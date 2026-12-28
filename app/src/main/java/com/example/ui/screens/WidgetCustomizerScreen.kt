package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.WidgetBgStyle
import com.example.ui.PrismLockViewModel
import com.example.ui.components.CustomizableWidgetCard
import com.example.ui.components.GlassChip
import com.example.ui.components.InteractiveCompanionWidget
import com.example.ui.components.StyledClockDisplay
import com.example.ui.theme.LocalMoodTheme

@Composable
fun WidgetCustomizerScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val mood = LocalMoodTheme.current
    val widgetBg by viewModel.widgetBgConfig.collectAsStateWithLifecycle()
    val clockConfig by viewModel.clockConfig.collectAsStateWithLifecycle()
    val glyphs by viewModel.handwritingGlyphs.collectAsStateWithLifecycle()
    val companion by viewModel.companionConfig.collectAsStateWithLifecycle()
    val tilt by viewModel.tiltState.collectAsStateWithLifecycle()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.updateWidgetBgConfig {
                it.copy(style = WidgetBgStyle.PHOTO, customPhotoUri = uri.toString())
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column {
                    Text("Widget Backgrounds", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Applies across Suggested, Clock & Companion widgets", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
            }

            // Live previews
            CustomizableWidgetCard(config = widgetBg) {
                StyledClockDisplay(config = clockConfig, handwritingGlyphs = glyphs)
            }
            CustomizableWidgetCard(config = widgetBg) {
                InteractiveCompanionWidget(config = companion, tilt = tilt, compact = true)
            }

            Text("Surface Style", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WidgetBgStyle.entries) { style ->
                    GlassChip(
                        label = style.displayName,
                        selected = widgetBg.style == style,
                        onClick = {
                            if (style == WidgetBgStyle.PHOTO && widgetBg.customPhotoUri == null) {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            } else {
                                viewModel.updateWidgetBgConfig { it.copy(style = style) }
                            }
                        }
                    )
                }
            }

            OutlinedButton(
                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pick Custom Background Photo")
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Background Opacity", style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                    Text("${(widgetBg.opacity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                }
                Slider(
                    value = widgetBg.opacity,
                    onValueChange = { v -> viewModel.updateWidgetBgConfig { it.copy(opacity = v) } },
                    valueRange = 0.2f..1.0f
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Corner Roundness", style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                    Text("${widgetBg.cornerRadiusDp.toInt()}dp", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                }
                Slider(
                    value = widgetBg.cornerRadiusDp,
                    onValueChange = { v -> viewModel.updateWidgetBgConfig { it.copy(cornerRadiusDp = v) } },
                    valueRange = 8f..36f
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Luminous Edge Glow", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                    Text("Adds a subtle mood-tinted border around cards", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
                Switch(
                    checked = widgetBg.borderGlow,
                    onCheckedChange = { g -> viewModel.updateWidgetBgConfig { it.copy(borderGlow = g) } }
                )
            }
        }
    }
}
