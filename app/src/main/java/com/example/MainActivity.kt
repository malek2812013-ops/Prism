package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.LauncherPreferences
import com.example.models.HomeUpConfig
import com.example.models.InstalledApp
import com.example.ui.PrismLockViewModel
import com.example.ui.components.EdgeLightingOverlay
import com.example.ui.components.PrismLockMirrorOverlay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.example.ui.screens.AiIconGeneratorScreen
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.ClockCreatorScreen
import com.example.ui.screens.CompanionStudioScreen
import com.example.ui.screens.EdgeLightingScreen
import com.example.ui.screens.HandwritingFontScreen
import com.example.ui.screens.HomeLauncherScreen
import com.example.ui.screens.HomeUpScreen
import com.example.ui.screens.HonorGuardScreen
import com.example.ui.screens.LockScreenStudioScreen
import com.example.ui.screens.MoodThemeScreen
import com.example.ui.screens.MultiStarScreen
import com.example.ui.screens.StudioDestination
import com.example.ui.screens.StudioHubScreen
import com.example.ui.screens.ThemeParkBackupScreen
import com.example.ui.screens.WidgetCustomizerScreen
import com.example.ui.theme.LocalMoodTheme
import com.example.ui.theme.PrismLockTheme

private enum class OverlayRoute {
    HOME,
    DRAWER,
    LOCK_STUDIO,
    STUDIO_HUB,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: PrismLockViewModel = viewModel()
            val moodTheme by viewModel.moodTheme.collectAsStateWithLifecycle()
            val monetPalette by viewModel.monetPalette.collectAsStateWithLifecycle()
            val homeUp by viewModel.homeUpConfig.collectAsStateWithLifecycle()

            PrismLockTheme(
                moodTheme = moodTheme,
                monetPalette = monetPalette,
                launcherFont = homeUp.launcherFont
            ) {
                PrismLockRoot(viewModel = viewModel, homeUp = homeUp)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        com.example.data.HomeAppWidgetManager.startListening(this)
    }

    override fun onStop() {
        com.example.data.HomeAppWidgetManager.stopListening(this)
        super.onStop()
    }
}

@Composable
private fun PrismLockRoot(viewModel: PrismLockViewModel, homeUp: HomeUpConfig) {
    val mood = LocalMoodTheme.current
    var drawerOpen by remember { mutableStateOf(false) }
    var route by remember { mutableStateOf(OverlayRoute.HOME) }
    var activeSubScreen by remember { mutableStateOf<StudioDestination?>(null) }
    var aiIconTargetApp by remember { mutableStateOf<InstalledApp?>(null) }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val lockConfig by viewModel.lockScreenConfig.collectAsStateWithLifecycle()
    val glyphs by viewModel.handwritingGlyphs.collectAsStateWithLifecycle()
    val tilt by viewModel.tiltState.collectAsStateWithLifecycle()
    val edgeConfig by viewModel.edgeLightingConfig.collectAsStateWithLifecycle()
    val activeEdgeEvent by viewModel.activeEdgeEvent.collectAsStateWithLifecycle()

    // Single shared progress (0f = PrismLock layer covering Home, 1f = Home fully revealed)
    val mirrorProgress = remember { Animatable(1f) }
    var mirrorLayerActive by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val persisted = runCatching { LauncherPreferences(context.applicationContext).lockScreenConfig.first() }.getOrNull()
        if (persisted?.mirrorLayerEnabled == true) {
            mirrorProgress.snapTo(0f)
            mirrorLayerActive = true
        }
    }

    LaunchedEffect(lockConfig.mirrorLayerEnabled) {
        if (!lockConfig.mirrorLayerEnabled && mirrorLayerActive) {
            // Instant fail-safe unlock whenever the quick toggle is turned OFF
            mirrorProgress.animateTo(1f, tween(220))
            mirrorLayerActive = false
        }
    }

    val openMirrorPreview: () -> Unit = {
        drawerOpen = false
        activeSubScreen = null
        route = OverlayRoute.HOME
        scope.launch {
            mirrorProgress.snapTo(0f)
            mirrorLayerActive = true
        }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshInstalledApps()
        viewModel.refreshHonorHealth()
        onPauseOrDispose {}
    }

    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    BackHandler(enabled = activeSubScreen != null) {
        activeSubScreen = null
        aiIconTargetApp = null
    }
    BackHandler(enabled = activeSubScreen == null && drawerOpen) {
        drawerOpen = false
    }
    BackHandler(enabled = activeSubScreen == null && !drawerOpen && route != OverlayRoute.HOME) {
        route = OverlayRoute.HOME
    }

    Scaffold(
        containerColor = mood.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 96.dp)
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // Base customizable Home Launcher with mirrored transform driven by the SAME progress (0f..1f)
            val mProg = mirrorProgress.value.coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (mirrorLayerActive) {
                            val s = 0.90f + 0.10f * mProg
                            scaleX = s
                            scaleY = s
                            translationY = (1f - mProg) * 48.dp.toPx()
                            alpha = 0.45f + 0.55f * mProg
                        }
                    }
            ) {
                HomeLauncherScreen(
                    viewModel = viewModel,
                    onSwipeUpOpenDrawer = { drawerOpen = true },
                    onOpenLockStudio = { route = OverlayRoute.LOCK_STUDIO },
                    onOpenStudioHub = { route = OverlayRoute.STUDIO_HUB },
                    onOpenClockCreator = { activeSubScreen = StudioDestination.CLOCK_CREATOR },
                    onOpenWidgetCustomizer = { activeSubScreen = StudioDestination.WIDGET_CUSTOMIZER },
                    onOpenCompanionStudio = { activeSubScreen = StudioDestination.COMPANION_STUDIO },
                    onOpenHomeUp = { activeSubScreen = StudioDestination.HOME_UP },
                    onOpenMultiStar = { activeSubScreen = StudioDestination.MULTISTAR },
                    onOpenHonorGuard = { activeSubScreen = StudioDestination.HONOR_GUARD },
                    onOpenThemePark = { activeSubScreen = StudioDestination.THEME_PARK },
                    onOpenMirrorPreview = openMirrorPreview,
                )
            }

            // Swipe-Up App Drawer Overlay (Horizontal paged OR Vertical scroll)
            AnimatedVisibility(
                visible = drawerOpen && activeSubScreen == null && route == OverlayRoute.HOME,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
            ) {
                AppDrawerScreen(
                    viewModel = viewModel,
                    onCreateAiIconForApp = { app ->
                        drawerOpen = false
                        aiIconTargetApp = app
                        activeSubScreen = StudioDestination.AI_ICONS
                    },
                    onCloseDrawer = { drawerOpen = false },
                    onPlaceOnHome = { app ->
                        viewModel.placeAppInFirstFreeHomeSlot(app)
                        drawerOpen = false
                    },
                    onPlaceOnDock = { app ->
                        viewModel.placeAppInFirstFreeDockSlot(app)
                        drawerOpen = false
                    }
                )
            }

            // Lock Screen 3D Depth Studio Overlay
            AnimatedVisibility(
                visible = route == OverlayRoute.LOCK_STUDIO && activeSubScreen == null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LockScreenStudioScreen(
                    viewModel = viewModel,
                    onBack = { route = OverlayRoute.HOME },
                    onPreviewMirrorLayer = openMirrorPreview,
                )
            }

            // Prism Studio Hub Overlay (AI Icons, Handwriting Font, Clock Creator, Moods, Widgets, Companion)
            AnimatedVisibility(
                visible = route == OverlayRoute.STUDIO_HUB && activeSubScreen == null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    StudioHubScreen(
                        viewModel = viewModel,
                        onOpenDestination = { dest ->
                            aiIconTargetApp = null
                            activeSubScreen = dest
                        }
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = mood.surfaceElevated.copy(alpha = 0.9f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(top = homeUp.extraMagicCapsuleTopDp.dp + 10.dp, end = 16.dp)
                    ) {
                        IconButton(onClick = { route = OverlayRoute.HOME }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Home", tint = mood.onSurface)
                        }
                    }
                }
            }

            // Deep Studio Creator Screens
            AnimatedVisibility(
                visible = activeSubScreen != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                when (activeSubScreen) {
                    StudioDestination.AI_ICONS -> AiIconGeneratorScreen(
                        viewModel = viewModel,
                        initialTargetApp = aiIconTargetApp,
                        onBack = { activeSubScreen = null; aiIconTargetApp = null }
                    )
                    StudioDestination.MOOD_THEMES -> MoodThemeScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    StudioDestination.HANDWRITING_FONT -> HandwritingFontScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    StudioDestination.CLOCK_CREATOR -> ClockCreatorScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    StudioDestination.WIDGET_CUSTOMIZER -> WidgetCustomizerScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    StudioDestination.COMPANION_STUDIO -> CompanionStudioScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    StudioDestination.HOME_UP -> HomeUpScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    StudioDestination.MULTISTAR -> MultiStarScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    StudioDestination.EDGE_LIGHTING -> EdgeLightingScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    StudioDestination.HONOR_GUARD -> HonorGuardScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    StudioDestination.THEME_PARK -> ThemeParkBackupScreen(
                        viewModel = viewModel,
                        onBack = { activeSubScreen = null }
                    )
                    null -> Unit
                }
            }

            // In-launcher PrismLock Mirror & Preview Layer (zero system lock interception, single-progress animation)
            if (mirrorLayerActive && route == OverlayRoute.HOME && activeSubScreen == null) {
                PrismLockMirrorOverlay(
                    config = lockConfig,
                    handwritingGlyphs = glyphs,
                    tilt = tilt,
                    progress = mirrorProgress,
                    onUnlocked = { mirrorLayerActive = false },
                    onDisableLayer = {
                        viewModel.updateLockScreenConfig { it.copy(mirrorLayerEnabled = false) }
                    }
                )
            }

            // Global live Edge Lighting+ overlay (triggers on incoming notifications & Test button)
            EdgeLightingOverlay(
                config = edgeConfig,
                activeEvent = activeEdgeEvent,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
