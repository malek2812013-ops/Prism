package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.graphics.DepthMaskProcessor
import com.example.graphics.HandwrittenText
import com.example.graphics.WallpaperSceneAnalysis
import com.example.graphics.WallpaperSceneAnalyzer
import com.example.models.ClockAnimation
import com.example.models.ClockConfig
import com.example.models.ClockEffectType
import com.example.models.ClockFontChoice
import com.example.models.ClockStylePreset
import com.example.models.GlyphStroke
import com.example.models.LockScreenConfig
import com.example.models.WallpaperPreset
import com.example.sensors.TiltState
import com.example.ui.theme.BebasNeueFontFamily
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMoodTheme
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PacificoFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RighteousFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SyneFontFamily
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
    ClockFontChoice.BEBAS_NEUE -> BebasNeueFontFamily
    ClockFontChoice.SYNE -> SyneFontFamily
    ClockFontChoice.RIGHTEOUS -> RighteousFontFamily
    ClockFontChoice.CAVEAT -> CaveatFontFamily
    ClockFontChoice.CORMORANT -> CormorantFontFamily
    ClockFontChoice.ORBITRON -> OrbitronFontFamily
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
private fun DepthClockText3D(
    text: String,
    useHandwriting: Boolean,
    handwritingGlyphs: Map<Char, List<GlyphStroke>>,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    charHeight: Dp,
    strokeScale: Float,
    primaryColor: Color,
    frontBrush: Brush?,
    frontColor: Color,
    fontWeight: FontWeight = FontWeight.Bold,
    lineHeight: TextUnit = TextUnit.Unspecified,
    depthEnabled: Boolean,
    depthStrength: Float,
    tilt: TiltState,
) {
    val layers = if (depthEnabled && depthStrength > 0.04f) 6 else 0
    val stepX = if (layers > 0) (1.15f + tilt.tiltX * 1.4f) * depthStrength else 0f
    val stepY = if (layers > 0) (1.35f + tilt.tiltY * 1.2f) * depthStrength else 0f
    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
    )

    Box(contentAlignment = Alignment.Center) {
        if (layers > 0) {
            // Soft floating shadow cast behind the deepest layer
            val shadowX = stepX * (layers + 2.4f)
            val shadowY = stepY * (layers + 2.8f)
            if (useHandwriting) {
                HandwrittenText(
                    text = text,
                    glyphs = handwritingGlyphs,
                    color = Color.Black.copy(alpha = 0.28f * depthStrength),
                    charHeight = charHeight,
                    strokeScale = strokeScale * 1.08f,
                    fallbackStyle = baseStyle.copy(color = Color.Black.copy(alpha = 0.28f * depthStrength)),
                    modifier = Modifier.offset(x = shadowX.dp, y = shadowY.dp)
                )
            } else {
                Text(
                    text = text,
                    style = baseStyle.copy(color = Color.Black.copy(alpha = 0.30f * depthStrength)),
                    maxLines = 1,
                    modifier = Modifier.offset(x = shadowX.dp, y = shadowY.dp)
                )
            }

            // Stacked 3D extrusion layers from back to front
            for (i in layers downTo 1) {
                val frac = i.toFloat() / layers.toFloat()
                val layerColor = Color(
                    red = (primaryColor.red * (1f - frac * 0.65f)).coerceIn(0f, 1f),
                    green = (primaryColor.green * (1f - frac * 0.65f)).coerceIn(0f, 1f),
                    blue = (primaryColor.blue * (1f - frac * 0.60f)).coerceIn(0f, 1f),
                    alpha = (0.38f + (1f - frac) * 0.42f).coerceIn(0.18f, 0.85f)
                )
                val ox = (stepX * i).dp
                val oy = (stepY * i).dp
                if (useHandwriting) {
                    HandwrittenText(
                        text = text,
                        glyphs = handwritingGlyphs,
                        color = layerColor,
                        charHeight = charHeight,
                        strokeScale = strokeScale,
                        fallbackStyle = baseStyle.copy(color = layerColor),
                        modifier = Modifier.offset(x = ox, y = oy)
                    )
                } else {
                    Text(
                        text = text,
                        style = baseStyle.copy(color = layerColor),
                        maxLines = 1,
                        modifier = Modifier.offset(x = ox, y = oy)
                    )
                }
            }
        }

        // Front clock face
        if (useHandwriting) {
            HandwrittenText(
                text = text,
                glyphs = handwritingGlyphs,
                color = primaryColor,
                charHeight = charHeight,
                strokeScale = strokeScale,
                fallbackStyle = baseStyle.copy(color = primaryColor)
            )
        } else {
            Text(
                text = text,
                style = if (frontBrush != null) baseStyle.copy(brush = frontBrush) else baseStyle.copy(color = frontColor),
                maxLines = 1
            )
        }
    }
}

@Composable
fun StyledClockDisplay(
    config: ClockConfig,
    handwritingGlyphs: Map<Char, List<GlyphStroke>>,
    modifier: Modifier = Modifier,
    tilt: TiltState = TiltState(),
    lockConfig: LockScreenConfig? = null,
) {
    val context = LocalContext.current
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

    val useBehindSubject = config.depthBehindSubject && lockConfig != null
    val isSmartScene = config.style == ClockStylePreset.SMART_SCENE
    val needWallpaperAnalysis = (useBehindSubject || isSmartScene) && lockConfig != null

    // Load wallpaper, foreground subject cutout & smart scene analysis
    var depthBgBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var depthFgBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var sceneAnalysis by remember { mutableStateOf<WallpaperSceneAnalysis?>(null) }
    LaunchedEffect(
        needWallpaperAnalysis,
        useBehindSubject,
        lockConfig?.wallpaperPreset,
        lockConfig?.customWallpaperUri,
        lockConfig?.depthThreshold,
        lockConfig?.subjectCutoutStartRatio,
        lockConfig?.maskFeather
    ) {
        if (!needWallpaperAnalysis || lockConfig == null) {
            depthBgBitmap = null
            depthFgBitmap = null
            sceneAnalysis = null
            return@LaunchedEffect
        }
        val res = when (lockConfig.wallpaperPreset) {
            WallpaperPreset.PRISM_PEAK -> R.drawable.img_wallpaper_prism
            WallpaperPreset.MONSTERA_CRYSTAL -> R.drawable.img_wallpaper_botanical
            WallpaperPreset.NEBULA_ASTRONAUT -> R.drawable.img_wallpaper_astronaut
            WallpaperPreset.CUSTOM_PHOTO -> null
        }
        val decoded = DepthMaskProcessor.decodeSampledWallpaper(
            context = context,
            drawableResId = res,
            customUri = if (lockConfig.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) lockConfig.customWallpaperUri else null,
            maxDimen = 720
        )
        depthBgBitmap = if (useBehindSubject) decoded else null
        val fg = if (decoded != null && (useBehindSubject || isSmartScene)) {
            DepthMaskProcessor.buildForegroundCutout(
                source = decoded,
                threshold = lockConfig.depthThreshold,
                subjectTopRatio = lockConfig.subjectCutoutStartRatio,
                feather = lockConfig.maskFeather
            )
        } else null
        depthFgBitmap = if (useBehindSubject) fg else null
        sceneAnalysis = if (isSmartScene) WallpaperSceneAnalyzer.analyze(decoded, fg) else null
    }

    val primaryColor = when {
        isSmartScene && sceneAnalysis != null -> Color(sceneAnalysis!!.accentHex)
        config.useMoodAccent -> mood.primary
        else -> Color(config.customColorHex)
    }
    val faceOnColor = when {
        isSmartScene && sceneAnalysis != null -> if (useBehindSubject) Color(sceneAnalysis!!.inkHex) else mood.onSurface
        useBehindSubject -> Color.White
        else -> mood.onSurface
    }
    val textBrush = if (config.animation == ClockAnimation.SHIMMER) {
        Brush.linearGradient(
            colors = listOf(primaryColor, Color.White, mood.secondary, primaryColor),
            start = Offset(shimmer * 420f - 180f, 0f),
            end = Offset(shimmer * 420f + 160f, 120f)
        )
    } else if (isSmartScene && sceneAnalysis != null) {
        Brush.linearGradient(listOf(Color(sceneAnalysis!!.accentHex), Color(sceneAnalysis!!.secondaryHex), faceOnColor))
    } else {
        Brush.linearGradient(listOf(primaryColor, faceOnColor))
    }

    val fontFamily = fontFamilyFor(config.font)
    val useHandwriting = config.font == ClockFontChoice.HANDWRITING && handwritingGlyphs.isNotEmpty()
    val scale = config.clockScale.coerceIn(0.65f, 1.55f)
    val strokeScale = config.strokeWeightScale.coerceIn(0.5f, 1.8f)

    val clockContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = config.offsetX * 56.dp.toPx() + (if (config.depthEnabled) -tilt.tiltX * 6.dp.toPx() * config.depthStrength else 0f)
                    translationY = config.offsetY * 32.dp.toPx() + (if (config.depthEnabled) -tilt.tiltY * 5.dp.toPx() * config.depthStrength else 0f)
                    rotationZ = config.rotationDeg
                    if (config.depthEnabled && config.depthStrength > 0.04f) {
                        rotationY = tilt.tiltX * 12f * config.depthStrength
                        rotationX = -tilt.tiltY * 10f * config.depthStrength
                        cameraDistance = 12f * density
                    }
                }
                .then(animModifier),
            contentAlignment = Alignment.Center
        ) {
            if (config.clockEffect != ClockEffectType.NONE) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rad = size.minDimension * 0.44f
                    when (config.clockEffect) {
                        ClockEffectType.NEON_GLOW -> {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(primaryColor.copy(alpha = 0.36f), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = rad * 1.45f
                                ),
                                radius = rad * 1.45f,
                                center = Offset(cx, cy)
                            )
                        }
                        ClockEffectType.GLASS_SHEEN -> {
                            val sx = size.width * (shimmer * 1.4f - 0.2f)
                            drawLine(
                                brush = Brush.linearGradient(
                                    listOf(Color.Transparent, Color.White.copy(alpha = 0.30f), Color.Transparent)
                                ),
                                start = Offset(sx - 60f, 0f),
                                end = Offset(sx + 60f, size.height),
                                strokeWidth = 42.dp.toPx()
                            )
                        }
                        ClockEffectType.CHROMATIC_EDGE -> {
                            drawCircle(
                                color = Color(0xFF22D3EE).copy(alpha = 0.28f),
                                radius = rad * 0.92f,
                                center = Offset(cx - 8f, cy),
                                style = Stroke(width = 3.dp.toPx())
                            )
                            drawCircle(
                                color = Color(0xFFF43F5E).copy(alpha = 0.28f),
                                radius = rad * 0.92f,
                                center = Offset(cx + 8f, cy),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                        ClockEffectType.PULSE_AURA -> {
                            val pulseR = rad * (0.85f + 0.35f * (breathe - 0.96f) / 0.07f)
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.28f * pulseAlpha),
                                radius = pulseR,
                                center = Offset(cx, cy),
                                style = Stroke(width = 4.dp.toPx())
                            )
                        }
                        ClockEffectType.PARTICLE_HALO -> {
                            val baseAngle = shimmer * 2f * PI.toFloat()
                            for (i in 0 until 12) {
                                val ang = baseAngle + i * (2f * PI.toFloat() / 12f)
                                val px = cx + cos(ang) * rad * 1.05f
                                val py = cy + sin(ang) * rad * 0.62f
                                drawCircle(
                                    color = (if (i % 2 == 0) primaryColor else mood.secondary).copy(alpha = 0.68f),
                                    radius = (2f + (i % 3)).dp.toPx(),
                                    center = Offset(px, py)
                                )
                            }
                        }
                        ClockEffectType.NONE -> Unit
                    }
                }
            }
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
                                color = if (useBehindSubject) Color.White.copy(alpha = 0.82f) else mood.onSurfaceMuted
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        DepthClockText3D(
                            text = timeStr,
                            useHandwriting = useHandwriting,
                            handwritingGlyphs = handwritingGlyphs,
                            fontFamily = fontFamily,
                            fontSize = (56f * scale).sp,
                            letterSpacing = config.letterSpacingSp.sp,
                            charHeight = (54f * scale).dp,
                            strokeScale = strokeScale,
                            primaryColor = primaryColor,
                            frontBrush = textBrush,
                            frontColor = faceOnColor,
                            depthEnabled = config.depthEnabled,
                            depthStrength = config.depthStrength,
                            tilt = tilt
                        )
                        if (config.customMessage.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = config.customMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = faceOnColor.copy(alpha = 0.88f),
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
                        DepthClockText3D(
                            text = hourStr,
                            useHandwriting = useHandwriting,
                            handwritingGlyphs = handwritingGlyphs,
                            fontFamily = fontFamily,
                            fontSize = (52f * scale).sp,
                            lineHeight = (48f * scale).sp,
                            letterSpacing = config.letterSpacingSp.sp,
                            charHeight = (44f * scale).dp,
                            strokeScale = strokeScale,
                            primaryColor = primaryColor,
                            frontBrush = null,
                            frontColor = primaryColor,
                            fontWeight = FontWeight.Black,
                            depthEnabled = config.depthEnabled,
                            depthStrength = config.depthStrength,
                            tilt = tilt
                        )
                        DepthClockText3D(
                            text = minStr,
                            useHandwriting = useHandwriting,
                            handwritingGlyphs = handwritingGlyphs,
                            fontFamily = fontFamily,
                            fontSize = (52f * scale).sp,
                            lineHeight = (48f * scale).sp,
                            letterSpacing = config.letterSpacingSp.sp,
                            charHeight = (44f * scale).dp,
                            strokeScale = strokeScale,
                            primaryColor = primaryColor,
                            frontBrush = null,
                            frontColor = faceOnColor,
                            fontWeight = FontWeight.Light,
                            depthEnabled = config.depthEnabled,
                            depthStrength = config.depthStrength,
                            tilt = tilt
                        )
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
                        DepthClockText3D(
                            text = timeStr,
                            useHandwriting = useHandwriting,
                            handwritingGlyphs = handwritingGlyphs,
                            fontFamily = fontFamily,
                            fontSize = (36f * scale).sp,
                            letterSpacing = config.letterSpacingSp.sp,
                            charHeight = (36f * scale).dp,
                            strokeScale = strokeScale,
                            primaryColor = primaryColor,
                            frontBrush = null,
                            frontColor = primaryColor,
                            depthEnabled = config.depthEnabled,
                            depthStrength = config.depthStrength,
                            tilt = tilt
                        )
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
                    DepthClockText3D(
                        text = timeStr,
                        useHandwriting = useHandwriting,
                        handwritingGlyphs = handwritingGlyphs,
                        fontFamily = if (config.font == ClockFontChoice.OUTFIT) PlayfairDisplayFontFamily else fontFamily,
                        fontSize = (50f * scale).sp,
                        letterSpacing = config.letterSpacingSp.sp,
                        charHeight = (48f * scale).dp,
                        strokeScale = strokeScale,
                        primaryColor = primaryColor,
                        frontBrush = null,
                        frontColor = faceOnColor,
                        depthEnabled = config.depthEnabled,
                        depthStrength = config.depthStrength,
                        tilt = tilt
                    )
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

            ClockStylePreset.NEON_RING -> {
                val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
                val secProgress = cal.get(Calendar.SECOND) / 60f
                Box(
                    modifier = Modifier.padding(14.dp).size((168f * scale).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 7.dp.toPx()
                        val pad = stroke / 2f
                        val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = primaryColor.copy(alpha = 0.22f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(primaryColor, mood.secondary, primaryColor)),
                            startAngle = -90f,
                            sweepAngle = (360f * secProgress).coerceAtLeast(18f),
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        DepthClockText3D(
                            text = hourStr,
                            useHandwriting = useHandwriting,
                            handwritingGlyphs = handwritingGlyphs,
                            fontFamily = fontFamily,
                            fontSize = (40f * scale).sp,
                            letterSpacing = config.letterSpacingSp.sp,
                            charHeight = (36f * scale).dp,
                            strokeScale = strokeScale,
                            primaryColor = primaryColor,
                            frontBrush = null,
                            frontColor = faceOnColor,
                            depthEnabled = config.depthEnabled,
                            depthStrength = config.depthStrength * 0.7f,
                            tilt = tilt
                        )
                        Text(
                            text = minStr,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = (36f * scale).sp,
                                fontWeight = FontWeight.Light,
                                color = primaryColor
                            )
                        )
                        if (config.showDate) {
                            Text(dateStr.take(6).uppercase(), style = MaterialTheme.typography.labelSmall, color = faceOnColor.copy(alpha = 0.72f))
                        }
                    }
                }
            }

            ClockStylePreset.SPLIT_FLIP -> {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(hourStr, minStr).forEachIndexed { idx, part ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFF1A2233).copy(alpha = 0.90f),
                                            Color(0xFF0E1420).copy(alpha = 0.94f)
                                        )
                                    )
                                )
                                .padding(horizontal = (18f * scale).dp, vertical = (14f * scale).dp),
                            contentAlignment = Alignment.Center
                        ) {
                            DepthClockText3D(
                                text = part,
                                useHandwriting = useHandwriting,
                                handwritingGlyphs = handwritingGlyphs,
                                fontFamily = fontFamily,
                                fontSize = (44f * scale).sp,
                                letterSpacing = 1.sp,
                                charHeight = (40f * scale).dp,
                                strokeScale = strokeScale,
                                primaryColor = if (idx == 0) primaryColor else Color.White,
                                frontBrush = null,
                                frontColor = if (idx == 0) primaryColor else Color.White,
                                depthEnabled = config.depthEnabled,
                                depthStrength = config.depthStrength * 0.5f,
                                tilt = tilt
                            )
                            // Classic flip-clock center hinge crease
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.5.dp)
                                    .background(Color.Black.copy(alpha = 0.55f))
                                    .align(Alignment.Center)
                            )
                        }
                    }
                }
            }

            ClockStylePreset.VERTICAL_RAIL -> {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        DepthClockText3D(
                            text = hourStr,
                            useHandwriting = useHandwriting,
                            handwritingGlyphs = handwritingGlyphs,
                            fontFamily = fontFamily,
                            fontSize = (58f * scale).sp,
                            lineHeight = (52f * scale).sp,
                            letterSpacing = config.letterSpacingSp.sp,
                            charHeight = (50f * scale).dp,
                            strokeScale = strokeScale,
                            primaryColor = primaryColor,
                            frontBrush = null,
                            frontColor = primaryColor,
                            fontWeight = FontWeight.Black,
                            depthEnabled = config.depthEnabled,
                            depthStrength = config.depthStrength,
                            tilt = tilt
                        )
                        DepthClockText3D(
                            text = minStr,
                            useHandwriting = useHandwriting,
                            handwritingGlyphs = handwritingGlyphs,
                            fontFamily = fontFamily,
                            fontSize = (58f * scale).sp,
                            lineHeight = (52f * scale).sp,
                            letterSpacing = config.letterSpacingSp.sp,
                            charHeight = (50f * scale).dp,
                            strokeScale = strokeScale,
                            primaryColor = primaryColor,
                            frontBrush = null,
                            frontColor = faceOnColor,
                            fontWeight = FontWeight.Light,
                            depthEnabled = config.depthEnabled,
                            depthStrength = config.depthStrength,
                            tilt = tilt
                        )
                    }
                    Box(modifier = Modifier.width(3.dp).height((96f * scale).dp).clip(RoundedCornerShape(50)).background(primaryColor))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (config.showDate) {
                            Text(dateStr.uppercase(), style = MaterialTheme.typography.titleMedium, color = faceOnColor)
                        }
                        if (config.customMessage.isNotBlank()) {
                            Text(config.customMessage, style = MaterialTheme.typography.bodySmall, color = primaryColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            ClockStylePreset.ARCH_ARC -> {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth(0.75f).height(26.dp)) {
                        drawArc(
                            color = primaryColor.copy(alpha = 0.72f),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    DepthClockText3D(
                        text = timeStr,
                        useHandwriting = useHandwriting,
                        handwritingGlyphs = handwritingGlyphs,
                        fontFamily = fontFamily,
                        fontSize = (52f * scale).sp,
                        letterSpacing = config.letterSpacingSp.sp,
                        charHeight = (48f * scale).dp,
                        strokeScale = strokeScale,
                        primaryColor = primaryColor,
                        frontBrush = textBrush,
                        frontColor = faceOnColor,
                        depthEnabled = config.depthEnabled,
                        depthStrength = config.depthStrength,
                        tilt = tilt
                    )
                    if (config.showDate || config.customMessage.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .background(primaryColor.copy(alpha = 0.16f), RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (config.customMessage.isNotBlank()) config.customMessage else dateStr,
                                style = MaterialTheme.typography.labelLarge,
                                color = primaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            ClockStylePreset.SMART_SCENE -> {
                val scene = sceneAnalysis ?: WallpaperSceneAnalysis()
                val accent = Color(scene.accentHex)
                val sec = Color(scene.secondaryHex)
                val smartLightSpec = Offset(
                    x = 180f + tilt.tiltX * 220f,
                    y = 60f + tilt.tiltY * 140f
                )
                val smartBrush = Brush.linearGradient(
                    colors = listOf(accent, Color.White, sec, accent),
                    start = Offset(smartLightSpec.x - 200f, smartLightSpec.y - 80f),
                    end = Offset(smartLightSpec.x + 200f, smartLightSpec.y + 80f)
                )
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Live extracted palette badge showing what the wallpaper analyzer detected
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.18f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(accent))
                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(sec))
                            Text(
                                text = "AUTO · ${scene.sceneLabel.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (useBehindSubject) Color(scene.inkHex) else mood.onSurface
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    DepthClockText3D(
                        text = timeStr,
                        useHandwriting = useHandwriting,
                        handwritingGlyphs = handwritingGlyphs,
                        fontFamily = fontFamily,
                        fontSize = (56f * scale).sp,
                        letterSpacing = config.letterSpacingSp.sp,
                        charHeight = (52f * scale).dp,
                        strokeScale = strokeScale,
                        primaryColor = accent,
                        frontBrush = smartBrush,
                        frontColor = if (useBehindSubject) Color(scene.inkHex) else faceOnColor,
                        depthEnabled = config.depthEnabled,
                        depthStrength = config.depthStrength,
                        tilt = tilt
                    )
                    if (config.showDate || config.customMessage.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = listOfNotNull(
                                dateStr.takeIf { config.showDate },
                                config.customMessage.takeIf { it.isNotBlank() }
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = (if (useBehindSubject) Color(scene.inkHex) else mood.onSurface).copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
    }

    if (useBehindSubject && lockConfig != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 190.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            depthBgBitmap?.let { bg ->
                Image(
                    bitmap = bg.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            scaleX = 1.08f
                            scaleY = 1.08f
                            translationX = -tilt.tiltX * 10.dp.toPx()
                            translationY = -tilt.tiltY * 8.dp.toPx()
                        }
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.14f),
                                Color.Black.copy(alpha = 0.36f)
                            )
                        )
                    )
            )
            // Clock behind the subject cutout!
            clockContent()
            // Foreground cutout subject placed ON TOP of the clock!
            depthFgBitmap?.let { fg ->
                Image(
                    bitmap = fg.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            scaleX = 1.08f * lockConfig.foregroundScale.coerceIn(0.6f, 1.5f)
                            scaleY = 1.08f * lockConfig.foregroundScale.coerceIn(0.6f, 1.5f)
                            translationX = lockConfig.foregroundOffsetX * 80.dp.toPx() + tilt.tiltX * 12.dp.toPx()
                            translationY = lockConfig.foregroundOffsetY * 60.dp.toPx() + tilt.tiltY * 9.dp.toPx()
                        }
                )
            }
        }
    } else {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            clockContent()
        }
    }
}
