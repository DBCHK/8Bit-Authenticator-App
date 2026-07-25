package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountEntity
import com.example.ui.components.PixelBorderBox
import com.example.ui.components.PixelButton
import com.example.ui.theme.*

@Composable
fun SecurityCheckupScreen(
    accounts: List<AccountEntity>,
    securityXp: Int,
    onBack: () -> Unit
) {
    val totalAccounts = accounts.size
    val shortKeysCount = accounts.count { it.secret.length < 12 }
    val defaultAlgoCount = accounts.count { it.algorithm == "SHA1" }
    val securityScore = remember(totalAccounts, shortKeysCount) {
        if (totalAccounts == 0) 50
        else (100 - (shortKeysCount * 10)).coerceIn(30, 100)
    }

    val rankTitle = when {
        securityScore >= 90 -> "S-RANK CYBER FORTRESS"
        securityScore >= 75 -> "A-RANK RETRO GUARDIAN"
        securityScore >= 60 -> "B-RANK SECURE PILOT"
        else -> "C-RANK RECRUIT"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("security_checkup_screen")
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
                    text = "VAULT SECURITY CHECK",
                    color = RetroGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Score Banner
            PixelBorderBox(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = RetroSurface,
                borderColor = RetroGold
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Shield",
                        tint = RetroGold,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$securityScore / 100",
                        color = RetroCyan,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = rankTitle,
                        color = RetroPink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "TOTAL RETRO XP: $securityXp PTS",
                        color = RetroGreen,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("SECURITY METRICS:", color = RetroCyan, fontSize = 12.sp, fontFamily = FontFamily.Monospace)

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    MetricItem(
                        title = "TOTAL PROTECTED ACCOUNTS",
                        status = "$totalAccounts ACTIVE 2FA KEYS",
                        isGood = totalAccounts > 0
                    )
                }
                item {
                    MetricItem(
                        title = "SECRET KEY STRENGTH",
                        status = if (shortKeysCount == 0) "ALL KEYS > 12 CHARS" else "$shortKeysCount SHORT KEYS DETECTED",
                        isGood = shortKeysCount == 0
                    )
                }
                item {
                    MetricItem(
                        title = "HMAC ALGORITHM HEALTH",
                        status = "RFC 6238 COMPLIANT ($defaultAlgoCount SHA1 / ${totalAccounts - defaultAlgoCount} HIGH-BITS)",
                        isGood = true
                    )
                }
                item {
                    MetricItem(
                        title = "ENCRYPTED BACKUP STATUS",
                        status = "READY FOR OFFLINE EXPORT",
                        isGood = true
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricItem(title: String, status: String, isGood: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(RetroSurface)
            .border(2.dp, if (isGood) RetroGreen else RetroPink)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, color = RetroGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Text(status, color = if (isGood) RetroGreen else RetroPink, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            }
            Icon(
                imageVector = if (isGood) Icons.Filled.VerifiedUser else Icons.Filled.Star,
                contentDescription = null,
                tint = if (isGood) RetroGreen else RetroPink
            )
        }
    }
}
