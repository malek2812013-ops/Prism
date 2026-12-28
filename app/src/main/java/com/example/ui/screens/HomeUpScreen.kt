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
import com.example.models.DockStyle
import com.example.models.DrawerScrollOrientation
import com.example.models.EdgeHandleSide
import com.example.models.FolderOpenLayout
import com.example.models.HomeGestureAction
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
            }

            // Drawer & Folder defaults
            HomeUpSection("App Drawer & Folders") {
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
