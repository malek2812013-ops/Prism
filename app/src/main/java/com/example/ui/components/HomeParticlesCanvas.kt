package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.models.HomeParticleEffect
import com.example.ui.theme.LocalMoodTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight 60/120 FPS ambient & swipe/touch-reactive particle layer for the Home screen.
 * Responds directly to horizontal pager scroll offset, tilt, and tap ripple coordinates.
 */
@Composable
fun HomeParticlesCanvas(
    effect: HomeParticleEffect,
    pageScrollOffset: () -> Float,
    touchPoint: Offset?,
    touchPulse: Float,
    tiltX: Float,
    tiltY: Float,
    modifier: Modifier = Modifier,
) {
    if (effect == HomeParticleEffect.NONE) return
    val mood = LocalMoodTheme.current

    val infinite = rememberInfiniteTransition(label = "homeParticles")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "particlePhase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val rad = phase * 2f * PI.toFloat()
        val scrollShift = -pageScrollOffset() * w * 0.14f
        val tx = -tiltX * 18f
        val ty = -tiltY * 14f

        when (effect) {
            HomeParticleEffect.STARLIGHT -> {
                for (i in 0 until 24) {
                    val baseX = ((i * 71) % 100) / 100f * w
                    val baseY = (((i * 43) % 100) / 100f + phase * 0.12f) % 1f * h
                    val x = ((baseX + scrollShift * (0.4f + (i % 3) * 0.3f) + tx) % w + w) % w
                    val y = ((baseY + ty) % h + h) % h
                    val twinkle = (0.28f + 0.72f * sin(rad * 2.5f + i).coerceAtLeast(0f))
                    val c = if (i % 4 == 0) mood.primary else Color.White
                    drawCircle(c.copy(alpha = twinkle * 0.55f), radius = (1.3f + (i % 3) * 0.9f).dp.toPx(), center = Offset(x, y))
                }
            }
            HomeParticleEffect.ORBS -> {
                for (i in 0 until 10) {
                    val baseX = ((i * 89) % 100) / 100f * w + sin(rad + i) * 26f
                    val baseY = (((i * 53) % 100) / 100f + (1f - phase) * 0.18f) % 1f * h
                    val x = ((baseX + scrollShift * (0.5f + (i % 2) * 0.4f) + tx) % w + w) % w
                    val c = when (i % 3) {
                        0 -> mood.primary
                        1 -> mood.secondary
                        else -> mood.tertiary
                    }
                    drawCircle(c.copy(alpha = 0.18f), radius = (12f + (i % 4) * 9f).dp.toPx(), center = Offset(x, baseY + ty))
                }
            }
            HomeParticleEffect.PETALS -> {
                for (i in 0 until 18) {
                    val baseX = (((i * 61) % 100) / 100f + sin(rad + i) * 0.06f) * w
                    val baseY = (((i * 37) % 100) / 100f + phase * (0.25f + (i % 3) * 0.08f)) % 1f * h
                    val x = ((baseX + scrollShift * 0.7f + tx) % w + w) % w
                    val c = if (i % 2 == 0) mood.primary else mood.onSurface
                    drawLine(
                        color = c.copy(alpha = 0.25f),
                        start = Offset(x, baseY),
                        end = Offset(x + 8f, baseY + 12f),
                        strokeWidth = 2.2.dp.toPx()
                    )
                }
            }
            HomeParticleEffect.CYBER_SPARKS -> {
                for (i in 0 until 20) {
                    val baseX = ((i * 47) % 100) / 100f * w
                    val baseY = (((i * 83) % 100) / 100f - phase * (0.35f + (i % 3) * 0.12f)) * h
                    val x = ((baseX + scrollShift + tx * 1.4f) % w + w) % w
                    val y = ((baseY % h) + h) % h
                    val c = if (i % 2 == 0) mood.primary else mood.secondary
                    drawLine(
                        color = c.copy(alpha = 0.42f),
                        start = Offset(x, y),
                        end = Offset(x + cos(rad + i) * 6f, y + 18.dp.toPx()),
                        strokeWidth = 1.6.dp.toPx()
                    )
                }
            }
            HomeParticleEffect.NONE -> Unit
        }

        // Reactive touch ripple burst when tapping/dragging on the Home canvas
        if (touchPoint != null && touchPulse > 0.01f) {
            val radius = (1f - touchPulse) * 110.dp.toPx() + 14.dp.toPx()
            drawCircle(
                color = mood.primary.copy(alpha = touchPulse * 0.34f),
                radius = radius,
                center = touchPoint
            )
            for (k in 0 until 8) {
                val ang = k * (2f * PI.toFloat() / 8f) + phase * 3f
                val dist = radius * 0.92f
                val px = touchPoint.x + cos(ang) * dist
                val py = touchPoint.y + sin(ang) * dist
                drawCircle(
                    color = (if (k % 2 == 0) mood.primary else mood.secondary).copy(alpha = touchPulse * 0.72f),
                    radius = (2.5f + touchPulse * 2f).dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }
    }
}
