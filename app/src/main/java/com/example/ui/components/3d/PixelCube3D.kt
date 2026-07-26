package com.example.ui.components.`3d`

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.RetroAudioEngine
import com.example.data.AccountEntity
import com.example.totp.TotpGenerator
import com.example.ui.components.PixelAvatar
import com.example.ui.theme.*

/**
 * 3D Interactive Pixel Vault Cube that renders 2FA account faces in real-time 3D perspective.
 * Users can swipe/drag to rotate the cube in 3D space!
 */
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun PixelCube3D(
    accounts: List<AccountEntity>,
    onSelectAccount: (AccountEntity) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth().height(280.dp)
) {
    var rotationX by remember { mutableStateOf(-15f) }
    var rotationY by remember { mutableStateOf(25f) }
    var autoSpin by remember { mutableStateOf(true) }

    val infiniteTransition = rememberInfiniteTransition(label = "cube_spin")
    val autoAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auto_angle"
    )

    val currentRotY = if (autoSpin) (rotationY + autoAngle) % 360f else rotationY

    val currentFaceIndex = remember(currentRotY) {
        val normalized = ((currentRotY % 360f) + 360f) % 360f
        when {
            normalized in 315f..360f || normalized in 0f..45f -> 0
            normalized in 45f..135f -> 1
            normalized in 135f..225f -> 2
            else -> 3
        }
    }

    val containerShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .testTag("3d_pixel_cube")
            .background(Color.Black, shape = containerShape)
            .border(3.dp, RetroCyan, shape = containerShape)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, _, _ ->
                    autoSpin = false
                    rotationY += pan.x * 0.5f
                    rotationX = (rotationX - pan.y * 0.5f).coerceIn(-60f, 60f)
                    RetroAudioEngine.playBeep(440f, 20)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // 3D Grid Background Lines
        val cyan = RetroCyan
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 20.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = cyan.copy(alpha = 0.15f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = cyan.copy(alpha = 0.15f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }

        // 3D Rotating Vault Container
        Box(
            modifier = Modifier
                .size(180.dp)
                .graphicsLayer {
                    this.rotationX = rotationX
                    this.rotationY = currentRotY
                    this.cameraDistance = 16f * density
                    this.transformOrigin = TransformOrigin.Center
                }
                .background(RetroSurface)
                .border(3.dp, RetroGold)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            val activeAccount = accounts.getOrNull(currentFaceIndex % accounts.size.coerceAtLeast(1))

            if (activeAccount != null) {
                val totpCode = remember(System.currentTimeMillis() / 30000L, activeAccount.secret) {
                    TotpGenerator.generateTotp(activeAccount.secret)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            onSelectAccount(activeAccount)
                        }
                ) {
                    PixelAvatar(
                        avatarType = activeAccount.pixelAvatar,
                        modifier = Modifier.size(36.dp),
                        tint = RetroCyan
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = activeAccount.issuer.uppercase(),
                        color = RetroGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${totpCode.take(3)} ${totpCode.drop(3)}",
                        color = RetroCyan,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "TAP 3D VAULT",
                        color = RetroPink,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                Text(
                    text = "3D VAULT\nEMPTY",
                    color = RetroPink,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 3D Controls hint label
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.8f))
                .border(1.dp, RetroCyan)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (autoSpin) "DRAG TO ROTATE 3D CUBE" else "3D TOUCH ACTIVE",
                color = RetroGreen,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
