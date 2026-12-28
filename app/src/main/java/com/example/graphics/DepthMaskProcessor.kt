package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.ArrayDeque
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Generates a foreground subject cutout bitmap (transparent sky/background) so the
 * 3D lock screen clock literally renders BEHIND peaks, objects, leaves, or characters.
 * Uses border-seeded color-distance flood fill + vertical subject prior + soft feathering.
 */
object DepthMaskProcessor {

    suspend fun decodeSampledWallpaper(
        context: Context,
        drawableResId: Int?,
        customUri: String?,
        maxDimen: Int = 960,
    ): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            if (!customUri.isNullOrBlank()) {
                val uri = Uri.parse(customUri)
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
            } else if (drawableResId != null) {
                BitmapFactory.decodeResource(context.resources, drawableResId, bounds)
            } else return@runCatching null

            var sample = 1
            while (bounds.outWidth / sample > maxDimen || bounds.outHeight / sample > maxDimen) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            if (!customUri.isNullOrBlank()) {
                val uri = Uri.parse(customUri)
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            } else if (drawableResId != null) {
                BitmapFactory.decodeResource(context.resources, drawableResId, opts)
            } else null
        }.getOrNull()
    }

    suspend fun buildForegroundCutout(
        source: Bitmap,
        threshold: Float,
        subjectTopRatio: Float,
        feather: Float = 0.55f,
    ): Bitmap = withContext(Dispatchers.Default) {
        // Process on a compact working grid for instant slider response (~15-35ms), then scale smoothly.
        val workW = 240
        val aspect = source.height.toFloat() / source.width.coerceAtLeast(1).toFloat()
        val workH = (workW * aspect).toInt().coerceIn(240, 520)

        val small = Bitmap.createScaledBitmap(source, workW, workH, true)
        val pixels = IntArray(workW * workH)
        small.getPixels(pixels, 0, workW, 0, 0, workW, workH)

        val isBg = BooleanArray(workW * workH)
        val visited = BooleanArray(workW * workH)
        val queue = ArrayDeque<Int>()

        // Sample average color across upper edges to model the sky/backdrop
        var sumR = 0L
        var sumG = 0L
        var sumB = 0L
        var count = 0
        val seedRows = max(2, (workH * 0.08f).toInt())
        for (y in 0 until seedRows) {
            for (x in 0 until workW step 2) {
                val c = pixels[y * workW + x]
                sumR += Color.red(c)
                sumG += Color.green(c)
                sumB += Color.blue(c)
                count++
            }
        }
        val baseR = (sumR / count.coerceAtLeast(1)).toFloat()
        val baseG = (sumG / count.coerceAtLeast(1)).toFloat()
        val baseB = (sumB / count.coerceAtLeast(1)).toFloat()

        // Seed flood fill from the entire top row and upper left/right borders
        for (x in 0 until workW) {
            val idx = x
            visited[idx] = true
            isBg[idx] = true
            queue.add(idx)
        }
        val sideLimit = (workH * 0.62f).toInt()
        for (y in 1 until sideLimit) {
            val left = y * workW
            val right = y * workW + (workW - 1)
            if (!visited[left]) {
                visited[left] = true; isBg[left] = true; queue.add(left)
            }
            if (!visited[right]) {
                visited[right] = true; isBg[right] = true; queue.add(right)
            }
        }

        // Convert UI threshold [0.1..0.9] to color distance tolerance
        val localTol = 18f + threshold * 68f
        val globalTol = 40f + threshold * 118f
        val topCutoffY = (workH * subjectTopRatio.coerceIn(0.05f, 0.72f)).toInt()

        val dx = intArrayOf(1, -1, 0, 0)
        val dy = intArrayOf(0, 0, 1, -1)

        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            val cx = cur % workW
            val cy = cur / workW
            val cColor = pixels[cur]
            val cR = Color.red(cColor)
            val cG = Color.green(cColor)
            val cB = Color.blue(cColor)

            // Stop background flood below lower portion so grounded subjects stay solid
            val maxFloodY = (workH * 0.82f).toInt()
            if (cy >= maxFloodY) continue

            for (dir in 0 until 4) {
                val nx = cx + dx[dir]
                val ny = cy + dy[dir]
                if (nx < 0 || nx >= workW || ny < 0 || ny >= workH) continue
                val nIdx = ny * workW + nx
                if (visited[nIdx]) continue

                val nColor = pixels[nIdx]
                val nR = Color.red(nColor)
                val nG = Color.green(nColor)
                val nB = Color.blue(nColor)

                val stepDist = colorDist(cR, cG, cB, nR, nG, nB)
                val baseDist = colorDist(baseR.toInt(), baseG.toInt(), baseB.toInt(), nR, nG, nB)

                val isAboveHorizon = ny < topCutoffY
                val allowLocal = stepDist < (if (isAboveHorizon) localTol * 1.45f else localTol)
                val allowGlobal = baseDist < (if (isAboveHorizon) globalTol * 1.35f else globalTol * 0.92f)
                if (ny < (workH * 0.10f).toInt() || (allowLocal && allowGlobal) || (isAboveHorizon && stepDist < localTol * 1.85f)) {
                    visited[nIdx] = true
                    isBg[nIdx] = true
                    queue.add(nIdx)
                }
            }
        }

        // Compose soft feathered alpha mask
        val featherRadius = when {
            feather < 0.25f -> 0
            feather < 0.65f -> 1
            else -> 2
        }
        val outPixels = IntArray(workW * workH)
        for (y in 0 until workH) {
            for (x in 0 until workW) {
                val idx = y * workW + x
                val c = pixels[idx]
                if (isBg[idx]) {
                    outPixels[idx] = Color.TRANSPARENT
                } else if (featherRadius == 0) {
                    outPixels[idx] = Color.argb(255, Color.red(c), Color.green(c), Color.blue(c))
                } else {
                    var fgNeighbors = 0
                    var totalNeighbors = 0
                    for (oy in -featherRadius..featherRadius) {
                        for (ox in -featherRadius..featherRadius) {
                            val nx = x + ox
                            val ny = y + oy
                            if (nx in 0 until workW && ny in 0 until workH) {
                                totalNeighbors++
                                if (!isBg[ny * workW + nx]) fgNeighbors++
                            }
                        }
                    }
                    val alpha = if (fgNeighbors == totalNeighbors) {
                        255
                    } else {
                        ((fgNeighbors.toFloat() / totalNeighbors.toFloat()) * 255f).toInt().coerceIn(0, 255)
                    }
                    outPixels[idx] = Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c))
                }
            }
        }

        val maskSmall = Bitmap.createBitmap(workW, workH, Bitmap.Config.ARGB_8888)
        maskSmall.setPixels(outPixels, 0, workW, 0, 0, workW, workH)
        val result = Bitmap.createScaledBitmap(maskSmall, source.width, source.height, true)
        if (maskSmall !== result) maskSmall.recycle()
        if (small !== source) small.recycle()
        result
    }

    private fun colorDist(r1: Int, g1: Int, b1: Int, r2: Int, g2: Int, b2: Int): Float {
        val dr = (r1 - r2).toFloat()
        val dg = (g1 - g2).toFloat()
        val db = (b1 - b2).toFloat()
        // Weighted perceptual RGB distance + luminance sensitivity
        val l1 = 0.299f * r1 + 0.587f * g1 + 0.114f * b1
        val l2 = 0.299f * r2 + 0.587f * g2 + 0.114f * b2
        return sqrt(0.30f * dr * dr + 0.59f * dg * dg + 0.11f * db * db) + abs(l1 - l2) * 0.25f
    }

    fun hasMeaningfulCutout(cutout: Bitmap?): Boolean {
        if (cutout == null) return false
        var fgCount = 0
        var total = 0
        val stepX = max(1, cutout.width / 24)
        val stepY = max(1, cutout.height / 24)
        for (y in 0 until cutout.height step stepY) {
            for (x in 0 until cutout.width step stepX) {
                if (Color.alpha(cutout.getPixel(x, y)) > 120) fgCount++
                total++
            }
        }
        val ratio = fgCount.toFloat() / total.coerceAtLeast(1)
        return ratio in 0.08f..0.92f
    }
}
