package com.example.graphics

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.GlyphStroke

private fun findGlyph(glyphs: Map<Char, List<GlyphStroke>>, ch: Char): List<GlyphStroke>? =
    glyphs[ch] ?: glyphs[ch.uppercaseChar()] ?: glyphs[ch.lowercaseChar()]

/**
 * Renders any string using the user's hand-drawn vector glyphs saved in Room.
 * Uses true per-character hybrid rendering so drawn glyphs ALWAYS appear immediately
 * even if a few characters haven't been drawn yet.
 */
@Composable
fun HandwrittenText(
    text: String,
    glyphs: Map<Char, List<GlyphStroke>>,
    color: Color,
    charHeight: Dp = 56.dp,
    charSpacing: Dp = 4.dp,
    strokeScale: Float = 1.0f,
    fallbackStyle: TextStyle = TextStyle.Default,
    modifier: Modifier = Modifier,
) {
    if (text.isEmpty()) return

    val anyDrawn = text.any { ch -> ch != ' ' && findGlyph(glyphs, ch) != null }
    if (!anyDrawn) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = fallbackStyle.copy(color = color),
                maxLines = 1
            )
        }
        return
    }

    val allDrawn = text.all { ch -> ch == ' ' || findGlyph(glyphs, ch) != null }
    if (allDrawn) {
        val cellWidthDp = charHeight * 0.60f
        val spaceWidthDp = charHeight * 0.30f
        val totalWidth = text.fold(0.dp) { acc, ch ->
            acc + (if (ch == ' ') spaceWidthDp else if (ch == ':') charHeight * 0.32f else cellWidthDp) + charSpacing
        }.coerceAtLeast(charHeight * 0.4f)

        Canvas(
            modifier = modifier
                .width(totalWidth)
                .height(charHeight)
        ) {
            val h = size.height
            val cellW = h * 0.60f
            val spaceW = h * 0.30f
            val colonW = h * 0.32f
            val gap = charSpacing.toPx()

            var cursorX = 0f
            text.forEach { ch ->
                val advance = when (ch) {
                    ' ' -> spaceW
                    ':' -> colonW
                    else -> cellW
                }
                val strokes = findGlyph(glyphs, ch)
                if (strokes != null) {
                    val drawW = if (ch == ':') cellW * 0.55f else cellW
                    val offsetX = if (ch == ':') cursorX - (drawW - colonW) * 0.5f else cursorX
                    drawGlyphStrokes(strokes, offsetX, drawW, h, color, strokeScale)
                }
                cursorX += advance + gap
            }
        }
    } else {
        // True per-character hybrid row: drawn chars render as user handwriting, missing chars render cleanly in fallbackStyle
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(charSpacing)
        ) {
            text.forEach { ch ->
                val strokes = findGlyph(glyphs, ch)
                when {
                    ch == ' ' -> Box(Modifier.width(charHeight * 0.28f).height(charHeight))
                    strokes != null -> {
                        val w = if (ch == ':') charHeight * 0.34f else charHeight * 0.58f
                        Canvas(modifier = Modifier.width(w).height(charHeight)) {
                            drawGlyphStrokes(strokes, 0f, size.width, size.height, color, strokeScale)
                        }
                    }
                    else -> {
                        Text(
                            text = ch.toString(),
                            style = fallbackStyle.copy(
                                color = color,
                                fontSize = if (fallbackStyle.fontSize.isSp) fallbackStyle.fontSize else (charHeight.value * 0.85f).sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGlyphStrokes(
    strokes: List<GlyphStroke>,
    offsetX: Float,
    drawW: Float,
    drawH: Float,
    color: Color,
    strokeScale: Float,
) {
    for (stroke in strokes) {
        val pts = stroke.points
        if (pts.size == 1) {
            drawCircle(
                color = color,
                radius = (stroke.strokeWidth * drawH * 0.55f * strokeScale).coerceAtLeast(2.5f),
                center = Offset(offsetX + pts[0].x * drawW, pts[0].y * drawH)
            )
        } else if (pts.size > 1) {
            val path = Path()
            path.moveTo(offsetX + pts[0].x * drawW, pts[0].y * drawH)
            for (i in 1 until pts.size) {
                val prev = pts[i - 1]
                val curr = pts[i]
                val midX = offsetX + ((prev.x + curr.x) * 0.5f) * drawW
                val midY = ((prev.y + curr.y) * 0.5f) * drawH
                path.quadraticTo(
                    offsetX + prev.x * drawW,
                    prev.y * drawH,
                    midX,
                    midY
                )
            }
            val last = pts.last()
            path.lineTo(offsetX + last.x * drawW, last.y * drawH)
            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = (stroke.strokeWidth * drawH * strokeScale).coerceAtLeast(3f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                )
            )
        }
    }
}

/**
 * Draws handwritten vector text directly onto an Android system Canvas (used by the Live Depth Wallpaper service).
 * Returns the rendered width in pixels.
 */
fun drawHandwrittenTextOnNativeCanvas(
    canvas: android.graphics.Canvas,
    text: String,
    glyphs: Map<Char, List<GlyphStroke>>,
    centerX: Float,
    centerY: Float,
    charHeightPx: Float,
    colorInt: Int,
    strokeScale: Float = 1.0f,
    fallbackPaint: Paint? = null,
) {
    if (text.isEmpty()) return
    val cellW = charHeightPx * 0.60f
    val spaceW = charHeightPx * 0.30f
    val colonW = charHeightPx * 0.32f
    val gap = charHeightPx * 0.06f

    val totalW = text.sumOf { ch ->
        val adv = when (ch) {
            ' ' -> spaceW
            ':' -> colonW
            else -> cellW
        }
        (adv + gap).toDouble()
    }.toFloat() - gap

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorInt
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorInt
        style = Paint.Style.FILL
    }
    val textPaint = fallbackPaint ?: Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorInt
        textSize = charHeightPx * 0.88f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }

    var cursorX = centerX - totalW / 2f
    val topY = centerY - charHeightPx / 2f

    text.forEach { ch ->
        val advance = when (ch) {
            ' ' -> spaceW
            ':' -> colonW
            else -> cellW
        }
        val strokes = findGlyph(glyphs, ch)
        if (strokes != null) {
            val drawW = if (ch == ':') cellW * 0.55f else cellW
            val offsetX = if (ch == ':') cursorX - (drawW - colonW) * 0.5f else cursorX
            for (stroke in strokes) {
                val pts = stroke.points
                if (pts.size == 1) {
                    val rad = (stroke.strokeWidth * charHeightPx * 0.55f * strokeScale).coerceAtLeast(2.5f)
                    canvas.drawCircle(offsetX + pts[0].x * drawW, topY + pts[0].y * charHeightPx, rad, dotPaint)
                } else if (pts.size > 1) {
                    val path = android.graphics.Path()
                    path.moveTo(offsetX + pts[0].x * drawW, topY + pts[0].y * charHeightPx)
                    for (i in 1 until pts.size) {
                        val prev = pts[i - 1]
                        val curr = pts[i]
                        val midX = offsetX + ((prev.x + curr.x) * 0.5f) * drawW
                        val midY = topY + ((prev.y + curr.y) * 0.5f) * charHeightPx
                        path.quadTo(offsetX + prev.x * drawW, topY + prev.y * charHeightPx, midX, midY)
                    }
                    val last = pts.last()
                    path.lineTo(offsetX + last.x * drawW, topY + last.y * charHeightPx)
                    paint.strokeWidth = (stroke.strokeWidth * charHeightPx * strokeScale).coerceAtLeast(3f)
                    canvas.drawPath(path, paint)
                }
            }
        } else if (ch != ' ') {
            textPaint.color = colorInt
            canvas.drawText(ch.toString(), cursorX + advance / 2f, centerY + charHeightPx * 0.28f, textPaint)
        }
        cursorX += advance + gap
    }
}

@Composable
fun GlyphPreviewCanvas(
    strokes: List<GlyphStroke>,
    color: Color,
    strokeScale: Float = 1.0f,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawGlyphStrokes(strokes, 0f, size.width, size.height, color, strokeScale)
    }
}
