package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dock
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.DrawerDensity
import com.example.models.DrawerLayoutMode
import com.example.models.DrawerScrollOrientation
import com.example.models.IconPackStyle
import com.example.models.IconShapeType
import com.example.models.InstalledApp
import com.example.ui.PrismLockViewModel
import com.example.ui.components.AppIconTile
import com.example.ui.components.GlassChip
import com.example.ui.theme.LocalMoodTheme
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.ceil

private enum class DrawerFilter(val label: String) {
    ALL("All Apps"),
    SMART("Smart Picks"),
    HIDDEN("Hidden")
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerScreen(
    viewModel: PrismLockViewModel,
    onCreateAiIconForApp: (InstalledApp) -> Unit,
    onCloseDrawer: (() -> Unit)? = null,
    onPlaceOnHome: ((InstalledApp) -> Unit)? = null,
    onPlaceOnDock: ((InstalledApp) -> Unit)? = null,
) {
    val mood = LocalMoodTheme.current
    val context = LocalContext.current
    val allApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val suggested by viewModel.suggestedApps.collectAsStateWithLifecycle()
    val drawerConfig by viewModel.drawerConfig.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(DrawerFilter.ALL) }
    var showGridControls by remember { mutableStateOf(false) }
    var selectedAppForSheet by remember { mutableStateOf<InstalledApp?>(null) }

    val filteredApps by remember(allApps, suggested, query, activeFilter) {
        derivedStateOf {
            val base = when (activeFilter) {
                DrawerFilter.ALL -> allApps.filter { !it.isHidden }
                DrawerFilter.SMART -> suggested
                DrawerFilter.HIDDEN -> allApps.filter { it.isHidden }
            }
            if (query.isBlank()) base
            else base.filter { it.label.contains(query, ignoreCase = true) }
        }
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mood.background.copy(alpha = 0.96f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .padding(top = statusPadding + 10.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onCloseDrawer != null) {
                    IconButton(onClick = onCloseDrawer, modifier = Modifier.testTag("drawer_close_button")) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Close drawer", tint = mood.onSurface)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("App Drawer", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text(
                        "${drawerConfig.scrollOrientation.displayName} · ${drawerConfig.columns} cols · ${drawerConfig.iconShape.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = mood.onSurfaceMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (showGridControls) mood.primary else mood.surfaceElevated,
                    modifier = Modifier.testTag("drawer_grid_toggle")
                ) {
                    IconButton(onClick = { showGridControls = !showGridControls }) {
                        Icon(
                            Icons.Default.Tune,
                            contentDescription = "Customize drawer",
                            tint = if (showGridControls) mood.background else mood.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search ${allApps.size} installed apps...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("drawer_search_input")
            )

            Spacer(Modifier.height(10.dp))

            // Quick filters + Horizontal / Vertical switcher right up front!
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DrawerFilter.entries) { filter ->
                    GlassChip(
                        label = filter.label,
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter }
                    )
                }
                items(DrawerScrollOrientation.entries) { orient ->
                    GlassChip(
                        label = orient.displayName,
                        selected = drawerConfig.scrollOrientation == orient,
                        onClick = { viewModel.updateDrawerConfig { it.copy(scrollOrientation = orient) } },
                        modifier = Modifier.testTag("drawer_orient_${orient.name.lowercase()}")
                    )
                }
            }

            AnimatedVisibility(visible = showGridControls) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = mood.surface,
                    border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.12f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Drawer Layout Studio", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Columns", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted, modifier = Modifier.width(68.dp))
                            listOf(3, 4, 5, 6).forEach { cols ->
                                GlassChip(
                                    label = "$cols",
                                    selected = drawerConfig.columns == cols,
                                    onClick = { viewModel.updateDrawerConfig { it.copy(columns = cols) } }
                                )
                            }
                        }

                        if (drawerConfig.scrollOrientation == DrawerScrollOrientation.HORIZONTAL) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Rows", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted, modifier = Modifier.width(68.dp))
                                listOf(4, 5, 6, 7).forEach { r ->
                                    GlassChip(
                                        label = "$r",
                                        selected = drawerConfig.rows == r,
                                        onClick = { viewModel.updateDrawerConfig { it.copy(rows = r) } }
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Spacing", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted, modifier = Modifier.width(68.dp))
                            DrawerDensity.entries.forEach { d ->
                                GlassChip(
                                    label = d.displayName,
                                    selected = drawerConfig.density == d,
                                    onClick = { viewModel.updateDrawerConfig { it.copy(density = d) } }
                                )
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IconShapeType.entries) { shape ->
                                GlassChip(
                                    label = shape.displayName,
                                    selected = drawerConfig.iconShape == shape,
                                    onClick = { viewModel.updateDrawerConfig { it.copy(iconShape = shape) } }
                                )
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IconPackStyle.entries) { pack ->
                                GlassChip(
                                    label = pack.displayName,
                                    selected = drawerConfig.iconPackStyle == pack,
                                    onClick = { viewModel.updateDrawerConfig { it.copy(iconPackStyle = pack) } }
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Icon Size (${drawerConfig.iconSizeDp.toInt()}dp)", style = MaterialTheme.typography.labelMedium, color = mood.onSurfaceMuted)
                            Spacer(Modifier.width(12.dp))
                            Slider(
                                value = drawerConfig.iconSizeDp,
                                onValueChange = { sz -> viewModel.updateDrawerConfig { it.copy(iconSizeDp = sz) } },
                                valueRange = 38f..68f,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Show app labels", style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
                            Switch(
                                checked = drawerConfig.showLabels,
                                onCheckedChange = { show -> viewModel.updateDrawerConfig { it.copy(showLabels = show) } }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Pinned favorites row", style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
                            Switch(
                                checked = drawerConfig.showFavoritesRow,
                                onCheckedChange = { show -> viewModel.updateDrawerConfig { it.copy(showFavoritesRow = show) } }
                            )
                        }
                    }
                }
            }

            if (drawerConfig.showFavoritesRow && query.isBlank() && activeFilter == DrawerFilter.ALL && suggested.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = mood.surface.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)),
                    modifier = Modifier.fillMaxWidth().testTag("drawer_favorites_row")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text("Favorites", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            suggested.take(5).forEach { app ->
                                DrawerAppCell(
                                    app = app,
                                    drawerConfig = drawerConfig.copy(iconSizeDp = drawerConfig.iconSizeDp.coerceAtMost(46f)),
                                    viewModel = viewModel,
                                    onClick = { viewModel.launchAppWithLockCheck(context, app) },
                                    onLongClick = { selectedAppForSheet = app }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (filteredApps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(bottom = 110.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (activeFilter == DrawerFilter.HIDDEN) "No hidden apps" else "No matching apps",
                            style = MaterialTheme.typography.titleMedium,
                            color = mood.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Long-press any app to place it on Home, Dock, split view, or craft an AI icon.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = mood.onSurfaceMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (drawerConfig.layoutMode == DrawerLayoutMode.CAROUSEL) {
                DrawerCarousel(
                    apps = filteredApps,
                    drawerConfig = drawerConfig,
                    viewModel = viewModel,
                    onOpen = { viewModel.launchAppWithLockCheck(context, it) },
                    onLongClick = { selectedAppForSheet = it },
                    bottomPadding = navPadding + if (onCloseDrawer != null) 24.dp else 96.dp
                )
            } else if (drawerConfig.layoutMode == DrawerLayoutMode.LIST) {
                DrawerAlphabetList(
                    apps = filteredApps,
                    drawerConfig = drawerConfig,
                    viewModel = viewModel,
                    onOpen = { viewModel.launchAppWithLockCheck(context, it) },
                    onLongClick = { selectedAppForSheet = it },
                    bottomPadding = navPadding + if (onCloseDrawer != null) 28.dp else 104.dp
                )
            } else if (drawerConfig.scrollOrientation == DrawerScrollOrientation.HORIZONTAL) {
                val perPage = (drawerConfig.columns * drawerConfig.rows).coerceAtLeast(12)
                val pageCount = ceil(filteredApps.size.toDouble() / perPage).toInt().coerceAtLeast(1)
                val pagerState = rememberPagerState(pageCount = { pageCount })

                LaunchedEffect(pageCount) {
                    if (pagerState.currentPage >= pageCount) {
                        pagerState.scrollToPage((pageCount - 1).coerceAtLeast(0))
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f).fillMaxWidth().testTag("drawer_horizontal_pager")
                    ) { page ->
                        val start = page * perPage
                        val pageApps = filteredApps.subList(start, minOf(start + perPage, filteredApps.size))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(drawerConfig.columns),
                            contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(drawerConfig.density.verticalSpacingDp.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(pageApps, key = { it.packageName }) { app ->
                                DrawerAppCell(
                                    app = app,
                                    drawerConfig = drawerConfig,
                                    viewModel = viewModel,
                                    onClick = { viewModel.launchAppWithLockCheck(context, app) },
                                    onLongClick = { selectedAppForSheet = app }
                                )
                            }
                        }
                    }

                    // Page indicator dots
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = navPadding + if (onCloseDrawer != null) 20.dp else 92.dp, top = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pageCount) { idx ->
                            val active = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(width = if (active) 20.dp else 7.dp, height = 7.dp)
                                    .clip(CircleShape)
                                    .background(if (active) mood.primary else mood.onSurfaceMuted.copy(alpha = 0.35f))
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(drawerConfig.columns),
                    contentPadding = PaddingValues(top = 6.dp, bottom = navPadding + if (onCloseDrawer != null) 28.dp else 104.dp),
                    verticalArrangement = Arrangement.spacedBy(drawerConfig.density.verticalSpacingDp.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize().testTag("drawer_apps_grid")
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        DrawerAppCell(
                            app = app,
                            drawerConfig = drawerConfig,
                            viewModel = viewModel,
                            onClick = { viewModel.launchAppWithLockCheck(context, app) },
                            onLongClick = { selectedAppForSheet = app }
                        )
                    }
                }
            }
        }
    }

    selectedAppForSheet?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { selectedAppForSheet = null },
            containerColor = mood.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconTile(
                        app = app,
                        shapeType = drawerConfig.iconShape,
                        packStyle = drawerConfig.iconPackStyle,
                        size = 48.dp,
                        uniformBacking = drawerConfig.uniformIconBacking,
                        uniformBgHex = drawerConfig.uniformIconBgHex,
                        loadSystemIcon = { viewModel.loadAppIcon(it) },
                        loadCustomFile = { viewModel.loadCustomIconFile(it) }
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(app.label, style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
                        Text("${app.launchCount} launches tracked", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (onPlaceOnHome != null) {
                    SheetActionRow(Icons.Default.AddToHomeScreen, "Add to Home Page") {
                        onPlaceOnHome(app)
                        selectedAppForSheet = null
                    }
                }
                if (onPlaceOnDock != null) {
                    SheetActionRow(Icons.Default.Dock, "Pin to Bottom Dock") {
                        onPlaceOnDock(app)
                        selectedAppForSheet = null
                    }
                }
                SheetActionRow(Icons.Default.Splitscreen, "Launch in Split-Screen (Honor)") {
                    viewModel.launchAppAdjacent(app)
                    selectedAppForSheet = null
                }
                SheetActionRow(Icons.Default.AutoAwesome, "Create AI Icon for ${app.label}") {
                    selectedAppForSheet = null
                    onCreateAiIconForApp(app)
                }
                SheetActionRow(
                    if (app.isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                    if (app.isLocked) "Unlock App (Remove Biometric)" else "Lock App with Biometric / PIN"
                ) {
                    viewModel.toggleLockApp(app.packageName)
                    selectedAppForSheet = null
                }
                SheetActionRow(
                    if (app.isHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    if (app.isHidden) "Unhide from Drawer" else "Hide from Drawer"
                ) {
                    viewModel.toggleHideApp(app.packageName)
                    selectedAppForSheet = null
                }
                SheetActionRow(Icons.Default.Info, "Android App Info") {
                    viewModel.appsRepo.openAppInfo(app.packageName)
                    selectedAppForSheet = null
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppCell(
    app: InstalledApp,
    drawerConfig: com.example.models.DrawerConfig,
    viewModel: PrismLockViewModel,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            AppIconTile(
                app = app,
                shapeType = drawerConfig.iconShape,
                packStyle = drawerConfig.iconPackStyle,
                size = drawerConfig.iconSizeDp.dp,
                uniformBacking = drawerConfig.uniformIconBacking,
                uniformBgHex = drawerConfig.uniformIconBgHex,
                loadSystemIcon = { viewModel.loadAppIcon(it) },
                loadCustomFile = { viewModel.loadCustomIconFile(it) }
            )
            if (app.isLocked) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.size(10.dp))
                }
            }
        }
        if (drawerConfig.showLabels) {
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
private fun SheetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = mood.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerCarousel(
    apps: List<InstalledApp>,
    drawerConfig: com.example.models.DrawerConfig,
    viewModel: PrismLockViewModel,
    onOpen: (InstalledApp) -> Unit,
    onLongClick: (InstalledApp) -> Unit,
    bottomPadding: Dp,
) {
    val mood = LocalMoodTheme.current
    val pagerState = rememberPagerState(pageCount = { apps.size })

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 44.dp, vertical = 12.dp),
            pageSpacing = 6.dp,
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("drawer_carousel_pager")
        ) { page ->
            val app = apps.getOrNull(page) ?: return@HorizontalPager
            val offset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val scale = 1f - (offset * 0.14f).coerceIn(0f, 0.24f)
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, mood.primary.copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - (offset * 0.30f).coerceIn(0f, 0.45f)
                    }
                    .combinedClickable(
                        onClick = { onOpen(app) },
                        onLongClick = { onLongClick(app) }
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    mood.primary.copy(alpha = 0.22f),
                                    mood.surface.copy(alpha = 0.94f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AppIconTile(
                            app = app,
                            shapeType = drawerConfig.iconShape,
                            packStyle = drawerConfig.iconPackStyle,
                            size = 104.dp,
                            uniformBacking = drawerConfig.uniformIconBacking,
                            uniformBgHex = drawerConfig.uniformIconBgHex,
                            loadSystemIcon = { viewModel.loadAppIcon(it) },
                            loadCustomFile = { viewModel.loadCustomIconFile(it) }
                        )
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleLarge,
                            color = mood.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap to open · hold for options",
                            style = MaterialTheme.typography.labelSmall,
                            color = mood.onSurfaceMuted
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = bottomPadding, top = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${pagerState.currentPage + 1} / ${apps.size}",
                style = MaterialTheme.typography.labelSmall,
                color = mood.onSurfaceMuted
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAlphabetList(
    apps: List<InstalledApp>,
    drawerConfig: com.example.models.DrawerConfig,
    viewModel: PrismLockViewModel,
    onOpen: (InstalledApp) -> Unit,
    onLongClick: (InstalledApp) -> Unit,
    bottomPadding: Dp,
) {
    val mood = LocalMoodTheme.current
    val sorted = remember(apps) { apps.sortedBy { it.label.lowercase() } }
    val sections = remember(sorted) {
        sorted.groupBy { app -> app.label.firstOrNull()?.uppercaseChar() ?: '#' }
    }
    val letters = remember(sections) { sections.keys.sorted() }
    val startIndices = remember(sections) {
        var index = 0
        letters.associateWith { letter ->
            val start = index
            index += 1 + (sections[letter]?.size ?: 0)
            start
        }
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 6.dp, bottom = bottomPadding, end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxSize().testTag("drawer_apps_list")
        ) {
            letters.forEach { letter ->
                item(key = "header_$letter") {
                    Text(
                        text = letter.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = mood.primary,
                        modifier = Modifier.padding(start = 8.dp, top = 10.dp, bottom = 2.dp)
                    )
                }
                items(sections[letter].orEmpty(), key = { it.packageName }) { app ->
                    DrawerListRow(
                        app = app,
                        drawerConfig = drawerConfig,
                        viewModel = viewModel,
                        onClick = { onOpen(app) },
                        onLongClick = { onLongClick(app) }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(20.dp)
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            letters.forEach { letter ->
                Text(
                    text = letter.toString(),
                    fontSize = 9.sp,
                    color = mood.onSurfaceMuted,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            scope.launch {
                                listState.scrollToItem(startIndices[letter] ?: 0)
                            }
                        }
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerListRow(
    app: InstalledApp,
    drawerConfig: com.example.models.DrawerConfig,
    viewModel: PrismLockViewModel,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .background(mood.surface.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconTile(
            app = app,
            shapeType = drawerConfig.iconShape,
            packStyle = drawerConfig.iconPackStyle,
            size = 40.dp,
            uniformBacking = drawerConfig.uniformIconBacking,
            uniformBgHex = drawerConfig.uniformIconBgHex,
            loadSystemIcon = { viewModel.loadAppIcon(it) },
            loadCustomFile = { viewModel.loadCustomIconFile(it) }
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge,
                color = mood.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.labelSmall,
                color = mood.onSurfaceMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (app.isLocked) {
            Icon(
                Icons.Default.Lock,
                contentDescription = "Locked",
                tint = mood.primary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
