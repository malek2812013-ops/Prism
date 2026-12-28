package com.example

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LauncherDatabase
import com.example.data.LauncherPreferences
import com.example.graphics.DepthMaskProcessor
import com.example.graphics.HandwrittenText
import com.example.graphics.WallpaperSceneAnalysis
import com.example.graphics.WallpaperSceneAnalyzer
import com.example.models.ClockFontChoice
import com.example.models.GlyphSerializer
import com.example.models.LiveEffectType
import com.example.models.LockScreenConfig
import com.example.models.WallpaperPreset
import com.example.ui.components.fontFamilyFor
import com.example.ui.components.rememberCurrentTimeMillis
import com.example.ui.theme.PrismLockTheme
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Full-screen PrismLock Cover Lock Screen Activity using standard Android
 * `setShowWhenLocked(true)` + `setTurnScreenOn(true)` APIs.
 *
 * Security note: Android strictly blocks third-party overlays from mirroring or
 * forwarding touches onto the system PIN/Pattern keypad (`FLAG_SECURE` / tapjacking).
 * Instead, swiping up gracefully:
 * - Finishes straight to Home when no lock credential is configured (`!isKeyguardSecure`).
 * - Calls `KeyguardManager.requestDismissKeyguard()` so Honor's real secure
 *   PIN / Pattern / Biometric prompt opens seamlessly when locked.
 */
class PrismLockScreenActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        val prefs = LauncherPreferences(applicationContext)
        val db = LauncherDatabase.getInstance(applicationContext)
        val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager

        setContent {
            val config by prefs.lockScreenConfig.collectAsStateWithLifecycle(initialValue = LockScreenConfig())
            val glyphFlow = remember(db) {
                db.glyphDao().observeAll().map { list ->
                    list.mapNotNull { e ->
                        val ch = e.charKey.firstOrNull() ?: return@mapNotNull null
                        ch to GlyphSerializer.decode(e.strokesJson)
                    }.toMap()
                }
            }
            val glyphs by glyphFlow.collectAsStateWithLifecycle(initialValue = emptyMap())

            PrismLockTheme {
                PrismCoverLockScreen(
                    config = config,
                    handwritingGlyphs = glyphs,
                    isKeyguardSecure = km?.isKeyguardSecure == true,
                    onRequestUnlock = {
                        if (km == null || !km.isKeyguardSecure) {
                            finish()
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            km.requestDismissKeyguard(
                                this@PrismLockScreenActivity,
                                object : KeyguardManager.KeyguardDismissCallback() {
                                    override fun onDismissSucceeded() {
                                        finish()
                                    }

                                    override fun onDismissCancelled() = Unit

                                    override fun onDismissError() = Unit
                                }
                            )
                        } else {
                            finish()
                        }
                    },
                    onOpenCamera = {
                        val openCam = {
                            runCatching {
                                startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
                            }
                            finish()
                        }
                        if (km != null && km.isKeyguardSecure && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            km.requestDismissKeyguard(
                                this@PrismLockScreenActivity,
                                object : KeyguardManager.KeyguardDismissCallback() {
                                    override fun onDismissSucceeded() {
                                        openCam()
                                    }
                                }
                            )
                        } else {
                            openCam()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PrismCoverLockScreen(
    config: LockScreenConfig,
    handwritingGlyphs: Map<Char, List<com.example.models.GlyphStroke>>,
    isKeyguardSecure: Boolean,
    onRequestUnlock: () -> Unit,
    onOpenCamera: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }

    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                val tx = (event.values[0] / 7.5f).coerceIn(-1f, 1f)
                val ty = ((event.values[1] - 4.5f) / 7.5f).coerceIn(-1f, 1f)
                tiltX = tiltX * 0.85f + (-tx) * 0.15f
                tiltY = tiltY * 0.85f + ty * 0.15f
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensor?.let { sm?.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { sm?.unregisterListener(listener) }
    }

    var baseBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var fgCutout by remember { mutableStateOf<Bitmap?>(null) }
    var analysis by remember { mutableStateOf(WallpaperSceneAnalysis()) }

    val drawableRes = when (config.wallpaperPreset) {
        WallpaperPreset.PRISM_PEAK -> R.drawable.img_wallpaper_prism
        WallpaperPreset.MONSTERA_CRYSTAL -> R.drawable.img_wallpaper_botanical
        WallpaperPreset.NEBULA_ASTRONAUT -> R.drawable.img_wallpaper_astronaut
        WallpaperPreset.CUSTOM_PHOTO -> null
    }

    LaunchedEffect(config.wallpaperPreset, config.customWallpaperUri) {
        baseBitmap = DepthMaskProcessor.decodeSampledWallpaper(
            context = context,
            drawableResId = drawableRes,
            customUri = if (config.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) config.customWallpaperUri else null,
            maxDimen = 1280
        )
    }

    LaunchedEffect(baseBitmap, config.depthEnabled, config.depthThreshold, config.subjectCutoutStartRatio, config.maskFeather) {
        val src = baseBitmap ?: return@LaunchedEffect
        fgCutout = if (config.depthEnabled) {
            DepthMaskProcessor.buildForegroundCutout(
                source = src,
                threshold = config.depthThreshold,
                subjectTopRatio = config.subjectCutoutStartRatio,
                feather = config.maskFeather
            )
        } else null
    }

    LaunchedEffect(baseBitmap, fgCutout, config.smartAdaptEnabled) {
        val src = baseBitmap ?: return@LaunchedEffect
        if (config.smartAdaptEnabled) {
            analysis = WallpaperSceneAnalyzer.analyze(src, fgCutout)
        }
    }

    var batteryPct by remember { mutableIntStateOf(100) }
    var isCharging by remember { mutableStateOf(false) }
    LaunchedEffect(context) {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        if (level >= 0 && scale > 0) batteryPct = ((level * 100f) / scale).roundToInt()
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    }

    val nowMillis = rememberCurrentTimeMillis(tickSeconds = false)
    val timeStr = remember(nowMillis, config.use24Hour) {
        SimpleDateFormat(if (config.use24Hour) "HH:mm" else "hh:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateStr = remember(nowMillis) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(nowMillis)).uppercase(Locale.getDefault())
    }

    val infinite = rememberInfiniteTransition(label = "coverFx")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "coverPhase"
    )
    val chevronBounce by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "chevronBounce"
    )

    val statusPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val effectiveAlpha = (1f + (dragOffsetY.value / 700f)).coerceIn(0.35f, 1f)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060A14))
            .graphicsLayer {
                translationY = dragOffsetY.value.coerceAtMost(0f)
                alpha = effectiveAlpha
            }
            .pointerInput(isKeyguardSecure) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragOffsetY.value < -190f) {
                            onRequestUnlock()
                            scope.launch { dragOffsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                        } else {
                            scope.launch { dragOffsetY.animateTo(0f, spring(dampingRatio = 0.72f)) }
                        }
                    },
                    onDragCancel = {
                        scope.launch { dragOffsetY.animateTo(0f, spring(dampingRatio = 0.72f)) }
                    },
                    onVerticalDrag = { _, dragAmount ->
                        val next = (dragOffsetY.value + dragAmount).coerceIn(-560f, 0f)
                        scope.launch { dragOffsetY.snapTo(next) }
                    }
                )
            }
    ) {
        val maxW = constraints.maxWidth.toFloat()
        val maxH = constraints.maxHeight.toFloat()
        val parallaxX = -tiltX * 16f * config.clock3DIntensity
        val parallaxY = -tiltY * 12f * config.clock3DIntensity

        // Base Wallpaper
        baseBitmap?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Cover lock wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.07f
                        scaleY = 1.07f
                        translationX = parallaxX * 0.45f
                        translationY = parallaxY * 0.45f
                    }
            )
        }

        // Live FX
        val fxAccent = if (config.smartAdaptEnabled) Color(analysis.accentHex) else Color(0xFF38BDF8)
        val fxSecondary = if (config.smartAdaptEnabled) Color(analysis.secondaryHex) else Color(0xFF818CF8)
        CoverLiveFxCanvas(config.liveEffect, phase, fxAccent, fxSecondary)

        // Contrast scrim when sky isn't light
        if (!(config.smartAdaptEnabled && analysis.isLightSky)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.40f), Color.Transparent)))
            )
        }

        // Layer 3: Smart/3D/Handwritten Clock
        val clockColor = if (config.smartAdaptEnabled) Color(analysis.inkHex) else Color(config.clockColorHex)
        val targetBiasY = if (config.smartAdaptEnabled) analysis.suggestedBiasY else config.clockVerticalBias
        val clockX = ((config.clockHorizontalBias - 0.5f) * maxW).roundToInt()
        val clockY = (maxH * targetBiasY).roundToInt()
        val fontFamily = fontFamilyFor(config.clockFont)
        val useHandwriting = config.clockFont == ClockFontChoice.HANDWRITING && handwritingGlyphs.isNotEmpty()
        val fontSizeSp = (86f * config.clockScale.coerceIn(0.65f, 1.85f)).sp

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(clockX, clockY - 40) }
                .graphicsLayer {
                    rotationZ = config.clockRotationDeg
                    rotationY = tiltX * 14f * config.clock3DIntensity
                    rotationX = -tiltY * 12f * config.clock3DIntensity
                    translationX = parallaxX * 0.9f
                    translationY = parallaxY * 0.9f
                    cameraDistance = 12f * density
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (config.showDate) {
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp, fontWeight = FontWeight.Bold),
                    color = clockColor.copy(alpha = 0.88f)
                )
                Spacer(Modifier.height(4.dp))
            }
            Box(contentAlignment = Alignment.Center) {
                val depthLayers = (4 * config.clock3DIntensity.coerceAtLeast(0.25f)).roundToInt().coerceIn(1, 6)
                for (i in depthLayers downTo 1) {
                    val offX = (i * (2f + tiltX * 1.6f)).dp
                    val offY = (i * (2.5f + tiltY * 1.3f)).dp
                    if (useHandwriting) {
                        HandwrittenText(
                            text = timeStr,
                            glyphs = handwritingGlyphs,
                            color = Color.Black.copy(alpha = 0.24f),
                            charHeight = (74f * config.clockScale).dp,
                            modifier = Modifier.offset(x = offX, y = offY)
                        )
                    } else {
                        Text(
                            text = timeStr,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = fontSizeSp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-2.5).sp,
                                color = Color.Black.copy(alpha = 0.26f)
                            ),
                            modifier = Modifier.offset(x = offX, y = offY),
                            maxLines = 1
                        )
                    }
                }
                if (useHandwriting) {
                    HandwrittenText(
                        text = timeStr,
                        glyphs = handwritingGlyphs,
                        color = clockColor,
                        charHeight = (74f * config.clockScale).dp
                    )
                } else {
                    Text(
                        text = timeStr,
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = fontSizeSp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-2.5).sp,
                            brush = Brush.verticalGradient(
                                if (config.smartAdaptEnabled) listOf(clockColor, fxAccent.copy(alpha = 0.9f))
                                else listOf(clockColor, clockColor.copy(alpha = 0.80f))
                            )
                        ),
                        maxLines = 1
                    )
                }
            }
            if (config.clockMessage.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = config.clockMessage,
                    style = MaterialTheme.typography.titleSmall,
                    color = clockColor.copy(alpha = 0.86f)
                )
            }
        }

        // Layer 4: Foreground subject cutout
        if (config.depthEnabled && fgCutout != null) {
            Image(
                bitmap = fgCutout!!.asImageBitmap(),
                contentDescription = "Foreground subject cutout",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = 1.07f * config.foregroundScale.coerceIn(0.85f, 1.35f)
                        scaleX = s
                        scaleY = s
                        translationX = parallaxX * 1.35f + config.foregroundOffsetX * maxW * 0.25f
                        translationY = parallaxY * 1.35f + config.foregroundOffsetY * maxH * 0.25f
                    }
            )
        }

        // Top compact status pills
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = statusPad + 12.dp, start = 20.dp, end = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (config.smartAdaptEnabled) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = fxAccent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(analysis.sceneLabel, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                        contentDescription = "Battery",
                        tint = if (isCharging) Color(0xFF34D399) else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("$batteryPct%", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }

        // Bottom Swipe-Up Unlock Hint & Quick Actions
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = navPad + 22.dp, start = 24.dp, end = 24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.42f),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(52.dp)
                    .clickable(onClick = onOpenCamera)
                    .testTag("cover_camera_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Open Camera", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clickable(onClick = onRequestUnlock)
                    .testTag("cover_unlock_hint"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.KeyboardArrowUp,
                    contentDescription = "Swipe up to unlock",
                    tint = Color.White,
                    modifier = Modifier
                        .size(24.dp)
                        .offset { IntOffset(0, chevronBounce.dp.roundToPx()) }
                        .alpha(0.9f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (isKeyguardSecure) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isKeyguardSecure) "Swipe up for Honor Unlock" else "Swipe up to open",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CoverLiveFxCanvas(
    effect: LiveEffectType,
    phase: Float,
    accent: Color,
    secondary: Color,
) {
    if (effect == LiveEffectType.NONE) return
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val rad = phase * 2f * PI.toFloat()
        when (effect) {
            LiveEffectType.AURORA_DRIFT -> {
                val x1 = w * (0.3f + 0.25f * sin(rad))
                val y1 = h * (0.22f + 0.08f * cos(rad))
                drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = 0.34f), Color.Transparent)), w * 0.65f, Offset(x1, y1))
                val x2 = w * (0.72f + 0.20f * cos(rad))
                val y2 = h * (0.38f + 0.09f * sin(rad))
                drawCircle(Brush.radialGradient(listOf(secondary.copy(alpha = 0.28f), Color.Transparent)), w * 0.55f, Offset(x2, y2))
            }
            LiveEffectType.STARLIGHT -> {
                for (i in 0 until 28) {
                    val sx = ((i * 73) % 100) / 100f * w
                    val sy = (((i * 41) % 100) / 100f + phase * 0.15f) % 1f * h
                    val tw = 0.35f + 0.65f * sin(rad * 2f + i).coerceAtLeast(0f)
                    drawCircle(Color.White.copy(alpha = tw * 0.72f), (1.8f + (i % 3)).dp.toPx(), Offset(sx, sy))
                }
            }
            LiveEffectType.FLOATING_PRISMS -> {
                for (i in 0 until 10) {
                    val px = ((i * 89) % 100) / 100f * w + sin(rad + i) * 20f
                    val py = (((i * 53) % 100) / 100f + (1f - phase) * 0.25f) % 1f * h
                    drawCircle((if (i % 2 == 0) accent else secondary).copy(alpha = 0.22f), (14f + (i % 4) * 8f).dp.toPx(), Offset(px, py))
                }
            }
            LiveEffectType.RAIN_GLASS -> {
                for (i in 0 until 28) {
                    val rx = ((i * 37) % 100) / 100f * w
                    val ry = (((i * 29) % 100) / 100f + phase * (1.2f + (i % 3) * 0.3f)) % 1f * h
                    drawLine(Color.White.copy(alpha = 0.28f), Offset(rx, ry), Offset(rx - 4f, ry + 26.dp.toPx()), 1.5.dp.toPx())
                }
            }
            LiveEffectType.NONE -> Unit
        }
    }
}
