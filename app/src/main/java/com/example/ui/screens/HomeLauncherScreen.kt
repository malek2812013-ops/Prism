package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HonorCompatHelper
import com.example.models.DockStyle
import com.example.models.EdgeHandleSide
import com.example.models.FolderOpenLayout
import com.example.models.FolderPageStyle
import com.example.models.HomeGestureAction
import com.example.models.HomeItemType
import com.example.models.HomeSlotItem
import com.example.models.IconPackStyle
import com.example.models.InstalledApp
import com.example.models.InteractiveWidgetsConfig
import com.example.models.LauncherFolder
import com.example.models.MoodTheme
import com.example.models.WallpaperPreset
import com.example.ui.PrismLockViewModel
import com.example.ui.components.AppIconTile
import com.example.ui.components.BatteryOrbWidget
import com.example.ui.components.CustomizableWidgetCard
import com.example.ui.components.FocusTimerWidget
import com.example.ui.components.FolderCustomizerSheet
import com.example.ui.components.FolderOverlay
import com.example.ui.components.FolderPageIcon
import com.example.ui.components.GlassChip
import com.example.ui.components.HabitCounterWidget
import com.example.ui.components.InteractiveCompanionWidget
import com.example.ui.components.StableOutlinedTextField
import com.example.ui.components.StyledClockDisplay
import com.example.ui.theme.LocalMoodTheme

private const val HOME_ROWS = 6
private const val HOME_COLS = 4

private data class SlotTarget(val row: Int, val col: Int, val isDock: Boolean)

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
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val mood = LocalMoodTheme.current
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

    var editMode by remember { mutableStateOf(false) }
    var targetSlotToAdd by remember { mutableStateOf<SlotTarget?>(null) }
    var openFolder by remember { mutableStateOf<LauncherFolder?>(null) }
    var editingFolder by remember { mutableStateOf<LauncherFolder?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }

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
                        translationX = -tilt.tiltX * 12.dp.toPx()
                        translationY = -tilt.tiltY * 12.dp.toPx()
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

            // EMPTY-BY-DEFAULT CUSTOMIZABLE 2D HOME PAGE GRID (supports resizable widgets across cols AND rows!)
            val pageItems = remember(homeItems) { homeItems.filter { !it.isDock } }
            val occupiedCells = remember(pageItems, homeRows, homeCols) {
                buildSet {
                    pageItems.forEach { item ->
                        for (r in item.row until (item.row + item.spanRows).coerceAtMost(homeRows)) {
                            for (c in item.col until (item.col + item.spanCols).coerceAtMost(homeCols)) {
                                add(r to c)
                            }
                        }
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("home_6x4_grid")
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
                                                .clickable { targetSlotToAdd = SlotTarget(slotRow, slotCol, isDock = false) }
                                        } else {
                                            Modifier.combinedClickable(
                                                onClick = {},
                                                onDoubleClick = { performGestureAction(homeUp.doubleTapAction) },
                                                onLongClick = { targetSlotToAdd = SlotTarget(slotRow, slotCol, isDock = false) }
                                            )
                                        }
                                    )
                                    .testTag("home_slot_${r}_${c}"),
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

                // Placed items & 2D resizable widgets layer
                pageItems.forEach { placed ->
                    val safeRow = placed.row.coerceIn(0, (homeRows - 1).coerceAtLeast(0))
                    val safeCol = placed.col.coerceIn(0, (homeCols - 1).coerceAtLeast(0))
                    val safeSpanCols = placed.spanCols.coerceIn(1, homeCols - safeCol)
                    val safeSpanRows = placed.spanRows.coerceIn(1, homeRows - safeRow)
                    Box(
                        modifier = Modifier
                            .offset(x = cellW * safeCol, y = cellH * safeRow)
                            .size(width = cellW * safeSpanCols, height = cellH * safeSpanRows)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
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
                            homeRows = homeRows,
                            homeCols = homeCols,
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
                                viewModel.resizeHomeItem(placed, newCols, newRows)
                            },
                            onRemove = {
                                if (placed.itemType == HomeItemType.FOLDER && placed.folderId != null) {
                                    viewModel.deleteFolder(placed.folderId)
                                } else {
                                    viewModel.removeHomeItem(placed.id)
                                }
                            }
                        )
                    }
                }

                // Subtle first-run hint only when page is completely empty & not in edit mode
                androidx.compose.animation.AnimatedVisibility(
                    visible = pageItems.isEmpty() && !editMode,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = "Long-press anywhere to add apps, folders or widgets\nSwipe up for App Drawer",
                        style = MaterialTheme.typography.bodySmall,
                        color = homeInk.copy(alpha = 0.50f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Subtle swipe-up handle chevron
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { onSwipeUpOpenDrawer() }
                    .padding(vertical = 4.dp, horizontal = 24.dp)
                    .testTag("swipe_up_drawer_handle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.KeyboardArrowUp,
                    contentDescription = "Swipe up for App Drawer",
                    tint = homeInk.copy(alpha = 0.65f),
                    modifier = Modifier.size(22.dp)
                )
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
                shape = RoundedCornerShape(30.dp),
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

        // Full-screen animated Folder Overlay (Grid / Ring / Half Ring!)
        openFolder?.let { folder ->
            val fresh = folderMap[folder.id] ?: folder
            FolderOverlay(
                folder = fresh,
                allApps = allApps,
                packStyle = drawerConfig.iconPackStyle,
                viewModel = viewModel,
                onDismiss = { openFolder = null },
                onCustomize = {
                    openFolder = null
                    editingFolder = fresh
                }
            )
        }
    }

    // Add Item to 6x4 Slot or Dock Sheet
    targetSlotToAdd?.let { slot ->
        AddToSlotSheet(
            slot = slot,
            allApps = allApps,
            defaultFolderLayout = homeUp.defaultFolderLayout,
            homeCols = homeCols,
            packStyle = drawerConfig.iconPackStyle,
            clockDepthBehindSubject = clockConfig.depthBehindSubject,
            viewModel = viewModel,
            onDismiss = { targetSlotToAdd = null },
            onPickApp = { app ->
                viewModel.placeAppAt(slot.row, slot.col, slot.isDock, app.packageName)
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
                    appPackages = appsPicked
                )
                targetSlotToAdd = null
            },
            onPickWidget = { type, spanCols, spanRows ->
                viewModel.placeWidgetAt(slot.row, slot.col, type, spanCols, spanRows)
                targetSlotToAdd = null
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
                        onClick = { showSettingsSheet = false; onOpenHonorGuard() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("MagicOS")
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
    HomeItemType.WIDGET_HABIT_COUNTER -> true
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
    onRemove: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        when (item.itemType) {
            HomeItemType.APP -> {
                val app = item.packageName?.let { appMap[it] } ?: return
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .combinedClickable(
                            onClick = { if (!editMode) viewModel.launchApp(app) },
                            onLongClick = onEnterEditMode
                        )
                        .padding(4.dp)
                ) {
                    AppIconTile(
                        app = app,
                        shapeType = drawerConfig.iconShape,
                        packStyle = drawerConfig.iconPackStyle,
                        size = if (isDockItem) 48.dp else 52.dp,
                        loadSystemIcon = { viewModel.loadAppIcon(it) },
                        loadCustomFile = { viewModel.loadCustomIconFile(it) }
                    )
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .combinedClickable(
                            onClick = { onOpenFolder(folder) },
                            onLongClick = onEnterEditMode
                        )
                        .padding(4.dp)
                        .testTag("home_folder_${folder.name}")
                ) {
                    FolderPageIcon(
                        folder = folder,
                        allApps = allApps,
                        packStyle = drawerConfig.iconPackStyle,
                        size = if (isDockItem) 48.dp else 54.dp,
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
                            Box(modifier = Modifier.clickable { viewModel.launchApp(app) }) {
                                AppIconTile(
                                    app = app,
                                    shapeType = drawerConfig.iconShape,
                                    packStyle = drawerConfig.iconPackStyle,
                                    size = 44.dp,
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
                }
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
    clockDepthBehindSubject: Boolean,
    viewModel: PrismLockViewModel,
    onDismiss: () -> Unit,
    onPickApp: (InstalledApp) -> Unit,
    onCreateFolder: (String, FolderOpenLayout, FolderPageStyle, List<String>) -> Unit,
    onPickWidget: (HomeItemType, Int, Int) -> Unit,
) {
    val mood = LocalMoodTheme.current
    var tab by remember { mutableStateOf(0) } // 0: App, 1: Folder, 2: Widget
    var folderName by remember { mutableStateOf("") }
    var appQuery by remember { mutableStateOf("") }
    var folderAppQuery by remember { mutableStateOf("") }
    var openLayout by remember(defaultFolderLayout) { mutableStateOf(defaultFolderLayout) }
    var pageStyle by remember { mutableStateOf(FolderPageStyle.MINI_GRID) }
    var pickedForFolder by remember { mutableStateOf(setOf<String>()) }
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
