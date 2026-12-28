package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.FirebaseSupport
import com.example.ui.PrismLockViewModel
import com.example.ui.theme.LocalMoodTheme

enum class StudioDestination {
    AI_ICONS,
    MOOD_THEMES,
    THEME_PARK,
    HANDWRITING_FONT,
    CLOCK_CREATOR,
    WIDGET_CUSTOMIZER,
    COMPANION_STUDIO,
    HOME_UP,
    MULTISTAR,
    EDGE_LIGHTING,
    HONOR_GUARD,
}

@Composable
fun StudioHubScreen(
    viewModel: PrismLockViewModel,
    onOpenDestination: (StudioDestination) -> Unit,
) {
    val mood = LocalMoodTheme.current
    val customIcons by viewModel.customIcons.collectAsStateWithLifecycle()
    val glyphs by viewModel.handwritingGlyphs.collectAsStateWithLifecycle()
    val savedClocks by viewModel.savedClocks.collectAsStateWithLifecycle()
    val widgetBg by viewModel.widgetBgConfig.collectAsStateWithLifecycle()
    val companion by viewModel.companionConfig.collectAsStateWithLifecycle()
    val homeUp by viewModel.homeUpConfig.collectAsStateWithLifecycle()
    val splitPairs by viewModel.splitPairs.collectAsStateWithLifecycle()
    val edgeLighting by viewModel.edgeLightingConfig.collectAsStateWithLifecycle()
    val honorHealth by viewModel.honorHealth.collectAsStateWithLifecycle()
    val smartInsight by viewModel.smartInsightState.collectAsStateWithLifecycle()
    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mood.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                top = statusPadding + homeUp.extraMagicCapsuleTopDp.dp + 12.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 116.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(end = 52.dp)) {
                    Text("PrismLock Studio", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text(
                        "Good Lock-grade customization built for Honor MagicOS",
                        style = MaterialTheme.typography.bodyMedium,
                        color = mood.onSurfaceMuted
                    )
                }
                Spacer(Modifier.height(4.dp))
            }

            // Honor MagicOS Guard banner
            item {
                val readyCount = listOf(honorHealth.isDefaultHome, honorHealth.isBatteryUnrestricted, honorHealth.notificationsEnabled).count { it }
                StudioWideCard(
                    title = "MagicOS Guard",
                    subtitle = if (viewModel.honorDeviceInfo.isHonorOrHuawei) {
                        "Handle Honor autostart, battery, notch & launcher restrictions"
                    } else {
                        "Launcher health, battery protection & safe area settings"
                    },
                    badge = "$readyCount/3 ready",
                    icon = Icons.Default.Shield,
                    accent = if (readyCount == 3) Color(0xFF34D399) else Color(0xFFF59E0B),
                    onClick = { onOpenDestination(StudioDestination.HONOR_GUARD) },
                    modifier = Modifier.testTag("studio_card_honor_guard")
                )
            }

            // Theme Park (Monet, Themes, Uniform Icons, Particles & JSON Backup)
            item {
                StudioWideCard(
                    title = "Theme Park & Backup",
                    subtitle = "Auto Monet wallpaper colors, themes, icon backing, particles & JSON backup",
                    badge = homeUp.homeThemePreset.displayName,
                    icon = Icons.Default.Palette,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenDestination(StudioDestination.THEME_PARK) },
                    modifier = Modifier.testTag("studio_card_theme_park")
                )
            }

            // Hero AI Icon Generator card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, mood.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDestination(StudioDestination.AI_ICONS) }
                        .testTag("studio_card_ai_icons")
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        mood.primary.copy(alpha = 0.28f),
                                        mood.secondary.copy(alpha = 0.22f),
                                        mood.surface
                                    )
                                )
                            )
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(54.dp).background(mood.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = if (mood.isDark) Color(0xFF06101D) else Color.White, modifier = Modifier.size(28.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("AI Icon Generator", style = MaterialTheme.typography.titleLarge, color = mood.onSurface)
                            Text(
                                "Generate custom app icons with Gemini & assign them instantly",
                                style = MaterialTheme.typography.bodyMedium,
                                color = mood.onSurfaceMuted
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${customIcons.size} custom icons saved",
                                style = MaterialTheme.typography.labelSmall,
                                color = mood.primary
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = mood.primary)
                    }
                }
            }

            // Good Lock Core Modules: Home Up + MultiStar
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StudioModuleCard(
                        title = "Home Up",
                        subtitle = "Grid, dock, gestures & edge handle",
                        badge = "${homeUp.homeRows}×${homeUp.homeCols}",
                        icon = Icons.Default.Tune,
                        accent = mood.primary,
                        onClick = { onOpenDestination(StudioDestination.HOME_UP) },
                        modifier = Modifier.weight(1f).testTag("studio_card_home_up")
                    )
                    StudioModuleCard(
                        title = "MultiStar Split",
                        subtitle = "Side-by-side app pairs for Honor",
                        badge = "${splitPairs.size} pairs",
                        icon = Icons.Default.Splitscreen,
                        accent = mood.secondary,
                        onClick = { onOpenDestination(StudioDestination.MULTISTAR) },
                        modifier = Modifier.weight(1f).testTag("studio_card_multistar")
                    )
                }
            }

            // Bento pairs
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StudioModuleCard(
                        title = "Handwriting Font",
                        subtitle = "Draw your own letters & clock digits",
                        badge = "${glyphs.size} glyphs",
                        icon = Icons.Default.Draw,
                        accent = mood.secondary,
                        onClick = { onOpenDestination(StudioDestination.HANDWRITING_FONT) },
                        modifier = Modifier.weight(1f).testTag("studio_card_handwriting")
                    )
                    StudioModuleCard(
                        title = "Clock Creator",
                        subtitle = "Style, animate & write notes on clocks",
                        badge = "${savedClocks.size} saved",
                        icon = Icons.Default.Schedule,
                        accent = mood.tertiary,
                        onClick = { onOpenDestination(StudioDestination.CLOCK_CREATOR) },
                        modifier = Modifier.weight(1f).testTag("studio_card_clock")
                    )
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StudioModuleCard(
                        title = "Mood & Packs",
                        subtitle = "Theme & icons matching your day",
                        badge = mood.displayName,
                        icon = Icons.Default.Palette,
                        accent = mood.primary,
                        onClick = { onOpenDestination(StudioDestination.MOOD_THEMES) },
                        modifier = Modifier.weight(1f).testTag("studio_card_mood")
                    )
                    StudioModuleCard(
                        title = "Widget Canvas",
                        subtitle = "Custom backgrounds, blur & photos",
                        badge = widgetBg.style.displayName,
                        icon = Icons.Default.Brush,
                        accent = mood.secondary,
                        onClick = { onOpenDestination(StudioDestination.WIDGET_CUSTOMIZER) },
                        modifier = Modifier.weight(1f).testTag("studio_card_widget_bg")
                    )
                }
            }

            item {
                StudioWideCard(
                    title = "Edge Lighting+",
                    subtitle = "Custom screen-edge glow, neon waves & sparkles when notifications arrive",
                    badge = if (edgeLighting.enabled) edgeLighting.effect.displayName else "Off",
                    icon = Icons.Default.NotificationsActive,
                    accent = Color(edgeLighting.colorHex),
                    onClick = { onOpenDestination(StudioDestination.EDGE_LIGHTING) },
                    modifier = Modifier.testTag("studio_card_edge_lighting")
                )
            }

            item {
                StudioWideCard(
                    title = "Interactive Companion Studio",
                    subtitle = "Customize ${companion.customName}, Battery Orb, Focus Timer & Habit Counter",
                    badge = companion.style.displayName,
                    icon = Icons.Default.Face,
                    accent = mood.tertiary,
                    onClick = { onOpenDestination(StudioDestination.COMPANION_STUDIO) },
                    modifier = Modifier.testTag("studio_card_companion")
                )
            }

            // Live Gemini Smart Layout Advisor card (connects SmartSuggestionAiService!)
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = mood.surface,
                    border = BorderStroke(1.dp, mood.secondary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Smart Layout Advisor", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                        when (val st = smartInsight) {
                            is com.example.ui.SmartInsightUiState.Idle -> {
                                Text(
                                    "Ask Gemini for a tailored Honor layout, widget combo & mood based on your usage habits.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = mood.onSurfaceMuted
                                )
                                if (viewModel.aiAvailable) {
                                    androidx.compose.material3.OutlinedButton(
                                        onClick = { viewModel.requestSmartInsight() },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.testTag("smart_insight_button")
                                    ) {
                                        Text("Get Smart Suggestion")
                                    }
                                } else {
                                    Text(
                                        text = FirebaseSupport.MISSING_CONFIG_MESSAGE,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = mood.onSurfaceMuted
                                    )
                                }
                            }
                            is com.example.ui.SmartInsightUiState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = mood.primary)
                                    Text("Analyzing your usage pattern...", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                                }
                            }
                            is com.example.ui.SmartInsightUiState.Success -> {
                                Text(st.insight.headline, style = MaterialTheme.typography.titleSmall, color = mood.primary)
                                Text("Widget: ${st.insight.suggestedWidget}", style = MaterialTheme.typography.bodySmall, color = mood.onSurface)
                                Text(st.insight.tip, style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    androidx.compose.material3.Button(onClick = { viewModel.applyRecommendedMood(st.insight.recommendedMood) }) {
                                        Text("Apply ${st.insight.recommendedMood}")
                                    }
                                    androidx.compose.material3.OutlinedButton(onClick = { viewModel.requestSmartInsight() }) {
                                        Text("Refresh")
                                    }
                                }
                            }
                            is com.example.ui.SmartInsightUiState.Error -> {
                                Text(st.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                androidx.compose.material3.OutlinedButton(onClick = { viewModel.requestSmartInsight() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioModuleCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mood = LocalMoodTheme.current
    Surface(
        modifier = modifier.height(174.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = mood.surface,
        border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.10f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp).background(accent.copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.14f)) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted, maxLines = 2)
            }
        }
    }
}

@Composable
private fun StudioWideCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mood = LocalMoodTheme.current
    Surface(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = mood.surface,
        border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.10f))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(46.dp).background(accent.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                    Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.14f)) {
                        Text(badge, style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = mood.onSurfaceMuted)
        }
    }
}
