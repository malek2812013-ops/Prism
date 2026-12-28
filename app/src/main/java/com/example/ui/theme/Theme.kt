package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.models.MoodTheme

val LocalMoodTheme = staticCompositionLocalOf { MoodTheme.AURORA }

private val PrismShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun PrismLockTheme(
    moodTheme: MoodTheme = MoodTheme.AURORA,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (moodTheme.isDark) {
        darkColorScheme(
            primary = moodTheme.primary,
            onPrimary = Color(0xFF06101D),
            primaryContainer = moodTheme.primary.copy(alpha = 0.18f),
            onPrimaryContainer = moodTheme.primary,
            secondary = moodTheme.secondary,
            onSecondary = Color(0xFF080E1A),
            secondaryContainer = moodTheme.secondary.copy(alpha = 0.18f),
            onSecondaryContainer = moodTheme.onSurface,
            tertiary = moodTheme.tertiary,
            background = moodTheme.background,
            onBackground = moodTheme.onSurface,
            surface = moodTheme.surface,
            onSurface = moodTheme.onSurface,
            surfaceVariant = moodTheme.surfaceElevated,
            onSurfaceVariant = moodTheme.onSurfaceMuted,
            outline = moodTheme.onSurface.copy(alpha = 0.14f),
            outlineVariant = moodTheme.onSurface.copy(alpha = 0.08f),
            error = Color(0xFFF87171),
        )
    } else {
        lightColorScheme(
            primary = moodTheme.primary,
            onPrimary = Color.White,
            primaryContainer = moodTheme.secondary.copy(alpha = 0.14f),
            onPrimaryContainer = moodTheme.primary,
            secondary = moodTheme.secondary,
            onSecondary = Color.White,
            secondaryContainer = moodTheme.surfaceElevated,
            onSecondaryContainer = moodTheme.onSurface,
            tertiary = moodTheme.tertiary,
            background = moodTheme.background,
            onBackground = moodTheme.onSurface,
            surface = moodTheme.surface,
            onSurface = moodTheme.onSurface,
            surfaceVariant = moodTheme.surfaceElevated,
            onSurfaceVariant = moodTheme.onSurfaceMuted,
            outline = moodTheme.onSurface.copy(alpha = 0.14f),
            outlineVariant = moodTheme.onSurface.copy(alpha = 0.08f),
            error = Color(0xFFDC2626),
        )
    }

    CompositionLocalProvider(LocalMoodTheme provides moodTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = PrismShapes,
            content = content
        )
    }
}
