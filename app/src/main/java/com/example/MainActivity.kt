package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.RetroAudioEngine
import com.example.ui.screens.AccountDetailDialog
import com.example.ui.screens.AddAccountDialog
import com.example.ui.screens.GoogleBackupDialog
import com.example.ui.screens.MainVaultScreen
import com.example.ui.screens.SecurityCheckupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.scan.QrScannerScreen
import com.example.ui.theme.RetroAuthenticatorTheme
import com.example.ui.viewmodel.AuthenticatorViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AuthenticatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val accounts by viewModel.accounts.collectAsStateWithLifecycle()

            RetroAuthenticatorTheme(palette = uiState.selectedTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BoxWithPadding(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when {
                            uiState.isScanningQr -> {
                                QrScannerScreen(
                                    onCodeScanned = { rawCode ->
                                        val success = viewModel.parseAndAddOtpAuthUri(rawCode)
                                        if (success) {
                                            RetroAudioEngine.playSuccess()
                                            Toast.makeText(
                                                this@MainActivity,
                                                "★ 2FA ACCOUNT ADDED TO VAULT! +100 XP ★",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            Toast.makeText(
                                                this@MainActivity,
                                                "INVALID 2FA QR FORMAT",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    onManualEntry = {
                                        viewModel.setScanningQr(false)
                                        viewModel.setAddingAccount(true)
                                    },
                                    onBack = {
                                        viewModel.setScanningQr(false)
                                    }
                                )
                            }

                            uiState.isSecurityCheckupOpen -> {
                                SecurityCheckupScreen(
                                    accounts = accounts,
                                    securityXp = uiState.securityXp,
                                    onBack = { viewModel.setSecurityCheckupOpen(false) }
                                )
                            }

                            uiState.isSettingsOpen -> {
                                SettingsScreen(
                                    currentPalette = uiState.selectedTheme,
                                    isSoundEnabled = uiState.isSoundEnabled,
                                    isMasterPinEnabled = uiState.isMasterPinEnabled,
                                    onPaletteSelect = { viewModel.setTheme(it) },
                                    onSoundToggle = { viewModel.toggleSound(it) },
                                    onMasterPinToggle = { viewModel.toggleMasterPin(it) },
                                    onBack = { viewModel.setSettingsOpen(false) },
                                    onOpenGoogleBackup = { viewModel.setGoogleBackupDialogOpen(true) }
                                )
                            }

                            else -> {
                                MainVaultScreen(
                                    state = uiState,
                                    accounts = accounts,
                                    onSearchChange = { viewModel.setSearchQuery(it) },
                                    onCategorySelect = { viewModel.setCategory(it) },
                                    onViewModeSelect = { viewModel.setViewMode(it) },
                                    onTogglePin = { viewModel.togglePin(it) },
                                    onDeleteAccount = { viewModel.deleteAccount(it) },
                                    onSelectDetailAccount = { viewModel.setActiveDetailAccount(it) },
                                    onScanQrClick = { viewModel.setScanningQr(true) },
                                    onAddAccountClick = { viewModel.setAddingAccount(true) },
                                    onSecurityCheckupClick = { viewModel.setSecurityCheckupOpen(true) },
                                    onSettingsClick = { viewModel.setSettingsOpen(true) },
                                    onToggleSound = { viewModel.toggleSound(it) },
                                    onGoogleBackupClick = { viewModel.setGoogleBackupDialogOpen(true) },
                                    onDismissNotification = { viewModel.clearBackupNotification() }
                                )
                            }
                        }

                        // Dialogs
                        if (uiState.isAddingAccount) {
                            AddAccountDialog(
                                onDismiss = { viewModel.setAddingAccount(false) },
                                onAdd = { issuer, name, secret, cat, av ->
                                    viewModel.addAccount(issuer, name, secret, cat, av)
                                    Toast.makeText(this@MainActivity, "2FA KEY SAVED!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }

                        if (uiState.isGoogleBackupDialogOpen) {
                            GoogleBackupDialog(
                                googleEmail = uiState.googleAccountEmail ?: "emailfordbchk@gmail.com",
                                isAutoBackupEnabled = uiState.isGoogleAutoBackupEnabled,
                                lastBackupTime = uiState.lastGoogleBackupTime,
                                backupCount = uiState.googleBackupAccountCount,
                                onDismiss = { viewModel.setGoogleBackupDialogOpen(false) },
                                onUpdateEmail = { viewModel.setGoogleAccountEmail(it) },
                                onToggleAutoBackup = { viewModel.toggleGoogleAutoBackup(it) },
                                onBackupNow = { viewModel.saveToGoogleCloudBackup() },
                                onRestoreNow = { viewModel.restoreFromGoogleCloudBackup() }
                            )
                        }

                        uiState.activeDetailAccount?.let { acc ->
                            AccountDetailDialog(
                                account = acc,
                                remainingSeconds = uiState.remainingSeconds,
                                progress = uiState.progressFraction,
                                onDismiss = { viewModel.setActiveDetailAccount(null) },
                                onDelete = { viewModel.deleteAccount(acc) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxWithPadding(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        content()
    }
}
