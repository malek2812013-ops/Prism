package com.example.ui.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.CompanionAccessory
import com.example.models.CompanionEyeStyle
import com.example.models.CompanionStyle
import com.example.models.HomeItemType
import com.example.models.TimeMood
import com.example.ui.PrismLockViewModel
import com.example.ui.components.CustomizableWidgetCard
import com.example.ui.components.GlassChip
import com.example.ui.components.InteractiveCompanionWidget
import com.example.ui.components.StableOutlinedTextField
import com.example.ui.theme.LocalMoodTheme
import java.util.Locale

private val CompanionColorSwatches = listOf(
    0xFF38BDF8, 0xFF818CF8, 0xFFE879F9, 0xFFFB7185,
    0xFFF59E0B, 0xFF34D399, 0xFF152744, 0xFFFFFFFF
)

@Composable
fun CompanionStudioScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val config by viewModel.companionConfig.collectAsStateWithLifecycle()
    val extraWidgets by viewModel.interactiveWidgetsConfig.collectAsStateWithLifecycle()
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
                .padding(top = statusPadding + 8.dp, bottom = navPadding + 32.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column {
                    Text("Interactive Widgets Studio", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Shape, color, eyes, accessories & bonus tilt widgets", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                }
            }

            CustomizableWidgetCard(config = widgetBg) {
                InteractiveCompanionWidget(config = config, tilt = tilt, compact = false)
            }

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

            Text("Shape", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CompanionStyle.entries) { style ->
                    GlassChip(
                        label = style.displayName,
                        selected = config.style == style,
                        onClick = { viewModel.updateCompanionConfig { it.copy(style = style) } }
                    )
                }
            }

            Text("Eyes Expression", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CompanionEyeStyle.entries) { eye ->
                    GlassChip(
                        label = eye.displayName,
                        selected = config.eyeStyle == eye,
                        onClick = { viewModel.updateCompanionConfig { it.copy(eyeStyle = eye) } }
                    )
                }
            }

            Text("Accessory", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CompanionAccessory.entries) { acc ->
                    GlassChip(
                        label = acc.displayName,
                        selected = config.accessory == acc,
                        onClick = { viewModel.updateCompanionConfig { it.copy(accessory = acc) } }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Custom Body Colors", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        Switch(
                            checked = config.useCustomColor,
                            onCheckedChange = { on -> viewModel.updateCompanionConfig { it.copy(useCustomColor = on) } }
                        )
                    }
                    Text("Primary Color", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        CompanionColorSwatches.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (config.primaryColorHex == hex) 2.5.dp else 1.dp, if (config.primaryColorHex == hex) mood.onSurface else Color.Transparent, CircleShape)
                                    .clickable { viewModel.updateCompanionConfig { it.copy(useCustomColor = true, primaryColorHex = hex) } }
                            )
                        }
                    }
                    Text("Secondary Color", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        CompanionColorSwatches.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (config.secondaryColorHex == hex) 2.5.dp else 1.dp, if (config.secondaryColorHex == hex) mood.onSurface else Color.Transparent, CircleShape)
                                    .clickable { viewModel.updateCompanionConfig { it.copy(useCustomColor = true, secondaryColorHex = hex) } }
                            )
                        }
                    }
                }
            }

            StableOutlinedTextField(
                value = config.customName,
                onValueChange = { name -> viewModel.updateCompanionConfig { it.copy(customName = name) } },
                label = "Companion name",
                maxLength = 16,
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Follow Time of Day", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                    Text("Auto mood shifts throughout the day", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                }
                Switch(
                    checked = config.followSystemTime,
                    onCheckedChange = { follow -> viewModel.updateCompanionConfig { it.copy(followSystemTime = follow) } }
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TimeMood.entries) { tm ->
                    GlassChip(
                        label = tm.displayName,
                        selected = !config.followSystemTime && config.manualMood == tm,
                        onClick = { viewModel.updateCompanionConfig { it.copy(followSystemTime = false, manualMood = tm) } }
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

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Show greeting & mood note", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                Switch(
                    checked = config.showGreeting,
                    onCheckedChange = { show -> viewModel.updateCompanionConfig { it.copy(showGreeting = show) } }
                )
            }

            Spacer(Modifier.height(6.dp))
            Text("Bonus Interactive Widgets", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
            Text("Customize and pin them directly onto your Home grid", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Habit Counter Widget", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                    StableOutlinedTextField(
                        value = extraWidgets.habitLabel,
                        onValueChange = { lbl -> viewModel.updateInteractiveWidgetsConfig { it.copy(habitLabel = lbl) } },
                        label = "Counter label (e.g. Water, Steps)",
                        maxLength = 20,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Daily goal: ${extraWidgets.habitTarget}", style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                        Spacer(Modifier.width(12.dp))
                        Slider(
                            value = extraWidgets.habitTarget.toFloat(),
                            onValueChange = { v -> viewModel.updateInteractiveWidgetsConfig { it.copy(habitTarget = v.toInt().coerceIn(1, 30)) } },
                            valueRange = 1f..30f,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("Focus Timer Minutes: ${extraWidgets.focusMinutes}m", style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                    Slider(
                        value = extraWidgets.focusMinutes.toFloat(),
                        onValueChange = { v -> viewModel.updateInteractiveWidgetsConfig { it.copy(focusMinutes = v.toInt().coerceIn(1, 90)) } },
                        valueRange = 1f..90f
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { viewModel.placeWidgetOnNextFreeRow(HomeItemType.WIDGET_BATTERY_ORB) }, modifier = Modifier.weight(1f)) {
                            Text("Pin Battery")
                        }
                        Button(onClick = { viewModel.placeWidgetOnNextFreeRow(HomeItemType.WIDGET_FOCUS_TIMER) }, modifier = Modifier.weight(1f)) {
                            Text("Pin Timer")
                        }
                        Button(onClick = { viewModel.placeWidgetOnNextFreeRow(HomeItemType.WIDGET_HABIT_COUNTER) }, modifier = Modifier.weight(1f)) {
                            Text("Pin Habit")
                        }
                    }
                }
            }
        }
    }
}
