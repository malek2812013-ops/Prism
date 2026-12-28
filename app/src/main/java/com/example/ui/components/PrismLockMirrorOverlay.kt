package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalLockHasher
import com.example.graphics.DepthMaskProcessor
import com.example.graphics.HandwrittenText
import com.example.models.ClockFontChoice
import com.example.models.GlyphStroke
import com.example.models.LauncherLockMode
import com.example.models.LockScreenConfig
import com.example.models.WallpaperPreset
import com.example.sensors.TiltState
import com.example.ui.theme.LocalMoodTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * In-launcher PrismLock Preview & Mirror Layer.
 *
 * Strictly isolated inside the launcher — NEVER intercepts Android's system
 * keyguard or captures system credentials. A single [progress] Animatable (0f..1f)
 * simultaneously drives BOTH this veil and the mirrored Home screen behind it
 * with zero dual touch pass-through and a single-fire completion transition.
 */
@Composable
fun PrismLockMirrorOverlay(
    config: LockScreenConfig,
    handwritingGlyphs: Map<Char, List<GlyphStroke>>,
    tilt: TiltState,
    progress: Animatable<Float, *>,
    onUnlocked: () -> Unit,
    onDisableLayer: () -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val mood = LocalMoodTheme.current

    val requiresLocalSecret = config.mirrorLockMode != LauncherLockMode.NONE &&
        config.mirrorSecretHash.isNotBlank() &&
        config.mirrorSecretSalt.isNotBlank()

    var showLocalPrompt by remember(config.mirrorLockMode, config.mirrorSecretHash) { mutableStateOf(false) }
    var promptError by remember { mutableStateOf<String?>(null) }
    var transitionFired by remember { mutableStateOf(false) }

    // Reset guard whenever overlay is shown back at 0f
    LaunchedEffect(progress.value == 0f) {
        if (progress.value == 0f) {
            transitionFired = false
        }
    }

    val drawableRes = when (config.wallpaperPreset) {
        WallpaperPreset.PRISM_PEAK -> R.drawable.img_wallpaper_prism
        WallpaperPreset.MONSTERA_CRYSTAL -> R.drawable.img_wallpaper_botanical
        WallpaperPreset.NEBULA_ASTRONAUT -> R.drawable.img_wallpaper_astronaut
        WallpaperPreset.CUSTOM_PHOTO -> null
    }
    var baseBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var fgCutout by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(config.wallpaperPreset, config.customWallpaperUri) {
        baseBitmap = DepthMaskProcessor.decodeSampledWallpaper(
            context = context,
            drawableResId = drawableRes,
            customUri = if (config.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) config.customWallpaperUri else null,
            maxDimen = 960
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

    val nowMillis = rememberCurrentTimeMillis(tickSeconds = false)
    val timeStr = remember(nowMillis, config.use24Hour) {
        SimpleDateFormat(if (config.use24Hour) "HH:mm" else "hh:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateStr = remember(nowMillis) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(nowMillis)).uppercase(Locale.getDefault())
    }

    val infinite = rememberInfiniteTransition(label = "mirrorChevron")
    val chevronOffset by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(tween(1100)),
        label = "chevronY"
    )

    val completeUnlockOnce: () -> Unit = {
        if (!transitionFired) {
            transitionFired = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            scope.launch {
                progress.animateTo(1f, spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow))
                onUnlocked()
            }
        }
    }

    val statusPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val p = progress.value.coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            // Absorb all touches so ZERO events pass through to Home underneath
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = {}
            )
            .pointerInput(showLocalPrompt, requiresLocalSecret) {
                if (!showLocalPrompt) {
                    val thresholdPx = (size.height * 0.42f).coerceAtLeast(240f)
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (transitionFired) return@detectVerticalDragGestures
                            if (progress.value >= 0.40f) {
                                if (requiresLocalSecret) {
                                    // Pause partway so Home mirrors gently behind local PIN/Pattern card
                                    scope.launch { progress.animateTo(0.62f, spring(dampingRatio = 0.82f)) }
                                    promptError = null
                                    showLocalPrompt = true
                                } else {
                                    completeUnlockOnce()
                                }
                            } else {
                                scope.launch { progress.animateTo(0f, spring(dampingRatio = 0.78f)) }
                            }
                        },
                        onDragCancel = {
                            if (!transitionFired && !showLocalPrompt) {
                                scope.launch { progress.animateTo(0f, spring(dampingRatio = 0.78f)) }
                            }
                        },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            if (transitionFired) return@detectVerticalDragGestures
                            val deltaP = -dragAmount / thresholdPx
                            val next = (progress.value + deltaP).coerceIn(0f, 1f)
                            scope.launch { progress.snapTo(next) }
                        }
                    )
                }
            }
            .testTag("prism_mirror_overlay")
    ) {
        val maxW = constraints.maxWidth.toFloat()
        val maxH = constraints.maxHeight.toFloat()

        // Veil visual layer driven strictly by the single shared `p`
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = -p * maxH * 0.88f
                    val s = 1f - 0.06f * p
                    scaleX = s
                    scaleY = s
                    alpha = (1f - p * 1.15f).coerceIn(0f, 1f)
                }
        ) {
            baseBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "PrismLock preview wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.07f
                            scaleY = 1.07f
                            translationX = -tilt.tiltX * 10.dp.toPx()
                            translationY = -tilt.tiltY * 8.dp.toPx()
                        }
                )
            } ?: Box(modifier = Modifier.fillMaxSize().background(mood.background))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.34f),
                                Color.Black.copy(alpha = 0.16f),
                                Color.Black.copy(alpha = 0.46f)
                            )
                        )
                    )
            )

            // 3D Clock behind optional subject cutout
            val clockColor = Color(config.clockColorHex)
            val clockX = ((config.clockHorizontalBias - 0.5f) * maxW).roundToInt()
            val clockY = (maxH * config.clockVerticalBias).roundToInt()
            val fontFamily = fontFamilyFor(config.clockFont)
            val useHandwriting = config.clockFont == ClockFontChoice.HANDWRITING && handwritingGlyphs.isNotEmpty()
            val fontSizeSp = (82f * config.clockScale.coerceIn(0.65f, 1.75f)).sp

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(clockX, clockY - 36) }
                    .graphicsLayer {
                        rotationZ = config.clockRotationDeg
                        rotationY = tilt.tiltX * 12f * config.clock3DIntensity
                        rotationX = -tilt.tiltY * 10f * config.clock3DIntensity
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
                if (useHandwriting) {
                    HandwrittenText(
                        text = timeStr,
                        glyphs = handwritingGlyphs,
                        color = clockColor,
                        charHeight = (70f * config.clockScale).dp
                    )
                } else {
                    Text(
                        text = timeStr,
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = fontSizeSp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-2.4).sp,
                            color = clockColor
                        ),
                        maxLines = 1
                    )
                }
                if (config.clockMessage.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = config.clockMessage,
                        style = MaterialTheme.typography.titleSmall,
                        color = clockColor.copy(alpha = 0.84f)
                    )
                }
            }

            if (config.depthEnabled && fgCutout != null) {
                Image(
                    bitmap = fgCutout!!.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = 1.07f * config.foregroundScale.coerceIn(0.85f, 1.35f)
                            scaleX = s
                            scaleY = s
                            translationX = config.foregroundOffsetX * maxW * 0.25f + tilt.tiltX * 14f * config.clock3DIntensity
                            translationY = config.foregroundOffsetY * maxH * 0.25f + tilt.tiltY * 11f * config.clock3DIntensity
                        }
                )
            }

            // Top badge + safe quick-disable pill
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = statusPad + 12.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.36f)
                ) {
                    Text(
                        text = "PrismLock Preview Layer",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.42f),
                    modifier = Modifier
                        .clickable {
                            onDisableLayer()
                            completeUnlockOnce()
                        }
                        .testTag("prism_mirror_quick_off")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Turn off layer", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Turn Off", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }

            // Bottom swipe-up indicator
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = navPad + 28.dp)
                    .clickable {
                        if (requiresLocalSecret) {
                            scope.launch { progress.animateTo(0.62f, spring(dampingRatio = 0.82f)) }
                            promptError = null
                            showLocalPrompt = true
                        } else {
                            completeUnlockOnce()
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.KeyboardArrowUp,
                    contentDescription = "Swipe up to open launcher",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp).offset { IntOffset(0, chevronOffset.dp.roundToPx()) }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (requiresLocalSecret) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            requiresLocalSecret && config.mirrorLockMode == LauncherLockMode.PIN -> "Swipe up for Launcher PIN"
                            requiresLocalSecret && config.mirrorLockMode == LauncherLockMode.PATTERN -> "Swipe up for Launcher Pattern"
                            else -> "Swipe up to enter Home"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                }
            }
        }

        // Optional local PIN / Pattern verification card (strictly inside PrismLock!)
        AnimatedVisibility(
            visible = showLocalPrompt && requiresLocalSecret,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = mood.surface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, mood.primary.copy(alpha = 0.35f)),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 330.dp)
                    .testTag("prism_local_unlock_card")
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = mood.primary, modifier = Modifier.size(26.dp))
                    Text(
                        text = if (config.mirrorLockMode == LauncherLockMode.PIN) "Enter Launcher PIN" else "Draw Launcher Pattern",
                        style = MaterialTheme.typography.titleLarge,
                        color = mood.onSurface
                    )
                    Text(
                        text = "Local preview lock only — separate from Android system lock.",
                        style = MaterialTheme.typography.labelSmall,
                        color = mood.onSurfaceMuted
                    )
                    if (promptError != null) {
                        Text(promptError!!, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    }

                    if (config.mirrorLockMode == LauncherLockMode.PIN) {
                        LocalPinPad(
                            onComplete = { entered ->
                                val ok = LocalLockHasher.verifySecret(entered, config.mirrorSecretSalt, config.mirrorSecretHash)
                                if (ok) {
                                    showLocalPrompt = false
                                    completeUnlockOnce()
                                } else {
                                    promptError = "Incorrect PIN — try again"
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        )
                    } else {
                        LocalPatternPad(
                            onComplete = { pattern ->
                                val ok = LocalLockHasher.verifySecret(pattern, config.mirrorSecretSalt, config.mirrorSecretHash)
                                if (ok) {
                                    showLocalPrompt = false
                                    completeUnlockOnce()
                                } else {
                                    promptError = "Pattern didn't match"
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        )
                    }

                    TextButton(
                        onClick = {
                            showLocalPrompt = false
                            promptError = null
                            scope.launch { progress.animateTo(0f, spring(dampingRatio = 0.80f)) }
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Composable
fun LocalPinPad(
    length: Int = 4,
    onComplete: (String) -> Unit,
) {
    val mood = LocalMoodTheme.current
    var digits by remember { mutableStateOf("") }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(length) { idx ->
                val filled = idx < digits.length
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (filled) mood.primary else mood.onSurfaceMuted.copy(alpha = 0.30f))
                )
            }
        }
        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "DEL"))
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                row.forEach { key ->
                    if (key.isEmpty()) {
                        Spacer(Modifier.size(56.dp))
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = mood.surfaceElevated,
                            modifier = Modifier
                                .size(56.dp)
                                .clickable {
                                    if (key == "DEL") {
                                        if (digits.isNotEmpty()) digits = digits.dropLast(1)
                                    } else if (digits.length < length) {
                                        val next = digits + key
                                        digits = next
                                        if (next.length == length) {
                                            onComplete(next)
                                            digits = ""
                                        }
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (key == "DEL") {
                                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Delete digit", tint = mood.onSurface, modifier = Modifier.size(20.dp))
                                } else {
                                    Text(key, style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LocalPatternPad(
    onComplete: (String) -> Unit,
) {
    val mood = LocalMoodTheme.current
    val selected = remember { mutableStateListOf<Int>() }
    var pointerPos by remember { mutableStateOf<Offset?>(null) }

    Box(
        modifier = Modifier
            .size(224.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(mood.surfaceElevated.copy(alpha = 0.65f))
            .pointerInput(Unit) {
                val cellW = size.width / 3f
                val cellH = size.height / 3f
                val centers = List(9) { i ->
                    Offset((i % 3 + 0.5f) * cellW, (i / 3 + 0.5f) * cellH)
                }
                val hitRadius = cellW * 0.36f
                fun hitNode(pt: Offset): Int? = centers.indices.firstOrNull { idx ->
                    hypot(pt.x - centers[idx].x, pt.y - centers[idx].y) <= hitRadius
                }

                detectDragGestures(
                    onDragStart = { start ->
                        selected.clear()
                        pointerPos = start
                        hitNode(start)?.let { selected.add(it) }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        pointerPos = change.position
                        hitNode(change.position)?.let { node ->
                            if (node !in selected) selected.add(node)
                        }
                    },
                    onDragEnd = {
                        pointerPos = null
                        if (selected.size >= 4) {
                            onComplete(selected.joinToString("-"))
                        }
                        selected.clear()
                    },
                    onDragCancel = {
                        pointerPos = null
                        selected.clear()
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = size.width / 3f
            val cellH = size.height / 3f
            val centers = List(9) { i ->
                Offset((i % 3 + 0.5f) * cellW, (i / 3 + 0.5f) * cellH)
            }
            for (i in 0 until selected.size - 1) {
                drawLine(
                    color = mood.primary,
                    start = centers[selected[i]],
                    end = centers[selected[i + 1]],
                    strokeWidth = 6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            if (selected.isNotEmpty() && pointerPos != null) {
                drawLine(
                    color = mood.primary.copy(alpha = 0.55f),
                    start = centers[selected.last()],
                    end = pointerPos!!,
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            centers.forEachIndexed { idx, c ->
                val active = idx in selected
                drawCircle(
                    color = if (active) mood.primary.copy(alpha = 0.25f) else Color.Transparent,
                    radius = 20.dp.toPx(),
                    center = c
                )
                drawCircle(
                    color = if (active) mood.primary else mood.onSurfaceMuted.copy(alpha = 0.55f),
                    radius = if (active) 9.dp.toPx() else 6.dp.toPx(),
                    center = c
                )
            }
        }
    }
}

/**
 * Dialog to set or replace the optional in-launcher local PIN or 3×3 pattern.
 */
@Composable
fun LocalSecretSetupDialog(
    mode: LauncherLockMode,
    onDismiss: () -> Unit,
    onSave: (saltB64: String, hashB64: String) -> Unit,
) {
    val mood = LocalMoodTheme.current
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = mood.surface,
        title = {
            Text(
                text = if (mode == LauncherLockMode.PIN) "Set Local 4-Digit PIN" else "Draw Local Pattern (min 4 dots)",
                color = mood.onSurface
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Saved as a salted SHA-256 hash inside PrismLock only. Never synced to backup or Android system lock.",
                    style = MaterialTheme.typography.bodySmall,
                    color = mood.onSurfaceMuted
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
                if (mode == LauncherLockMode.PIN) {
                    LocalPinPad(onComplete = { pin ->
                        if (pin.length == 4) {
                            val (salt, hash) = LocalLockHasher.hashSecret(pin)
                            onSave(salt, hash)
                        } else {
                            errorMsg = "Enter 4 digits"
                        }
                    })
                } else {
                    LocalPatternPad(onComplete = { pat ->
                        if (pat.split("-").size >= 4) {
                            val (salt, hash) = LocalLockHasher.hashSecret(pat)
                            onSave(salt, hash)
                        } else {
                            errorMsg = "Connect at least 4 dots"
                        }
                    })
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
