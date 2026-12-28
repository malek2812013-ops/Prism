package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.HomeParticleEffect
import com.example.models.HomeThemePreset
import com.example.models.IconPackStyle
import com.example.models.IconShapeType
import com.example.ui.PrismLockViewModel
import com.example.ui.components.GlassChip
import com.example.ui.theme.LocalMoodTheme
import kotlinx.coroutines.launch

private val IconBackingSwatches = listOf(
    0xFF18233B, 0xFF0F172A, 0xFFF5EFE3, 0xFF1E293B, 0xFF2D193D, 0xFF0E201B, 0xFF2D2018, 0xFFFFFFFF
)

/**
 * Theme Park Auto-Theme Studio + Uniform Icon Backing + Particles + Nova-grade JSON Backup/Restore.
 */
@Composable
fun ThemeParkBackupScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mood = LocalMoodTheme.current
    val homeUp by viewModel.homeUpConfig.collectAsStateWithLifecycle()
    val drawer by viewModel.drawerConfig.collectAsStateWithLifecycle()
    val monet by viewModel.monetPalette.collectAsStateWithLifecycle()

    val exportDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportBackupJson()
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    viewModel.showMessage("Backup saved to JSON file")
                }.onFailure {
                    viewModel.showMessage("Could not write backup file")
                }
            }
        }
    }

    val importDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (text.isNullOrBlank()) {
                    viewModel.showMessage("Empty or unreadable backup file")
                } else {
                    viewModel.importBackupJson(text)
                }
            }
        }
    }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("theme_park_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column {
                    Text("Theme Park & Backup", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Monet colors, Icon shapes, Particles & JSON Restore", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
            }

            // Home Screen Themes
            StudioCard("Screen Themes") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(HomeThemePreset.entries) { preset ->
                        val selected = homeUp.homeThemePreset == preset
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else mood.surfaceElevated,
                            border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.08f)),
                            modifier = Modifier
                                .width(150.dp)
                                .clickable { viewModel.applyHomeThemePreset(preset) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Palette, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else preset.moodTheme.primary)
                                Text(preset.displayName, style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                                Text(preset.subtitle, style = MaterialTheme.typography.labelSmall, color = mood.onSurfaceMuted, maxLines = 2)
                            }
                        }
                    }
                }
            }

            // Material You / Monet Auto Extraction from Wallpaper
            StudioCard("Wallpaper Monet (Material You)") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(monet.primaryHex, monet.secondaryHex, monet.tertiaryHex).forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(1.5.dp, mood.onSurface.copy(alpha = 0.3f), CircleShape)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(if (monet.enabled) "Active" else "Off", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Text(
                    "Extracts harmonious accents directly from your current wallpaper and applies them to folders, drawer, search bar & widgets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = mood.onSurfaceMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.extractAndApplyMonetPalette() },
                        modifier = Modifier.weight(1f).testTag("extract_monet_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Extract Colors")
                    }
                    if (monet.enabled) {
                        OutlinedButton(
                            onClick = { viewModel.clearMonetPalette() },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Reset")
                        }
                    }
                }
            }

            // Uniform Icon Shape & Backing Studio (for apps without icon packs!)
            StudioCard("Unified Icons & Backing") {
                Text("Icon Shape", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IconShapeType.entries) { shape ->
                        GlassChip(shape.displayName, drawer.iconShape == shape, {
                            viewModel.updateDrawerConfig { it.copy(iconShape = shape) }
                        })
                    }
                }
                Text("Icon Style", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IconPackStyle.entries) { style ->
                        GlassChip(style.displayName, drawer.iconPackStyle == style, {
                            viewModel.updateDrawerConfig { it.copy(iconPackStyle = style) }
                        })
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Uniform Icon Background", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                        Text("Places every icon inside a unified tinted plate for cohesive look", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                    }
                    Switch(
                        checked = drawer.uniformIconBacking,
                        onCheckedChange = { on -> viewModel.updateDrawerConfig { it.copy(uniformIconBacking = on) } }
                    )
                }
                if (drawer.uniformIconBacking) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(IconBackingSwatches) { hex ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (drawer.uniformIconBgHex == hex) 2.5.dp else 1.dp,
                                        color = if (drawer.uniformIconBgHex == hex) MaterialTheme.colorScheme.primary else mood.onSurface.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.updateDrawerConfig { it.copy(uniformIconBgHex = hex) } }
                            )
                        }
                    }
                }
            }

            // Home Interactive Particles
            StudioCard("Home Touch & Swipe Particles") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HomeParticleEffect.entries) { fx ->
                        GlassChip(fx.displayName, homeUp.homeParticleEffect == fx, {
                            viewModel.updateHomeUpConfig { it.copy(homeParticleEffect = fx) }
                        })
                    }
                }
            }

            // Nova-grade Backup & Restore JSON
            StudioCard("Backup & Restore (JSON)") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Save your entire Home layout, pages, sub-grid offsets, widget stacks, folders, themes & clock FX into a portable JSON file.",
                        style = MaterialTheme.typography.bodySmall,
                        color = mood.onSurfaceMuted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { exportDocLauncher.launch("prismlock-backup.json") },
                        modifier = Modifier.weight(1f).testTag("export_backup_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save JSON")
                    }
                    OutlinedButton(
                        onClick = { importDocLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier.weight(1f).testTag("restore_backup_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore")
                    }
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val json = viewModel.exportBackupJson()
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "PrismLock Layout Backup")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(send, "Share PrismLock Backup JSON"))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Backup JSON")
                }
            }
        }
    }
}

@Composable
private fun StudioCard(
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
