package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.CompanionStyle
import com.example.models.TimeMood
import com.example.ui.PrismLockViewModel
import com.example.ui.components.CustomizableWidgetCard
import com.example.ui.components.GlassChip
import com.example.ui.components.InteractiveCompanionWidget
import com.example.ui.theme.LocalMoodTheme
import java.util.Locale

@Composable
fun CompanionStudioScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val config by viewModel.companionConfig.collectAsStateWithLifecycle()
    val widgetBg by viewModel.widgetBgConfig.collectAsStateWithLifecycle()
    val tilt by viewModel.tiltState.collectAsStateWithLifecycle()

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
                    Text("Interactive Companion", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Tilt your phone or drag the character to see it lean", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
            }

            CustomizableWidgetCard(config = widgetBg) {
                InteractiveCompanionWidget(config = config, tilt = tilt, compact = false)
            }

            // Live accelerometer telemetry readout
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = mood.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (tilt.hasHardwareSensor) "Tilt Sensor Active" else "Drag character to tilt",
                        style = MaterialTheme.typography.labelLarge,
                        color = mood.primary
                    )
                    Text(
                        text = String.format(Locale.US, "X: %+.2f  Y: %+.2f", tilt.tiltX, tilt.tiltY),
                        style = MaterialTheme.typography.labelMedium,
                        color = mood.onSurfaceMuted
                    )
                }
            }

            Text("Character Form", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CompanionStyle.entries) { style ->
                    GlassChip(
                        label = style.displayName,
                        selected = config.style == style,
                        onClick = { viewModel.updateCompanionConfig { it.copy(style = style) } }
                    )
                }
            }

            OutlinedTextField(
                value = config.customName,
                onValueChange = { name -> viewModel.updateCompanionConfig { it.copy(customName = name.take(16)) } },
                label = { Text("Companion name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Follow Time of Day", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                    Text("Changes facial expression & aura automatically", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
                Switch(
                    checked = config.followSystemTime,
                    onCheckedChange = { follow -> viewModel.updateCompanionConfig { it.copy(followSystemTime = follow) } }
                )
            }

            Text(
                text = if (config.followSystemTime) "Tap a mood below to preview it:" else "Active Expression:",
                style = MaterialTheme.typography.labelLarge,
                color = mood.onSurfaceMuted
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TimeMood.entries) { tm ->
                    GlassChip(
                        label = tm.displayName,
                        selected = !config.followSystemTime && config.manualMood == tm,
                        onClick = {
                            viewModel.updateCompanionConfig {
                                it.copy(followSystemTime = false, manualMood = tm)
                            }
                        }
                    )
                }
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Lean Sensitivity", style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                    Text("${(config.tiltSensitivity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = mood.primary)
                }
                Slider(
                    value = config.tiltSensitivity,
                    onValueChange = { s -> viewModel.updateCompanionConfig { it.copy(tiltSensitivity = s) } },
                    valueRange = 0.3f..1.8f
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Show greeting & mood note", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                Switch(
                    checked = config.showGreeting,
                    onCheckedChange = { show -> viewModel.updateCompanionConfig { it.copy(showGreeting = show) } }
                )
            }
        }
    }
}
