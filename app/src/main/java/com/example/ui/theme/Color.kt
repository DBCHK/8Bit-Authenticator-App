package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Geometric Balance Palette Defaults
val RetroBackground = Color(0xFF1C1B1F)
val RetroSurface = Color(0xFF313033)
val RetroSurfaceVariant = Color(0xFF49454F)
val RetroBorder = Color(0xFF000000)

val RetroCyan = Color(0xFFD0BCFF)      // Primary Lavender
val RetroPink = Color(0xFFEFB8C8)      // Rose / Pink Accent
val RetroGreen = Color(0xFFB6F0C2)     // Soft Mint Green
val RetroGold = Color(0xFFCCC2DC)      // Secondary Muted Lavender
val RetroPurple = Color(0xFFD0BCFF)
val RetroOrange = Color(0xFFEFB8C8)

val TextPrimary = Color(0xFFE6E1E5)
val TextSecondary = Color(0xFFCAC4D0)
val TextAccent = Color(0xFFD0BCFF)

// Theme Palettes for user selection
data class RetroPalette(
    val name: String,
    val background: Color,
    val surface: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color
)

val GeometricBalancePalette = RetroPalette(
    name = "Geometric Balance",
    background = Color(0xFF1C1B1F),
    surface = Color(0xFF313033),
    primary = Color(0xFFD0BCFF),
    secondary = Color(0xFFCCC2DC),
    accent = Color(0xFFEFB8C8)
)

val CyberArcadePalette = RetroPalette(
    name = "Cyber Arcade",
    background = Color(0xFF090814),
    surface = Color(0xFF141226),
    primary = Color(0xFF00F0FF),
    secondary = Color(0xFFFF2A6D),
    accent = Color(0xFFFFD700)
)

val GameBoyPalette = RetroPalette(
    name = "GameBoy 1989",
    background = Color(0xFF0F380F),
    surface = Color(0xFF306230),
    primary = Color(0xFF9BBC0F),
    secondary = Color(0xFF8BAC0F),
    accent = Color(0xFF9BBC0F)
)

val MatrixGreenPalette = RetroPalette(
    name = "Matrix CRT",
    background = Color(0xFF031003),
    surface = Color(0xFF092009),
    primary = Color(0xFF05FFA1),
    secondary = Color(0xFF00C853),
    accent = Color(0xFFB9F6CA)
)

val NESNeonPalette = RetroPalette(
    name = "NES Neon",
    background = Color(0xFF15002A),
    surface = Color(0xFF2A0054),
    primary = Color(0xFFFF2A6D),
    secondary = Color(0xFF00F0FF),
    accent = Color(0xFF7B2CBF)
)

