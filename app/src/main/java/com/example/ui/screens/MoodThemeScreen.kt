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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.IconPackStyle
import com.example.models.IconShapeType
import com.example.models.MoodTheme
import com.example.ui.PrismLockViewModel
import com.example.ui.components.AppIconTile
import com.example.ui.components.GlassChip
import com.example.ui.theme.LocalMoodTheme

@Composable
fun MoodThemeScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val drawerConfig by viewModel.drawerConfig.collectAsStateWithLifecycle()
    val sampleApps by viewModel.suggestedApps.collectAsStateWithLifecycle()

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column {
                    Text("Mood & Icon Packs", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Match your phone theme & icons to how you feel today", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
            }

            // Live icon pack preview
            if (sampleApps.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = mood.surface,
                    border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.10f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Live Icon Pack Preview", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            sampleApps.take(4).forEach { app ->
                                AppIconTile(
                                    app = app,
                                    shapeType = drawerConfig.iconShape,
                                    packStyle = drawerConfig.iconPackStyle,
                                    size = 54.dp,
                                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                )
                            }
                        }
                    }
                }
            }

            Text("Daily Mood Themes", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
            MoodTheme.entries.forEach { themeOption ->
                val selected = mood == themeOption
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = themeOption.surface,
                    border = if (selected) BorderStroke(2.dp, themeOption.primary) else BorderStroke(1.dp, themeOption.onSurface.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setMoodTheme(themeOption) }
                        .testTag("mood_option_${themeOption.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                            Box(Modifier.size(28.dp).clip(CircleShape).background(themeOption.primary))
                            Box(Modifier.size(28.dp).clip(CircleShape).background(themeOption.secondary))
                            Box(Modifier.size(28.dp).clip(CircleShape).background(themeOption.tertiary))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(themeOption.displayName, style = MaterialTheme.typography.titleMedium, color = themeOption.onSurface)
                            Text(themeOption.subtitle, style = MaterialTheme.typography.bodySmall, color = themeOption.onSurfaceMuted)
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier.size(30.dp).clip(CircleShape).background(themeOption.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Active theme", tint = if (themeOption.isDark) Color(0xFF06101D) else Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Text("Icon Pack Style", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconPackStyle.entries) { pack ->
                    GlassChip(
                        label = pack.displayName,
                        selected = drawerConfig.iconPackStyle == pack,
                        onClick = { viewModel.updateDrawerConfig { it.copy(iconPackStyle = pack) } }
                    )
                }
            }

            Text("Icon Shape", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconShapeType.entries) { shape ->
                    GlassChip(
                        label = shape.displayName,
                        selected = drawerConfig.iconShape == shape,
                        onClick = { viewModel.updateDrawerConfig { it.copy(iconShape = shape) } }
                    )
                }
            }
        }
    }
}
