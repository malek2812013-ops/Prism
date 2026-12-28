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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HonorCompatHelper
import com.example.models.EdgeLightingEffect
import com.example.ui.PrismLockViewModel
import com.example.ui.components.EdgeLightingOverlay
import com.example.ui.components.GlassChip
import com.example.ui.theme.LocalMoodTheme
import java.util.Locale
import kotlin.math.roundToInt

private val EdgeSwatches = listOf(0xFF38BDF8, 0xFF818CF8, 0xFFE879F9, 0xFFFB7185, 0xFFF59E0B, 0xFF34D399, 0xFFFFFFFF)

@Composable
fun EdgeLightingScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val mood = LocalMoodTheme.current
    val config by viewModel.edgeLightingConfig.collectAsStateWithLifecycle()
    val health by viewModel.honorHealth.collectAsStateWithLifecycle()
    val homeUp by viewModel.homeUpConfig.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refreshHonorHealth()
        onPauseOrDispose {}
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
                .padding(
                    top = statusPadding + homeUp.extraMagicCapsuleTopDp.dp + 8.dp,
                    bottom = navPadding + 32.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("edge_lighting_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Edge Lighting+", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("Good Lock notification edge glow for Honor screens", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                }
            }

            // Live mini screen preview
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(210.dp)
                    .height(145.dp)
                    .clip(RoundedCornerShape(config.cornerRadiusDp.coerceIn(10f, 44f).dp))
                    .background(Color(0xFF070B14)),
                contentAlignment = Alignment.Center
            ) {
                EdgeLightingOverlay(
                    config = config.copy(strokeWidthDp = config.strokeWidthDp * 0.72f),
                    activeEvent = null,
                    alwaysAnimatePreview = true
                )
                Text("Live Edge Preview", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.75f))
            }

            Button(
                onClick = { viewModel.triggerTestEdgeLighting() },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("test_edge_lighting_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Test Effect Full Screen")
            }

            // Real enable switches & permissions
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable Edge Lighting+", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                            Text("Reacts automatically to incoming notifications", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                        }
                        Switch(
                            checked = config.enabled,
                            onCheckedChange = { on -> viewModel.updateEdgeLightingConfig { it.copy(enabled = on) } }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            if (health.isNotificationListenerEnabled) Icons.Default.CheckCircle else Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = if (health.isNotificationListenerEnabled) Color(0xFF34D399) else Color(0xFFF59E0B)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notification Access", style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                            Text(
                                if (health.isNotificationListenerEnabled) "Active & listening" else "Required to detect incoming notifications",
                                style = MaterialTheme.typography.bodySmall,
                                color = mood.onSurfaceMuted
                            )
                        }
                        OutlinedButton(onClick = { HonorCompatHelper.openNotificationListenerSettings(context) }) {
                            Text(if (health.isNotificationListenerEnabled) "Open" else "Allow")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            if (health.canDrawOverlays) Icons.Default.CheckCircle else Icons.Default.Layers,
                            contentDescription = null,
                            tint = if (health.canDrawOverlays) Color(0xFF34D399) else mood.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Glow Over Other Apps", style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
                            Text(
                                if (health.canDrawOverlays) "Overlay permission granted" else "Optional: light edges even outside PrismLock",
                                style = MaterialTheme.typography.bodySmall,
                                color = mood.onSurfaceMuted
                            )
                        }
                        if (health.canDrawOverlays) {
                            Switch(
                                checked = config.systemOverlayEnabled,
                                onCheckedChange = { on -> viewModel.updateEdgeLightingConfig { it.copy(systemOverlayEnabled = on) } }
                            )
                        } else {
                            OutlinedButton(onClick = { HonorCompatHelper.openOverlayPermissionSettings(context) }) {
                                Text("Grant")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show compact notification pill", style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
                        Switch(
                            checked = config.showBannerPill,
                            onCheckedChange = { on -> viewModel.updateEdgeLightingConfig { it.copy(showBannerPill = on) } }
                        )
                    }
                }
            }

            // Style & Colors
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Effect Style", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EdgeLightingEffect.entries) { eff ->
                            GlassChip(
                                label = eff.displayName,
                                selected = config.effect == eff,
                                onClick = { viewModel.updateEdgeLightingConfig { it.copy(effect = eff) } }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Rainbow Gradient", style = MaterialTheme.typography.bodyMedium, color = mood.onSurface)
                        Switch(
                            checked = config.useRainbow,
                            onCheckedChange = { on -> viewModel.updateEdgeLightingConfig { it.copy(useRainbow = on) } }
                        )
                    }

                    Text("Primary Color", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        EdgeSwatches.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (config.colorHex == hex) 2.5.dp else 1.dp,
                                        color = if (config.colorHex == hex) mood.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.updateEdgeLightingConfig { it.copy(useRainbow = false, colorHex = hex) } }
                            )
                        }
                    }

                    Text("Secondary Color", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        EdgeSwatches.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (config.secondaryColorHex == hex) 2.5.dp else 1.dp,
                                        color = if (config.secondaryColorHex == hex) mood.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.updateEdgeLightingConfig { it.copy(useRainbow = false, secondaryColorHex = hex) } }
                            )
                        }
                    }
                }
            }

            // Geometry & Timing Sliders
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Fine Tuning (Honor Screen Fit)", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                    EdgeSlider("Width", "${config.strokeWidthDp.roundToInt()} dp", config.strokeWidthDp, 2f..16f) { v ->
                        viewModel.updateEdgeLightingConfig { it.copy(strokeWidthDp = v) }
                    }
                    EdgeSlider("Corner Radius", "${config.cornerRadiusDp.roundToInt()} dp", config.cornerRadiusDp, 0f..64f) { v ->
                        viewModel.updateEdgeLightingConfig { it.copy(cornerRadiusDp = v) }
                    }
                    EdgeSlider("Speed", "${String.format(Locale.US, "%.1f", config.speed)}x", config.speed, 0.4f..2.5f) { v ->
                        viewModel.updateEdgeLightingConfig { it.copy(speed = v) }
                    }
                    EdgeSlider("Duration", "${String.format(Locale.US, "%.1f", config.durationSeconds)}s", config.durationSeconds, 1.5f..8f) { v ->
                        viewModel.updateEdgeLightingConfig { it.copy(durationSeconds = v) }
                    }
                    EdgeSlider("Glow Brightness", "${(config.glowIntensity * 100).roundToInt()}%", config.glowIntensity, 0.2f..1f) { v ->
                        viewModel.updateEdgeLightingConfig { it.copy(glowIntensity = v) }
                    }
                }
            }
        }
    }
}

@Composable
private fun EdgeSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    val mood = LocalMoodTheme.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = mood.onSurface)
            Text(valueText, style = MaterialTheme.typography.labelSmall, color = mood.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
