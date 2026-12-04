package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NeuroWaveDarkColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = ObsidianBase,
    primaryContainer = Color(0xFF0E3A3B),
    onPrimaryContainer = Color(0xFF9DF7EC),
    secondary = AccentSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF231C4A),
    onSecondaryContainer = Color(0xFFD6CCFF),
    tertiary = AccentTertiary,
    onTertiary = ObsidianBase,
    tertiaryContainer = Color(0xFF152954),
    onTertiaryContainer = Color(0xFFC9DBFF),
    background = ObsidianBase,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBase,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = Color(0xFF1F2D4A),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1A253B),
    error = DangerRed,
    onError = Color.White
)

@Composable
fun NeuroWaveTheme(
    accentColor: Color = AccentPrimary,
    content: @Composable () -> Unit
) {
    val colorScheme = NeuroWaveDarkColorScheme.copy(
        primary = accentColor
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NeuroWaveTypography,
        content = content
    )
}
