package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.models.EdgeLightingConfig
import com.example.models.EdgeLightingEffect
import com.example.services.EdgeLightingEvent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reusable full-bleed animated Edge Lighting+ overlay used both live inside PrismLock
 * when notifications arrive AND inside the Edge Lighting preview studio.
 */
@Composable
fun EdgeLightingOverlay(
    config: EdgeLightingConfig,
    activeEvent: EdgeLightingEvent?,
    modifier: Modifier = Modifier,
    alwaysAnimatePreview: Boolean = false,
) {
    val visible = activeEvent != null || alwaysAnimatePreview
    if (!visible) return

    val infinite = rememberInfiniteTransition(label = "edgeLighting")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween((2600f / config.speed.coerceIn(0.4f, 2.5f)).toInt().coerceAtLeast(500), easing = LinearEasing)
        ),
        label = "edgePhase"
    )

    val statusPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val c1 = Color(config.colorHex)
    val c2 = Color(config.secondaryColorHex)
    val rainbowColors = listOf(
        Color(0xFF38BDF8),
        Color(0xFF818CF8),
        Color(0xFFE879F9),
        Color(0xFFFB7185),
        Color(0xFFF59E0B),
        Color(0xFF34D399),
        Color(0xFF38BDF8),
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val strokePx = config.strokeWidthDp.dp.toPx()
            val radiusPx = config.cornerRadiusDp.dp.toPx()
            val rad = phase * 2f * PI.toFloat()
            val glowAlpha = config.glowIntensity.coerceIn(0.2f, 1f)

            val brush = if (config.useRainbow || config.effect == EdgeLightingEffect.RAINBOW_FLOW) {
                Brush.sweepGradient(colors = rainbowColors, center = Offset(w / 2f, h / 2f))
            } else {
                Brush.linearGradient(
                    colors = listOf(c1, c2, c1),
                    start = Offset(w * (0.5f + 0.5f * cos(rad)), 0f),
                    end = Offset(w * (0.5f - 0.5f * cos(rad)), h)
                )
            }

            when (config.effect) {
                EdgeLightingEffect.GLOW_BORDER, EdgeLightingEffect.RAINBOW_FLOW -> {
                    rotate(degrees = if (config.useRainbow || config.effect == EdgeLightingEffect.RAINBOW_FLOW) phase * 360f * 0.25f else 0f, pivot = center) {
                        // Outer soft glow halo
                        drawRoundRect(
                            brush = brush,
                            topLeft = Offset(strokePx / 2f, strokePx / 2f),
                            size = Size(w - strokePx, h - strokePx),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                            alpha = glowAlpha * 0.34f,
                            style = Stroke(width = strokePx * 2.8f)
                        )
                        // Sharp neon core
                        drawRoundRect(
                            brush = brush,
                            topLeft = Offset(strokePx / 2f, strokePx / 2f),
                            size = Size(w - strokePx, h - strokePx),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                            alpha = glowAlpha,
                            style = Stroke(width = strokePx)
                        )
                    }
                }

                EdgeLightingEffect.ECLIPSE_WAVE -> {
                    val pulseR = (w * (0.42f + 0.28f * sin(rad).coerceAtLeast(0f)))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(c1.copy(alpha = glowAlpha * 0.45f), c2.copy(alpha = glowAlpha * 0.22f), Color.Transparent),
                            center = Offset(w / 2f, statusPad.toPx() + 26.dp.toPx()),
                            radius = pulseR
                        ),
                        radius = pulseR,
                        center = Offset(w / 2f, statusPad.toPx() + 26.dp.toPx())
                    )
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                        size = Size(w - strokePx, h - strokePx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        alpha = glowAlpha * 0.65f,
                        style = Stroke(width = strokePx * 0.8f)
                    )
                }

                EdgeLightingEffect.SPARKLE_SWEEP -> {
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                        size = Size(w - strokePx, h - strokePx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        alpha = glowAlpha * 0.42f,
                        style = Stroke(width = strokePx)
                    )
                    val sweepY = phase * h
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, c1, Color.White, c2, Color.Transparent)),
                        start = Offset(0f, sweepY),
                        end = Offset(w * 0.25f, sweepY),
                        strokeWidth = strokePx * 1.4f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, c2, Color.White, c1, Color.Transparent)),
                        start = Offset(w * 0.75f, h - sweepY),
                        end = Offset(w, h - sweepY),
                        strokeWidth = strokePx * 1.4f,
                        cap = StrokeCap.Round
                    )
                    // Edge sparkles
                    for (i in 0 until 8) {
                        val yPos = ((i / 8f + phase) % 1f) * h
                        val leftSide = i % 2 == 0
                        val xPos = if (leftSide) strokePx else w - strokePx
                        drawCircle(Color.White.copy(alpha = glowAlpha * 0.9f), radius = strokePx * 0.85f, center = Offset(xPos, yPos))
                    }
                }

                EdgeLightingEffect.NEON_PULSE -> {
                    val beat = 0.25f + 0.75f * sin(rad * 2f).coerceAtLeast(0f)
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                        size = Size(w - strokePx, h - strokePx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        alpha = glowAlpha * beat * 0.42f,
                        style = Stroke(width = strokePx * 3.4f)
                    )
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                        size = Size(w - strokePx, h - strokePx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        alpha = glowAlpha * beat,
                        style = Stroke(width = strokePx)
                    )
                }

                EdgeLightingEffect.DUAL_SIDE -> {
                    val barLen = h * (0.35f + 0.28f * sin(rad).coerceAtLeast(0f))
                    val startY = (h - barLen) / 2f
                    drawLine(
                        brush = Brush.verticalGradient(listOf(Color.Transparent, c1, Color.White, c2, Color.Transparent)),
                        start = Offset(strokePx, startY),
                        end = Offset(strokePx, startY + barLen),
                        strokeWidth = strokePx * 2.2f,
                        cap = StrokeCap.Round,
                        alpha = glowAlpha * 0.38f
                    )
                    drawLine(
                        brush = Brush.verticalGradient(listOf(Color.Transparent, c1, c2, Color.Transparent)),
                        start = Offset(strokePx, startY),
                        end = Offset(strokePx, startY + barLen),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round,
                        alpha = glowAlpha
                    )
                    drawLine(
                        brush = Brush.verticalGradient(listOf(Color.Transparent, c2, Color.White, c1, Color.Transparent)),
                        start = Offset(w - strokePx, startY),
                        end = Offset(w - strokePx, startY + barLen),
                        strokeWidth = strokePx * 2.2f,
                        cap = StrokeCap.Round,
                        alpha = glowAlpha * 0.38f
                    )
                    drawLine(
                        brush = Brush.verticalGradient(listOf(Color.Transparent, c2, c1, Color.Transparent)),
                        start = Offset(w - strokePx, startY),
                        end = Offset(w - strokePx, startY + barLen),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round,
                        alpha = glowAlpha
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = config.showBannerPill && activeEvent != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = statusPad + 14.dp, start = 24.dp, end = 24.dp)
        ) {
            activeEvent?.let { ev ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xE60B1120),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, c1.copy(alpha = 0.75f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(26.dp).background(c1.copy(alpha = 0.22f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = c1, modifier = Modifier.size(15.dp))
                        }
                        Text(
                            text = if (ev.title.isNotBlank()) "${ev.appName} · ${ev.title}" else ev.appName,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
