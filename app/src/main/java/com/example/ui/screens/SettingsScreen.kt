package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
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
import com.example.audio.RetroAudioEngine
import com.example.ui.components.PixelButton
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    currentPalette: RetroPalette,
    isSoundEnabled: Boolean,
    isMasterPinEnabled: Boolean,
    onPaletteSelect: (RetroPalette) -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onMasterPinToggle: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenGoogleBackup: () -> Unit = {}
) {
    val palettes = listOf(GeometricBalancePalette, CyberArcadePalette, GameBoyPalette, MatrixGreenPalette, NESNeonPalette)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen")
            .background(RetroBackground)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelButton(onClick = onBack, buttonColor = RetroSurfaceVariant) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = RetroCyan)
                }
                Text(
                    text = "VAULT SETTINGS",
                    color = RetroGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 8-Bit Theme Selection
            Text("8-BIT VISUAL PALETTE:", color = RetroCyan, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(palettes) { pal ->
                    val isSelected = pal.name == currentPalette.name
                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .background(pal.background)
                            .border(2.dp, if (isSelected) RetroGold else Color.DarkGray)
                            .clickable {
                                RetroAudioEngine.playBeep(600f, 30)
                                onPaletteSelect(pal)
                            }
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = pal.name.uppercase(),
                                color = pal.primary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(14.dp).background(pal.primary))
                                Box(modifier = Modifier.size(14.dp).background(pal.secondary))
                                Box(modifier = Modifier.size(14.dp).background(pal.accent))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Audio Sound FX Toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RetroSurface)
                    .border(2.dp, RetroCyan)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null, tint = RetroCyan)
                        Column {
                            Text("8-BIT CHIPTUNE AUDIO", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text("SYNTH SQUARE WAVE SOUNDS", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                    Switch(
                        checked = isSoundEnabled,
                        onCheckedChange = {
                            onSoundToggle(it)
                            if (it) RetroAudioEngine.playBeep(880f, 50)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = RetroCyan,
                            checkedTrackColor = RetroSurfaceVariant
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Master PIN Security Lock
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RetroSurface)
                    .border(2.dp, RetroGold)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = RetroGold)
                        Column {
                            Text("MASTER PIN PROTECTION", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text("REQUIRE RETRO PIN ON LAUNCH", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                    Switch(
                        checked = isMasterPinEnabled,
                        onCheckedChange = {
                            onMasterPinToggle(it)
                            RetroAudioEngine.playBeep(700f, 40)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = RetroGold,
                            checkedTrackColor = RetroSurfaceVariant
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Google Account Backup & Cloud Restore
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RetroSurface, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .border(2.dp, Color.Black, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(RetroCyan, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                .border(1.5.dp, Color.Black, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("G", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
                        }
                        Column {
                            Text("GOOGLE ACCOUNT BACKUP", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text("AUTO-RESTORE 2FA KEYS ON REINSTALL", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                    PixelButton(
                        onClick = {
                            RetroAudioEngine.playBeep(600f, 30)
                            onOpenGoogleBackup()
                        },
                        buttonColor = RetroCyan
                    ) {
                        Text("MANAGE", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}
