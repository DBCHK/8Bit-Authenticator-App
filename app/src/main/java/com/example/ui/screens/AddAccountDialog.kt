package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.RetroAudioEngine
import com.example.ui.components.PixelAvatar
import com.example.ui.components.PixelButton
import com.example.ui.theme.*

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

@Composable
fun AddAccountDialog(
    onDismiss: () -> Unit,
    onAdd: (issuer: String, accountName: String, secret: String, category: String, avatar: String) -> Unit
) {
    var issuer by remember { mutableStateOf("") }
    var accountName by remember { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }
    var selectedAvatar by remember { mutableStateOf("KEY") }

    val avatars = listOf("KEY", "GOOGLE", "GITHUB", "DISCORD", "NINTENDO", "TWITCH", "AWS", "GAMEBOY")
    val categories = listOf("Personal", "Work", "Gaming", "Crypto", "VIP")
    val dialogShape = RoundedCornerShape(18.dp)

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_account_dialog")
                .background(RetroSurface, shape = dialogShape)
                .border(3.dp, Color.Black, shape = dialogShape)
                .clip(dialogShape)
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ADD 2FA CODE",
                        color = RetroCyan,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = RetroPink)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = issuer,
                    onValueChange = { issuer = it },
                    label = { Text("SERVICE / ISSUER (e.g. Google)", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RetroCyan,
                        unfocusedBorderColor = Color.Black,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color.Black, shape = RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it },
                    label = { Text("ACCOUNT NAME (e.g. user@email.com)", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RetroCyan,
                        unfocusedBorderColor = Color.Black,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color.Black, shape = RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = secret,
                    onValueChange = { secret = it },
                    label = { Text("SECRET KEY (Base32, e.g. JBSWY3DPEHPK3PXP)", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RetroCyan,
                        unfocusedBorderColor = Color.Black,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color.Black, shape = RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("PICK 8-BIT AVATAR:", color = RetroCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(avatars) { av ->
                        val isSelected = av == selectedAvatar
                        Box(
                            modifier = Modifier
                                .border(2.dp, if (isSelected) RetroGold else Color.DarkGray)
                                .clickable {
                                    selectedAvatar = av
                                    RetroAudioEngine.playBeep(500f, 20)
                                }
                                .padding(4.dp)
                        ) {
                            PixelAvatar(avatarType = av, tint = if (isSelected) RetroGold else TextSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("CATEGORY:", color = RetroCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        val isSelected = cat == category
                        Box(
                            modifier = Modifier
                                .background(if (isSelected) RetroCyan else RetroSurfaceVariant)
                                .border(1.dp, Color.Black)
                                .clickable {
                                    category = cat
                                    RetroAudioEngine.playBeep(500f, 20)
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = cat.uppercase(),
                                color = if (isSelected) Color.Black else TextPrimary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    PixelButton(
                        onClick = {
                            if (secret.isNotBlank()) {
                                onAdd(
                                    issuer.ifBlank { "Custom Service" },
                                    accountName.ifBlank { "account@vault" },
                                    secret,
                                    category,
                                    selectedAvatar
                                )
                            }
                        },
                        buttonColor = RetroGreen
                    ) {
                        Text("SAVE 2FA KEY", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}
