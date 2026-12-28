package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.models.InstalledApp
import com.example.models.MoodTheme
import com.example.models.SplitAppPair
import com.example.models.WallpaperPreset
import com.example.ui.PrismLockViewModel
import com.example.ui.SmartInsightUiState
import com.example.ui.components.AppIconTile
import com.example.ui.components.CustomizableWidgetCard
import com.example.ui.components.InteractiveCompanionWidget
import com.example.ui.components.SectionHeader
import com.example.ui.components.StyledClockDisplay
import com.example.ui.theme.LocalMoodTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeLauncherScreen(
    viewModel: PrismLockViewModel,
    onOpenDrawer: () -> Unit,
    onOpenClockCreator: () -> Unit,
    onOpenWidgetCustomizer: () -> Unit,
    onOpenCompanionStudio: () -> Unit,
    onOpenMoodThemes: () -> Unit,
    onOpenAiIcons: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val clockConfig by viewModel.clockConfig.collectAsStateWithLifecycle()
    val widgetBgConfig by viewModel.widgetBgConfig.collectAsStateWithLifecycle()
    val drawerConfig by viewModel.drawerConfig.collectAsStateWithLifecycle()
    val companionConfig by viewModel.companionConfig.collectAsStateWithLifecycle()
    val lockConfig by viewModel.lockScreenConfig.collectAsStateWithLifecycle()
    val glyphs by viewModel.handwritingGlyphs.collectAsStateWithLifecycle()
    val suggestedApps by viewModel.suggestedApps.collectAsStateWithLifecycle()
    val allApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val splitPairs by viewModel.splitPairs.collectAsStateWithLifecycle()
    val tilt by viewModel.tiltState.collectAsStateWithLifecycle()
    val totalLaunches by viewModel.totalLaunches.collectAsStateWithLifecycle()
    val insightState by viewModel.smartInsightState.collectAsStateWithLifecycle()

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showCreatePairSheet by remember { mutableStateOf(false) }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val wallpaperRes = when (lockConfig.wallpaperPreset) {
        WallpaperPreset.MONSTERA_CRYSTAL -> R.drawable.img_wallpaper_botanical
        WallpaperPreset.NEBULA_ASTRONAUT -> R.drawable.img_wallpaper_astronaut
        else -> R.drawable.img_wallpaper_prism
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(wallpaperRes) else null

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle parallax live wallpaper canvas behind home widgets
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
                    scaleX = 1.08f
                    scaleY = 1.08f
                    translationX = -tilt.tiltX * 14.dp.toPx()
                    translationY = -tilt.tiltY * 14.dp.toPx()
                }
                .alpha(if (mood.isDark) 0.28f else 0.14f)
        )

        // Atmospheric mood tint overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            mood.background.copy(alpha = 0.72f),
                            mood.background.copy(alpha = 0.88f),
                            mood.background.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                top = statusPadding + 12.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "PrismLock",
                                style = MaterialTheme.typography.headlineMedium,
                                color = mood.onSurface
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = mood.primary.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .clickable { onOpenMoodThemes() }
                                    .testTag("home_mood_pill")
                            ) {
                                Text(
                                    text = mood.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mood.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = if (viewModel.appsRepo.isHonorDevice()) "Honor Magic Ready · $totalLaunches launches learned"
                            else "${allApps.size} apps · $totalLaunches smart launches",
                            style = MaterialTheme.typography.bodyMedium,
                            color = mood.onSurfaceMuted
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Launcher settings", tint = mood.onSurface)
                    }
                }
            }

            // Custom Styled Clock Widget (Pinned to Home)
            item {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier
                        .clickable { onOpenClockCreator() }
                        .testTag("home_clock_widget")
                ) {
                    StyledClockDisplay(
                        config = clockConfig,
                        handwritingGlyphs = glyphs,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Customize clock",
                        tint = mood.onSurfaceMuted.copy(alpha = 0.6f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .size(16.dp)
                    )
                }
            }

            // Tilt-Reactive Interactive Companion Widget
            item {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier.testTag("home_companion_widget")
                ) {
                    InteractiveCompanionWidget(
                        config = companionConfig,
                        tilt = tilt,
                        compact = true
                    )
                    IconButton(
                        onClick = onOpenCompanionStudio,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag("companion_edit_button")
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Customize companion",
                            tint = mood.onSurfaceMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Smart Suggested Apps Widget
            item {
                CustomizableWidgetCard(
                    config = widgetBgConfig,
                    modifier = Modifier.testTag("home_suggested_widget")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader(
                            title = "Smart Suggested",
                            subtitle = if (totalLaunches == 0) "Adapts as you launch apps" else "Ranked for this time of day",
                            trailing = {
                                Row {
                                    IconButton(
                                        onClick = { viewModel.requestSmartInsight() },
                                        modifier = Modifier.testTag("smart_ai_insight_button")
                                    ) {
                                        Icon(
                                            Icons.Default.AutoAwesome,
                                            contentDescription = "Get AI widget suggestion",
                                            tint = mood.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = onOpenWidgetCustomizer,
                                        modifier = Modifier.testTag("widget_bg_edit_button")
                                    ) {
                                        Icon(
                                            Icons.Default.Brush,
                                            contentDescription = "Customize widget background",
                                            tint = mood.onSurfaceMuted
                                        )
                                    }
                                }
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        if (suggestedApps.isEmpty()) {
                            Text(
                                text = "Scanning installed apps...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = mood.onSurfaceMuted
                            )
                        } else {
                            val topRow = suggestedApps.take(4)
                            val secondRow = suggestedApps.drop(4).take(4)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                topRow.forEach { app ->
                                    SuggestedAppSlot(
                                        app = app,
                                        shapeType = drawerConfig.iconShape,
                                        packStyle = drawerConfig.iconPackStyle,
                                        showLabel = drawerConfig.showLabels,
                                        viewModel = viewModel
                                    )
                                }
                            }
                            if (secondRow.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    secondRow.forEach { app ->
                                        SuggestedAppSlot(
                                            app = app,
                                            shapeType = drawerConfig.iconShape,
                                            packStyle = drawerConfig.iconPackStyle,
                                            showLabel = drawerConfig.showLabels,
                                            viewModel = viewModel
                                        )
                                    }
                                    repeat(4 - secondRow.size) { Spacer(Modifier.width(64.dp)) }
                                }
                            }
                        }

                        // Real Firebase AI Logic Smart Suggestion Card
                        AnimatedVisibility(visible = insightState !is SmartInsightUiState.Idle) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp),
                                shape = RoundedCornerShape(18.dp),
                                color = mood.primary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, mood.primary.copy(alpha = 0.30f))
                            ) {
                                when (val st = insightState) {
                                    is SmartInsightUiState.Loading -> {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = mood.primary)
                                            Text("Analyzing your rhythm...", style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
                                        }
                                    }
                                    is SmartInsightUiState.Success -> {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(st.insight.headline, style = MaterialTheme.typography.labelLarge, color = mood.primary)
                                            Spacer(Modifier.height(4.dp))
                                            Text(st.insight.suggestedWidget, style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
                                            Spacer(Modifier.height(4.dp))
                                            Text(st.insight.tip, style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                                            Spacer(Modifier.height(8.dp))
                                            val matchedMood = runCatching { MoodTheme.valueOf(st.insight.recommendedMood) }.getOrNull()
                                            if (matchedMood != null && matchedMood != mood) {
                                                TextButton(
                                                    onClick = { viewModel.applyRecommendedMood(st.insight.recommendedMood) },
                                                    contentPadding = PaddingValues(0.dp)
                                                ) {
                                                    Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Switch mood to ${matchedMood.displayName}")
                                                }
                                            }
                                        }
                                    }
                                    is SmartInsightUiState.Error -> {
                                        Text(
                                            text = st.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                    SmartInsightUiState.Idle -> Unit
                                }
                            }
                        }
                    }
                }
            }

            // Honor Multitasking Split-Screen Pairs Dock
            if (drawerConfig.honorEdgeDockEnabled) {
                item {
                    CustomizableWidgetCard(
                        config = widgetBgConfig,
                        modifier = Modifier.testTag("honor_multitask_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SectionHeader(
                                title = "Multitask Split Pairs",
                                subtitle = "One-tap adjacent launch for Honor MagicOS",
                                trailing = {
                                    IconButton(
                                        onClick = { showCreatePairSheet = true },
                                        modifier = Modifier.testTag("add_split_pair_button")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Create split pair", tint = mood.primary)
                                    }
                                }
                            )
                            Spacer(Modifier.height(10.dp))
                            if (splitPairs.isEmpty()) {
                                OutlinedButton(
                                    onClick = { showCreatePairSheet = true },
                                    modifier = Modifier.fillMaxWidth().testTag("empty_split_pair_cta"),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Default.Splitscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Create your first split-screen app pair")
                                }
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(splitPairs, key = { it.id }) { pair ->
                                        SplitPairPill(
                                            pair = pair,
                                            allApps = allApps,
                                            viewModel = viewModel,
                                            onLaunch = { viewModel.launchSplitPair(pair) },
                                            onDelete = { viewModel.deleteSplitPair(pair.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Studio Action Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "App Drawer",
                        subtitle = "${drawerConfig.columns}-col grid",
                        icon = Icons.Default.GridView,
                        onClick = onOpenDrawer,
                        modifier = Modifier.weight(1f).testTag("quick_drawer_tile")
                    )
                    QuickActionTile(
                        title = "AI Icons",
                        subtitle = "Create icon",
                        icon = Icons.Default.AutoAwesome,
                        onClick = onOpenAiIcons,
                        modifier = Modifier.weight(1f).testTag("quick_ai_icons_tile")
                    )
                    QuickActionTile(
                        title = "Moods",
                        subtitle = "Daily theme",
                        icon = Icons.Default.Palette,
                        onClick = onOpenMoodThemes,
                        modifier = Modifier.weight(1f).testTag("quick_mood_tile")
                    )
                }
            }
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            containerColor = mood.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Launcher & Honor Setup", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                val isDefault = remember { viewModel.appsRepo.isDefaultHomeLauncher() }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = mood.surfaceElevated
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = mood.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isDefault) "PrismLock is Default Home" else "Set as Default Launcher",
                                style = MaterialTheme.typography.titleMedium,
                                color = mood.onSurface
                            )
                            Text(
                                text = "Use Home button & Honor gestures seamlessly",
                                style = MaterialTheme.typography.bodyMedium,
                                color = mood.onSurfaceMuted
                            )
                        }
                        Button(
                            onClick = { viewModel.appsRepo.openDefaultHomeSettings() },
                            colors = ButtonDefaults.buttonColors(containerColor = mood.primary)
                        ) {
                            Text(if (isDefault) "Manage" else "Set")
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Honor Multitask Dock", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        Text("Show quick split-screen pairs on Home", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                    }
                    Switch(
                        checked = drawerConfig.honorEdgeDockEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.updateDrawerConfig { it.copy(honorEdgeDockEnabled = enabled) }
                        }
                    )
                }
                OutlinedButton(
                    onClick = {
                        viewModel.clearUsageHistory()
                        showSettingsSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Reset Smart Usage Habits")
                }
            }
        }
    }

    if (showCreatePairSheet) {
        CreateSplitPairSheet(
            apps = allApps,
            onDismiss = { showCreatePairSheet = false },
            onSave = { title, first, second ->
                viewModel.createSplitPair(title, first, second)
                showCreatePairSheet = false
            }
        )
    }
}

@Composable
private fun SuggestedAppSlot(
    app: InstalledApp,
    shapeType: com.example.models.IconShapeType,
    packStyle: com.example.models.IconPackStyle,
    showLabel: Boolean,
    viewModel: PrismLockViewModel,
) {
    val mood = LocalMoodTheme.current
    Column(
        modifier = Modifier
            .width(68.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { viewModel.launchApp(app) }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconTile(
            app = app,
            shapeType = shapeType,
            packStyle = packStyle,
            size = 52.dp,
            loadSystemIcon = { viewModel.loadAppIcon(it) },
            loadCustomFile = { viewModel.loadCustomIconFile(it) }
        )
        if (showLabel) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodySmall,
                color = mood.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SplitPairPill(
    pair: SplitAppPair,
    allApps: List<InstalledApp>,
    viewModel: PrismLockViewModel,
    onLaunch: () -> Unit,
    onDelete: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val first = allApps.firstOrNull { it.packageName == pair.firstPackage }
    val second = allApps.firstOrNull { it.packageName == pair.secondPackage }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = mood.surfaceElevated.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.12f)),
        modifier = Modifier.clickable(onClick = onLaunch)
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (first != null) {
                AppIconTile(
                    app = first,
                    shapeType = com.example.models.IconShapeType.CIRCLE,
                    packStyle = com.example.models.IconPackStyle.ORIGINAL,
                    size = 30.dp,
                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                )
            }
            if (second != null) {
                AppIconTile(
                    app = second,
                    shapeType = com.example.models.IconShapeType.CIRCLE,
                    packStyle = com.example.models.IconPackStyle.ORIGINAL,
                    size = 30.dp,
                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                )
            }
            Column(modifier = Modifier.widthIn(max = 110.dp)) {
                Text(pair.title, style = MaterialTheme.typography.labelLarge, color = mood.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Split launch", style = MaterialTheme.typography.labelSmall, color = mood.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, contentDescription = "Remove pair", tint = mood.onSurfaceMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mood = LocalMoodTheme.current
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = mood.surface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(mood.primary.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = mood.primary, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = mood.onSurface, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = mood.onSurfaceMuted, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateSplitPairSheet(
    apps: List<InstalledApp>,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    val mood = LocalMoodTheme.current
    var title by remember { mutableStateOf("") }
    var firstApp by remember { mutableStateOf(apps.firstOrNull()) }
    var secondApp by remember { mutableStateOf(apps.getOrNull(1)) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = mood.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("New Split-Screen Pair", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Pair name (e.g., Notes + Browser)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("First app", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(apps.take(24), key = { "a_${it.packageName}" }) { app ->
                    com.example.ui.components.GlassChip(
                        label = app.label,
                        selected = firstApp?.packageName == app.packageName,
                        onClick = { firstApp = app }
                    )
                }
            }
            Text("Second app", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(apps.take(24), key = { "b_${it.packageName}" }) { app ->
                    com.example.ui.components.GlassChip(
                        label = app.label,
                        selected = secondApp?.packageName == app.packageName,
                        onClick = { secondApp = app }
                    )
                }
            }
            Button(
                onClick = {
                    val f = firstApp
                    val s = secondApp
                    if (f != null && s != null) {
                        val finalTitle = title.ifBlank { "${f.label.take(8)} + ${s.label.take(8)}" }
                        onSave(finalTitle, f.packageName, s.packageName)
                    }
                },
                enabled = firstApp != null && secondApp != null && firstApp?.packageName != secondApp?.packageName,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Split Pair")
            }
        }
    }
}
