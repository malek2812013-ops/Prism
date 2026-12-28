package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.FirebaseSupport
import com.example.data.CustomIconEntity
import com.example.models.InstalledApp
import com.example.ui.AiIconUiState
import com.example.ui.PrismLockViewModel
import com.example.ui.components.GlassChip
import com.example.ui.components.iconShapeFor
import com.example.ui.theme.LocalMoodTheme

private val IconStyles = listOf(
    "3D frosted glass",
    "Minimal neon line",
    "Soft clay pastel",
    "Liquid chrome",
    "Paper origami",
    "Botanical luxury"
)

@Composable
fun AiIconGeneratorScreen(
    viewModel: PrismLockViewModel,
    initialTargetApp: InstalledApp? = null,
    onBack: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val apps by viewModel.installedApps.collectAsStateWithLifecycle()
    val drawerConfig by viewModel.drawerConfig.collectAsStateWithLifecycle()
    val savedIcons by viewModel.customIcons.collectAsStateWithLifecycle()
    val aiState by viewModel.aiIconState.collectAsStateWithLifecycle()

    var selectedApp by remember(initialTargetApp) { mutableStateOf(initialTargetApp) }
    var prompt by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf(IconStyles.first()) }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("ai_icon_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column {
                    Text("AI Icon Generator", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Powered by Gemini · auto-applies to your launcher", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
            }

            // Live generation preview box
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(210.dp).padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (val state = aiState) {
                        is AiIconUiState.Idle -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(iconShapeFor(drawerConfig.iconShape))
                                        .background(mood.primary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = mood.primary, modifier = Modifier.size(40.dp))
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Describe your icon style below and tap Generate",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = mood.onSurfaceMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        is AiIconUiState.Loading -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = mood.primary)
                                Spacer(Modifier.height(12.dp))
                                Text("Crafting icon with Gemini...", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                                Text("Image synthesis usually takes 20–50 seconds", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                            }
                        }
                        is AiIconUiState.Success -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    bitmap = state.bitmap.asImageBitmap(),
                                    contentDescription = "Generated AI icon",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(128.dp)
                                        .clip(iconShapeFor(drawerConfig.iconShape))
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = state.savedEntity?.assignedPackage?.let { "Applied to ${selectedApp?.label ?: it}" }
                                        ?: "Saved to your custom icon gallery",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = mood.primary
                                )
                            }
                        }
                        is AiIconUiState.Error -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = "Generation Failed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = mood.onSurfaceMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Text("1. Target App (optional)", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GlassChip(
                        label = "Standalone Pack",
                        selected = selectedApp == null,
                        onClick = { selectedApp = null }
                    )
                }
                items(apps.take(30), key = { it.packageName }) { app ->
                    GlassChip(
                        label = app.label,
                        selected = selectedApp?.packageName == app.packageName,
                        onClick = { selectedApp = app }
                    )
                }
            }

            Text("2. Art Style", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconStyles) { style ->
                    GlassChip(
                        label = style,
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style }
                    )
                }
            }

            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("Describe the icon motif (e.g., glowing camera lens)") },
                modifier = Modifier.fillMaxWidth().testTag("ai_icon_prompt_input"),
                maxLines = 2,
                shape = RoundedCornerShape(16.dp)
            )

            if (!viewModel.aiAvailable) {
                Text(
                    text = FirebaseSupport.MISSING_CONFIG_MESSAGE,
                    style = MaterialTheme.typography.bodySmall,
                    color = mood.onSurfaceMuted
                )
            }

            Button(
                onClick = { viewModel.generateAiIcon(prompt, selectedStyle, selectedApp) },
                enabled = viewModel.aiAvailable && aiState !is AiIconUiState.Loading,
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("ai_icon_generate_button"),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (aiState is AiIconUiState.Loading) "Generating..." else "Generate Custom Icon")
            }

            // Saved AI Icon Gallery
            if (savedIcons.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("Your Generated Icons (${savedIcons.size})", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(savedIcons, key = { it.id }) { entity ->
                        SavedIconCard(
                            entity = entity,
                            shapeType = drawerConfig.iconShape,
                            selectedApp = selectedApp,
                            viewModel = viewModel,
                            onDelete = { viewModel.deleteCustomIcon(entity) },
                            onApply = {
                                selectedApp?.let { viewModel.assignCustomIcon(entity.id, it.packageName) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedIconCard(
    entity: CustomIconEntity,
    shapeType: com.example.models.IconShapeType,
    selectedApp: InstalledApp?,
    viewModel: PrismLockViewModel,
    onDelete: () -> Unit,
    onApply: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val bitmap by produceState<Bitmap?>(initialValue = null, entity.filePath) {
        value = viewModel.loadCustomIconFile(entity.filePath)
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = mood.surface,
        border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.1f)),
        modifier = Modifier.width(126.dp).clickable(enabled = selectedApp != null, onClick = onApply)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap!!.asImageBitmap(),
                        contentDescription = entity.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(68.dp).clip(iconShapeFor(shapeType))
                    )
                } else {
                    Box(modifier = Modifier.size(68.dp).clip(iconShapeFor(shapeType)).background(mood.surfaceElevated))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(entity.label, style = MaterialTheme.typography.labelLarge, color = mood.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = if (selectedApp != null) "Tap to apply" else entity.style.take(12),
                style = MaterialTheme.typography.labelSmall,
                color = mood.primary,
                maxLines = 1
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete icon", tint = mood.onSurfaceMuted, modifier = Modifier.size(18.dp))
            }
        }
    }
}
