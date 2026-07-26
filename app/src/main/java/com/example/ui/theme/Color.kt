package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Cyberpunk Palette Defaults
val RetroBorder = Color(0xFF000000)

val TextPrimary = Color(0xFFF0F6FC)
val TextSecondary = Color(0xFF9AA5B5)
val TextAccent = Color(0xFF00F0FF)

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
    name = "Cyberpunk 2077",
    background = Color(0xFF0A0C14),
    surface = Color(0xFF121824),
    primary = Color(0xFF00F0FF),  // Electric Neon Cyan
    secondary = Color(0xFFFF007A),// Neon Cyber Magenta
    accent = Color(0xFFFFE600)   // High-Vis Electric Yellow
)

val CyberArcadePalette = RetroPalette(
    name = "Neon Synthwave",
    background = Color(0xFF080614),
    surface = Color(0xFF140F2A),
    primary = Color(0xFF00F0FF),
    secondary = Color(0xFFFF2A6D),
    accent = Color(0xFFFFE600)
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

val AllRetroPalettes = listOf(
    GeometricBalancePalette,
    CyberArcadePalette,
    GameBoyPalette,
    MatrixGreenPalette,
    NESNeonPalette
)


