package com.example.graphics

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

/**
 * Real pixel-level analysis of a wallpaper + optional foreground cutout mask so
 * the Smart Adaptive Clock can automatically pick harmonious colors, crisp sky
 * contrast (dark ink vs glowing white), mood label, and safe sky position.
 */
data class WallpaperSceneAnalysis(
    val accentHex: Long = 0xFF38BDF8,
    val secondaryHex: Long = 0xFF818CF8,
    val inkHex: Long = 0xFFFFFFFF,
    val isLightSky: Boolean = false,
    val suggestedBiasY: Float = 0.24f,
    val sceneLabel: String = "Adaptive Scene",
)

object WallpaperSceneAnalyzer {

    suspend fun analyze(
        baseBitmap: Bitmap?,
        fgCutout: Bitmap? = null,
    ): WallpaperSceneAnalysis = withContext(Dispatchers.Default) {
        if (baseBitmap == null) return@withContext WallpaperSceneAnalysis()

        val w = baseBitmap.width.coerceAtLeast(1)
        val h = baseBitmap.height.coerceAtLeast(1)
        val stepX = max(1, w / 28)
        val stepY = max(1, h / 40)

        // 1) Measure top-sky luminance for guaranteed legibility
        var skyLumSum = 0.0
        var skyCount = 0
        for (y in 0 until (h * 0.34f).toInt().coerceAtLeast(1) step stepY) {
            for (x in 0 until w step stepX) {
                val p = baseBitmap.getPixel(x, y)
                val lum = 0.2126 * AndroidColor.red(p) + 0.7152 * AndroidColor.green(p) + 0.0722 * AndroidColor.blue(p)
                skyLumSum += lum
                skyCount++
            }
        }
        val avgSkyLum = if (skyCount > 0) skyLumSum / skyCount else 80.0
        val isLightSky = avgSkyLum > 158.0

        // 2) Bucket hues across the whole image to extract dominant vibrant accent
        val hueBins = IntArray(12)
        val hueR = LongArray(12)
        val hueG = LongArray(12)
        val hueB = LongArray(12)
        val hsv = FloatArray(3)

        var totalR = 0L
        var totalG = 0L
        var totalB = 0L
        var totalCount = 0

        for (y in 0 until h step stepY) {
            for (x in 0 until w step stepX) {
                val p = baseBitmap.getPixel(x, y)
                val r = AndroidColor.red(p)
                val g = AndroidColor.green(p)
                val b = AndroidColor.blue(p)
                totalR += r; totalG += g; totalB += b; totalCount++
                AndroidColor.RGBToHSV(r, g, b, hsv)
                if (hsv[1] > 0.22f && hsv[2] > 0.16f && hsv[2] < 0.96f) {
                    val bin = ((hsv[0] / 30f).toInt()).coerceIn(0, 11)
                    hueBins[bin]++
                    hueR[bin] += r
                    hueG[bin] += g
                    hueB[bin] += b
                }
            }
        }

        val bestBin = hueBins.indices.maxByOrNull { hueBins[it] } ?: 6
        val accentInt = if (hueBins[bestBin] > 4) {
            val c = hueBins[bestBin]
            val r = (hueR[bestBin] / c).toInt().coerceIn(0, 255)
            val g = (hueG[bestBin] / c).toInt().coerceIn(0, 255)
            val b = (hueB[bestBin] / c).toInt().coerceIn(0, 255)
            // Gently boost brightness/saturation if sky is dark so clock pops vividly
            AndroidColor.RGBToHSV(r, g, b, hsv)
            hsv[1] = hsv[1].coerceIn(0.45f, 0.92f)
            hsv[2] = if (isLightSky) hsv[2].coerceIn(0.22f, 0.56f) else hsv[2].coerceIn(0.76f, 0.98f)
            AndroidColor.HSVToColor(hsv)
        } else if (totalCount > 0) {
            AndroidColor.rgb((totalR / totalCount).toInt(), (totalG / totalCount).toInt(), (totalB / totalCount).toInt())
        } else {
            AndroidColor.parseColor("#38BDF8")
        }

        val secondBin = hueBins.indices.filter { it != bestBin && kotlin.math.abs(it - bestBin) > 1 }.maxByOrNull { hueBins[it] }
            ?: ((bestBin + 3) % 12)
        val secondaryInt = if (hueBins[secondBin] > 2) {
            val c = hueBins[secondBin]
            AndroidColor.rgb(
                (hueR[secondBin] / c).toInt().coerceIn(40, 255),
                (hueG[secondBin] / c).toInt().coerceIn(40, 255),
                (hueB[secondBin] / c).toInt().coerceIn(40, 255)
            )
        } else {
            AndroidColor.HSVToColor(floatArrayOf((hsv[0] + 42f) % 360f, 0.65f, if (isLightSky) 0.45f else 0.92f))
        }

        // 3) Inspect foreground cutout top edge to place clock in open space above/behind subject
        var suggestedBiasY = 0.24f
        if (fgCutout != null) {
            val fw = fgCutout.width.coerceAtLeast(1)
            val fh = fgCutout.height.coerceAtLeast(1)
            var subjectTopY = fh
            val fxStep = max(1, fw / 20)
            for (y in 0 until fh step max(1, fh / 40)) {
                var opaqueCount = 0
                var sampled = 0
                for (x in (fw * 0.2f).toInt() until (fw * 0.8f).toInt() step fxStep) {
                    val alpha = AndroidColor.alpha(fgCutout.getPixel(x, y))
                    if (alpha > 150) opaqueCount++
                    sampled++
                }
                if (sampled > 0 && opaqueCount.toFloat() / sampled >= 0.22f) {
                    subjectTopY = y
                    break
                }
            }
            val topFrac = subjectTopY.toFloat() / fh.toFloat()
            suggestedBiasY = (topFrac - 0.12f).coerceIn(0.14f, 0.36f)
        }

        // 4) Derive descriptive real scene mood label
        AndroidColor.RGBToHSV(AndroidColor.red(accentInt), AndroidColor.green(accentInt), AndroidColor.blue(accentInt), hsv)
        val hue = hsv[0]
        val sceneLabel = when {
            hue in 75f..165f && isLightSky -> "Botanical Daylight"
            hue in 75f..165f -> "Emerald Night"
            hue in 15f..60f && isLightSky -> "Golden Hour"
            hue in 15f..60f -> "Amber Dusk"
            hue in 180f..255f && isLightSky -> "Alpine Sky"
            hue in 180f..255f -> "Deep Horizon"
            hue in 255f..335f -> "Prism Nebula"
            else -> if (isLightSky) "Soft Studio" else "Obsidian Calm"
        }

        val inkInt = if (isLightSky) AndroidColor.parseColor("#0F1A2B") else AndroidColor.WHITE
        WallpaperSceneAnalysis(
            accentHex = (accentInt.toLong() and 0xFFFFFFFFL),
            secondaryHex = (secondaryInt.toLong() and 0xFFFFFFFFL),
            inkHex = (inkInt.toLong() and 0xFFFFFFFFL),
            isLightSky = isLightSky,
            suggestedBiasY = suggestedBiasY,
            sceneLabel = sceneLabel,
        )
    }
}
