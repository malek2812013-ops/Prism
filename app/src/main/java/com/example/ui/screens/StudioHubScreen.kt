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
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.PrismLockViewModel
import com.example.ui.theme.LocalMoodTheme

enum class StudioDestination {
    AI_ICONS,
    MOOD_THEMES,
    HANDWRITING_FONT,
    CLOCK_CREATOR,
    WIDGET_CUSTOMIZER,
    COMPANION_STUDIO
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
                top = statusPadding + 12.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 116.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text("Prism Studio", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text(
                        "Good Lock-grade creative modules built for your Honor phone",
                        style = MaterialTheme.typography.bodyMedium,
                        color = mood.onSurfaceMuted
                    )
                }
                Spacer(Modifier.height(6.dp))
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
                    title = "Interactive Companion Studio",
                    subtitle = "Customize ${companion.customName} — leans with your phone tilt and shifts mood throughout the day",
                    badge = companion.style.displayName,
                    icon = Icons.Default.Face,
                    accent = mood.tertiary,
                    onClick = { onOpenDestination(StudioDestination.COMPANION_STUDIO) },
                    modifier = Modifier.testTag("studio_card_companion")
                )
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
