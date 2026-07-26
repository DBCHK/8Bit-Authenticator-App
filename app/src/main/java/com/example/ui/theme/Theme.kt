package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalRetroPalette = staticCompositionLocalOf { GeometricBalancePalette }

val RetroBackground: Color
    @Composable get() = LocalRetroPalette.current.background

val RetroSurface: Color
    @Composable get() = LocalRetroPalette.current.surface

val RetroSurfaceVariant: Color
    @Composable get() = LocalRetroPalette.current.surface.copy(alpha = 0.85f)

val RetroCyan: Color
    @Composable get() = LocalRetroPalette.current.primary

val RetroPink: Color
    @Composable get() = LocalRetroPalette.current.secondary

val RetroGold: Color
    @Composable get() = LocalRetroPalette.current.accent

val RetroGreen: Color
    @Composable get() = if (LocalRetroPalette.current == MatrixGreenPalette || LocalRetroPalette.current == GameBoyPalette) LocalRetroPalette.current.primary else Color(0xFF00FF9D)

val RetroPurple: Color
    @Composable get() = LocalRetroPalette.current.accent

val RetroOrange: Color
    @Composable get() = LocalRetroPalette.current.secondary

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
        surfaceVariant = palette.surface.copy(alpha = 0.85f),
        onBackground = TextPrimary,
        onSurface = TextPrimary,
        onSurfaceVariant = TextSecondary
    )

    CompositionLocalProvider(LocalRetroPalette provides palette) {
        MaterialTheme(
            colorScheme = customColorScheme,
            typography = Typography,
            content = content
        )
    }
}
