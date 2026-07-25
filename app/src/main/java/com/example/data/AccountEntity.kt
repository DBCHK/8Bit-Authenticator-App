package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val issuer: String,
    val accountName: String,
    val secret: String,
    val algorithm: String = "SHA1",
    val digits: Int = 6,
    val period: Int = 30,
    val type: String = "TOTP", // TOTP or HOTP
    val counter: Long = 0,
    val category: String = "Personal", // Personal, Work, Gaming, Crypto, VIP
    val pixelAvatar: String = "KEY", // GOOGLE, GITHUB, DISCORD, NINTENDO, TWITCH, AWS, KEY, GAMEBOY, CYBER_LOCK
    val themeColorHex: String = "#00F0FF",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
