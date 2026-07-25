package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = RetroCyan,
    onPrimary = Color.Black,
    secondary = RetroPink,
    onSecondary = Color.White,
    tertiary = RetroGold,
    background = RetroBackground,
    surface = RetroSurface,
    surfaceVariant = RetroSurfaceVariant,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun RetroAuthenticatorTheme(
    palette: RetroPalette = GeometricBalancePalette,
    content: @Composable () -> Unit
) {
    val customColorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = Color.Black,
        secondary = palette.secondary,
        onSecondary = Color.White,
        tertiary = palette.accent,
        background = palette.background,
        surface = palette.surface,
        onBackground = TextPrimary,
        onSurface = TextPrimary
    )

    MaterialTheme(
        colorScheme = customColorScheme,
        typography = Typography,
        content = content
    )
}
