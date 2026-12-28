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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.models.CompanionConfig
import com.example.models.CompanionStyle
import com.example.models.TimeMood
import com.example.sensors.TiltState
import com.example.ui.theme.LocalMoodTheme
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * Interactive companion widget that literally leans with the phone's accelerometer/gravity tilt
 * (and also lets the user drag to test leaning on flat desks/emulators), changes its expression
 * & aura based on the time of day, and bounces playfully when tapped.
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
        targetValue = if (tapBounce) 1.14f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.42f),
        label = "bounce"
    )

    val auraColors = when (activeMood) {
        TimeMood.MORNING -> listOf(Color(0xFFFDE68A), Color(0xFF38BDF8))
        TimeMood.NOON -> listOf(moodTheme.primary, moodTheme.tertiary)
        TimeMood.GOLDEN -> listOf(Color(0xFFF59E0B), Color(0xFFFB7185))
        TimeMood.EVENING -> listOf(Color(0xFF818CF8), Color(0xFFE879F9))
        TimeMood.NIGHT -> listOf(Color(0xFF334155), Color(0xFF6366F1))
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
                .size(if (compact) 74.dp else 94.dp)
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
            Canvas(modifier = Modifier.size(if (compact) 70.dp else 88.dp)) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f
                val r = minOf(w, h) * 0.42f

                // Soft glowing aura behind character
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(auraColors[0].copy(alpha = 0.42f), Color.Transparent)
                    ),
                    radius = r * 1.3f,
                    center = Offset(cx, cy)
                )

                val bodyBrush = Brush.linearGradient(
                    colors = auraColors,
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )

                // Body silhouette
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
                        // Antenna
                        drawLine(
                            color = auraColors[0],
                            start = Offset(cx, cy - r * 0.78f),
                            end = Offset(cx + smoothX * 8f, cy - r * 1.15f),
                            strokeWidth = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 5.dp.toPx(),
                            center = Offset(cx + smoothX * 8f, cy - r * 1.15f)
                        )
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
                }

                // Gloss specular highlight
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = r * 0.26f,
                    center = Offset(cx - r * 0.34f, cy - r * 0.38f)
                )

                // Facial expression shifts with lean direction AND time of day!
                val eyeShiftX = smoothX * r * 0.20f
                val eyeShiftY = smoothY * r * 0.14f
                val eyeY = cy - r * 0.10f + eyeShiftY
                val eyeOffset = r * 0.34f
                val inkColor = Color(0xFF0B1220)

                if (blink || activeMood == TimeMood.NIGHT) {
                    // Closed / sleepy crescent eyes
                    drawLine(
                        color = inkColor,
                        start = Offset(cx - eyeOffset - r * 0.14f + eyeShiftX, eyeY),
                        end = Offset(cx - eyeOffset + r * 0.14f + eyeShiftX, eyeY + r * 0.04f),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = inkColor,
                        start = Offset(cx + eyeOffset - r * 0.14f + eyeShiftX, eyeY + r * 0.04f),
                        end = Offset(cx + eyeOffset + r * 0.14f + eyeShiftX, eyeY),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                } else {
                    val eyeR = when (activeMood) {
                        TimeMood.MORNING -> r * 0.13f
                        TimeMood.NOON -> r * 0.11f
                        TimeMood.GOLDEN -> r * 0.12f
                        TimeMood.EVENING -> r * 0.10f
                        TimeMood.NIGHT -> r * 0.08f
                    }
                    drawCircle(inkColor, radius = eyeR, center = Offset(cx - eyeOffset + eyeShiftX, eyeY))
                    drawCircle(inkColor, radius = eyeR, center = Offset(cx + eyeOffset + eyeShiftX, eyeY))
                    // Bright eye catchlights
                    drawCircle(Color.White, radius = eyeR * 0.38f, center = Offset(cx - eyeOffset + eyeShiftX - 2f, eyeY - 2f))
                    drawCircle(Color.White, radius = eyeR * 0.38f, center = Offset(cx + eyeOffset + eyeShiftX - 2f, eyeY - 2f))
                }

                // Cheek blush for golden & morning moods
                if (activeMood == TimeMood.MORNING || activeMood == TimeMood.GOLDEN || tapBounce) {
                    drawCircle(Color(0xFFFB7185).copy(alpha = 0.42f), radius = r * 0.14f, center = Offset(cx - r * 0.56f + eyeShiftX, cy + r * 0.16f + eyeShiftY))
                    drawCircle(Color(0xFFFB7185).copy(alpha = 0.42f), radius = r * 0.14f, center = Offset(cx + r * 0.56f + eyeShiftX, cy + r * 0.16f + eyeShiftY))
                }

                // Mouth varies with time of day & tap bounce
                val mouthY = cy + r * 0.24f + eyeShiftY
                val mouthPath = Path()
                when {
                    tapBounce || activeMood == TimeMood.MORNING -> {
                        mouthPath.moveTo(cx - r * 0.22f + eyeShiftX, mouthY)
                        mouthPath.quadraticTo(cx + eyeShiftX, mouthY + r * 0.26f, cx + r * 0.22f + eyeShiftX, mouthY)
                    }
                    activeMood == TimeMood.NOON -> {
                        mouthPath.moveTo(cx - r * 0.18f + eyeShiftX, mouthY + r * 0.04f)
                        mouthPath.lineTo(cx + r * 0.18f + eyeShiftX, mouthY + r * 0.04f)
                    }
                    activeMood == TimeMood.GOLDEN -> {
                        mouthPath.moveTo(cx - r * 0.20f + eyeShiftX, mouthY)
                        mouthPath.quadraticTo(cx + eyeShiftX, mouthY + r * 0.18f, cx + r * 0.20f + eyeShiftX, mouthY)
                    }
                    activeMood == TimeMood.EVENING -> {
                        mouthPath.moveTo(cx - r * 0.16f + eyeShiftX, mouthY)
                        mouthPath.quadraticTo(cx + eyeShiftX, mouthY + r * 0.12f, cx + r * 0.16f + eyeShiftX, mouthY)
                    }
                    activeMood == TimeMood.NIGHT -> {
                        drawCircle(inkColor, radius = r * 0.09f, center = Offset(cx + eyeShiftX, mouthY + r * 0.04f))
                    }
                }
                if (activeMood != TimeMood.NIGHT) {
                    drawPath(
                        path = mouthPath,
                        color = inkColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = auraColors[0].copy(alpha = 0.2f)
                ) {
                    Text(
                        text = activeMood.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (moodTheme.isDark) auraColors[0] else moodTheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = config.customName,
                    style = MaterialTheme.typography.labelMedium,
                    color = moodTheme.onSurfaceMuted
                )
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
