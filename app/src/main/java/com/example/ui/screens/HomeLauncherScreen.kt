package com.example.ui.screens

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HomeAppWidgetManager
import com.example.data.HonorCompatHelper
import com.example.models.ClockFontChoice
import com.example.models.DockStyle
import com.example.models.EdgeHandleSide
import com.example.models.FolderOpenLayout
import com.example.models.FolderPageStyle
import com.example.models.HomeGestureAction
import com.example.models.HomeItemType
import com.example.models.HomePageAnimation
import com.example.models.HomeSlotItem
import com.example.models.IconPackStyle
import com.example.models.InstalledApp
import com.example.models.InteractiveWidgetsConfig
import com.example.models.LauncherFolder
import com.example.models.MoodTheme
import com.example.models.SearchBarPosition
import com.example.models.WallpaperPreset
import com.example.ui.PrismLockViewModel
import com.example.ui.components.AppIconTile
import com.example.ui.components.BatteryOrbWidget
import com.example.ui.components.CustomizableWidgetCard
import com.example.ui.components.DiyWidgetConfig
import com.example.ui.components.DiyWidgetView
import com.example.ui.components.FocusTimerWidget
import com.example.ui.components.FolderCustomizerSheet
import com.example.ui.components.FolderOverlay
import com.example.ui.components.FolderPageIcon
import com.example.ui.components.GlassChip
import com.example.ui.components.HabitCounterWidget
import com.example.ui.components.HomeParticlesCanvas
import com.example.ui.components.HomeSearchPill
import com.example.ui.components.InteractiveCompanionWidget
import com.example.ui.components.ItemTransformSheet
import com.example.ui.components.PhotoFrameWidget
import com.example.ui.components.StableOutlinedTextField
import com.example.ui.components.StyledClockDisplay
import com.example.ui.components.UniversalSearchSheet
import com.example.ui.theme.LocalMoodTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.absoluteValue

private data class SlotTarget(val row: Int, val col: Int, val isDock: Boolean, val page: Int = 0)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeLauncherScreen(
    viewModel: PrismLockViewModel,
    onSwipeUpOpenDrawer: () -> Unit,
    onOpenLockStudio: () -> Unit,
    onOpenStudioHub: () -> Unit,
    onOpenClockCreator: () -> Unit,
    onOpenWidgetCustomizer: () -> Unit,
    onOpenCompanionStudio: () -> Unit,
    onOpenHomeUp: () -> Unit,
    onOpenMultiStar: () -> Unit,
    onOpenHonorGuard: () -> Unit,
    onOpenThemePark: () -> Unit = {},
    onOpenMirrorPreview: () -> Unit = {},
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val mood = LocalMoodTheme.current
    val scope = rememberCoroutineScope()
    val homeItems by viewModel.homeItems.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val allApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val suggestedApps by viewModel.suggestedApps.collectAsStateWithLifecycle()
    val drawerConfig by viewModel.drawerConfig.collectAsStateWithLifecycle()
    val widgetBgConfig by viewModel.widgetBgConfig.collectAsStateWithLifecycle()
    val clockConfig by viewModel.clockConfig.collectAsStateWithLifecycle()
    val companionConfig by viewModel.companionConfig.collectAsStateWithLifecycle()
    val interactiveWidgets by viewModel.interactiveWidgetsConfig.collectAsStateWithLifecycle()
    val lockConfig by viewModel.lockScreenConfig.collectAsStateWithLifecycle()
    val homeUp by viewModel.homeUpConfig.collectAsStateWithLifecycle()
    val honorHealth by viewModel.honorHealth.collectAsStateWithLifecycle()
    val glyphs by viewModel.handwritingGlyphs.collectAsStateWithLifecycle()
    val splitPairs by viewModel.splitPairs.collectAsStateWithLifecycle()
    val tilt by viewModel.tiltState.collectAsStateWithLifecycle()

    val isPaperInk = mood == MoodTheme.INK_FOUNTAIN
    val homeInk = if (isPaperInk) mood.onSurface else Color.White
    val topPillBg = if (isPaperInk) mood.surfaceElevated.copy(alpha = 0.88f) else Color.Black.copy(alpha = 0.28f)

    val homeRows = homeUp.homeRows.coerceIn(4, 7)
    val homeCols = homeUp.homeCols.coerceIn(3, 6)
    val homePageCount = homeUp.homePageCount.coerceIn(1, 6)
    val useLoopPages = homeUp.loopPagesEnabled && homePageCount > 1
    val virtualPageCount = if (useLoopPages) 6000 else homePageCount
    val initialVirtualPage = if (useLoopPages) (virtualPageCount / 2) - ((virtualPageCount / 2) % homePageCount) else 0
    val pagerState = rememberPagerState(initialPage = initialVirtualPage, pageCount = { virtualPageCount })
    val activeHomePage = if (useLoopPages) pagerState.currentPage % homePageCount else pagerState.currentPage.coerceIn(0, homePageCount - 1)
    val parallaxMult = if (homeUp.homeParallaxEnabled) homeUp.homeParallaxStrength.coerceIn(0f, 1.8f) else 0f

    var editMode by remember { mutableStateOf(false) }
    var targetSlotToAdd by remember { mutableStateOf<SlotTarget?>(null) }
    var stackTargetItem by remember { mutableStateOf<HomeSlotItem?>(null) }
    var openFolder by remember { mutableStateOf<LauncherFolder?>(null) }
    var transformItem by remember { mutableStateOf<HomeSlotItem?>(null) }
    var editingFolder by remember { mutableStateOf<LauncherFolder?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }

    // Pending Android AppWidget pick/bind state
    var pendingWidgetId by remember { mutableIntStateOf(-1) }
    var pendingWidgetSlot by remember { mutableStateOf<SlotTarget?>(null) }

    val bindWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val slot = pendingWidgetSlot
        val widgetId = pendingWidgetId
        if (res.resultCode == Activity.RESULT_OK && widgetId > 0 && slot != null) {
            viewModel.placeSystemWidgetAt(slot.row, slot.col, slot.page, widgetId, homeCols, 2)
        } else if (widgetId > 0) {
            HomeAppWidgetManager.deleteWidgetId(context, widgetId)
        }
        pendingWidgetId = -1
        pendingWidgetSlot = null
    }

    val pickWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val data = res.data
        val slot = pendingWidgetSlot
        val widgetId = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId) ?: pendingWidgetId
        if (res.resultCode == Activity.RESULT_OK && widgetId > 0 && slot != null) {
            val mgr = HomeAppWidgetManager.getManager(context)
            val info = mgr.getAppWidgetInfo(widgetId)
            if (info != null) {
                viewModel.placeSystemWidgetAt(slot.row, slot.col, slot.page, widgetId, homeCols, 2)
                pendingWidgetId = -1
                pendingWidgetSlot = null
            } else {
                val component = data?.component
                if (component != null) {
                    val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, component)
                    }
                    bindWidgetLauncher.launch(bindIntent)
                } else {
                    HomeAppWidgetManager.deleteWidgetId(context, widgetId)
                    pendingWidgetId = -1
                    pendingWidgetSlot = null
                }
            }
        } else {
            if (widgetId > 0) HomeAppWidgetManager.deleteWidgetId(context, widgetId)
            pendingWidgetId = -1
            pendingWidgetSlot = null
        }
    }

    // Reactive particle touch burst state
    var touchPoint by remember { mutableStateOf<Offset?>(null) }
    val touchPulse = remember { Animatable(0f) }

    var swipeDragSum by remember { mutableFloatStateOf(0f) }

    BackHandler(enabled = editMode) { editMode = false }
    LifecycleResumeEffect(Unit) {
        viewModel.refreshHonorHealth()
        onPauseOrDispose {}
    }

    val performGestureAction: (HomeGestureAction) -> Unit = { action ->
        if (action != HomeGestureAction.NONE && homeUp.hapticFeedback) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        when (action) {
            HomeGestureAction.NONE -> Unit
            HomeGestureAction.NOTIFICATIONS -> HonorCompatHelper.expandNotificationShade(context)
            HomeGestureAction.APP_DRAWER -> onSwipeUpOpenDrawer()
            HomeGestureAction.PRISM_STUDIO -> onOpenStudioHub()
            HomeGestureAction.LOCK_STUDIO -> onOpenLockStudio()
            HomeGestureAction.EDIT_PAGE -> editMode = !editMode
            HomeGestureAction.MULTISTAR -> onOpenMultiStar()
        }
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val wallpaperRes = when (lockConfig.wallpaperPreset) {
        WallpaperPreset.MONSTERA_CRYSTAL -> R.drawable.img_wallpaper_botanical
        WallpaperPreset.NEBULA_ASTRONAUT -> R.drawable.img_wallpaper_astronaut
        else -> R.drawable.img_wallpaper_prism
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(wallpaperRes) else null

    val appMap = remember(allApps) { allApps.associateBy { it.packageName } }
    val folderMap = remember(folders) { folders.associateBy { it.id } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    touchPoint = down.position
                    scope.launch {
                        touchPulse.snapTo(1f)
                        touchPulse.animateTo(0f, tween(650))
                    }
                }
            }
            .pointerInput(editMode, homeUp.swipeDownAction, homeUp.hapticFeedback) {
                if (!editMode) {
                    detectVerticalDragGestures(
                        onDragStart = { swipeDragSum = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            swipeDragSum += dragAmount
                            if (swipeDragSum < -95f) {
                                swipeDragSum = 0f
                                if (homeUp.hapticFeedback) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSwipeUpOpenDrawer()
                            } else if (swipeDragSum > 110f) {
                                swipeDragSum = 0f
                                performGestureAction(homeUp.swipeDownAction)
                            }
                        }
                    )
                }
            }
    ) {
        // Full-bleed parallax wallpaper OR tactile cotton-paper canvas for Fountain Ink theme
        if (isPaperInk) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                mood.surface,
                                mood.background,
                                mood.surfaceElevated
                            )
                        )
                    )
            )
            // Subtle warm fountain-ink paper vignette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.Transparent, mood.onSurface.copy(alpha = 0.04f))
                        )
                    )
            )
        } else {
            AsyncImage(
                model = if (lockConfig.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO && !lockConfig.customWallpaperUri.isNullOrBlank()) {
                    android.net.Uri.parse(lockConfig.customWallpaperUri)
                } else wallpaperRes,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.07f
                        scaleY = 1.07f
                        translationX = -tilt.tiltX * 12.dp.toPx() * parallaxMult
                        translationY = -tilt.tiltY * 12.dp.toPx() * parallaxMult
                    }
            )

            // Subtle dark readability scrim (preserves wallpaper beauty)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.28f),
                                Color.Black.copy(alpha = 0.14f),
                                Color.Black.copy(alpha = 0.44f)
                            )
                        )
                    )
            )
        }

        // Touch-, tilt- & swipe-reactive floating particles layer (60/120 FPS Canvas)
        HomeParticlesCanvas(
            effect = homeUp.homeParticleEffect,
            pageScrollOffset = { pagerState.currentPageOffsetFraction },
            touchPoint = touchPoint,
            touchPulse = touchPulse.value,
            tiltX = tilt.tiltX * parallaxMult,
            tiltY = tilt.tiltY * parallaxMult,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(
                    top = statusPadding + homeUp.extraMagicCapsuleTopDp.dp + 8.dp,
                    bottom = navPadding + 10.dp,
                    start = 12.dp,
                    end = 12.dp
                )
        ) {
            // Minimal discreet launcher top controls (shown softly, brighter in edit mode)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (editMode) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = mood.primary,
                        modifier = Modifier.clickable { editMode = false }.testTag("exit_edit_mode_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = if (mood.isDark) Color(0xFF06101D) else Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Done (${homeRows}×${homeCols})", style = MaterialTheme.typography.labelLarge, color = if (mood.isDark) Color(0xFF06101D) else Color.White)
                        }
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    DiscreetTopIcon(Icons.Default.Lock, "Lock Studio", onOpenLockStudio, "top_lock_studio", topPillBg, homeInk)
                    DiscreetTopIcon(Icons.Default.AutoAwesome, "Prism Studio", onOpenStudioHub, "top_studio_hub", topPillBg, homeInk)
                    if (editMode) {
                        DiscreetTopIcon(
                            Icons.Default.DeleteSweep,
                            "Remove empty pages",
                            { viewModel.compactHomePages() },
                            "top_compact_pages",
                            topPillBg,
                            homeInk
                        )
                    }
                    DiscreetTopIcon(
                        if (editMode) Icons.Default.Check else Icons.Default.Edit,
                        "Edit ${homeRows}x${homeCols} page",
                        { editMode = !editMode },
                        "top_edit_home",
                        topPillBg,
                        homeInk
                    )
                    DiscreetTopIcon(Icons.Default.Settings, "Launcher settings", { showSettingsSheet = true }, "home_settings_button", topPillBg, homeInk)
                }
            }

            if (homeUp.searchBarPosition == SearchBarPosition.TOP) {
                Spacer(Modifier.height(6.dp))
                HomeSearchPill(
                    engine = homeUp.searchEngine,
                    isPaperInk = isPaperInk,
                    onClick = { showSearchSheet = true },
                    glassOpacity = homeUp.searchBarOpacity,
                    cornerDp = homeUp.searchBarCornerDp,
                    glow = homeUp.searchBarGlow,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Multi-Page LOOPING 2D Home Grid (supports Sub-Grid offsets & One UI Widget Stacking!)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .graphicsLayer {
                        if (parallaxMult > 0.05f) {
                            translationX = tilt.tiltX * 5.dp.toPx() * parallaxMult
                            translationY = tilt.tiltY * 4.dp.toPx() * parallaxMult
                        }
                    }
                    .testTag("home_6x4_grid")
            ) { virtualPage ->
                val pageIndex = if (useLoopPages) virtualPage % homePageCount else virtualPage
                val pageDelta = (pagerState.currentPage - virtualPage) + pagerState.currentPageOffsetFraction
                val pageOffset = pageDelta.absoluteValue
                val pageItems = remember(homeItems, pageIndex) {
                    homeItems.filter { !it.isDock && it.page.coerceIn(0, (homePageCount - 1).coerceAtLeast(0)) == pageIndex }
                }
                val itemGroups = remember(pageItems) {
                    pageItems.groupBy { item ->
                        item.stackGroupId ?: "slot_${item.row}_${item.col}_${item.id}"
                    }.values.toList()
                }
                val occupiedCells = remember(itemGroups, homeRows, homeCols) {
                    buildSet {
                        itemGroups.forEach { group ->
                            val anchor = group.first()
                            for (r in anchor.row until (anchor.row + anchor.spanRows).coerceAtMost(homeRows)) {
                                for (c in anchor.col until (anchor.col + anchor.spanCols).coerceAtMost(homeCols)) {
                                    add(r to c)
                                }
                            }
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            when (homeUp.pageAnimation) {
                                HomePageAnimation.DEPTH -> {
                                    val scale = 1f - (pageOffset * 0.10f).coerceIn(0f, 0.18f)
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = 1f - (pageOffset * 0.30f).coerceIn(0f, 0.45f)
                                }
                                HomePageAnimation.CUBE -> {
                                    rotationY = pageDelta * -16f
                                    cameraDistance = 18f * density
                                    alpha = 1f - (pageOffset * 0.20f).coerceIn(0f, 0.35f)
                                }
                                HomePageAnimation.FADE -> {
                                    alpha = 1f - (pageOffset * 0.55f).coerceIn(0f, 0.85f)
                                }
                                HomePageAnimation.SLIDE, HomePageAnimation.NONE -> Unit
                            }
                        }
                ) {
                    val cellW = maxWidth / homeCols
                    val cellH = maxHeight / homeRows

                    // Empty slots layer
                    for (r in 0 until homeRows) {
                        for (c in 0 until homeCols) {
                            if ((r to c) !in occupiedCells) {
                                val slotRow = r
                                val slotCol = c
                                Box(
                                    modifier = Modifier
                                        .offset(x = cellW * c, y = cellH * r)
                                        .size(width = cellW, height = cellH)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .then(
                                            if (editMode) {
                                                Modifier
                                                    .background(homeInk.copy(alpha = 0.08f))
                                                    .clickable { targetSlotToAdd = SlotTarget(slotRow, slotCol, isDock = false, page = pageIndex) }
                                            } else {
                                                Modifier.combinedClickable(
                                                    onClick = {},
                                                    onDoubleClick = { performGestureAction(homeUp.doubleTapAction) },
                                                    onLongClick = { targetSlotToAdd = SlotTarget(slotRow, slotCol, isDock = false, page = pageIndex) }
                                                )
                                            }
                                        )
                                        .testTag("home_slot_${pageIndex}_${r}_${c}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (editMode) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Add item at row ${r + 1}, col ${c + 1}",
                                            tint = homeInk.copy(alpha = 0.55f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Placed items, Sub-Grid offsets & Stacked Widget Pagers
                    itemGroups.forEach { group ->
                        val anchor = group.first()
                        val safeRow = anchor.row.coerceIn(0, (homeRows - 1).coerceAtLeast(0))
                        val safeCol = anchor.col.coerceIn(0, (homeCols - 1).coerceAtLeast(0))
                        val safeSpanCols = anchor.spanCols.coerceIn(1, homeCols - safeCol)
                        val safeSpanRows = anchor.spanRows.coerceIn(1, homeRows - safeRow)
                        val subX = if (homeUp.subGridEnabled) anchor.offsetXFrac else 0f
                        val subY = if (homeUp.subGridEnabled) anchor.offsetYFrac else 0f

                        Box(
                            modifier = Modifier
                                .offset(x = cellW * (safeCol + subX), y = cellH * (safeRow + subY))
                                .size(width = cellW * safeSpanCols, height = cellH * safeSpanRows)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (group.size > 1) {
                                val stackPagerState = rememberPagerState(pageCount = { group.size })
                                Box(modifier = Modifier.fillMaxSize()) {
                                    HorizontalPager(state = stackPagerState, modifier = Modifier.fillMaxSize()) { sIdx ->
                                        val stackedItem = group[sIdx]
                                        PlacedHomeItemView(
                                            item = stackedItem,
                                            appMap = appMap,
                                            folderMap = folderMap,
                                            drawerConfig = drawerConfig,
                                            widgetBgConfig = widgetBgConfig,
                                            clockConfig = clockConfig,
                                            companionConfig = companionConfig,
                                            interactiveWidgets = interactiveWidgets,
                                            lockConfig = lockConfig,
                                            glyphs = glyphs,
                                            suggestedApps = suggestedApps,
                                            splitPairs = splitPairs,
                                            allApps = allApps,
                                            tilt = tilt,
                                            editMode = editMode,
                                            homeRows = homeRows,
                                            homeCols = homeCols,
                                            homeIconSizeDp = homeUp.homeIconSizeDp,
                                            subGridEnabled = homeUp.subGridEnabled,
                                            labelColor = homeInk,
                                            viewModel = viewModel,
                                            onOpenFolder = { f -> if (editMode) editingFolder = f else openFolder = f },
                                            onOpenLockStudio = onOpenLockStudio,
                                            onOpenStudioHub = onOpenStudioHub,
                                            onOpenClockCreator = onOpenClockCreator,
                                            onOpenWidgetCustomizer = onOpenWidgetCustomizer,
                                            onOpenCompanionStudio = onOpenCompanionStudio,
                                            onOpenMultiStar = onOpenMultiStar,
                                            onEnterEditMode = { editMode = true },
                                            onResize = { newCols, newRows ->
                                                group.forEach { viewModel.resizeHomeItem(it, newCols, newRows) }
                                            },
                                            onNudge = { dx, dy ->
                                                group.forEach { viewModel.nudgeHomeItemSubGrid(it, it.offsetXFrac + dx, it.offsetYFrac + dy) }
                                            },
                                            onAddStack = { stackTargetItem = anchor },
                                            onRemove = {
                                                viewModel.removeHomeItem(stackedItem.id)
                                            },
                                            cellWidth = cellW,
                                            cellHeight = cellH,
                                            onMoveBy = { dc, dr ->
                                                val targetCol = (anchor.col + dc).coerceIn(0, (homeCols - anchor.spanCols).coerceAtLeast(0))
                                                val targetRow = (anchor.row + dr).coerceIn(0, (homeRows - anchor.spanRows).coerceAtLeast(0))
                                                if (targetCol != anchor.col || targetRow != anchor.row) {
                                                    group.forEach { viewModel.moveHomeItemTo(it, targetRow, targetCol, false) }
                                                }
                                            },
                                            onTransform = { transformItem = stackedItem }
                                        )
                                    }
                                    // Stack page indicator dots
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = if (editMode) 36.dp else 4.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.Black.copy(alpha = 0.35f))
                                            .padding(horizontal = 6.dp, vertical = 3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        repeat(group.size) { d ->
                                            Box(
                                                modifier = Modifier
                                                    .size(if (stackPagerState.currentPage == d) 7.dp else 5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (stackPagerState.currentPage == d) mood.primary else Color.White.copy(alpha = 0.55f))
                                            )
                                        }
                                    }
                                }
                            } else {
                                PlacedHomeItemView(
                                    item = anchor,
                                    appMap = appMap,
                                    folderMap = folderMap,
                                    drawerConfig = drawerConfig,
                                    widgetBgConfig = widgetBgConfig,
                                    clockConfig = clockConfig,
                                    companionConfig = companionConfig,
                                    interactiveWidgets = interactiveWidgets,
                                    lockConfig = lockConfig,
                                    glyphs = glyphs,
                                    suggestedApps = suggestedApps,
                                    splitPairs = splitPairs,
                                    allApps = allApps,
                                    tilt = tilt,
                                    editMode = editMode,
                                    homeRows = homeRows,
                                    homeCols = homeCols,
                                    homeIconSizeDp = homeUp.homeIconSizeDp,
                                    subGridEnabled = homeUp.subGridEnabled,
                                    labelColor = homeInk,
                                    viewModel = viewModel,
                                    onOpenFolder = { f ->
                                        if (editMode) editingFolder = f else openFolder = f
                                    },
                                    onOpenLockStudio = onOpenLockStudio,
                                    onOpenStudioHub = onOpenStudioHub,
                                    onOpenClockCreator = onOpenClockCreator,
                                    onOpenWidgetCustomizer = onOpenWidgetCustomizer,
                                    onOpenCompanionStudio = onOpenCompanionStudio,
                                    onOpenMultiStar = onOpenMultiStar,
                                    onEnterEditMode = { editMode = true },
                                    onResize = { newCols, newRows ->
                                        viewModel.resizeHomeItem(anchor, newCols, newRows)
                                    },
                                    onNudge = { dx, dy ->
                                        viewModel.nudgeHomeItemSubGrid(anchor, anchor.offsetXFrac + dx, anchor.offsetYFrac + dy)
                                    },
                                    onAddStack = { stackTargetItem = anchor },
                                    onRemove = {
                                        if (anchor.itemType == HomeItemType.FOLDER && anchor.folderId != null) {
                                            viewModel.deleteFolder(anchor.folderId)
                                        } else {
                                            viewModel.removeHomeItem(anchor.id)
                                        }
                                    },
                                    cellWidth = cellW,
                                    cellHeight = cellH,
                                    onMoveBy = { dc, dr ->
                                        val targetCol = (anchor.col + dc).coerceIn(0, (homeCols - anchor.spanCols).coerceAtLeast(0))
                                        val targetRow = (anchor.row + dr).coerceIn(0, (homeRows - anchor.spanRows).coerceAtLeast(0))
                                        if (targetCol != anchor.col || targetRow != anchor.row) {
                                            viewModel.moveHomeItemTo(anchor, targetRow, targetCol, false)
                                        }
                                    },
                                    onTransform = { transformItem = anchor }
                                )
                            }
                        }
                    }

                    // Subtle first-run hint only when current page is completely empty & not in edit mode
                    androidx.compose.animation.AnimatedVisibility(
                        visible = pageItems.isEmpty() && !editMode,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            text = "Long-press anywhere to add apps, folders or widgets\nSwipe up for App Drawer · Swipe sides for pages",
                            style = MaterialTheme.typography.bodySmall,
                            color = homeInk.copy(alpha = 0.50f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Home page dots indicator (when multiple pages enabled)
            if (homePageCount > 1) {
                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(homePageCount) { idx ->
                        val active = idx == activeHomePage
                        Box(
                            modifier = Modifier
                                .size(width = if (active) 18.dp else 6.dp, height = 6.dp)
                                .clip(CircleShape)
                                .background(if (active) mood.primary else homeInk.copy(alpha = 0.36f))
                        )
                    }
                }
            }

            // Subtle swipe-up handle chevron
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { onSwipeUpOpenDrawer() }
                    .padding(vertical = 2.dp, horizontal = 24.dp)
                    .testTag("swipe_up_drawer_handle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.KeyboardArrowUp,
                    contentDescription = "Swipe up for App Drawer",
                    tint = homeInk.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }

            if (homeUp.searchBarPosition == SearchBarPosition.ABOVE_DOCK) {
                HomeSearchPill(
                    engine = homeUp.searchEngine,
                    isPaperInk = isPaperInk,
                    onClick = { showSearchSheet = true },
                    glassOpacity = homeUp.searchBarOpacity,
                    cornerDp = homeUp.searchBarCornerDp,
                    glow = homeUp.searchBarGlow,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
                Spacer(Modifier.height(4.dp))
            }

            // EMPTY-BY-DEFAULT BOTTOM DOCK BAR (3-5 customizable slots & Good Lock styles)
            val dockItems = remember(homeItems) { homeItems.filter { it.isDock } }
            val dockBgColor = when (homeUp.dockStyle) {
                DockStyle.GLASS -> if (isPaperInk) mood.surfaceElevated.copy(alpha = 0.72f) else Color.Black.copy(alpha = 0.34f)
                DockStyle.SOLID -> mood.surface.copy(alpha = 0.96f)
                DockStyle.TRANSLUCENT -> mood.primary.copy(alpha = if (isPaperInk) 0.10f else 0.14f)
                DockStyle.INVISIBLE -> Color.Transparent
            }
            val dockBorder = when (homeUp.dockStyle) {
                DockStyle.INVISIBLE -> if (editMode) BorderStroke(1.dp, homeInk.copy(alpha = 0.25f)) else null
                else -> BorderStroke(1.dp, homeInk.copy(alpha = if (editMode) 0.32f else 0.16f))
            }
            Surface(
                shape = RoundedCornerShape(homeUp.dockCornerDp.dp),
                color = dockBgColor,
                border = dockBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .testTag("home_dock_bar")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0 until drawerConfig.dockColumns) {
                        val placed = dockItems.firstOrNull { it.col == col }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .then(
                                    if (placed == null) {
                                        if (editMode) {
                                            Modifier
                                                .background(homeInk.copy(alpha = 0.09f))
                                                .clickable { targetSlotToAdd = SlotTarget(0, col, isDock = true) }
                                        } else {
                                            Modifier.combinedClickable(
                                                onClick = {},
                                                onLongClick = { targetSlotToAdd = SlotTarget(0, col, isDock = true) }
                                            )
                                        }
                                    } else Modifier
                                )
                                .testTag("dock_slot_$col"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (placed != null) {
                                PlacedHomeItemView(
                                    item = placed,
                                    appMap = appMap,
                                    folderMap = folderMap,
                                    drawerConfig = drawerConfig,
                                    widgetBgConfig = widgetBgConfig,
                                    clockConfig = clockConfig,
                                    companionConfig = companionConfig,
                                    interactiveWidgets = interactiveWidgets,
                                    lockConfig = lockConfig,
                                    glyphs = glyphs,
                                    suggestedApps = suggestedApps,
                                    splitPairs = splitPairs,
                                    allApps = allApps,
                                    tilt = tilt,
                                    editMode = editMode,
                                    isDockItem = true,
                                    homeRows = homeRows,
                                    homeCols = homeCols,
                                    homeIconSizeDp = homeUp.homeIconSizeDp,
                                    subGridEnabled = false,
                                    labelColor = homeInk,
                                    viewModel = viewModel,
                                    onOpenFolder = { f -> if (editMode) editingFolder = f else openFolder = f },
                                    onOpenLockStudio = onOpenLockStudio,
                                    onOpenStudioHub = onOpenStudioHub,
                                    onOpenClockCreator = onOpenClockCreator,
                                    onOpenWidgetCustomizer = onOpenWidgetCustomizer,
                                    onOpenCompanionStudio = onOpenCompanionStudio,
                                    onOpenMultiStar = onOpenMultiStar,
                                    onEnterEditMode = { editMode = true },
                                    onResize = { _, _ -> },
                                    onNudge = { _, _ -> },
                                    onAddStack = {},
                                    onRemove = {
                                        if (placed.itemType == HomeItemType.FOLDER && placed.folderId != null) {
                                            viewModel.deleteFolder(placed.folderId)
                                        } else {
                                            viewModel.removeHomeItem(placed.id)
                                        }
                                    }
                                )
                            } else if (editMode) {
                                Icon(Icons.Default.Add, contentDescription = "Add to dock", tint = homeInk.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            if (homeUp.searchBarPosition == SearchBarPosition.BOTTOM_DOCK) {
                Spacer(Modifier.height(6.dp))
                HomeSearchPill(
                    engine = homeUp.searchEngine,
                    isPaperInk = isPaperInk,
                    onClick = { showSearchSheet = true },
                    glassOpacity = homeUp.searchBarOpacity,
                    cornerDp = homeUp.searchBarCornerDp,
                    glow = homeUp.searchBarGlow,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // One Hand Operation+ Edge Handle (left or right side of Honor Home screen)
        if (homeUp.edgeHandleEnabled && !editMode && openFolder == null) {
            val isRight = homeUp.edgeHandleSide == EdgeHandleSide.RIGHT
            Box(
                modifier = Modifier
                    .align(if (isRight) Alignment.TopEnd else Alignment.TopStart)
                    .fillMaxSize()
            ) {
                androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val yOffset = (maxHeight * homeUp.edgeHandleVerticalBias).coerceIn(100.dp, maxHeight - 130.dp)
                    Box(
                        modifier = Modifier
                            .align(if (isRight) Alignment.TopEnd else Alignment.TopStart)
                            .padding(top = yOffset)
                            .minimumInteractiveComponentSize()
                            .width(12.dp)
                            .height(74.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = if (isRight) 10.dp else 0.dp,
                                    bottomStart = if (isRight) 10.dp else 0.dp,
                                    topEnd = if (isRight) 0.dp else 10.dp,
                                    bottomEnd = if (isRight) 0.dp else 10.dp
                                )
                            )
                            .background(mood.primary.copy(alpha = homeUp.edgeHandleOpacity.coerceIn(0.25f, 0.95f)))
                            .clickable { performGestureAction(homeUp.edgeHandleAction) }
                            .testTag("one_hand_edge_handle")
                    )
                }
            }
        }

        if (homeUp.floatingCompanionEnabled && !editMode) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val density = LocalDensity.current
                val buddySizePx = with(density) { homeUp.floatingCompanionSizeDp.dp.toPx() }
                val maxX = (constraints.maxWidth - buddySizePx).coerceAtLeast(1f)
                val maxY = (constraints.maxHeight - buddySizePx).coerceAtLeast(1f)
                var buddyX by remember { mutableFloatStateOf(homeUp.floatingCompanionX) }
                var buddyY by remember { mutableFloatStateOf(homeUp.floatingCompanionY) }
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (buddyX * maxX).toInt(),
                                (buddyY * maxY).toInt()
                            )
                        }
                        .size(homeUp.floatingCompanionSizeDp.dp)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    viewModel.updateHomeUpConfig {
                                        it.copy(
                                            floatingCompanionX = buddyX,
                                            floatingCompanionY = buddyY
                                        )
                                    }
                                }
                            ) { change, amount ->
                                change.consume()
                                buddyX = (buddyX + amount.x / maxX).coerceIn(0f, 1f)
                                buddyY = (buddyY + amount.y / maxY).coerceIn(0f, 1f)
                            }
                        }
                ) {
                    InteractiveCompanionWidget(
                        config = companionConfig,
                        tilt = tilt,
                        compact = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Full-screen / Pop-up animated Folder Overlay (Grid / Ring / Half Ring!)
        openFolder?.let { folder ->
            val fresh = folderMap[folder.id] ?: folder
            FolderOverlay(
                folder = fresh,
                allApps = allApps,
                packStyle = drawerConfig.iconPackStyle,
                uniformBacking = drawerConfig.uniformIconBacking,
                uniformBgHex = drawerConfig.uniformIconBgHex,
                viewModel = viewModel,
                onDismiss = { openFolder = null },
                onCustomize = {
                    openFolder = null
                    editingFolder = fresh
                }
            )
        }
    }

    // Universal Search Sheet (Multi-Engine + Local Apps + Opt-in Contacts)
    if (showSearchSheet) {
        UniversalSearchSheet(
            allApps = allApps,
            drawerConfig = drawerConfig,
            engine = homeUp.searchEngine,
            contactsEnabled = homeUp.contactsSearchEnabled,
            glassOpacity = homeUp.searchBarOpacity,
            cornerDp = homeUp.searchBarCornerDp,
            glow = homeUp.searchBarGlow,
            viewModel = viewModel,
            onEngineSelected = { eng -> viewModel.updateHomeUpConfig { it.copy(searchEngine = eng) } },
            onContactsToggle = { on -> viewModel.updateHomeUpConfig { it.copy(contactsSearchEnabled = on) } },
            onLaunchApp = { app -> viewModel.launchAppWithLockCheck(context, app) },
            onDismiss = { showSearchSheet = false }
        )
    }

    // Widget Stack Picker Sheet
    stackTargetItem?.let { anchor ->
        ModalBottomSheet(onDismissRequest = { stackTargetItem = null }, containerColor = mood.surface) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Add Widget to Stack", style = MaterialTheme.typography.headlineSmall, color = mood.onSurface)
                Text("Swipe left or right on the widget slot to flip between stacked cards.", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                listOf(
                    Triple(HomeItemType.WIDGET_CLOCK, "Custom Clock Widget", Icons.Default.Schedule),
                    Triple(HomeItemType.WIDGET_COMPANION, "Interactive Companion", Icons.Default.Face),
                    Triple(HomeItemType.WIDGET_BATTERY_ORB, "Battery Fluid Orb", Icons.Default.BatteryChargingFull),
                    Triple(HomeItemType.WIDGET_FOCUS_TIMER, "Focus Timer Ring", Icons.Default.Timer),
                    Triple(HomeItemType.WIDGET_HABIT_COUNTER, "Habit Counter", Icons.Default.CheckCircle),
                    Triple(HomeItemType.WIDGET_SUGGESTED, "Smart Suggested Apps", Icons.Default.Widgets),
                    Triple(HomeItemType.WIDGET_SPLIT_PAIRS, "Honor Split Pairs Bar", Icons.Default.Splitscreen),
                ).forEach { (wType, title, ic) ->
                    WidgetChoiceRow(title, "Stack with current slot", ic) {
                        viewModel.addWidgetToStack(anchor, wType)
                        stackTargetItem = null
                    }
                }
            }
        }
    }

    // Add Item to Home Slot or Dock Sheet
    targetSlotToAdd?.let { slot ->
        AddToSlotSheet(
            slot = slot,
            allApps = allApps,
            defaultFolderLayout = homeUp.defaultFolderLayout,
            homeCols = homeCols,
            packStyle = drawerConfig.iconPackStyle,
            uniformBacking = drawerConfig.uniformIconBacking,
            uniformBgHex = drawerConfig.uniformIconBgHex,
            clockDepthBehindSubject = clockConfig.depthBehindSubject,
            viewModel = viewModel,
            onDismiss = { targetSlotToAdd = null },
            onPickApp = { app ->
                viewModel.placeAppAt(slot.row, slot.col, slot.isDock, app.packageName, page = slot.page)
                targetSlotToAdd = null
            },
            onCreateFolder = { name, layout, pageStyle, appsPicked ->
                viewModel.createAndPlaceFolder(
                    row = slot.row,
                    col = slot.col,
                    isDock = slot.isDock,
                    name = name,
                    openLayout = layout,
                    pageStyle = pageStyle,
                    appPackages = appsPicked,
                    page = slot.page
                )
                targetSlotToAdd = null
            },
            onPickWidget = { type, spanCols, spanRows ->
                viewModel.placeWidgetAt(slot.row, slot.col, type, spanCols, spanRows, page = slot.page)
                targetSlotToAdd = null
            },
            onPickPhotoWidget = { uri ->
                viewModel.placeWidgetAt(
                    row = slot.row,
                    col = slot.col,
                    type = HomeItemType.WIDGET_PHOTO,
                    spanCols = homeCols,
                    spanRows = 2,
                    page = slot.page,
                    photoUri = uri
                )
                targetSlotToAdd = null
            },
            onPickDiyWidget = { config, spanCols, spanRows ->
                viewModel.placeWidgetAt(
                    row = slot.row,
                    col = slot.col,
                    type = HomeItemType.WIDGET_DIY,
                    spanCols = spanCols,
                    spanRows = spanRows,
                    page = slot.page,
                    customConfigJson = config.toJson()
                )
                targetSlotToAdd = null
            },
            onPickSystemWidget = {
                val (allocId, pickIntent) = HomeAppWidgetManager.createPickIntent(context)
                pendingWidgetId = allocId
                pendingWidgetSlot = slot
                targetSlotToAdd = null
                runCatching { pickWidgetLauncher.launch(pickIntent) }
                    .onFailure {
                        HomeAppWidgetManager.deleteWidgetId(context, allocId)
                        pendingWidgetId = -1
                        pendingWidgetSlot = null
                        viewModel.showMessage("System widget picker unavailable on this device.")
                    }
            }
        )
    }

    // Folder Customizer Sheet
    editingFolder?.let { f ->
        val fresh = folderMap[f.id] ?: f
        FolderCustomizerSheet(
            folder = fresh,
            allApps = allApps,
            viewModel = viewModel,
            packStyle = drawerConfig.iconPackStyle,
            uniformBacking = drawerConfig.uniformIconBacking,
            uniformBgHex = drawerConfig.uniformIconBgHex,
            onDismiss = { editingFolder = null },
            onSave = { updated ->
                viewModel.updateFolder(updated)
                editingFolder = null
            },
            onDelete = {
                viewModel.deleteFolder(fresh.id)
                editingFolder = null
            }
        )
    }

    transformItem?.let { target ->
        ItemTransformSheet(
            item = target,
            viewModel = viewModel,
            onDismiss = { transformItem = null }
        )
    }

    // Launcher & Honor Settings Sheet
    if (showSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }, containerColor = mood.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Launcher Settings", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                val isDefault = honorHealth.isDefaultHome
                Surface(shape = RoundedCornerShape(18.dp), color = mood.surfaceElevated) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = mood.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isDefault) "PrismLock is Default" else "Set as Default Home", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                            Text("Ready for Honor MagicOS gestures", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                        }
                        Button(onClick = { viewModel.appsRepo.openDefaultHomeSettings() }) {
                            Text(if (isDefault) "Manage" else "Set")
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showSettingsSheet = false; onOpenHomeUp() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Home Up")
                    }
                    OutlinedButton(
                        onClick = { showSettingsSheet = false; onOpenThemePark() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Themes")
                    }
                    OutlinedButton(
                        onClick = { showSettingsSheet = false; onOpenHonorGuard() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guard")
                    }
                }
                Text("Dock Slots (${drawerConfig.dockColumns})", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 4, 5).forEach { count ->
                        GlassChip(
                            label = "$count slots",
                            selected = drawerConfig.dockColumns == count,
                            onClick = { viewModel.updateDrawerConfig { it.copy(dockColumns = count) } }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Show app labels on page", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                    Switch(
                        checked = drawerConfig.showLabels,
                        onCheckedChange = { show -> viewModel.updateDrawerConfig { it.copy(showLabels = show) } }
                    )
                }
                // Quick ON/OFF toggle for the experimental in-launcher PrismLock Preview Layer
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = mood.surfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("PrismLock Preview Layer", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                                Text("In-launcher only (separate from system lock)", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                            }
                            Switch(
                                checked = lockConfig.mirrorLayerEnabled,
                                onCheckedChange = { on -> viewModel.updateLockScreenConfig { it.copy(mirrorLayerEnabled = on) } },
                                modifier = Modifier.testTag("settings_mirror_layer_switch")
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                showSettingsSheet = false
                                onOpenMirrorPreview()
                            },
                            modifier = Modifier.fillMaxWidth().testTag("settings_mirror_preview_button")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Preview Mirror Layer Now")
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        viewModel.clearHomeLayout()
                        showSettingsSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Clear Home Page & Dock")
                }
            }
        }
    }
}

@Composable
private fun DiscreetTopIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
    tag: String,
    bgColor: Color = Color.Black.copy(alpha = 0.28f),
    tintColor: Color = Color.White.copy(alpha = 0.88f),
) {
    Surface(
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier.testTag(tag)
    ) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = description, tint = tintColor, modifier = Modifier.size(20.dp))
        }
    }
}

private fun HomeItemType.isWidget(): Boolean = when (this) {
    HomeItemType.WIDGET_CLOCK,
    HomeItemType.WIDGET_COMPANION,
    HomeItemType.WIDGET_SUGGESTED,
    HomeItemType.WIDGET_SPLIT_PAIRS,
    HomeItemType.WIDGET_BATTERY_ORB,
    HomeItemType.WIDGET_FOCUS_TIMER,
    HomeItemType.WIDGET_HABIT_COUNTER,
    HomeItemType.WIDGET_SYSTEM -> true
    else -> false
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PlacedHomeItemView(
    item: HomeSlotItem,
    appMap: Map<String, InstalledApp>,
    folderMap: Map<String, LauncherFolder>,
    drawerConfig: com.example.models.DrawerConfig,
    widgetBgConfig: com.example.models.WidgetBgConfig,
    clockConfig: com.example.models.ClockConfig,
    companionConfig: com.example.models.CompanionConfig,
    interactiveWidgets: InteractiveWidgetsConfig,
    lockConfig: com.example.models.LockScreenConfig,
    glyphs: Map<Char, List<com.example.models.GlyphStroke>>,
    suggestedApps: List<InstalledApp>,
    splitPairs: List<com.example.models.SplitAppPair>,
    allApps: List<InstalledApp>,
    tilt: com.example.sensors.TiltState,
    editMode: Boolean,
    isDockItem: Boolean = false,
    homeRows: Int,
    homeCols: Int,
    homeIconSizeDp: Float,
    subGridEnabled: Boolean,
    labelColor: Color,
    viewModel: PrismLockViewModel,
    onOpenFolder: (LauncherFolder) -> Unit,
    onOpenLockStudio: () -> Unit,
    onOpenStudioHub: () -> Unit,
    onOpenClockCreator: () -> Unit,
    onOpenWidgetCustomizer: () -> Unit,
    onOpenCompanionStudio: () -> Unit,
    onOpenMultiStar: () -> Unit,
    onEnterEditMode: () -> Unit,
    onResize: (Int, Int) -> Unit,
    onNudge: (Float, Float) -> Unit,
    onAddStack: () -> Unit,
    onRemove: () -> Unit,
    cellWidth: Dp = 0.dp,
    cellHeight: Dp = 0.dp,
    onMoveBy: (Int, Int) -> Unit = { _, _ -> },
    onTransform: (() -> Unit)? = null,
) {
    val mood = LocalMoodTheme.current
    val context = LocalContext.current
    val iconSize = if (isDockItem) homeIconSizeDp.coerceIn(38f, 52f).dp else homeIconSizeDp.coerceIn(36f, 68f).dp
    var dragAccum by remember(item.id) { mutableStateOf(Offset.Zero) }
    var dragging by remember(item.id) { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val dragScale = if (dragging) 1.05f else 1f
                scaleX = item.scale.coerceIn(0.5f, 2f) * dragScale
                scaleY = item.scale.coerceIn(0.5f, 2f) * dragScale
                rotationZ = item.rotationZ
                rotationX = item.tiltX
                rotationY = item.tiltY
                cameraDistance = 24f * density
                alpha = if (dragging) 0.92f else 1f
                shadowElevation = if (dragging) 14f else 0f
            }
            .then(
                if (editMode && !isDockItem && cellWidth > 0.dp && cellHeight > 0.dp) {
                    Modifier.pointerInput(item.id, cellWidth, cellHeight) {
                        detectDragGestures(
                            onDragStart = {
                                dragging = true
                                dragAccum = Offset.Zero
                            },
                            onDragEnd = {
                                dragging = false
                                dragAccum = Offset.Zero
                            },
                            onDragCancel = {
                                dragging = false
                                dragAccum = Offset.Zero
                            },
                            onDrag = { change, delta ->
                                change.consume()
                                dragAccum += delta
                                val widthPx = cellWidth.toPx()
                                val heightPx = cellHeight.toPx()
                                val colDelta = (dragAccum.x / widthPx).toInt()
                                val rowDelta = (dragAccum.y / heightPx).toInt()
                                if (colDelta != 0 || rowDelta != 0) {
                                    onMoveBy(colDelta, rowDelta)
                                    dragAccum -= Offset(colDelta * widthPx, rowDelta * heightPx)
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
    ) {
        when (item.itemType) {
            HomeItemType.APP -> {
                val app = item.packageName?.let { appMap[it] } ?: return
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .combinedClickable(
                            onClick = { if (!editMode) viewModel.launchAppWithLockCheck(context, app) },
                            onLongClick = onEnterEditMode
                        )
                        .padding(4.dp)
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        AppIconTile(
                            app = app,
                            shapeType = drawerConfig.iconShape,
                            packStyle = drawerConfig.iconPackStyle,
                            size = iconSize,
                            uniformBacking = drawerConfig.uniformIconBacking,
                            uniformBgHex = drawerConfig.uniformIconBgHex,
                            loadSystemIcon = { viewModel.loadAppIcon(it) },
                            loadCustomFile = { viewModel.loadCustomIconFile(it) }
                        )
                        if (app.isLocked) {
                            Box(
                                modifier = Modifier.size(15.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.size(9.dp))
                            }
                        }
                    }
                    if (!isDockItem && drawerConfig.showLabels) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HomeItemType.FOLDER -> {
                val folder = item.folderId?.let { folderMap[it] } ?: return
                val tapAsApp = folder.tapAsAppPackage?.let { appMap[it] }
                var folderDrag by remember { mutableFloatStateOf(0f) }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .pointerInput(folder.id, tapAsApp, editMode) {
                            if (tapAsApp != null && !editMode) {
                                detectVerticalDragGestures(
                                    onDragStart = { folderDrag = 0f },
                                    onVerticalDrag = { _, dy ->
                                        folderDrag += dy
                                        if (folderDrag < -36f || folderDrag > 36f) {
                                            folderDrag = 0f
                                            onOpenFolder(folder)
                                        }
                                    }
                                )
                            }
                        }
                        .combinedClickable(
                            onClick = {
                                if (!editMode && tapAsApp != null) {
                                    viewModel.launchAppWithLockCheck(context, tapAsApp)
                                } else {
                                    onOpenFolder(folder)
                                }
                            },
                            onLongClick = onEnterEditMode
                        )
                        .padding(4.dp)
                        .testTag("home_folder_${folder.name}")
                ) {
                    FolderPageIcon(
                        folder = folder,
                        allApps = allApps,
                        packStyle = drawerConfig.iconPackStyle,
                        uniformBacking = drawerConfig.uniformIconBacking,
                        uniformBgHex = drawerConfig.uniformIconBgHex,
                        size = iconSize + 2.dp,
                        viewModel = viewModel
                    )
                    if (!isDockItem && folder.showLabel) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HomeItemType.WIDGET_PHOTO -> {
                PhotoFrameWidget(
                    photoUri = item.photoUri,
                    modifier = Modifier.fillMaxSize().combinedClickable(
                        onClick = { if (editMode) onEnterEditMode() },
                        onLongClick = onEnterEditMode
                    )
                )
            }

            HomeItemType.WIDGET_DIY -> {
                val diyConfig = remember(item.customConfigJson) {
                    DiyWidgetConfig.fromJson(item.customConfigJson)
                }
                DiyWidgetView(
                    config = diyConfig,
                    appMap = appMap,
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize().combinedClickable(
                        onClick = { if (!editMode) viewModel.showMessage("DIY widget — long-press to edit its angle") },
                        onLongClick = onEnterEditMode
                    )
                )
            }

            HomeItemType.WIDGET_CLOCK -> {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier.fillMaxSize().combinedClickable(
                        onClick = { if (!editMode) onOpenClockCreator() },
                        onLongClick = onEnterEditMode
                    )
                ) {
                    StyledClockDisplay(
                        config = clockConfig,
                        handwritingGlyphs = glyphs,
                        tilt = tilt,
                        lockConfig = lockConfig,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            HomeItemType.WIDGET_COMPANION -> {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier.combinedClickable(
                        onClick = { if (!editMode) onOpenCompanionStudio() },
                        onLongClick = onEnterEditMode
                    )
                ) {
                    InteractiveCompanionWidget(config = companionConfig, tilt = tilt, compact = true)
                }
            }

            HomeItemType.WIDGET_SUGGESTED -> {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier.combinedClickable(
                        onClick = { if (!editMode) onOpenWidgetCustomizer() },
                        onLongClick = onEnterEditMode
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        suggestedApps.take(4).forEach { app ->
                            Box(modifier = Modifier.clickable { viewModel.launchAppWithLockCheck(context, app) }) {
                                AppIconTile(
                                    app = app,
                                    shapeType = drawerConfig.iconShape,
                                    packStyle = drawerConfig.iconPackStyle,
                                    size = 44.dp,
                                    uniformBacking = drawerConfig.uniformIconBacking,
                                    uniformBgHex = drawerConfig.uniformIconBgHex,
                                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                )
                            }
                        }
                    }
                }
            }

            HomeItemType.WIDGET_SPLIT_PAIRS -> {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier.combinedClickable(onClick = { if (!editMode) onOpenMultiStar() }, onLongClick = onEnterEditMode)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Splitscreen, contentDescription = null, tint = mood.primary, modifier = Modifier.size(18.dp))
                        if (splitPairs.isEmpty()) {
                            Text("Honor Split Pairs", style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(splitPairs, key = { it.id }) { pair ->
                                    GlassChip(
                                        label = pair.title,
                                        selected = false,
                                        onClick = { viewModel.launchSplitPair(pair) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HomeItemType.WIDGET_BATTERY_ORB -> {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier.fillMaxSize().combinedClickable(
                        onClick = { if (!editMode) onOpenCompanionStudio() },
                        onLongClick = onEnterEditMode
                    )
                ) {
                    BatteryOrbWidget(config = interactiveWidgets, tilt = tilt)
                }
            }

            HomeItemType.WIDGET_FOCUS_TIMER -> {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier.fillMaxSize().combinedClickable(
                        onClick = { if (!editMode) onOpenCompanionStudio() },
                        onLongClick = onEnterEditMode
                    )
                ) {
                    FocusTimerWidget(config = interactiveWidgets)
                }
            }

            HomeItemType.WIDGET_HABIT_COUNTER -> {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier.fillMaxSize().combinedClickable(
                        onClick = { if (!editMode) onOpenCompanionStudio() },
                        onLongClick = onEnterEditMode
                    )
                ) {
                    HabitCounterWidget(
                        config = interactiveWidgets,
                        onIncrement = { viewModel.updateInteractiveWidgetsConfig { it.copy(habitCount = (it.habitCount + 1).coerceAtMost(999)) } },
                        onDecrement = { viewModel.updateInteractiveWidgetsConfig { it.copy(habitCount = (it.habitCount - 1).coerceAtLeast(0)) } },
                        onReset = { viewModel.updateInteractiveWidgetsConfig { it.copy(habitCount = 0) } }
                    )
                }
            }

            HomeItemType.WIDGET_SYSTEM -> {
                val info = remember(item.appWidgetId) {
                    if (item.appWidgetId > 0) HomeAppWidgetManager.getManager(context).getAppWidgetInfo(item.appWidgetId) else null
                }
                if (info != null) {
                    Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp))) {
                        AndroidView(
                            factory = { ctx ->
                                runCatching {
                                    HomeAppWidgetManager.getHost(ctx).createView(ctx, item.appWidgetId, info).apply {
                                        setAppWidget(item.appWidgetId, info)
                                    }
                                }.getOrElse {
                                    android.widget.TextView(ctx).apply {
                                        text = ctx.getString(R.string.widget_unavailable)
                                        gravity = android.view.Gravity.CENTER
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    CustomizableWidgetCard(
                        config = widgetBgConfig,
                        modifier = Modifier.fillMaxSize().combinedClickable(onClick = {}, onLongClick = onEnterEditMode)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Android, contentDescription = null, tint = mood.onSurfaceMuted)
                            Text("System Widget Unbound", style = MaterialTheme.typography.labelSmall, color = mood.onSurfaceMuted)
                        }
                    }
                }
            }

            HomeItemType.SHORTCUT_LOCK -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.combinedClickable(onClick = onOpenLockStudio, onLongClick = onEnterEditMode)
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(mood.primary.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Lock Studio", tint = mood.primary)
                    }
                    if (!isDockItem) Text("Lock", style = MaterialTheme.typography.labelSmall, color = labelColor)
                }
            }

            HomeItemType.SHORTCUT_STUDIO -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.combinedClickable(onClick = onOpenStudioHub, onLongClick = onEnterEditMode)
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(mood.secondary.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Studio", tint = mood.secondary)
                    }
                    if (!isDockItem) Text("Studio", style = MaterialTheme.typography.labelSmall, color = labelColor)
                }
            }
        }

        // Widget resize controls in Edit Mode (supports growing/shrinking width & height!)
        if (editMode && !isDockItem && item.itemType.isWidget()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = mood.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, mood.primary.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    val canShrinkW = item.spanCols > 1
                    val canGrowW = item.spanCols < homeCols
                    val canShrinkH = item.spanRows > 1
                    val canGrowH = item.spanRows < homeRows.coerceAtMost(4)
                    if (canShrinkW) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onResize(item.spanCols - 1, item.spanRows) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("W-", style = MaterialTheme.typography.labelSmall, color = mood.onSurface)
                        }
                    }
                    if (canGrowW) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onResize(item.spanCols + 1, item.spanRows) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("W+", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                        }
                    }
                    if (item.spanCols >= 2) {
                        Text("${item.spanCols}×${item.spanRows}", style = MaterialTheme.typography.labelSmall, color = mood.onSurfaceMuted)
                    }
                    if (canShrinkH) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onResize(item.spanCols, item.spanRows - 1) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("H-", style = MaterialTheme.typography.labelSmall, color = mood.onSurface)
                        }
                    }
                    if (canGrowH) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onResize(item.spanCols, item.spanRows + 1) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("H+", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                        }
                    }
                    if (item.itemType != HomeItemType.WIDGET_SYSTEM) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onAddStack() }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Layers, contentDescription = "Stack widget", tint = mood.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Sub-Grid micro-nudge controls in Edit Mode (move icons/widgets smoothly between cells!)
        if (editMode && !isDockItem && subGridEnabled) {
            Surface(
                shape = RoundedCornerShape(50),
                color = mood.surface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, mood.secondary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.minimumInteractiveComponentSize().clickable { onNudge(-0.25f, 0f) }.padding(2.dp)) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Nudge left", tint = mood.onSurface, modifier = Modifier.size(16.dp))
                    }
                    Box(modifier = Modifier.minimumInteractiveComponentSize().clickable { onNudge(0.25f, 0f) }.padding(2.dp)) {
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Nudge right", tint = mood.onSurface, modifier = Modifier.size(16.dp))
                    }
                    Box(modifier = Modifier.minimumInteractiveComponentSize().clickable { onNudge(0f, -0.25f) }.padding(2.dp)) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Nudge up", tint = mood.onSurface, modifier = Modifier.size(16.dp))
                    }
                    Box(modifier = Modifier.minimumInteractiveComponentSize().clickable { onNudge(0f, 0.25f) }.padding(2.dp)) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Nudge down", tint = mood.onSurface, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        if (editMode && onTransform != null) {
            Surface(
                shape = CircleShape,
                color = mood.primary.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .minimumInteractiveComponentSize()
                    .size(22.dp)
                    .clickable(onClick = onTransform)
            ) {
                Icon(
                    Icons.Default.Tune,
                    contentDescription = "DIY angle",
                    tint = Color.White,
                    modifier = Modifier.padding(3.dp)
                )
            }
        }

        // Remove badge in Edit Mode (preserves 48dp minimum touch target)
        if (editMode) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .size(22.dp)
                    .clickable(onClick = onRemove)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.padding(3.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddToSlotSheet(
    slot: SlotTarget,
    allApps: List<InstalledApp>,
    defaultFolderLayout: FolderOpenLayout,
    homeCols: Int,
    packStyle: IconPackStyle,
    uniformBacking: Boolean,
    uniformBgHex: Long,
    clockDepthBehindSubject: Boolean,
    viewModel: PrismLockViewModel,
    onDismiss: () -> Unit,
    onPickApp: (InstalledApp) -> Unit,
    onCreateFolder: (String, FolderOpenLayout, FolderPageStyle, List<String>) -> Unit,
    onPickWidget: (HomeItemType, Int, Int) -> Unit,
    onPickPhotoWidget: (String) -> Unit,
    onPickDiyWidget: (DiyWidgetConfig, Int, Int) -> Unit,
    onPickSystemWidget: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    var tab by remember { mutableStateOf(0) } // 0: App, 1: Folder, 2: Widget
    var folderName by remember { mutableStateOf("") }
    var appQuery by remember { mutableStateOf("") }
    var folderAppQuery by remember { mutableStateOf("") }
    var openLayout by remember(defaultFolderLayout) { mutableStateOf(defaultFolderLayout) }
    var pageStyle by remember { mutableStateOf(FolderPageStyle.MINI_GRID) }
    var pickedForFolder by remember { mutableStateOf(setOf<String>()) }
    var diyMode by remember { mutableStateOf(false) }
    var diyConfig by remember { mutableStateOf(DiyWidgetConfig()) }
    var diySpans by remember { mutableStateOf(2 to 2) }
    var photoTarget by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val photoPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            when (photoTarget) {
                "widget" -> onPickPhotoWidget(uri.toString())
                "diy" -> diyConfig = diyConfig.copy(photoUri = uri.toString())
            }
        }
        photoTarget = null
    }
    val filteredApps = remember(allApps, appQuery) {
        if (appQuery.isBlank()) allApps else allApps.filter { it.label.contains(appQuery, ignoreCase = true) }
    }
    val filteredFolderApps = remember(allApps, folderAppQuery) {
        if (folderAppQuery.isBlank()) allApps else allApps.filter { it.label.contains(folderAppQuery, ignoreCase = true) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = mood.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (slot.isDock) "Add to Dock Slot ${slot.col + 1}" else "Add to Home (${slot.row + 1}, ${slot.col + 1})",
                style = MaterialTheme.typography.headlineMedium,
                color = mood.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassChip("App", selected = tab == 0, onClick = { tab = 0 })
                GlassChip("Folder", selected = tab == 1, onClick = { tab = 1 })
                if (!slot.isDock) GlassChip("Widget", selected = tab == 2, onClick = { tab = 2 })
            }

            when (tab) {
                0 -> {
                    StableOutlinedTextField(
                        value = appQuery,
                        onValueChange = { appQuery = it },
                        placeholder = "Search apps...",
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onPickApp(app) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AppIconTile(
                                    app = app,
                                    shapeType = com.example.models.IconShapeType.SQUIRCLE,
                                    packStyle = packStyle,
                                    size = 40.dp,
                                    uniformBacking = uniformBacking,
                                    uniformBgHex = uniformBgHex,
                                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                )
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = mood.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                1 -> {
                    StableOutlinedTextField(
                        value = folderName,
                        onValueChange = { folderName = it },
                        label = "Folder name (e.g., Social)",
                        maxLength = 18,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Open style", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderOpenLayout.entries.forEach { layout ->
                            GlassChip(layout.displayName, selected = openLayout == layout, onClick = { openLayout = layout })
                        }
                    }
                    Text("Icon look on page", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FolderPageStyle.entries) { st ->
                            GlassChip(st.displayName, selected = pageStyle == st, onClick = { pageStyle = st })
                        }
                    }
                    Text("Pick apps (${pickedForFolder.size} selected)", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                    StableOutlinedTextField(
                        value = folderAppQuery,
                        onValueChange = { folderAppQuery = it },
                        placeholder = "Search apps for folder...",
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredFolderApps, key = { it.packageName }) { app ->
                            val sel = app.packageName in pickedForFolder
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (sel) mood.primary.copy(alpha = 0.16f) else Color.Transparent)
                                    .clickable {
                                        pickedForFolder = if (sel) pickedForFolder - app.packageName else pickedForFolder + app.packageName
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AppIconTile(
                                    app = app,
                                    shapeType = com.example.models.IconShapeType.SQUIRCLE,
                                    packStyle = packStyle,
                                    size = 38.dp,
                                    uniformBacking = uniformBacking,
                                    uniformBgHex = uniformBgHex,
                                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                )
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = mood.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (sel) {
                                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = mood.primary)
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { onCreateFolder(folderName.ifBlank { "Folder" }, openLayout, pageStyle, pickedForFolder.toList()) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Create Folder")
                    }
                }

                2 -> {
                    if (diyMode) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(400.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("DIY Widget Builder", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
                                GlassChip("Back", selected = false, onClick = { diyMode = false })
                            }
                            StableOutlinedTextField(
                                value = diyConfig.title,
                                onValueChange = { diyConfig = diyConfig.copy(title = it) },
                                label = "Title",
                                maxLength = 24,
                                modifier = Modifier.fillMaxWidth()
                            )
                            StableOutlinedTextField(
                                value = diyConfig.subtitle,
                                onValueChange = { diyConfig = diyConfig.copy(subtitle = it) },
                                label = "Subtitle",
                                maxLength = 40,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Show clock", color = mood.onSurface)
                                Switch(
                                    checked = diyConfig.showClock,
                                    onCheckedChange = { diyConfig = diyConfig.copy(showClock = it) }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Show title", color = mood.onSurface)
                                Switch(
                                    checked = diyConfig.showTitle,
                                    onCheckedChange = { diyConfig = diyConfig.copy(showTitle = it) }
                                )
                            }
                            Text("Clock font", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ClockFontChoice.entries) { font ->
                                    GlassChip(
                                        label = font.displayName,
                                        selected = diyConfig.clockFont == font,
                                        onClick = { diyConfig = diyConfig.copy(clockFont = font) }
                                    )
                                }
                            }
                            Text(
                                "Text size ${diyConfig.textSizeSp.roundToInt()}sp",
                                style = MaterialTheme.typography.labelLarge,
                                color = mood.onSurfaceMuted
                            )
                            Slider(
                                value = diyConfig.textSizeSp,
                                onValueChange = { diyConfig = diyConfig.copy(textSizeSp = it) },
                                valueRange = 12f..30f
                            )
                            Text(
                                "Corner radius ${diyConfig.cornerDp.roundToInt()}dp",
                                style = MaterialTheme.typography.labelLarge,
                                color = mood.onSurfaceMuted
                            )
                            Slider(
                                value = diyConfig.cornerDp,
                                onValueChange = { diyConfig = diyConfig.copy(cornerDp = it) },
                                valueRange = 0f..44f
                            )
                            Text("Accent", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    0xFF38BDF8, 0xFFE879F9, 0xFF34D399,
                                    0xFFF59E0B, 0xFFFB7185, 0xFF818CF8
                                ).forEach { hex ->
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(hex),
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clickable { diyConfig = diyConfig.copy(accentHex = hex) }
                                    ) {}
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        photoTarget = "diy"
                                        photoPicker.launch(arrayOf("image/*"))
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (diyConfig.photoUri == null) "Add photo" else "Change photo")
                                }
                                if (diyConfig.photoUri != null) {
                                    OutlinedButton(onClick = { diyConfig = diyConfig.copy(photoUri = null) }) {
                                        Text("Remove")
                                    }
                                }
                            }
                            Text("Widget size", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(2 to 1, 2 to 2, 4 to 2).forEach { spans ->
                                    GlassChip(
                                        label = "${spans.first}x${spans.second}",
                                        selected = diySpans == spans,
                                        onClick = { diySpans = spans }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    onPickDiyWidget(
                                        diyConfig.copy(backgroundHex = 0xFF0F172A),
                                        diySpans.first.coerceAtMost(homeCols),
                                        diySpans.second
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) { Text("Create DIY widget") }
                        }
                    } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            WidgetChoiceRow("Custom Clock Widget", "3D depth effect, tilt, behind-subject & handwriting", Icons.Default.Schedule) {
                                onPickWidget(HomeItemType.WIDGET_CLOCK, homeCols, if (clockDepthBehindSubject) 2 else 1)
                            }
                        }
                        item {
                            WidgetChoiceRow("Photo Frame", "Pick any photo from your gallery, resizable and tiltable", Icons.Default.Photo) {
                                photoTarget = "widget"
                                photoPicker.launch(arrayOf("image/*"))
                            }
                        }
                        item {
                            WidgetChoiceRow("DIY Widget", "Build your own: text, live clock, photo and app shortcut", Icons.Default.Build) {
                                diyMode = true
                            }
                        }
                        item {
                            WidgetChoiceRow("Interactive Companion", "Customizable shape, eyes, colors & accessories", Icons.Default.Face) {
                                onPickWidget(HomeItemType.WIDGET_COMPANION, homeCols, 1)
                            }
                        }
                        item {
                            WidgetChoiceRow("Battery Fluid Orb", "Live battery level with tilt-sloshing liquid", Icons.Default.BatteryChargingFull) {
                                onPickWidget(HomeItemType.WIDGET_BATTERY_ORB, homeCols, 1)
                            }
                        }
                        item {
                            WidgetChoiceRow("Focus Timer Ring", "Interactive Pomodoro countdown on your Home", Icons.Default.Timer) {
                                onPickWidget(HomeItemType.WIDGET_FOCUS_TIMER, homeCols, 1)
                            }
                        }
                        item {
                            WidgetChoiceRow("Habit Counter", "Tap + / - daily tracker saved automatically", Icons.Default.CheckCircle) {
                                onPickWidget(HomeItemType.WIDGET_HABIT_COUNTER, homeCols, 1)
                            }
                        }
                        item {
                            WidgetChoiceRow("Smart Suggested Apps", "Learns your top apps by hour", Icons.Default.Widgets) {
                                onPickWidget(HomeItemType.WIDGET_SUGGESTED, homeCols, 1)
                            }
                        }
                        item {
                            WidgetChoiceRow("Honor Split Pairs Bar", "One-tap adjacent multitasking", Icons.Default.Splitscreen) {
                                onPickWidget(HomeItemType.WIDGET_SPLIT_PAIRS, homeCols, 1)
                            }
                        }
                        item {
                            WidgetChoiceRow("Android System Widget", "Add any real installed app widget via AppWidgetHost", Icons.Default.Android) {
                                onPickSystemWidget()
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
private fun WidgetChoiceRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = mood.surfaceElevated,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = mood.primary, modifier = Modifier.size(22.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
            }
        }
    }
}
