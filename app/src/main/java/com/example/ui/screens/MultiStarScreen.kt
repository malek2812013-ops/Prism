package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.InstalledApp
import com.example.ui.PrismLockViewModel
import com.example.ui.components.AppIconTile
import com.example.ui.components.GlassChip
import com.example.ui.theme.LocalMoodTheme

/**
 * Good Lock MultiStar studio for Honor MagicOS side-by-side split-screen multitasking pairs.
 */
@Composable
fun MultiStarScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val allApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val drawerConfig by viewModel.drawerConfig.collectAsStateWithLifecycle()
    val splitPairs by viewModel.splitPairs.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var firstApp by remember { mutableStateOf<InstalledApp?>(null) }
    var secondApp by remember { mutableStateOf<InstalledApp?>(null) }
    var pairTitle by remember { mutableStateOf("") }

    val filteredApps = remember(allApps, query) {
        if (query.isBlank()) allApps else allApps.filter { it.label.contains(query, ignoreCase = true) }
    }
    val appMap = remember(allApps) { allApps.associateBy { it.packageName } }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(mood.background)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = statusPadding + 8.dp,
                bottom = navPadding + 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("multistar_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                    }
                    Column {
                        Text("MultiStar Split Hub", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                        Text("One-tap side-by-side multitasking pairs for Honor MagicOS", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                    }
                }
            }

            // Create new Split Pair card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = mood.surface,
                    border = BorderStroke(1.dp, mood.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Create Split-Screen Pair", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        OutlinedTextField(
                            value = pairTitle,
                            onValueChange = { pairTitle = it.take(24) },
                            label = { Text("Pair name (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SlotPreviewBadge("App 1", firstApp?.label ?: "Pick below", firstApp != null, Modifier.weight(1f)) { firstApp = null }
                            Icon(Icons.Default.Splitscreen, contentDescription = null, tint = mood.primary, modifier = Modifier.size(20.dp))
                            SlotPreviewBadge("App 2", secondApp?.label ?: "Pick below", secondApp != null, Modifier.weight(1f)) { secondApp = null }
                        }
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Search apps...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filteredApps.take(40), key = { it.packageName }) { app ->
                                val selected = firstApp?.packageName == app.packageName || secondApp?.packageName == app.packageName
                                GlassChip(
                                    label = app.label,
                                    selected = selected,
                                    onClick = {
                                        when {
                                            firstApp?.packageName == app.packageName -> firstApp = null
                                            secondApp?.packageName == app.packageName -> secondApp = null
                                            firstApp == null -> firstApp = app
                                            else -> secondApp = app
                                        }
                                    }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                val a = firstApp ?: return@Button
                                val b = secondApp ?: return@Button
                                val title = pairTitle.ifBlank { "${a.label.take(10)} + ${b.label.take(10)}" }
                                viewModel.createSplitPair(title, a.packageName, b.packageName)
                                firstApp = null
                                secondApp = null
                                pairTitle = ""
                            },
                            enabled = firstApp != null && secondApp != null,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_split_pair_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Split Pair")
                        }
                    }
                }
            }

            item {
                Text("Saved Pairs (${splitPairs.size})", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
            }

            if (splitPairs.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = mood.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Splitscreen, contentDescription = null, tint = mood.onSurfaceMuted, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("No split pairs yet", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                            Text(
                                "Create a pair above, then add the Honor Split Pairs widget to your Home 6×4 page.",
                                style = MaterialTheme.typography.bodySmall,
                                color = mood.onSurfaceMuted
                            )
                        }
                    }
                }
            } else {
                items(splitPairs, key = { it.id }) { pair ->
                    val first = appMap[pair.firstPackage]
                    val second = appMap[pair.secondPackage]
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = mood.surface,
                        border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.10f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.launchSplitPair(pair) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (first != null) {
                                AppIconTile(
                                    app = first,
                                    shapeType = drawerConfig.iconShape,
                                    packStyle = drawerConfig.iconPackStyle,
                                    size = 40.dp,
                                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                )
                            }
                            if (second != null) {
                                AppIconTile(
                                    app = second,
                                    shapeType = drawerConfig.iconShape,
                                    packStyle = drawerConfig.iconPackStyle,
                                    size = 40.dp,
                                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pair.title, style = MaterialTheme.typography.titleMedium, color = mood.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${first?.label ?: pair.firstPackage} · ${second?.label ?: pair.secondPackage}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = mood.onSurfaceMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { viewModel.launchSplitPair(pair) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Launch split pair", tint = mood.primary)
                            }
                            IconButton(onClick = { viewModel.deleteSplitPair(pair.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete pair", tint = mood.onSurfaceMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotPreviewBadge(
    slotTitle: String,
    value: String,
    filled: Boolean,
    modifier: Modifier = Modifier,
    onClear: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (filled) mood.primary.copy(alpha = 0.16f) else mood.surfaceElevated,
        border = if (filled) BorderStroke(1.dp, mood.primary.copy(alpha = 0.5f)) else null,
        modifier = modifier.clickable(enabled = filled, onClick = onClear)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(slotTitle, style = MaterialTheme.typography.labelSmall, color = mood.onSurfaceMuted)
            Text(value, style = MaterialTheme.typography.labelLarge, color = mood.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
