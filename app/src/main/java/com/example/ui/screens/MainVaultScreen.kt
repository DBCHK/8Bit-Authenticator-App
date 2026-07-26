package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeOff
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
import com.example.audio.RetroAudioEngine
import com.example.data.AccountEntity
import com.example.ui.components.CRTScanlineOverlay
import com.example.ui.components.PixelAvatar
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelProgressGauge
import com.example.ui.components.`3d`.PixelCube3D
import com.example.ui.components.`3d`.RetroCard3D
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuthenticatorUiState
import com.example.ui.viewmodel.ViewMode

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

@Composable
fun MainVaultScreen(
    state: AuthenticatorUiState,
    accounts: List<AccountEntity>,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onViewModeSelect: (ViewMode) -> Unit,
    onTogglePin: (Int) -> Unit,
    onDeleteAccount: (AccountEntity) -> Unit,
    onSelectDetailAccount: (AccountEntity) -> Unit,
    onScanQrClick: () -> Unit,
    onAddAccountClick: () -> Unit,
    onSecurityCheckupClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onGoogleBackupClick: () -> Unit = {},
    onDismissNotification: () -> Unit = {}
) {
    val clipboardManager = LocalClipboardManager.current
    val categories = listOf("ALL", "GAMING", "WORK", "PERSONAL", "CRYPTO", "VIP")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_vault_screen")
            .background(RetroBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // GEOMETRIC BALANCE TOP HEADER BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(RetroCyan, shape = RoundedCornerShape(6.dp))
                            .border(2.dp, Color.Black, shape = RoundedCornerShape(6.dp))
                    )
                    Text(
                        text = "PIXI_AUTH",
                        color = RetroCyan,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-0.5).sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Google Backup Status Chip
                    Box(
                        modifier = Modifier
                            .background(RetroSurfaceVariant, shape = RoundedCornerShape(10.dp))
                            .border(2.dp, RetroCyan, shape = RoundedCornerShape(10.dp))
                            .clickable {
                                RetroAudioEngine.playBeep(600f, 20)
                                onGoogleBackupClick()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("G", color = RetroCyan, fontWeight = FontWeight.Black, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                            Text("BACKUP", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(RetroSurfaceVariant, shape = RoundedCornerShape(10.dp))
                            .border(2.dp, Color.Black, shape = RoundedCornerShape(10.dp))
                            .clickable { onSecurityCheckupClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = "Security Check", tint = RetroCyan, modifier = Modifier.size(20.dp))
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(RetroSurfaceVariant, shape = RoundedCornerShape(10.dp))
                            .border(2.dp, Color.Black, shape = RoundedCornerShape(10.dp))
                            .clickable { onToggleSound(!state.isSoundEnabled) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isSoundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                            contentDescription = "Sound Toggle",
                            tint = RetroCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(RetroSurfaceVariant, shape = RoundedCornerShape(10.dp))
                            .border(2.dp, Color.Black, shape = RoundedCornerShape(10.dp))
                            .clickable { onSettingsClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = TextPrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // SYSTEM INTEGRITY & TIMER PROGRESS BANNER (Geometric Balance Style)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RetroSurface, shape = RoundedCornerShape(12.dp))
                    .border(2.dp, Color.Black, shape = RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SYSTEM INTEGRITY",
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "SECURE (${state.remainingSeconds}s)",
                            color = RetroCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Progress Track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .background(Color.Black, shape = RoundedCornerShape(4.dp))
                            .border(1.5.dp, RetroSurfaceVariant, shape = RoundedCornerShape(4.dp))
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(state.progressFraction)
                                .background(RetroCyan, shape = RoundedCornerShape(2.dp))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // View Mode & Search Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Search Input
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("SEARCH ACCOUNTS...", color = TextSecondary, fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = RetroCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RetroCyan,
                        unfocusedBorderColor = Color.Black,
                        focusedContainerColor = RetroSurface,
                        unfocusedContainerColor = RetroSurface,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .border(2.dp, Color.Black, shape = RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.width(8.dp))

                // View Mode Buttons (3D Cards / 3D Cube)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ViewModeButton(
                        icon = Icons.Filled.List,
                        isSelected = state.viewMode == ViewMode.CARDS_3D,
                        onClick = { onViewModeSelect(ViewMode.CARDS_3D) }
                    )
                    ViewModeButton(
                        icon = Icons.Filled.ViewInAr,
                        isSelected = state.viewMode == ViewMode.CUBE_3D,
                        onClick = { onViewModeSelect(ViewMode.CUBE_3D) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val isSelected = cat == state.selectedCategory
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) RetroCyan else RetroSurface,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(2.dp, Color.Black, shape = RoundedCornerShape(10.dp))
                            .clickable {
                                RetroAudioEngine.playBeep(500f, 20)
                                onCategorySelect(cat)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.Black else TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // VAULT MAIN CONTENT AREA
            when (state.viewMode) {
                ViewMode.CUBE_3D -> {
                    PixelCube3D(
                        accounts = accounts,
                        onSelectAccount = onSelectDetailAccount
                    )
                }
                else -> {
                    if (accounts.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(RetroSurface)
                                .border(2.dp, RetroPink)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "NO 2FA KEYS IN VAULT",
                                    color = RetroPink,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "TAP 'SCAN QR' OR 'ADD KEY' TO ADD YOUR FIRST ACCOUNT!",
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(accounts, key = { it.id }) { acc ->
                                RetroCard3D(
                                    account = acc,
                                    remainingSeconds = state.remainingSeconds,
                                    progress = state.progressFraction,
                                    onCopyCode = { code ->
                                        clipboardManager.setText(AnnotatedString(code))
                                    },
                                    onTogglePin = { onTogglePin(acc.id) },
                                    onEdit = { onSelectDetailAccount(acc) },
                                    onDelete = { onDeleteAccount(acc) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Animated CRT Scanline Shader
        CRTScanlineOverlay()

        // BACKUP NOTIFICATION BANNER
        state.backupMessageNotification?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp, start = 20.dp, end = 20.dp)
                    .background(RetroSurface, shape = RoundedCornerShape(12.dp))
                    .border(2.dp, RetroCyan, shape = RoundedCornerShape(12.dp))
                    .clickable { onDismissNotification() }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(RetroCyan, shape = RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("G", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                    Text(
                        text = msg,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissNotification, modifier = Modifier.size(20.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = TextSecondary)
                    }
                }
            }
        }

        // FLOATING ACTION BUTTONS (SCAN QR & ADD KEY)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            PixelButton(
                onClick = onScanQrClick,
                buttonColor = RetroCyan,
                testTag = "scan_qr_fab"
            ) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scan QR", tint = Color.Black)
                Spacer(modifier = Modifier.width(6.dp))
                Text("SCAN CODE", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }

            PixelButton(
                onClick = onAddAccountClick,
                buttonColor = RetroGold,
                testTag = "add_key_fab"
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Key", tint = Color.Black)
                Spacer(modifier = Modifier.width(6.dp))
                Text("ADD CODE", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

@Composable
private fun ViewModeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = androidx.compose.foundation.shape.CutCornerShape(topEnd = 8.dp, bottomStart = 8.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(if (isSelected) RetroCyan else RetroSurface, shape = shape)
            .border(2.dp, if (isSelected) Color.White.copy(alpha = 0.8f) else Color.Black, shape = shape)
            .clickable {
                RetroAudioEngine.playBeep(500f, 20)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) Color.Black else TextPrimary
        )
    }
}
