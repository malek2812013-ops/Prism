package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.models.CompanionAccessory
import com.example.models.CompanionConfig
import com.example.models.CompanionEyeStyle
import com.example.models.CompanionStyle
import com.example.models.TimeMood
import com.example.sensors.TiltState
import com.example.ui.theme.LocalMoodTheme
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive companion widget supporting custom colors, 7 body shapes, 5 eye styles,
 * 5 accessories, tilt leaning, tap bounce, and live time-of-day expressions.
 */
@Composable
fun InteractiveCompanionWidget(
    config: CompanionConfig,
    tilt: TiltState,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val moodTheme = LocalMoodTheme.current
    val nowMillis = rememberCurrentTimeMillis(tickSeconds = false)
    val hour = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
    }
    val activeMood = if (config.followSystemTime) TimeMood.forHour(hour) else config.manualMood

    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var tapBounce by remember { mutableStateOf(false) }
    var blink by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3800)
            blink = true
            delay(130)
            blink = false
        }
    }

    LaunchedEffect(tapBounce) {
        if (tapBounce) {
            delay(320)
            tapBounce = false
        }
    }

    val rawX = if (isDragging) dragTiltX else tilt.tiltX * config.tiltSensitivity
    val rawY = if (isDragging) dragTiltY else tilt.tiltY * config.tiltSensitivity

    val smoothX by animateFloatAsState(
        targetValue = rawX.coerceIn(-1f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.65f),
        label = "tiltX"
    )
    val smoothY by animateFloatAsState(
        targetValue = rawY.coerceIn(-1f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.65f),
        label = "tiltY"
    )
    val bounceScale by animateFloatAsState(
        targetValue = if (tapBounce) 1.15f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.42f),
        label = "bounce"
    )

    val auraColors = if (config.useCustomColor) {
        listOf(Color(config.primaryColorHex), Color(config.secondaryColorHex))
    } else {
        when (activeMood) {
            TimeMood.MORNING -> listOf(Color(0xFFFDE68A), Color(0xFF38BDF8))
            TimeMood.NOON -> listOf(moodTheme.primary, moodTheme.tertiary)
            TimeMood.GOLDEN -> listOf(Color(0xFFF59E0B), Color(0xFFFB7185))
            TimeMood.EVENING -> listOf(Color(0xFF818CF8), Color(0xFFE879F9))
            TimeMood.NIGHT -> listOf(Color(0xFF334155), Color(0xFF6366F1))
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { tapBounce = true }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false; dragTiltX = 0f; dragTiltY = 0f },
                    onDragCancel = { isDragging = false; dragTiltX = 0f; dragTiltY = 0f },
                    onDrag = { _, dragAmount ->
                        dragTiltX = (dragTiltX + dragAmount.x / 110f).coerceIn(-1f, 1f)
                        dragTiltY = (dragTiltY + dragAmount.y / 110f).coerceIn(-1f, 1f)
                    }
                )
            }
            .padding(horizontal = 18.dp, vertical = if (compact) 12.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 74.dp else 98.dp)
                .graphicsLayer {
                    rotationZ = smoothX * 22f
                    translationX = smoothX * 14.dp.toPx()
                    translationY = smoothY * 8.dp.toPx()
                    rotationY = smoothX * 18f
                    rotationX = -smoothY * 14f
                    scaleX = bounceScale
                    scaleY = bounceScale
                    cameraDistance = 12f * density
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(if (compact) 70.dp else 92.dp)) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f + 2.dp.toPx()
                val r = minOf(w, h) * 0.40f

                drawCircle(
                    brush = Brush.radialGradient(listOf(auraColors[0].copy(alpha = 0.42f), Color.Transparent)),
                    radius = r * 1.35f,
                    center = Offset(cx, cy)
                )

                val bodyBrush = Brush.linearGradient(colors = auraColors, start = Offset(0f, 0f), end = Offset(w, h))

                when (config.style) {
                    CompanionStyle.ORB_BUDDY -> {
                        drawCircle(brush = bodyBrush, radius = r, center = Offset(cx, cy))
                    }
                    CompanionStyle.PRISM_CAT -> {
                        val earLeft = Path().apply {
                            moveTo(cx - r * 0.78f, cy - r * 0.25f)
                            lineTo(cx - r * 0.72f, cy - r * 1.05f)
                            lineTo(cx - r * 0.16f, cy - r * 0.68f)
                            close()
                        }
                        val earRight = Path().apply {
                            moveTo(cx + r * 0.78f, cy - r * 0.25f)
                            lineTo(cx + r * 0.72f, cy - r * 1.05f)
                            lineTo(cx + r * 0.16f, cy - r * 0.68f)
                            close()
                        }
                        drawPath(earLeft, brush = bodyBrush)
                        drawPath(earRight, brush = bodyBrush)
                        drawCircle(brush = bodyBrush, radius = r * 0.96f, center = Offset(cx, cy + r * 0.06f))
                    }
                    CompanionStyle.PIXEL_BOT -> {
                        drawLine(
                            color = auraColors[0],
                            start = Offset(cx, cy - r * 0.78f),
                            end = Offset(cx + smoothX * 8f, cy - r * 1.15f),
                            strokeWidth = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = Offset(cx + smoothX * 8f, cy - r * 1.15f))
                        drawRoundRect(
                            brush = bodyBrush,
                            topLeft = Offset(cx - r * 0.96f, cy - r * 0.78f),
                            size = Size(r * 1.92f, r * 1.56f),
                            cornerRadius = CornerRadius(r * 0.45f, r * 0.45f)
                        )
                    }
                    CompanionStyle.CLOUD_SPIRIT -> {
                        drawCircle(brush = bodyBrush, radius = r * 0.56f, center = Offset(cx - r * 0.42f, cy + r * 0.1f))
                        drawCircle(brush = bodyBrush, radius = r * 0.56f, center = Offset(cx + r * 0.42f, cy + r * 0.1f))
                        drawCircle(brush = bodyBrush, radius = r * 0.72f, center = Offset(cx, cy - r * 0.18f))
                        drawRoundRect(
                            brush = bodyBrush,
                            topLeft = Offset(cx - r * 0.72f, cy),
                            size = Size(r * 1.44f, r * 0.65f),
                            cornerRadius = CornerRadius(r * 0.35f, r * 0.35f)
                        )
                    }
                    CompanionStyle.BUNNY_DROP -> {
                        drawOval(brush = bodyBrush, topLeft = Offset(cx - r * 0.56f, cy - r * 1.38f), size = Size(r * 0.42f, r * 0.95f))
                        drawOval(brush = bodyBrush, topLeft = Offset(cx + r * 0.14f, cy - r * 1.38f), size = Size(r * 0.42f, r * 0.95f))
                        drawCircle(brush = bodyBrush, radius = r * 0.94f, center = Offset(cx, cy + r * 0.1f))
                    }
                    CompanionStyle.GHOST_GLOW -> {
                        val ghost = Path().apply {
                            moveTo(cx - r * 0.88f, cy + r * 0.85f)
                            lineTo(cx - r * 0.88f, cy - r * 0.1f)
                            cubicTo(cx - r * 0.88f, cy - r * 1.15f, cx + r * 0.88f, cy - r * 1.15f, cx + r * 0.88f, cy - r * 0.1f)
                            lineTo(cx + r * 0.88f, cy + r * 0.85f)
                            quadraticTo(cx + r * 0.58f, cy + r * 0.52f, cx + r * 0.28f, cy + r * 0.85f)
                            quadraticTo(cx, cy + r * 0.52f, cx - r * 0.28f, cy + r * 0.85f)
                            quadraticTo(cx - r * 0.58f, cy + r * 0.52f, cx - r * 0.88f, cy + r * 0.85f)
                            close()
                        }
                        drawPath(ghost, brush = bodyBrush)
                    }
                    CompanionStyle.HEX_CORE -> {
                        val hex = Path().apply {
                            for (i in 0 until 6) {
                                val ang = (PI / 3.0 * i) - PI / 6.0
                                val px = cx + (r * 1.02f * cos(ang)).toFloat()
                                val py = cy + (r * 1.02f * sin(ang)).toFloat()
                                if (i == 0) moveTo(px, py) else lineTo(px, py)
                            }
                            close()
                        }
                        drawPath(hex, brush = bodyBrush)
                    }
                }

                // Soft specular gloss
                drawCircle(color = Color.White.copy(alpha = 0.26f), radius = r * 0.25f, center = Offset(cx - r * 0.34f, cy - r * 0.34f))

                // Eyes shift with tilt & respect user's eye style
                val eyeShiftX = smoothX * r * 0.19f
                val eyeShiftY = smoothY * r * 0.13f
                val eyeY = cy - r * 0.08f + eyeShiftY
                val eyeOffset = r * 0.34f
                val inkColor = Color(0xFF0B1220)

                val lx = cx - eyeOffset + eyeShiftX
                val rx = cx + eyeOffset + eyeShiftX

                if (blink || config.eyeStyle == CompanionEyeStyle.SLEEPY || (config.followSystemTime && activeMood == TimeMood.NIGHT)) {
                    drawLine(inkColor, Offset(lx - r * 0.13f, eyeY), Offset(lx + r * 0.13f, eyeY + r * 0.04f), 3.2.dp.toPx(), StrokeCap.Round)
                    drawLine(inkColor, Offset(rx - r * 0.13f, eyeY + r * 0.04f), Offset(rx + r * 0.13f, eyeY), 3.2.dp.toPx(), StrokeCap.Round)
                } else when (config.eyeStyle) {
                    CompanionEyeStyle.DOT -> {
                        val eyeR = r * 0.12f
                        drawCircle(inkColor, eyeR, Offset(lx, eyeY))
                        drawCircle(inkColor, eyeR, Offset(rx, eyeY))
                        drawCircle(Color.White, eyeR * 0.38f, Offset(lx - 2f, eyeY - 2f))
                        drawCircle(Color.White, eyeR * 0.38f, Offset(rx - 2f, eyeY - 2f))
                    }
                    CompanionEyeStyle.ANIME -> {
                        val eyeR = r * 0.16f
                        drawCircle(inkColor, eyeR, Offset(lx, eyeY))
                        drawCircle(inkColor, eyeR, Offset(rx, eyeY))
                        drawCircle(Color.White, eyeR * 0.45f, Offset(lx - 2.5f, eyeY - 2.5f))
                        drawCircle(Color.White, eyeR * 0.45f, Offset(rx - 2.5f, eyeY - 2.5f))
                        drawCircle(Color.White.copy(alpha = 0.85f), eyeR * 0.22f, Offset(lx + 2.5f, eyeY + 2.5f))
                        drawCircle(Color.White.copy(alpha = 0.85f), eyeR * 0.22f, Offset(rx + 2.5f, eyeY + 2.5f))
                    }
                    CompanionEyeStyle.STAR -> {
                        drawMiniStar(Offset(lx, eyeY), r * 0.16f, Color(0xFFFDE68A))
                        drawMiniStar(Offset(rx, eyeY), r * 0.16f, Color(0xFFFDE68A))
                    }
                    CompanionEyeStyle.HEART -> {
                        drawMiniHeart(Offset(lx, eyeY), r * 0.14f, Color(0xFFFB7185))
                        drawMiniHeart(Offset(rx, eyeY), r * 0.14f, Color(0xFFFB7185))
                    }
                    CompanionEyeStyle.SLEEPY -> Unit
                }

                // Cheek blush
                if (activeMood == TimeMood.MORNING || activeMood == TimeMood.GOLDEN || tapBounce) {
                    drawCircle(Color(0xFFFB7185).copy(alpha = 0.40f), r * 0.13f, Offset(cx - r * 0.56f + eyeShiftX, cy + r * 0.16f + eyeShiftY))
                    drawCircle(Color(0xFFFB7185).copy(alpha = 0.40f), r * 0.13f, Offset(cx + r * 0.56f + eyeShiftX, cy + r * 0.16f + eyeShiftY))
                }

                // Mouth
                val mouthY = cy + r * 0.24f + eyeShiftY
                val mouthPath = Path()
                if (activeMood == TimeMood.NIGHT && config.followSystemTime && !tapBounce) {
                    drawCircle(inkColor, r * 0.08f, Offset(cx + eyeShiftX, mouthY + r * 0.04f))
                } else {
                    val smile = when {
                        tapBounce || activeMood == TimeMood.MORNING -> r * 0.24f
                        activeMood == TimeMood.NOON -> r * 0.04f
                        else -> r * 0.16f
                    }
                    mouthPath.moveTo(cx - r * 0.20f + eyeShiftX, mouthY)
                    mouthPath.quadraticTo(cx + eyeShiftX, mouthY + smile, cx + r * 0.20f + eyeShiftX, mouthY)
                    drawPath(mouthPath, inkColor, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                }

                // Optional Accessory!
                when (config.accessory) {
                    CompanionAccessory.NONE -> Unit
                    CompanionAccessory.GLASSES -> {
                        drawRoundRect(inkColor, Offset(lx - r * 0.23f, eyeY - r * 0.16f), Size(r * 0.46f, r * 0.32f), CornerRadius(6f, 6f), style = Stroke(2.4.dp.toPx()))
                        drawRoundRect(inkColor, Offset(rx - r * 0.23f, eyeY - r * 0.16f), Size(r * 0.46f, r * 0.32f), CornerRadius(6f, 6f), style = Stroke(2.4.dp.toPx()))
                        drawLine(inkColor, Offset(lx + r * 0.23f, eyeY), Offset(rx - r * 0.23f, eyeY), 2.4.dp.toPx())
                    }
                    CompanionAccessory.HALO -> {
                        drawOval(
                            color = Color(0xFFFDE68A),
                            topLeft = Offset(cx - r * 0.48f, cy - r * 1.24f),
                            size = Size(r * 0.96f, r * 0.26f),
                            style = Stroke(3.dp.toPx())
                        )
                    }
                    CompanionAccessory.CROWN -> {
                        val crown = Path().apply {
                            moveTo(cx - r * 0.38f, cy - r * 0.85f)
                            lineTo(cx - r * 0.42f, cy - r * 1.22f)
                            lineTo(cx - r * 0.16f, cy - r * 1.02f)
                            lineTo(cx, cy - r * 1.32f)
                            lineTo(cx + r * 0.16f, cy - r * 1.02f)
                            lineTo(cx + r * 0.42f, cy - r * 1.22f)
                            lineTo(cx + r * 0.38f, cy - r * 0.85f)
                            close()
                        }
                        drawPath(crown, color = Color(0xFFF59E0B))
                        drawPath(crown, color = Color(0xFFFDE68A), style = Stroke(1.5.dp.toPx(), join = StrokeJoin.Round))
                    }
                    CompanionAccessory.HEADPHONES -> {
                        drawArc(
                            color = Color(0xFF0F172A),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(cx - r * 1.02f, cy - r * 0.98f),
                            size = Size(r * 2.04f, r * 1.85f),
                            style = Stroke(4.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawRoundRect(Color(0xFF38BDF8), Offset(cx - r * 1.15f, cy - r * 0.22f), Size(r * 0.26f, r * 0.54f), CornerRadius(8f, 8f))
                        drawRoundRect(Color(0xFF38BDF8), Offset(cx + r * 0.89f, cy - r * 0.22f), Size(r * 0.26f, r * 0.54f), CornerRadius(8f, 8f))
                    }
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = auraColors[0].copy(alpha = 0.2f)) {
                    Text(
                        text = activeMood.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (moodTheme.isDark) auraColors[0] else moodTheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(text = config.customName, style = MaterialTheme.typography.labelMedium, color = moodTheme.onSurfaceMuted)
            }
            if (config.showGreeting) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (tapBounce) "Hey there!" else activeMood.greeting,
                    style = MaterialTheme.typography.titleLarge,
                    color = moodTheme.onSurface
                )
                Text(
                    text = if (isDragging) "Leaning with touch" else activeMood.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = moodTheme.onSurfaceMuted
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMiniStar(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) radius else radius * 0.45f
            val ang = Math.toRadians((i * 36 - 90).toDouble())
            val px = center.x + (r * cos(ang)).toFloat()
            val py = center.y + (r * sin(ang)).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, color = color)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMiniHeart(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + r * 0.9f)
        cubicTo(center.x - r * 1.4f, center.y + r * 0.1f, center.x - r * 1.2f, center.y - r * 1.1f, center.x, center.y - r * 0.35f)
        cubicTo(center.x + r * 1.2f, center.y - r * 1.1f, center.x + r * 1.4f, center.y + r * 0.1f, center.x, center.y + r * 0.9f)
        close()
    }
    drawPath(path, color = color)
}
