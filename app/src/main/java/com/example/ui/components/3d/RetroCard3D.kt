package com.example.ui.components.`3d`

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.RetroAudioEngine
import com.example.data.AccountEntity
import com.example.totp.TotpGenerator
import com.example.ui.components.PixelAvatar
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelProgressGauge
import com.example.ui.theme.*

/**
 * Interactive 3D Perspective Card with 180° Flip Animation & Tactile 3D Depth.
 */
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

@Composable
fun RetroCard3D(
    account: AccountEntity,
    remainingSeconds: Int,
    progress: Float,
    onCopyCode: (String) -> Unit,
    onTogglePin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFlipped by remember { mutableStateOf(false) }
    var copiedAnimation by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val cardShape = RoundedCornerShape(18.dp)

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "card_flip_3d"
    )

    val currentTotp = remember(remainingSeconds / account.period, account.secret, account.counter) {
        if (account.type == "HOTP") {
            TotpGenerator.generateHotp(account.secret, account.counter, account.digits, account.algorithm)
        } else {
            TotpGenerator.generateTotp(account.secret, System.currentTimeMillis() / 1000L, account.period, account.digits, account.algorithm)
        }
    }

    LaunchedEffect(copiedAnimation) {
        if (copiedAnimation) {
            kotlinx.coroutines.delay(1800)
            copiedAnimation = false
        }
    }

    // 3D Shadow Layer + Perspective Card Container
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("retro_card_3d_${account.id}")
            .padding(bottom = 10.dp, end = 6.dp)
    ) {
        // Hard 8-bit black 3D shadow offset (Geometric Balance)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 6.dp, y = 6.dp)
                .background(Color.Black, shape = cardShape)
        )

        // Main 3D Flipping Card Body
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 14f * density
                }
                .background(RetroSurface, shape = cardShape)
                .border(4.dp, Color.Black, shape = cardShape)
                .clip(cardShape)
                .padding(16.dp)
        ) {
            if (rotation <= 90f) {
                // FRONT FACE
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixelAvatar(
                                avatarType = account.pixelAvatar,
                                modifier = Modifier.size(36.dp),
                                tint = RetroCyan
                            )
                            Column {
                                Text(
                                    text = account.issuer.uppercase(),
                                    color = RetroCyan,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = account.accountName,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // "TAP TO COPY" Badge (Geometric Balance Rose Badge)
                            Box(
                                modifier = Modifier
                                    .background(RetroPink, shape = RoundedCornerShape(6.dp))
                                    .border(1.5.dp, Color.Black, shape = RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (copiedAnimation) "COPIED!" else "TAP TO COPY",
                                    color = Color(0xFF492532),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            IconButton(onClick = {
                                RetroAudioEngine.playBeep(520f, 30)
                                onTogglePin()
                            }) {
                                Icon(
                                    imageVector = if (account.isPinned) Icons.Filled.Pin else Icons.Outlined.Pin,
                                    contentDescription = "Pin",
                                    tint = if (account.isPinned) RetroGold else TextSecondary
                                )
                            }
                            IconButton(onClick = {
                                RetroAudioEngine.playBeep(700f, 40)
                                isFlipped = !isFlipped
                            }) {
                                Icon(
                                    imageVector = Icons.Filled.Flip,
                                    contentDescription = "3D Flip",
                                    tint = RetroCyan
                                )
                            }
                            IconButton(onClick = {
                                RetroAudioEngine.playBeep(400f, 30)
                                showDeleteConfirm = true
                            }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete Account",
                                    tint = RetroPink
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 6-Digit TOTP Code & Copy Action Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val formattedCode = if (currentTotp.length == 6) {
                            "${currentTotp.take(3)} ${currentTotp.drop(3)}"
                        } else currentTotp

                        Column {
                            Text(
                                text = formattedCode,
                                color = if (remainingSeconds <= 5) RetroPink else RetroCyan,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 3.sp
                            )
                        }

                        // Copy Action Button
                        Box(
                            modifier = Modifier
                                .background(
                                    if (copiedAnimation) RetroGreen else RetroCyan,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(2.dp, Color.Black, shape = RoundedCornerShape(10.dp))
                                .clickable {
                                    copiedAnimation = true
                                    RetroAudioEngine.playSuccess()
                                    onCopyCode(currentTotp)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (copiedAnimation) "COPIED" else "COPY",
                                    color = Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 30s Segmented Countdown Bar
                    PixelProgressGauge(
                        progress = progress,
                        remainingSeconds = remainingSeconds
                    )
                }
            } else {
                // BACK FACE (Mirrored horizontal rotation for clean flip text)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { rotationY = 180f }
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "3D KEY VAULT INFO",
                                color = RetroGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            IconButton(onClick = {
                                RetroAudioEngine.playBeep(700f, 40)
                                isFlipped = !isFlipped
                            }) {
                                Icon(
                                    imageVector = Icons.Filled.Flip,
                                    contentDescription = "Flip Back",
                                    tint = RetroCyan
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "SECRET: ${account.secret.take(6)}••••••••",
                            color = RetroGreen,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "ALGO: ${account.algorithm} | PERIOD: ${account.period}s | TYPE: ${account.type}",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(RetroSurfaceVariant, shape = RoundedCornerShape(8.dp))
                                    .border(1.5.dp, RetroPink, shape = RoundedCornerShape(8.dp))
                                    .clickable {
                                        RetroAudioEngine.playBeep(400f, 30)
                                        showDeleteConfirm = true
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete",
                                        tint = RetroPink,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("DELETE", color = RetroPink, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .background(RetroCyan)
                                    .border(1.dp, Color.Black)
                                    .clickable {
                                        RetroAudioEngine.playBeep(600f, 30)
                                        onEdit()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Edit",
                                        tint = Color.Black,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("EDIT", color = Color.Black, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        Dialog(onDismissRequest = { showDeleteConfirm = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RetroSurface, shape = RoundedCornerShape(18.dp))
                    .border(3.dp, Color.Black, shape = RoundedCornerShape(18.dp))
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "DELETE 2FA KEY?",
                        color = RetroPink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Remove ${account.issuer} (${account.accountName}) from your vault?",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PixelButton(
                            onClick = { showDeleteConfirm = false },
                            buttonColor = RetroSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("CANCEL", color = TextPrimary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }

                        PixelButton(
                            onClick = {
                                showDeleteConfirm = false
                                RetroAudioEngine.playBeep(300f, 50)
                                onDelete()
                            },
                            buttonColor = RetroPink,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("DELETE", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}
