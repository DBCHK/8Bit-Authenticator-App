package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.RetroAudioEngine
import com.example.ui.theme.*

import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * Geometric Balance 8-Bit Border Box with rounded 2xl corners and hard 6.dp offset drop shadow.
 */
@Composable
fun PixelBorderBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color = RetroSurface,
    borderColor: Color = Color.Black,
    accentColor: Color = RetroCyan,
    shadowOffset: Dp = 6.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .background(Color.Black, shape = shape) // Hard offset drop shadow
            .offset(x = (-shadowOffset), y = (-shadowOffset))
            .background(backgroundColor, shape = shape)
            .border(3.dp, borderColor, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Interactive 8-Bit Pixel Button with Geometric Balance rounded 2xl styling and tactile press offset.
 */
@Composable
fun PixelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonColor: Color = RetroCyan,
    textColor: Color = Color.Black,
    enabled: Boolean = true,
    testTag: String = "pixel_button",
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffset = if (isPressed && enabled) 3.dp else 0.dp
    val shape = RoundedCornerShape(16.dp)

    LaunchedEffect(isPressed) {
        if (isPressed && enabled) {
            RetroAudioEngine.playBeep(660f, 40)
        }
    }

    Box(
        modifier = modifier
            .testTag(testTag)
            .offset(x = pressOffset, y = pressOffset)
            .background(Color.Black, shape = shape)
            .border(3.dp, Color.Black, shape = shape)
            .clip(shape)
            .background(if (enabled) buttonColor else Color.Gray)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) {
                RetroAudioEngine.playBeep(880f, 50)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}

/**
 * Pixelated Avatar Icon drawn on Canvas (8x8 pixel sprite art!).
 */
@Composable
fun PixelAvatar(
    avatarType: String,
    modifier: Modifier = Modifier.size(40.dp),
    tint: Color = RetroCyan
) {
    Box(
        modifier = modifier
            .background(Color.Black)
            .border(2.dp, tint)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pixelSize = size.width / 8f

            fun drawPixel(x: Int, y: Int, color: Color) {
                drawRect(
                    color = color,
                    topLeft = Offset(x * pixelSize, y * pixelSize),
                    size = Size(pixelSize, pixelSize)
                )
            }

            when (avatarType.uppercase()) {
                "GOOGLE" -> {
                    // 8x8 Google 'G'
                    val gMap = arrayOf(
                        "01111110",
                        "11000000",
                        "11001111",
                        "11000011",
                        "11000011",
                        "11000011",
                        "11001111",
                        "01111110"
                    )
                    for (r in 0..7) {
                        for (c in 0..7) {
                            if (gMap[r][c] == '1') drawPixel(c, r, tint)
                        }
                    }
                }
                "GITHUB" -> {
                    // 8x8 Octocat Pixel
                    val catMap = arrayOf(
                        "01000010",
                        "11100111",
                        "11111111",
                        "10111101",
                        "11111111",
                        "01111110",
                        "00111100",
                        "01011010"
                    )
                    for (r in 0..7) {
                        for (c in 0..7) {
                            if (catMap[r][c] == '1') drawPixel(c, r, tint)
                        }
                    }
                }
                "DISCORD" -> {
                    // 8x8 Discord Wumpus / Controller
                    val dMap = arrayOf(
                        "01111110",
                        "11111111",
                        "11011011",
                        "11111111",
                        "11111111",
                        "11000011",
                        "01100110",
                        "00100100"
                    )
                    for (r in 0..7) {
                        for (c in 0..7) {
                            if (dMap[r][c] == '1') drawPixel(c, r, tint)
                        }
                    }
                }
                "NINTENDO" -> {
                    // Game Pad
                    val padMap = arrayOf(
                        "00000000",
                        "01111110",
                        "11011111",
                        "11111111",
                        "11111101",
                        "01111110",
                        "00000000",
                        "00000000"
                    )
                    for (r in 0..7) {
                        for (c in 0..7) {
                            if (padMap[r][c] == '1') drawPixel(c, r, tint)
                        }
                    }
                }
                else -> {
                    // Default 8x8 Key / Padlock
                    val keyMap = arrayOf(
                        "00111100",
                        "01000010",
                        "01000010",
                        "00111100",
                        "00011000",
                        "00011100",
                        "00011000",
                        "00011100"
                    )
                    for (r in 0..7) {
                        for (c in 0..7) {
                            if (keyMap[r][c] == '1') drawPixel(c, r, tint)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Animated CRT Retro Scanlines Overlay.
 */
@Composable
fun CRTScanlineOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "crt_scan")
    val alphaAnim by transition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crt_alpha"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val scanlineSpacing = 6.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawRect(
                color = Color.Black.copy(alpha = alphaAnim),
                topLeft = Offset(0f, y),
                size = Size(size.width, 2.dp.toPx())
            )
            y += scanlineSpacing
        }
    }
}

/**
 * Pixelated Segmented Fuel Gauge for 30s TOTP Timer.
 */
@Composable
fun PixelProgressGauge(
    progress: Float, // 1.0 -> 0.0
    remainingSeconds: Int,
    modifier: Modifier = Modifier.fillMaxWidth().height(16.dp)
) {
    val barColor = when {
        remainingSeconds <= 5 -> RetroPink
        remainingSeconds <= 12 -> RetroGold
        else -> RetroCyan
    }

    Box(
        modifier = modifier
            .background(Color.Black)
            .border(2.dp, Color.Black)
            .padding(2.dp)
            .background(RetroSurfaceVariant)
    ) {
        val totalSegments = 15
        val filledSegments = (progress * totalSegments).toInt().coerceIn(0, totalSegments)

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (i in 0 until totalSegments) {
                val isFilled = i < filledSegments
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (isFilled) barColor else Color.DarkGray.copy(alpha = 0.4f))
                )
            }
        }
    }
}
