package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.graphics.HandwrittenText
import com.example.models.ClockAnimation
import com.example.models.ClockConfig
import com.example.models.ClockFontChoice
import com.example.models.ClockStylePreset
import com.example.models.GlyphStroke
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMoodTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PacificoFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun fontFamilyFor(choice: ClockFontChoice): FontFamily = when (choice) {
    ClockFontChoice.OUTFIT -> OutfitFontFamily
    ClockFontChoice.SPACE_GROTESK -> SpaceGroteskFontFamily
    ClockFontChoice.PLAYFAIR -> PlayfairDisplayFontFamily
    ClockFontChoice.JETBRAINS -> JetBrainsMonoFontFamily
    ClockFontChoice.PACIFICO -> PacificoFontFamily
    ClockFontChoice.HANDWRITING -> OutfitFontFamily // Fallback when glyph missing
}

@Composable
fun rememberCurrentTimeMillis(tickSeconds: Boolean): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(tickSeconds) {
        while (true) {
            now = System.currentTimeMillis()
            delay(if (tickSeconds) 1000L else 10_000L)
        }
    }
    return now
}

@Composable
fun StyledClockDisplay(
    config: ClockConfig,
    handwritingGlyphs: Map<Char, List<GlyphStroke>>,
    modifier: Modifier = Modifier,
) {
    val mood = LocalMoodTheme.current
    val nowMillis = rememberCurrentTimeMillis(tickSeconds = config.showSeconds || config.style == ClockStylePreset.MINIMAL_ANALOG)
    val date = remember(nowMillis) { Date(nowMillis) }

    val pattern = when {
        config.use24Hour && config.showSeconds -> "HH:mm:ss"
        config.use24Hour -> "HH:mm"
        config.showSeconds -> "hh:mm:ss"
        else -> "hh:mm"
    }
    val timeStr = remember(nowMillis, pattern) {
        SimpleDateFormat(pattern, Locale.getDefault()).format(date)
    }
    val hourStr = remember(nowMillis, config.use24Hour) {
        SimpleDateFormat(if (config.use24Hour) "HH" else "hh", Locale.getDefault()).format(date)
    }
    val minStr = remember(nowMillis) {
        SimpleDateFormat("mm", Locale.getDefault()).format(date)
    }
    val dateStr = remember(nowMillis) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(date)
    }

    val infinite = rememberInfiniteTransition(label = "clockAnim")
    val breathe by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe"
    )
    val floatOffset by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float"
    )
    val shimmer by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.68f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    val animModifier = when (config.animation) {
        ClockAnimation.BREATHE -> Modifier.graphicsLayer { scaleX = breathe; scaleY = breathe }
        ClockAnimation.FLOAT -> Modifier.graphicsLayer { translationY = floatOffset.dp.toPx() }
        ClockAnimation.PULSE -> Modifier.graphicsLayer { alpha = pulseAlpha }
        else -> Modifier
    }

    val primaryColor = if (config.useMoodAccent) mood.primary else Color(config.customColorHex)
    val textBrush = if (config.animation == ClockAnimation.SHIMMER) {
        Brush.linearGradient(
            colors = listOf(primaryColor, Color.White, mood.secondary, primaryColor),
            start = Offset(shimmer * 420f - 180f, 0f),
            end = Offset(shimmer * 420f + 160f, 120f)
        )
    } else {
        Brush.linearGradient(listOf(primaryColor, mood.onSurface))
    }

    val fontFamily = fontFamilyFor(config.font)
    val useHandwriting = config.font == ClockFontChoice.HANDWRITING && handwritingGlyphs.isNotEmpty()
    val scale = config.clockScale.coerceIn(0.75f, 1.35f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(animModifier),
        contentAlignment = Alignment.Center
    ) {
        when (config.style) {
            ClockStylePreset.DIGITAL_BOLD -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    if (config.showDate) {
                        Text(
                            text = dateStr.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = mood.onSurfaceMuted
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    if (useHandwriting) {
                        HandwrittenText(
                            text = timeStr,
                            glyphs = handwritingGlyphs,
                            color = primaryColor,
                            charHeight = (54f * scale).dp,
                            fallbackStyle = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = (54f * scale).sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    } else {
                        Text(
                            text = timeStr,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = (56f * scale).sp,
                                fontWeight = FontWeight.Bold,
                                brush = textBrush,
                                letterSpacing = (-1.5).sp
                            ),
                            maxLines = 1
                        )
                    }
                    if (config.customMessage.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = config.customMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = mood.onSurface.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            ClockStylePreset.STACKED_TALL -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        if (useHandwriting) {
                            HandwrittenText(
                                text = hourStr,
                                glyphs = handwritingGlyphs,
                                color = primaryColor,
                                charHeight = (44f * scale).dp,
                                fallbackStyle = TextStyle(fontFamily = fontFamily, fontSize = (46f * scale).sp, fontWeight = FontWeight.Bold)
                            )
                            HandwrittenText(
                                text = minStr,
                                glyphs = handwritingGlyphs,
                                color = mood.onSurface,
                                charHeight = (44f * scale).dp,
                                fallbackStyle = TextStyle(fontFamily = fontFamily, fontSize = (46f * scale).sp, fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Text(
                                text = hourStr,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = (52f * scale).sp,
                                    lineHeight = (48f * scale).sp,
                                    fontWeight = FontWeight.Black,
                                    color = primaryColor
                                )
                            )
                            Text(
                                text = minStr,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = (52f * scale).sp,
                                    lineHeight = (48f * scale).sp,
                                    fontWeight = FontWeight.Light,
                                    color = mood.onSurface
                                )
                            )
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.weight(1f).padding(start = 16.dp)
                    ) {
                        if (config.showDate) {
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.titleMedium,
                                color = mood.onSurface
                            )
                        }
                        if (config.customMessage.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(primaryColor.copy(alpha = 0.16f), RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = config.customMessage,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = primaryColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            ClockStylePreset.CAPSULE_CARD -> {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .background(primaryColor.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        if (useHandwriting) {
                            HandwrittenText(
                                text = timeStr,
                                glyphs = handwritingGlyphs,
                                color = primaryColor,
                                charHeight = (36f * scale).dp,
                                fallbackStyle = TextStyle(fontFamily = fontFamily, fontSize = (36f * scale).sp, fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Text(
                                text = timeStr,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = (36f * scale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        if (config.showDate) {
                            Text(dateStr, style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        }
                        if (config.customMessage.isNotBlank()) {
                            Text(
                                config.customMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = mood.onSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            ClockStylePreset.EDITORIAL_DATE -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = if (config.customMessage.isNotBlank()) config.customMessage.uppercase() else "TODAY",
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor
                    )
                    Spacer(Modifier.height(4.dp))
                    if (useHandwriting) {
                        HandwrittenText(
                            text = timeStr,
                            glyphs = handwritingGlyphs,
                            color = mood.onSurface,
                            charHeight = (48f * scale).dp,
                            fallbackStyle = TextStyle(fontFamily = PlayfairDisplayFontFamily, fontSize = (48f * scale).sp)
                        )
                    } else {
                        Text(
                            text = timeStr,
                            style = TextStyle(
                                fontFamily = if (config.font == ClockFontChoice.OUTFIT) PlayfairDisplayFontFamily else fontFamily,
                                fontSize = (50f * scale).sp,
                                fontWeight = FontWeight.Bold,
                                color = mood.onSurface
                            )
                        )
                    }
                    if (config.showDate) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.bodyLarge,
                            color = mood.onSurfaceMuted
                        )
                    }
                }
            }

            ClockStylePreset.MINIMAL_ANALOG -> {
                val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
                val sec = cal.get(Calendar.SECOND)
                val min = cal.get(Calendar.MINUTE)
                val hr = cal.get(Calendar.HOUR)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Canvas(modifier = Modifier.size((92f * scale).dp)) {
                        val r = size.minDimension / 2f
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.14f),
                            radius = r,
                            center = c
                        )
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.55f),
                            radius = r - 3.dp.toPx(),
                            center = c,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        // Tick marks
                        for (i in 0 until 12) {
                            val ang = Math.toRadians((i * 30 - 90).toDouble())
                            val inner = r * 0.80f
                            val outer = r * 0.90f
                            drawLine(
                                color = mood.onSurfaceMuted.copy(alpha = 0.65f),
                                start = Offset(c.x + (inner * cos(ang)).toFloat(), c.y + (inner * sin(ang)).toFloat()),
                                end = Offset(c.x + (outer * cos(ang)).toFloat(), c.y + (outer * sin(ang)).toFloat()),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        // Hour hand
                        val hrAng = Math.toRadians(((hr + min / 60f) * 30 - 90).toDouble())
                        drawLine(
                            color = mood.onSurface,
                            start = c,
                            end = Offset(c.x + (r * 0.48f * cos(hrAng)).toFloat(), c.y + (r * 0.48f * sin(hrAng)).toFloat()),
                            strokeWidth = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        // Minute hand
                        val minAng = Math.toRadians((min * 6 - 90).toDouble())
                        drawLine(
                            color = primaryColor,
                            start = c,
                            end = Offset(c.x + (r * 0.70f * cos(minAng)).toFloat(), c.y + (r * 0.70f * sin(minAng)).toFloat()),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        // Second hand
                        val secAng = Math.toRadians((sec * 6 - 90).toDouble())
                        drawLine(
                            color = mood.secondary,
                            start = c,
                            end = Offset(c.x + (r * 0.78f * cos(secAng)).toFloat(), c.y + (r * 0.78f * sin(secAng)).toFloat()),
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(color = primaryColor, radius = 4.dp.toPx(), center = c)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = timeStr,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = (28f * scale).sp,
                                fontWeight = FontWeight.Bold,
                                color = mood.onSurface
                            )
                        )
                        if (config.showDate) {
                            Text(dateStr, style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                        }
                        if (config.customMessage.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = config.customMessage,
                                style = MaterialTheme.typography.labelLarge,
                                color = primaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
