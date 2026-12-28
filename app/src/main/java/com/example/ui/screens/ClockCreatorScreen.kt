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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.ClockAnimation
import com.example.models.ClockEffectType
import com.example.models.ClockFontChoice
import com.example.models.ClockStylePreset
import com.example.ui.PrismLockViewModel
import com.example.ui.components.CustomizableWidgetCard
import com.example.ui.components.GlassChip
import com.example.ui.components.StyledClockDisplay
import com.example.ui.theme.LocalMoodTheme
import java.util.Locale

private val ClockColors = listOf(0xFFFFFFFF, 0xFF38BDF8, 0xFFF59E0B, 0xFF34D399, 0xFFE879F9, 0xFFFB7185)

@Composable
fun ClockCreatorScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val clockConfig by viewModel.clockConfig.collectAsStateWithLifecycle()
    val widgetBg by viewModel.widgetBgConfig.collectAsStateWithLifecycle()
    val glyphs by viewModel.handwritingGlyphs.collectAsStateWithLifecycle()
    val savedClocks by viewModel.savedClocks.collectAsStateWithLifecycle()
    val lockConfig by viewModel.lockScreenConfig.collectAsStateWithLifecycle()
    val tilt by viewModel.tiltState.collectAsStateWithLifecycle()

    var presetName by remember { mutableStateOf("My Signature Clock") }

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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column {
                    Text("Clock Creator", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Style, animate, customize font & write on it", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
            }

            // Live clock widget preview with real 3D tilt depth & behind-subject cutout
            CustomizableWidgetCard(config = widgetBg) {
                StyledClockDisplay(
                    config = clockConfig,
                    handwritingGlyphs = glyphs,
                    tilt = tilt,
                    lockConfig = lockConfig,
                    modifier = Modifier.padding(vertical = if (clockConfig.depthBehindSubject) 0.dp else 8.dp)
                )
            }

            Text("Style Preset", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClockStylePreset.entries) { style ->
                    GlassChip(
                        label = style.displayName,
                        selected = clockConfig.style == style,
                        onClick = { viewModel.updateClockConfig { it.copy(style = style) } }
                    )
                }
            }

            Text("Font (includes your Handwriting)", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClockFontChoice.entries) { font ->
                    GlassChip(
                        label = font.displayName,
                        selected = clockConfig.font == font,
                        onClick = { viewModel.updateClockConfig { it.copy(font = font) } }
                    )
                }
            }

            Text("Animation", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClockAnimation.entries) { anim ->
                    GlassChip(
                        label = anim.displayName,
                        selected = clockConfig.animation == anim,
                        onClick = { viewModel.updateClockConfig { it.copy(animation = anim) } }
                    )
                }
            }

            Text("Visual Effect", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClockEffectType.entries) { fx ->
                    GlassChip(
                        label = fx.displayName,
                        selected = clockConfig.clockEffect == fx,
                        onClick = { viewModel.updateClockConfig { it.copy(clockEffect = fx) } }
                    )
                }
            }

            com.example.ui.components.StableOutlinedTextField(
                value = clockConfig.customMessage,
                onValueChange = { msg -> viewModel.updateClockConfig { it.copy(customMessage = msg) } },
                label = "Write something on your clock",
                maxLength = 40,
                modifier = Modifier.fillMaxWidth().testTag("clock_message_input"),
                shape = RoundedCornerShape(16.dp)
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Accent", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                ClockColors.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .clickable {
                                viewModel.updateClockConfig { it.copy(useMoodAccent = false, customColorHex = hex) }
                            }
                    )
                }
                GlassChip(
                    label = "Mood",
                    selected = clockConfig.useMoodAccent,
                    onClick = { viewModel.updateClockConfig { it.copy(useMoodAccent = true) } }
                )
            }

            // Flexible position, size, tilt & spacing controls
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Flexible Controls", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        androidx.compose.material3.TextButton(
                            onClick = {
                                viewModel.updateClockConfig {
                                    it.copy(clockScale = 1.0f, offsetX = 0f, offsetY = 0f, rotationDeg = 0f, letterSpacingSp = -1.2f, strokeWeightScale = 1.0f)
                                }
                            }
                        ) { Text("Reset") }
                    }
                    ClockSlider("Scale", "${(clockConfig.clockScale * 100).toInt()}%", clockConfig.clockScale, 0.65f..1.55f) { s ->
                        viewModel.updateClockConfig { it.copy(clockScale = s) }
                    }
                    ClockSlider("Move Left / Right", "${(clockConfig.offsetX * 100).toInt()}", clockConfig.offsetX, -1f..1f) { v ->
                        viewModel.updateClockConfig { it.copy(offsetX = v) }
                    }
                    ClockSlider("Move Up / Down", "${(clockConfig.offsetY * 100).toInt()}", clockConfig.offsetY, -1f..1f) { v ->
                        viewModel.updateClockConfig { it.copy(offsetY = v) }
                    }
                    ClockSlider("Tilt Angle", "${clockConfig.rotationDeg.toInt()}°", clockConfig.rotationDeg, -18f..18f) { v ->
                        viewModel.updateClockConfig { it.copy(rotationDeg = v) }
                    }
                    ClockSlider("Letter Spacing", "${String.format(Locale.US, "%.1f", clockConfig.letterSpacingSp)}", clockConfig.letterSpacingSp, -4f..8f) { v ->
                        viewModel.updateClockConfig { it.copy(letterSpacingSp = v) }
                    }
                    if (clockConfig.font == ClockFontChoice.HANDWRITING) {
                        ClockSlider("Handwriting Thickness", "${(clockConfig.strokeWeightScale * 100).toInt()}%", clockConfig.strokeWeightScale, 0.5f..1.8f) { v ->
                            viewModel.updateClockConfig { it.copy(strokeWeightScale = v) }
                        }
                    }
                }
            }

            // 3D Depth Effect controls for Home Screen & Lock Screen clocks
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("3D Depth Effect (Home Clock)", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("3D Layers & Tilt Parallax", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                            Text("Lifts digits in 3D as you tilt your phone", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                        }
                        Switch(
                            checked = clockConfig.depthEnabled,
                            onCheckedChange = { on -> viewModel.updateClockConfig { it.copy(depthEnabled = on) } }
                        )
                    }
                    if (clockConfig.depthEnabled) {
                        ClockSlider("Depth Strength", "${(clockConfig.depthStrength * 100).toInt()}%", clockConfig.depthStrength, 0.1f..1.0f) { v ->
                            viewModel.updateClockConfig { it.copy(depthStrength = v) }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hide Behind Wallpaper Subject", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                            Text("Places your Lock Studio cutout in front of this Home clock (resize H+ for best view)", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                        }
                        Switch(
                            checked = clockConfig.depthBehindSubject,
                            onCheckedChange = { on -> viewModel.updateClockConfig { it.copy(depthBehindSubject = on) } }
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Show Seconds", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                Switch(checked = clockConfig.showSeconds, onCheckedChange = { v -> viewModel.updateClockConfig { it.copy(showSeconds = v) } })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Show Date", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                Switch(checked = clockConfig.showDate, onCheckedChange = { v -> viewModel.updateClockConfig { it.copy(showDate = v) } })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("24-Hour Format", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                Switch(checked = clockConfig.use24Hour, onCheckedChange = { v -> viewModel.updateClockConfig { it.copy(use24Hour = v) } })
            }

            com.example.ui.components.StableOutlinedTextField(
                value = presetName,
                onValueChange = { presetName = it },
                label = "Preset Name",
                maxLength = 28,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Button(
                onClick = {
                    viewModel.pinClockPreset(presetName, clockConfig)
                    viewModel.placeClockWidgetOnHome()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("pin_clock_home_button"),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save & Pin to Home Screen")
            }

            if (savedClocks.isNotEmpty()) {
                Text("Saved Clocks", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
                savedClocks.forEach { saved ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = mood.surface,
                        border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth().clickable { viewModel.applySavedClock(saved) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(saved.name, style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                                Text("${saved.style} · ${saved.font} · \"${saved.message}\"", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                            }
                            IconButton(onClick = { viewModel.deleteSavedClock(saved.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete preset", tint = mood.onSurfaceMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    val mood = LocalMoodTheme.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = mood.primary)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}

