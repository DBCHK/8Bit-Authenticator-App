package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.RetroAudioEngine
import com.example.data.AccountEntity
import com.example.totp.TotpGenerator
import com.example.ui.components.PixelAvatar
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelProgressGauge
import com.example.ui.scan.QrCodeGenerator
import com.example.ui.theme.*

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

@Composable
fun AccountDetailDialog(
    account: AccountEntity,
    remainingSeconds: Int,
    progress: Float,
    onDismiss: () -> Unit,
    onDelete: () -> Unit = {}
) {
    val clipboardManager = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf(false) }
    val dialogShape = RoundedCornerShape(18.dp)

    val totpCode = remember(remainingSeconds / account.period, account.secret) {
        TotpGenerator.generateTotp(account.secret, System.currentTimeMillis() / 1000L, account.period, account.digits, account.algorithm)
    }

    val otpUri = remember(account) {
        "otpauth://totp/${account.issuer}:${account.accountName}?secret=${account.secret}&issuer=${account.issuer}&algorithm=${account.algorithm}&digits=${account.digits}&period=${account.period}"
    }

    val qrBitmap = remember(otpUri) {
        QrCodeGenerator.generateQrBitmap(otpUri, 280, 280)
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("account_detail_dialog")
                .background(RetroSurface, shape = dialogShape)
                .border(3.dp, Color.Black, shape = dialogShape)
                .clip(dialogShape)
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PixelAvatar(avatarType = account.pixelAvatar, tint = RetroCyan)
                        Text(
                            text = account.issuer.uppercase(),
                            color = RetroCyan,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = RetroPink)
                    }
                }

                Text(
                    text = account.accountName,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Enlarged 8-Bit TOTP Display
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black, shape = RoundedCornerShape(12.dp))
                        .border(2.dp, RetroCyan, shape = RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${totpCode.take(3)} ${totpCode.drop(3)}",
                            color = RetroCyan,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        PixelProgressGauge(progress = progress, remainingSeconds = remainingSeconds)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ZXing 3D QR Barcode Image
                if (qrBitmap != null) {
                    Box(
                        modifier = Modifier
                            .background(Color.White)
                            .border(3.dp, Color.Black)
                            .padding(8.dp)
                    ) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "2FA QR Code",
                            modifier = Modifier.size(160.dp)
                        )
                    }
                    Text(
                        text = "SCAN QR TO EXPORT / IMPORT TO OTHER DEVICE",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PixelButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(totpCode))
                            copiedNotice = true
                            RetroAudioEngine.playSuccess()
                        },
                        buttonColor = RetroGreen,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (copiedNotice) "COPIED!" else "COPY CODE",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }

                    PixelButton(
                        onClick = {
                            RetroAudioEngine.playBeep(300f, 50)
                            onDelete()
                            onDismiss()
                        },
                        buttonColor = RetroPink,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DELETE",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
