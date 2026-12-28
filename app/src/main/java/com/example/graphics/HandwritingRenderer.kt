package com.example.graphics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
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
import com.example.models.GlyphStroke

/**
 * Renders any string using the user's hand-drawn vector glyphs saved in Room.
 * Falls back cleanly to standard text characters for any glyph not drawn yet.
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
    val totalChars = text.length
    val cellWidthDp = charHeight * 0.62f
    val spaceWidthDp = charHeight * 0.32f
    val totalWidth = text.fold(0.dp) { acc, ch ->
        acc + (if (ch == ' ') spaceWidthDp else if (ch == ':') charHeight * 0.34f else cellWidthDp) + charSpacing
    }

    // Use a single unified Canvas when every non-space char is drawn for ultra-smooth 3D shadow layering
    val allDrawn = text.all { ch ->
        ch == ' ' || glyphs.containsKey(ch) || glyphs.containsKey(ch.uppercaseChar()) || glyphs.containsKey(ch.lowercaseChar())
    }

    if (allDrawn && totalChars > 0) {
        Canvas(
            modifier = modifier
                .width(totalWidth)
                .height(charHeight)
        ) {
            val h = size.height
            val cellW = h * 0.62f
            val spaceW = h * 0.32f
            val colonW = h * 0.34f
            val gap = charSpacing.toPx()

            var cursorX = 0f
            text.forEach { ch ->
                val advance = when (ch) {
                    ' ' -> spaceW
                    ':' -> colonW
                    else -> cellW
                }
                val strokes = glyphs[ch]
                    ?: glyphs[ch.uppercaseChar()]
                    ?: glyphs[ch.lowercaseChar()]
                if (strokes != null) {
                    val drawW = if (ch == ':') cellW * 0.55f else cellW
                    val offsetX = if (ch == ':') cursorX - (drawW - colonW) * 0.5f else cursorX
                    for (stroke in strokes) {
                        val path = Path()
                        val pts = stroke.points
                        if (pts.size == 1) {
                            drawCircle(
                                color = color,
                                radius = (stroke.strokeWidth * h * 0.55f * strokeScale).coerceAtLeast(2.5f),
                                center = Offset(offsetX + pts[0].x * drawW, pts[0].y * h)
                            )
                        } else if (pts.size > 1) {
                            path.moveTo(offsetX + pts[0].x * drawW, pts[0].y * h)
                            for (i in 1 until pts.size) {
                                val prev = pts[i - 1]
                                val curr = pts[i]
                                val midX = offsetX + ((prev.x + curr.x) * 0.5f) * drawW
                                val midY = ((prev.y + curr.y) * 0.5f) * h
                                path.quadraticTo(
                                    offsetX + prev.x * drawW,
                                    prev.y * h,
                                    midX,
                                    midY
                                )
                            }
                            val last = pts.last()
                            path.lineTo(offsetX + last.x * drawW, last.y * h)
                            drawPath(
                                path = path,
                                color = color,
                                style = Stroke(
                                    width = (stroke.strokeWidth * h * strokeScale).coerceAtLeast(3f),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                )
                            )
                        }
                    }
                }
                cursorX += advance + gap
            }
        }
    } else {
        // Hybrid inline rendering: drawn chars use Canvas, missing chars render cleanly in fallbackStyle
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(text = text, style = fallbackStyle.copy(color = color))
        }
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
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)
        for (stroke in strokes) {
            val pts = stroke.points
            if (pts.size == 1) {
                drawCircle(
                    color = color,
                    radius = (stroke.strokeWidth * unit * 0.55f * strokeScale).coerceAtLeast(2f),
                    center = Offset(pts[0].x * w, pts[0].y * h)
                )
            } else if (pts.size > 1) {
                val path = Path().apply {
                    moveTo(pts[0].x * w, pts[0].y * h)
                    for (i in 1 until pts.size) {
                        val prev = pts[i - 1]
                        val curr = pts[i]
                        quadraticTo(
                            prev.x * w,
                            prev.y * h,
                            (prev.x + curr.x) * 0.5f * w,
                            (prev.y + curr.y) * 0.5f * h
                        )
                    }
                    lineTo(pts.last().x * w, pts.last().y * h)
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(
                        width = (stroke.strokeWidth * unit * strokeScale).coerceAtLeast(2.5f),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}
