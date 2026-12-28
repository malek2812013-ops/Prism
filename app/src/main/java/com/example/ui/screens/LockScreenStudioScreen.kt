package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.PrismLockScreenActivity
import com.example.R
import com.example.graphics.DepthMaskProcessor
import com.example.graphics.HandwrittenText
import com.example.graphics.WallpaperSceneAnalysis
import com.example.graphics.WallpaperSceneAnalyzer
import com.example.models.ClockFontChoice
import com.example.models.LauncherLockMode
import com.example.models.LiveEffectType
import com.example.models.LockScreenConfig
import com.example.models.WallpaperPreset
import com.example.models.WallpaperTarget
import com.example.ui.PrismLockViewModel
import com.example.ui.components.GlassChip
import com.example.ui.components.LocalSecretSetupDialog
import com.example.ui.components.fontFamilyFor
import com.example.ui.components.rememberCurrentTimeMillis
import com.example.ui.theme.LocalMoodTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val LockClockSwatches = listOf(0xFFFFFFFF, 0xFF38BDF8, 0xFFFDE68A, 0xFFE879F9, 0xFF34D399, 0xFFFB7185)

@Composable
fun LockScreenStudioScreen(
    viewModel: PrismLockViewModel,
    onBack: (() -> Unit)? = null,
    onPreviewMirrorLayer: () -> Unit = {},
) {
    val context = LocalContext.current
    val mood = LocalMoodTheme.current
    val config by viewModel.lockScreenConfig.collectAsStateWithLifecycle()
    val glyphs by viewModel.handwritingGlyphs.collectAsStateWithLifecycle()
    val tilt by viewModel.tiltState.collectAsStateWithLifecycle()

    var fullscreen by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Wallpaper, 1: 3D Depth, 2: Clock, 3: Live FX
    var wallpaperTarget by remember { mutableStateOf(WallpaperTarget.BOTH) }
    var secretSetupMode by remember { mutableStateOf<LauncherLockMode?>(null) }
    BackHandler(enabled = fullscreen) { fullscreen = false }

    var baseBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var fgCutoutBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isBuildingMask by remember { mutableStateOf(false) }
    var sceneAnalysis by remember { mutableStateOf(WallpaperSceneAnalysis()) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.updateLockScreenConfig {
                it.copy(wallpaperPreset = WallpaperPreset.CUSTOM_PHOTO, customWallpaperUri = uri.toString())
            }
        }
    }

    val drawableRes = when (config.wallpaperPreset) {
        WallpaperPreset.PRISM_PEAK -> R.drawable.img_wallpaper_prism
        WallpaperPreset.MONSTERA_CRYSTAL -> R.drawable.img_wallpaper_botanical
        WallpaperPreset.NEBULA_ASTRONAUT -> R.drawable.img_wallpaper_astronaut
        WallpaperPreset.CUSTOM_PHOTO -> null
    }

    // Decode wallpaper bitmap asynchronously
    LaunchedEffect(config.wallpaperPreset, config.customWallpaperUri) {
        baseBitmap = DepthMaskProcessor.decodeSampledWallpaper(
            context = context,
            drawableResId = drawableRes,
            customUri = if (config.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) config.customWallpaperUri else null,
            maxDimen = 960
        )
    }

    // Recompute foreground cutout mask whenever wallpaper, depth threshold, or feather changes
    LaunchedEffect(baseBitmap, config.depthEnabled, config.depthThreshold, config.subjectCutoutStartRatio, config.maskFeather) {
        val src = baseBitmap
        if (src == null || !config.depthEnabled) {
            fgCutoutBitmap = null
            return@LaunchedEffect
        }
        isBuildingMask = true
        fgCutoutBitmap = DepthMaskProcessor.buildForegroundCutout(
            source = src,
            threshold = config.depthThreshold,
            subjectTopRatio = config.subjectCutoutStartRatio,
            feather = config.maskFeather
        )
        isBuildingMask = false
    }

    LaunchedEffect(baseBitmap, fgCutoutBitmap, config.smartAdaptEnabled) {
        val src = baseBitmap ?: return@LaunchedEffect
        if (config.smartAdaptEnabled) {
            sceneAnalysis = WallpaperSceneAnalyzer.analyze(src, fgCutoutBitmap)
        }
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    if (fullscreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            LockScreenDepthPreview(
                config = config,
                baseBitmap = baseBitmap,
                fgCutoutBitmap = fgCutoutBitmap,
                sceneAnalysis = sceneAnalysis,
                handwritingGlyphs = glyphs,
                tiltX = tilt.tiltX,
                tiltY = tilt.tiltY,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = statusPadding + 14.dp, end = 16.dp)
            ) {
                IconButton(onClick = { fullscreen = false }) {
                    Icon(Icons.Default.FullscreenExit, contentDescription = "Exit preview", tint = Color.White)
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(mood.background)
            .widthIn(max = 640.dp)
            .verticalScroll(rememberScrollState())
            .padding(top = statusPadding + 12.dp, bottom = navPadding + 32.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("lock_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Lock Studio", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                Text(
                    "Live FX · 3D Clock · Subject Depth Mask",
                    style = MaterialTheme.typography.bodyMedium,
                    color = mood.onSurfaceMuted
                )
            }
            IconButton(
                onClick = { fullscreen = true },
                modifier = Modifier.testTag("lock_fullscreen_button")
            ) {
                Icon(Icons.Default.Fullscreen, contentDescription = "Fullscreen preview", tint = mood.primary)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Live 3D Depth Lock Screen Phone Frame Preview
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(0.76f)
                .height(380.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(Color.Black)
                .clickable { fullscreen = true }
                .testTag("lock_preview_frame")
        ) {
            LockScreenDepthPreview(
                config = config,
                baseBitmap = baseBitmap,
                fgCutoutBitmap = fgCutoutBitmap,
                sceneAnalysis = sceneAnalysis,
                handwritingGlyphs = glyphs,
                tiltX = tilt.tiltX,
                tiltY = tilt.tiltY,
                modifier = Modifier.fillMaxSize()
            )
            if (isBuildingMask) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = mood.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Isolating subject...", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Studio control tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf("Wallpaper", "3D Depth", "Clock & Font", "Live FX")
            items(tabs.indices.toList()) { idx ->
                GlassChip(
                    label = tabs[idx],
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    modifier = Modifier.testTag("lock_tab_$idx")
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = mood.surface,
            border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.10f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        Text("Choose Depth Wallpaper", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(WallpaperPreset.entries) { preset ->
                                val selected = config.wallpaperPreset == preset
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) mood.primary.copy(alpha = 0.2f) else mood.surfaceElevated,
                                    border = if (selected) BorderStroke(2.dp, mood.primary) else null,
                                    modifier = Modifier
                                        .clickable {
                                            if (preset == WallpaperPreset.CUSTOM_PHOTO) {
                                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            } else {
                                                viewModel.updateLockScreenConfig { it.copy(wallpaperPreset = preset) }
                                            }
                                        }
                                        .width(126.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Icon(
                                            if (preset == WallpaperPreset.CUSTOM_PHOTO) Icons.Default.PhotoLibrary else Icons.Default.Wallpaper,
                                            contentDescription = null,
                                            tint = if (selected) mood.primary else mood.onSurfaceMuted
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(preset.displayName, style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                                        Text(preset.subtitle, style = MaterialTheme.typography.labelSmall, color = mood.onSurfaceMuted, maxLines = 2)
                                    }
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.fillMaxWidth().testTag("pick_lock_photo_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Import Photo from Gallery")
                        }
                    }

                    1 -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Layers, contentDescription = null, tint = mood.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Clock Behind Subject", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                                }
                                Text("Tune cutout & position so the clock tucks cleanly behind objects", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                            }
                            Switch(
                                checked = config.depthEnabled,
                                onCheckedChange = { on -> viewModel.updateLockScreenConfig { it.copy(depthEnabled = on) } }
                            )
                        }
                        SliderRow("Subject Edge Threshold", config.depthThreshold, 0.12f..0.85f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(depthThreshold = v) }
                        }
                        SliderRow("Subject Top Height", config.subjectCutoutStartRatio, 0.08f..0.70f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(subjectCutoutStartRatio = v) }
                        }
                        SliderRow("Edge Softness (Feather)", config.maskFeather, 0f..1f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(maskFeather = v) }
                        }
                        SliderRow("Subject Left / Right", config.foregroundOffsetX, -0.5f..0.5f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(foregroundOffsetX = v) }
                        }
                        SliderRow("Subject Up / Down", config.foregroundOffsetY, -0.5f..0.5f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(foregroundOffsetY = v) }
                        }
                        SliderRow("Subject Zoom", config.foregroundScale, 0.85f..1.35f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(foregroundScale = v) }
                        }
                        SliderRow("Clock Left / Right", config.clockHorizontalBias, 0.2f..0.8f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(clockHorizontalBias = v) }
                        }
                        SliderRow("Clock Up / Down", config.clockVerticalBias, 0.10f..0.72f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(clockVerticalBias = v) }
                        }
                        SliderRow("3D Perspective Tilt", config.clock3DIntensity, 0f..1.5f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(clock3DIntensity = v) }
                        }
                    }

                    2 -> {
                        Text("Clock Font", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ClockFontChoice.entries) { f ->
                                GlassChip(
                                    label = f.displayName,
                                    selected = config.clockFont == f,
                                    onClick = { viewModel.updateLockScreenConfig { it.copy(clockFont = f) } }
                                )
                            }
                        }
                        SliderRow("Clock Scale", config.clockScale, 0.70f..1.75f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(clockScale = v) }
                        }
                        SliderRow("Clock Rotation", config.clockRotationDeg / 20f, -1f..1f) { v ->
                            viewModel.updateLockScreenConfig { it.copy(clockRotationDeg = v * 20f) }
                        }
                        com.example.ui.components.StableOutlinedTextField(
                            value = config.clockMessage,
                            onValueChange = { msg -> viewModel.updateLockScreenConfig { it.copy(clockMessage = msg) } },
                            label = "Custom lock screen text",
                            maxLength = 36,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("24-Hour Format", style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
                            Switch(checked = config.use24Hour, onCheckedChange = { v -> viewModel.updateLockScreenConfig { it.copy(use24Hour = v) } })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Show Date", style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
                            Switch(checked = config.showDate, onCheckedChange = { v -> viewModel.updateLockScreenConfig { it.copy(showDate = v) } })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            LockClockSwatches.forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .clickable { viewModel.updateLockScreenConfig { it.copy(clockColorHex = hex) } }
                                ) {
                                    if (config.clockColorHex == hex) {
                                        Box(
                                            Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.6f))
                                                .align(Alignment.Center)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        Text("Live Wallpaper Motion", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(LiveEffectType.entries) { fx ->
                                GlassChip(
                                    label = fx.displayName,
                                    selected = config.liveEffect == fx,
                                    onClick = { viewModel.updateLockScreenConfig { it.copy(liveEffect = fx) } }
                                )
                            }
                        }
                        Text(
                            "Subtle animated light ribbons, starlight particles, and glass depth motion react smoothly with your Honor gyroscope.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = mood.onSurfaceMuted
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Lock-Only Clock toggle (prevents lock clock from showing behind Honor Home & Recents!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Clock Only on Lock Screen", style = MaterialTheme.typography.titleSmall, color = mood.onSurface)
                        Text(
                            "Hides the live wallpaper clock on Honor Home & Recents automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = mood.onSurfaceMuted
                        )
                    }
                    Switch(
                        checked = config.lockOnlyClock,
                        onCheckedChange = { on -> viewModel.updateLockScreenConfig { it.copy(lockOnlyClock = on) } },
                        modifier = Modifier.testTag("lock_only_clock_switch")
                    )
                }

                // Smart Wallpaper-Adaptive toggle with live detected scene pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = mood.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Smart Wallpaper Auto-Adapt", style = MaterialTheme.typography.titleSmall, color = mood.onSurface)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(sceneAnalysis.accentHex))
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Detected: ${sceneAnalysis.sceneLabel} · auto color & sky contrast",
                                style = MaterialTheme.typography.bodySmall,
                                color = mood.onSurfaceMuted
                            )
                        }
                    }
                    Switch(
                        checked = config.smartAdaptEnabled,
                        onCheckedChange = { on -> viewModel.updateLockScreenConfig { it.copy(smartAdaptEnabled = on) } },
                        modifier = Modifier.testTag("lock_smart_adapt_switch")
                    )
                }

                // REAL Live Wallpaper CTA so the ticking 3D/handwritten clock & depth mask appear on the Lock Screen!
                Button(
                    onClick = { viewModel.openLiveDepthWallpaperPicker() },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("apply_live_depth_wallpaper_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Set Live 3D Clock Wallpaper")
                }

                // In-Launcher PrismLock Mirror & Preview Layer (strictly separate from system lock!)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = mood.surfaceElevated,
                    border = BorderStroke(1.dp, mood.primary.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("In-Launcher Mirror Layer", style = MaterialTheme.typography.titleSmall, color = mood.onSurface)
                                Text(
                                    "Safe preview veil with single-progress mirror swipe. Never intercepts Android's system lock.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = mood.onSurfaceMuted
                                )
                            }
                            Switch(
                                checked = config.mirrorLayerEnabled,
                                onCheckedChange = { on -> viewModel.updateLockScreenConfig { it.copy(mirrorLayerEnabled = on) } },
                                modifier = Modifier.testTag("lock_mirror_enable_switch")
                            )
                        }

                        Text("Optional Launcher Unlock", style = MaterialTheme.typography.labelMedium, color = mood.onSurfaceMuted)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(LauncherLockMode.entries) { mode ->
                                GlassChip(
                                    label = mode.displayName,
                                    selected = config.mirrorLockMode == mode,
                                    onClick = {
                                        if (mode == LauncherLockMode.NONE) {
                                            viewModel.updateLockScreenConfig { it.copy(mirrorLockMode = mode) }
                                        } else {
                                            val hasHash = config.mirrorSecretHash.isNotBlank() && config.mirrorLockMode == mode
                                            if (!hasHash) {
                                                secretSetupMode = mode
                                            } else {
                                                viewModel.updateLockScreenConfig { it.copy(mirrorLockMode = mode) }
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        if (config.mirrorLockMode != LauncherLockMode.NONE) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { secretSetupMode = config.mirrorLockMode },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (config.mirrorSecretHash.isNotBlank()) "Change ${config.mirrorLockMode.displayName}" else "Set ${config.mirrorLockMode.displayName}")
                                }
                                if (config.mirrorSecretHash.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.updateLockScreenConfig {
                                                it.copy(mirrorLockMode = LauncherLockMode.NONE, mirrorSecretSalt = "", mirrorSecretHash = "")
                                            }
                                            viewModel.showMessage("Cleared local launcher lock")
                                        }
                                    ) {
                                        Text("Clear")
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = onPreviewMirrorLayer,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("preview_mirror_layer_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Test Mirror Layer on Home")
                        }
                    }
                }

                // Optional standalone cover screen preview (clearly separate from system lock bypass)
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(context, PrismLockScreenActivity::class.java))
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("launch_cover_lock_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Standalone Lock Preview Activity")
                }
                Text(
                    text = "System lock separation: PrismLock never intercepts or replaces Android's PIN/Pattern keypad. Use the In-Launcher Mirror Layer above for a safe, toggleable swipe preview and optional local launcher lock.",
                    style = MaterialTheme.typography.bodySmall,
                    color = mood.onSurfaceMuted
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WallpaperTarget.entries.forEach { tgt ->
                        GlassChip(
                            label = tgt.displayName,
                            selected = wallpaperTarget == tgt,
                            onClick = { wallpaperTarget = tgt }
                        )
                    }
                }
                OutlinedButton(
                    onClick = { viewModel.applyLockWallpaperToSystem(config, wallpaperTarget) },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("apply_wallpaper_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Static Photo Only (${wallpaperTarget.displayName})")
                }
            }
        }
    }

    secretSetupMode?.let { mode ->
        LocalSecretSetupDialog(
            mode = mode,
            onDismiss = { secretSetupMode = null },
            onSave = { salt, hash ->
                viewModel.updateLockScreenConfig {
                    it.copy(
                        mirrorLockMode = mode,
                        mirrorSecretSalt = salt,
                        mirrorSecretHash = hash,
                    )
                }
                secretSetupMode = null
                viewModel.showMessage("${mode.displayName} saved locally in PrismLock")
            }
        )
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    val mood = LocalMoodTheme.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
            Text("${(value * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = mood.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun LockScreenDepthPreview(
    config: LockScreenConfig,
    baseBitmap: Bitmap?,
    fgCutoutBitmap: Bitmap?,
    sceneAnalysis: WallpaperSceneAnalysis,
    handwritingGlyphs: Map<Char, List<com.example.models.GlyphStroke>>,
    tiltX: Float,
    tiltY: Float,
    modifier: Modifier = Modifier,
) {
    val nowMillis = rememberCurrentTimeMillis(tickSeconds = false)
    val timeStr = remember(nowMillis, config.use24Hour) {
        SimpleDateFormat(if (config.use24Hour) "HH:mm" else "hh:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateStr = remember(nowMillis) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(nowMillis)) }

    val infinite = rememberInfiniteTransition(label = "lockLiveFx")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    val parallaxX = -tiltX * 14f * config.clock3DIntensity
    val parallaxY = -tiltY * 10f * config.clock3DIntensity

    BoxWithConstraints(modifier = modifier.background(Color(0xFF060A14))) {
        val maxW = constraints.maxWidth.toFloat()
        val maxH = constraints.maxHeight.toFloat()

        // LAYER 1: Base wallpaper with subtle background parallax
        if (baseBitmap != null) {
            Image(
                bitmap = baseBitmap.asImageBitmap(),
                contentDescription = "Lock screen wallpaper",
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

        // LAYER 2: Live animated effect
        LiveEffectOverlay(effect = config.liveEffect, phase = phase, modifier = Modifier.fillMaxSize())

        // Soft top vignette for clock legibility (skipped in smart mode on light skies)
        if (!(config.smartAdaptEnabled && sceneAnalysis.isLightSky)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.36f), Color.Transparent)))
            )
        }

        // LAYER 3: 3D Extruded Clock (freely positioned horizontally & vertically + rotated!)
        val clockX = ((config.clockHorizontalBias - 0.5f) * maxW).roundToInt()
        val effectiveBiasY = if (config.smartAdaptEnabled) sceneAnalysis.suggestedBiasY else config.clockVerticalBias
        val clockY = (maxH * effectiveBiasY).roundToInt()
        val fontFamily = fontFamilyFor(config.clockFont)
        val clockColor = if (config.smartAdaptEnabled) Color(sceneAnalysis.inkHex) else Color(config.clockColorHex)
        val useHandwriting = config.clockFont == ClockFontChoice.HANDWRITING && handwritingGlyphs.isNotEmpty()
        val fontSizeSp = (66f * config.clockScale).sp

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(clockX, clockY - 40) }
                .graphicsLayer {
                    rotationZ = config.clockRotationDeg
                    rotationY = tiltX * 16f * config.clock3DIntensity
                    rotationX = -tiltY * 14f * config.clock3DIntensity
                    translationX = parallaxX * 0.9f
                    translationY = parallaxY * 0.9f
                    cameraDistance = 12f * density
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (config.showDate) {
                Text(
                    text = dateStr.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                    color = clockColor.copy(alpha = 0.88f)
                )
                Spacer(Modifier.height(2.dp))
            }
            Box(contentAlignment = Alignment.Center) {
                val depthLayers = (4 * config.clock3DIntensity.coerceAtLeast(0.25f)).roundToInt().coerceIn(1, 6)
                for (i in depthLayers downTo 1) {
                    val offX = (i * (1.8f + tiltX * 1.4f)).dp
                    val offY = (i * (2.2f + tiltY * 1.1f)).dp
                    if (useHandwriting) {
                        HandwrittenText(
                            text = timeStr,
                            glyphs = handwritingGlyphs,
                            color = Color.Black.copy(alpha = 0.22f),
                            charHeight = (58f * config.clockScale).dp,
                            modifier = Modifier.offset(x = offX, y = offY)
                        )
                    } else {
                        Text(
                            text = timeStr,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = fontSizeSp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-2).sp,
                                color = Color.Black.copy(alpha = 0.24f)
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
                        charHeight = (58f * config.clockScale).dp,
                        fallbackStyle = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = fontSizeSp,
                            fontWeight = FontWeight.Black
                        )
                    )
                } else {
                    Text(
                        text = timeStr,
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = fontSizeSp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-2).sp,
                            brush = Brush.verticalGradient(listOf(clockColor, clockColor.copy(alpha = 0.78f)))
                        ),
                        maxLines = 1
                    )
                }
            }
            if (config.clockMessage.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = config.clockMessage,
                    style = MaterialTheme.typography.labelLarge,
                    color = clockColor.copy(alpha = 0.85f)
                )
            }
        }

        // LAYER 4: Foreground Subject Cutout (ON TOP of the 3D Clock, user-repositionable!)
        if (config.depthEnabled && fgCutoutBitmap != null) {
            Image(
                bitmap = fgCutoutBitmap.asImageBitmap(),
                contentDescription = "Foreground depth subject",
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
    }
}

@Composable
private fun LiveEffectOverlay(
    effect: LiveEffectType,
    phase: Float,
    modifier: Modifier = Modifier,
) {
    val mood = LocalMoodTheme.current
    if (effect == LiveEffectType.NONE) return

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val rad = phase * 2f * PI.toFloat()

        when (effect) {
            LiveEffectType.AURORA_DRIFT -> {
                val x1 = w * (0.3f + 0.25f * sin(rad))
                val y1 = h * (0.22f + 0.08f * cos(rad))
                drawCircle(
                    brush = Brush.radialGradient(listOf(mood.primary.copy(alpha = 0.34f), Color.Transparent)),
                    radius = w * 0.65f,
                    center = Offset(x1, y1)
                )
                val x2 = w * (0.72f + 0.20f * cos(rad))
                val y2 = h * (0.38f + 0.09f * sin(rad))
                drawCircle(
                    brush = Brush.radialGradient(listOf(mood.secondary.copy(alpha = 0.28f), Color.Transparent)),
                    radius = w * 0.55f,
                    center = Offset(x2, y2)
                )
            }
            LiveEffectType.STARLIGHT -> {
                for (i in 0 until 26) {
                    val sx = ((i * 73) % 100) / 100f * w
                    val sy = (((i * 41) % 100) / 100f + phase * 0.15f) % 1f * h
                    val twinkle = (0.35f + 0.65f * sin(rad * 2f + i).coerceAtLeast(0f))
                    drawCircle(Color.White.copy(alpha = twinkle * 0.7f), radius = (1.5f + (i % 3)).dp.toPx(), center = Offset(sx, sy))
                }
            }
            LiveEffectType.FLOATING_PRISMS -> {
                for (i in 0 until 10) {
                    val px = ((i * 89) % 100) / 100f * w + sin(rad + i) * 18f
                    val py = (((i * 53) % 100) / 100f + (1f - phase) * 0.25f) % 1f * h
                    drawCircle(
                        color = if (i % 2 == 0) mood.primary.copy(alpha = 0.22f) else mood.secondary.copy(alpha = 0.22f),
                        radius = (12f + (i % 4) * 8f).dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }
            LiveEffectType.RAIN_GLASS -> {
                for (i in 0 until 28) {
                    val rx = ((i * 37) % 100) / 100f * w
                    val ry = (((i * 29) % 100) / 100f + phase * (1.2f + (i % 3) * 0.3f)) % 1f * h
                    drawLine(
                        color = Color.White.copy(alpha = 0.28f),
                        start = Offset(rx, ry),
                        end = Offset(rx - 4f, ry + 26.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
            }
            LiveEffectType.NONE -> Unit
        }
    }
}
