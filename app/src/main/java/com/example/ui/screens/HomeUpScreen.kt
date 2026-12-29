package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.ClockFontChoice
import com.example.models.DockStyle
import com.example.models.DrawerLayoutMode
import com.example.models.DrawerScrollOrientation
import com.example.models.EdgeHandleSide
import com.example.models.FolderOpenLayout
import com.example.models.HomeGestureAction
import com.example.models.HomePageAnimation
import com.example.models.HomeParticleEffect
import com.example.models.SearchBarPosition
import com.example.models.SearchEngine
import com.example.ui.PrismLockViewModel
import com.example.ui.components.GlassChip
import com.example.ui.theme.LocalMoodTheme
import kotlin.math.roundToInt

/**
 * Good Lock Home Up + One Hand Operation+ studio for deep launcher customization.
 */
@Composable
fun HomeUpScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val homeUp by viewModel.homeUpConfig.collectAsStateWithLifecycle()
    val drawer by viewModel.drawerConfig.collectAsStateWithLifecycle()

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(mood.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(top = statusPadding + 8.dp, bottom = navPadding + 28.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("home_up_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column {
                    Text("Home Up Studio", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Grid, Dock, Folders, Gestures & One-Hand Edge Handle", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
            }

            // Home Grid & Dock Section
            HomeUpSection("Home Page Grid (${homeUp.homeRows}×${homeUp.homeCols})") {
                Text("Rows (default 6)", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4, 5, 6, 7).forEach { r ->
                        GlassChip("$r", selected = homeUp.homeRows == r, onClick = { viewModel.updateHomeUpConfig { it.copy(homeRows = r) } })
                    }
                }
                Text("Columns (default 4)", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 4, 5, 6).forEach { c ->
                        GlassChip("$c", selected = homeUp.homeCols == c, onClick = { viewModel.updateHomeUpConfig { it.copy(homeCols = c) } })
                    }
                }
                Text("Bottom Dock Slots (${drawer.dockColumns})", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 4, 5).forEach { d ->
                        GlassChip("$d slots", selected = drawer.dockColumns == d, onClick = { viewModel.updateDrawerConfig { it.copy(dockColumns = d) } })
                    }
                }
                Text("Dock Style", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DockStyle.entries) { st ->
                        GlassChip(st.displayName, selected = homeUp.dockStyle == st, onClick = { viewModel.updateHomeUpConfig { it.copy(dockStyle = st) } })
                    }
                }
                Text("Home Pages (${homeUp.homePageCount})", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 3, 4, 5, 6).forEach { p ->
                        GlassChip("$p", selected = homeUp.homePageCount == p, onClick = { viewModel.updateHomeUpConfig { it.copy(homePageCount = p) } })
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Loop Pages (Infinite Scroll)", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                        Text("Wrap smoothly from last page back to page 1", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                    }
                    Switch(
                        checked = homeUp.loopPagesEnabled,
                        onCheckedChange = { on -> viewModel.updateHomeUpConfig { it.copy(loopPagesEnabled = on) } }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sub-Grid Positioning", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                        Text("Nudge icons & widgets between grid cells in Edit Mode", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                    }
                    Switch(
                        checked = homeUp.subGridEnabled,
                        onCheckedChange = { on -> viewModel.updateHomeUpConfig { it.copy(subGridEnabled = on) } }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Home Icon Size", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                    Text("${homeUp.homeIconSizeDp.roundToInt()}dp", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                }
                Slider(
                    value = homeUp.homeIconSizeDp,
                    onValueChange = { v -> viewModel.updateHomeUpConfig { it.copy(homeIconSizeDp = v) } },
                    valueRange = 36f..68f
                )
            }

            // Parallax, Particles & Search Bar
            HomeUpSection("Depth, Particles & Search Bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("3D Parallax Depth", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                    Switch(
                        checked = homeUp.homeParallaxEnabled,
                        onCheckedChange = { on -> viewModel.updateHomeUpConfig { it.copy(homeParallaxEnabled = on) } }
                    )
                }
                if (homeUp.homeParallaxEnabled) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Parallax Strength", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                        Text("${(homeUp.homeParallaxStrength * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                    }
                    Slider(
                        value = homeUp.homeParallaxStrength,
                        onValueChange = { v -> viewModel.updateHomeUpConfig { it.copy(homeParallaxStrength = v) } },
                        valueRange = 0.2f..1.8f
                    )
                }
                Text("Touch & Swipe Particles", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HomeParticleEffect.entries) { fx ->
                        GlassChip(fx.displayName, selected = homeUp.homeParticleEffect == fx, onClick = { viewModel.updateHomeUpConfig { it.copy(homeParticleEffect = fx) } })
                    }
                }
                Text("Search Bar Position", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SearchBarPosition.entries) { pos ->
                        GlassChip(pos.displayName, selected = homeUp.searchBarPosition == pos, onClick = { viewModel.updateHomeUpConfig { it.copy(searchBarPosition = pos) } })
                    }
                }
                Text("Default Search Engine", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SearchEngine.entries) { eng ->
                        GlassChip(eng.displayName, selected = homeUp.searchEngine == eng, onClick = { viewModel.updateHomeUpConfig { it.copy(searchEngine = eng) } })
                    }
                }
                Text("Search Bar Glass Opacity", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${(homeUp.searchBarOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                }
                Slider(
                    value = homeUp.searchBarOpacity,
                    onValueChange = { v -> viewModel.updateHomeUpConfig { it.copy(searchBarOpacity = v) } },
                    valueRange = 0.2f..1f
                )
                Text("Search Bar Corner Radius", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${homeUp.searchBarCornerDp.roundToInt()}dp", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                }
                Slider(
                    value = homeUp.searchBarCornerDp,
                    onValueChange = { v -> viewModel.updateHomeUpConfig { it.copy(searchBarCornerDp = v) } },
                    valueRange = 8f..40f
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Glow while typing", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                    Switch(
                        checked = homeUp.searchBarGlow,
                        onCheckedChange = { on -> viewModel.updateHomeUpConfig { it.copy(searchBarGlow = on) } }
                    )
                }
                Text("Dock Corner Radius", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${homeUp.dockCornerDp.roundToInt()}dp", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                }
                Slider(
                    value = homeUp.dockCornerDp,
                    onValueChange = { v -> viewModel.updateHomeUpConfig { it.copy(dockCornerDp = v) } },
                    valueRange = 12f..44f
                )
            }

            HomeUpSection("Typography & Page Motion") {
                Text("Launcher Font", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ClockFontChoice.entries) { font ->
                        GlassChip(
                            label = font.displayName,
                            selected = homeUp.launcherFont == font,
                            onClick = { viewModel.updateHomeUpConfig { it.copy(launcherFont = font) } }
                        )
                    }
                }
                Text("Home Page Turn Animation", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HomePageAnimation.entries) { anim ->
                        GlassChip(
                            label = anim.displayName,
                            selected = homeUp.pageAnimation == anim,
                            onClick = { viewModel.updateHomeUpConfig { it.copy(pageAnimation = anim) } }
                        )
                    }
                }
            }

            // Drawer & Folder defaults
            HomeUpSection("App Drawer & Folders") {
                Text("Drawer Layout", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerLayoutMode.entries.forEach { mode ->
                        GlassChip(
                            label = mode.displayName,
                            selected = drawer.layoutMode == mode,
                            onClick = { viewModel.updateDrawerConfig { it.copy(layoutMode = mode) } }
                        )
                    }
                }
                Text("Drawer Scroll Mode", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerScrollOrientation.entries.forEach { orient ->
                        GlassChip(
                            label = orient.displayName,
                            selected = drawer.scrollOrientation == orient,
                            onClick = { viewModel.updateDrawerConfig { it.copy(scrollOrientation = orient) } }
                        )
                    }
                }
                Text("Default Folder Opening Style", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FolderOpenLayout.entries.forEach { layout ->
                        GlassChip(
                            label = layout.displayName,
                            selected = homeUp.defaultFolderLayout == layout,
                            onClick = { viewModel.updateHomeUpConfig { it.copy(defaultFolderLayout = layout) } }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show labels on Home page", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                    Switch(
                        checked = drawer.showLabels,
                        onCheckedChange = { v -> viewModel.updateDrawerConfig { it.copy(showLabels = v) } }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show Favorites row in Drawer", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                    Switch(
                        checked = drawer.showFavoritesRow,
                        onCheckedChange = { v -> viewModel.updateDrawerConfig { it.copy(showFavoritesRow = v) } }
                    )
                }
            }

            // Home Gestures
            HomeUpSection("Home Gestures") {
                Text("Swipe Down on Home", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HomeGestureAction.entries) { act ->
                        GlassChip(
                            label = act.displayName,
                            selected = homeUp.swipeDownAction == act,
                            onClick = { viewModel.updateHomeUpConfig { it.copy(swipeDownAction = act) } }
                        )
                    }
                }
                Text("Double Tap Empty Space", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HomeGestureAction.entries) { act ->
                        GlassChip(
                            label = act.displayName,
                            selected = homeUp.doubleTapAction == act,
                            onClick = { viewModel.updateHomeUpConfig { it.copy(doubleTapAction = act) } }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Haptic gesture feedback", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                    Switch(
                        checked = homeUp.hapticFeedback,
                        onCheckedChange = { v -> viewModel.updateHomeUpConfig { it.copy(hapticFeedback = v) } }
                    )
                }
            }

            HomeUpSection("DIY Angles & Floating Companion") {
                Text(
                    "Long-press any app, folder or widget on Home, then tap the tune badge to rotate, scale and tilt it individually.",
                    style = MaterialTheme.typography.bodySmall,
                    color = mood.onSurfaceMuted
                )
                Text("Apply tilt to every item", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Flat" to 0f, "Soft" to -8f, "Deep" to -16f, "Dramatic" to -24f).forEach { (label, tilt) ->
                        OutlinedButton(onClick = {
                            viewModel.applyTransformToAllItems(0f, 1f, tilt, tilt)
                        }) { Text(label) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Fan left" to -6f, "Fan right" to 6f).forEach { (label, angle) ->
                        OutlinedButton(onClick = {
                            viewModel.applyTransformToAllItems(angle, 1f, 0f, 0f)
                        }) { Text(label) }
                    }
                    OutlinedButton(onClick = { viewModel.resetAllItemTransforms() }) { Text("Reset all") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Floating companion", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                        Text("A draggable buddy that lives outside widgets", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                    }
                    Switch(
                        checked = homeUp.floatingCompanionEnabled,
                        onCheckedChange = { on ->
                            viewModel.updateHomeUpConfig { it.copy(floatingCompanionEnabled = on) }
                        }
                    )
                }
                if (homeUp.floatingCompanionEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Size", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                        Text("${homeUp.floatingCompanionSizeDp.roundToInt()}dp", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                    }
                    Slider(
                        value = homeUp.floatingCompanionSizeDp,
                        onValueChange = { v -> viewModel.updateHomeUpConfig { it.copy(floatingCompanionSizeDp = v) } },
                        valueRange = 64f..180f
                    )
                }
            }

            // One Hand Operation+ Edge Handle
            HomeUpSection("One-Hand Edge Handle") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable Quick Edge Handle", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                        Text("Slim pill on the side of your Home screen for instant thumb reach", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                    }
                    Switch(
                        checked = homeUp.edgeHandleEnabled,
                        onCheckedChange = { on -> viewModel.updateHomeUpConfig { it.copy(edgeHandleEnabled = on) } }
                    )
                }
                if (homeUp.edgeHandleEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EdgeHandleSide.entries.forEach { side ->
                            GlassChip(
                                label = side.displayName,
                                selected = homeUp.edgeHandleSide == side,
                                onClick = { viewModel.updateHomeUpConfig { it.copy(edgeHandleSide = side) } }
                            )
                        }
                    }
                    Text("Edge Handle Action", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HomeGestureAction.entries.filter { it != HomeGestureAction.NONE }) { act ->
                            GlassChip(
                                label = act.displayName,
                                selected = homeUp.edgeHandleAction == act,
                                onClick = { viewModel.updateHomeUpConfig { it.copy(edgeHandleAction = act) } }
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Vertical Position", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                        Text("${(homeUp.edgeHandleVerticalBias * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                    }
                    Slider(
                        value = homeUp.edgeHandleVerticalBias,
                        onValueChange = { v -> viewModel.updateHomeUpConfig { it.copy(edgeHandleVerticalBias = v) } },
                        valueRange = 0.2f..0.85f
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Opacity", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                        Text("${(homeUp.edgeHandleOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                    }
                    Slider(
                        value = homeUp.edgeHandleOpacity,
                        onValueChange = { v -> viewModel.updateHomeUpConfig { it.copy(edgeHandleOpacity = v) } },
                        valueRange = 0.2f..1.0f
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HomeUpSection(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val mood = LocalMoodTheme.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = mood.surface,
        border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = {
                Text(title, style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                content()
            }
        )
    }
}
