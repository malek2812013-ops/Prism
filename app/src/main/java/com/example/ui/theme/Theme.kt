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
import com.example.models.ClockFontChoice
import com.example.models.CustomMonetPalette
import com.example.models.MoodTheme

val LocalMoodTheme = staticCompositionLocalOf { MoodTheme.AURORA }
val LocalMonetPalette = staticCompositionLocalOf { CustomMonetPalette() }

private val PrismShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun PrismLockTheme(
    moodTheme: MoodTheme = MoodTheme.AURORA,
    monetPalette: CustomMonetPalette = CustomMonetPalette(),
    launcherFont: ClockFontChoice = ClockFontChoice.OUTFIT,
    content: @Composable () -> Unit,
) {
    val activePrimary = if (monetPalette.enabled) Color(monetPalette.primaryHex) else moodTheme.primary
    val activeSecondary = if (monetPalette.enabled) Color(monetPalette.secondaryHex) else moodTheme.secondary
    val activeTertiary = if (monetPalette.enabled) Color(monetPalette.tertiaryHex) else moodTheme.tertiary

    val colorScheme = if (moodTheme.isDark) {
        darkColorScheme(
            primary = activePrimary,
            onPrimary = Color(0xFF06101D),
            primaryContainer = activePrimary.copy(alpha = 0.18f),
            onPrimaryContainer = activePrimary,
            secondary = activeSecondary,
            onSecondary = Color(0xFF080E1A),
            secondaryContainer = activeSecondary.copy(alpha = 0.18f),
            onSecondaryContainer = moodTheme.onSurface,
            tertiary = activeTertiary,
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
            primary = activePrimary,
            onPrimary = Color.White,
            primaryContainer = activeSecondary.copy(alpha = 0.14f),
            onPrimaryContainer = activePrimary,
            secondary = activeSecondary,
            onSecondary = Color.White,
            secondaryContainer = moodTheme.surfaceElevated,
            onSecondaryContainer = moodTheme.onSurface,
            tertiary = activeTertiary,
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

    CompositionLocalProvider(
        LocalMoodTheme provides moodTheme,
        LocalMonetPalette provides monetPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography.withFontFamily(launcherFontFamily(launcherFont)),
            shapes = PrismShapes,
            content = content
        )
    }
}
