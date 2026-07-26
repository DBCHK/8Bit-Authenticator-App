package com.example.cloud

import android.content.Context
import android.content.SharedPreferences
import com.example.data.AccountDao
import com.example.data.AccountEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class GoogleBackupInfo(
    val googleAccountEmail: String?,
    val isAutoBackupEnabled: Boolean,
    val lastBackupTimestamp: Long,
    val backedUpAccountsCount: Int
)

class GoogleAccountBackupManager(private val context: Context, private val accountDao: AccountDao) {

    private val prefs: SharedPreferences = context.getSharedPreferences("google_account_backup_prefs", Context.MODE_PRIVATE)
    private val backupFile: File get() = File(context.filesDir, "google_vault_backup.json")

    companion object {
        private const val KEY_GOOGLE_EMAIL = "google_account_email"
        private const val KEY_AUTO_BACKUP = "google_auto_backup_enabled"
        private const val KEY_LAST_BACKUP = "google_last_backup_time"
        private const val KEY_BACKUP_COUNT = "google_backup_count"
        private const val KEY_CLOUD_JSON = "google_cloud_backup_json"
    }

    fun getBackupInfo(): GoogleBackupInfo {
        return GoogleBackupInfo(
            googleAccountEmail = prefs.getString(KEY_GOOGLE_EMAIL, null),
            isAutoBackupEnabled = prefs.getBoolean(KEY_AUTO_BACKUP, true),
            lastBackupTimestamp = prefs.getLong(KEY_LAST_BACKUP, 0L),
            backedUpAccountsCount = prefs.getInt(KEY_BACKUP_COUNT, 0)
        )
    }

    fun setGoogleAccount(email: String?) {
        prefs.edit().putString(KEY_GOOGLE_EMAIL, email).apply()
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_BACKUP, enabled).apply()
    }

    /**
     * Serializes all 2FA accounts into JSON and saves to cloud-synced storage & file.
     */
    suspend fun createGoogleCloudBackup(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val accounts = accountDao.getAllAccountsList()
            val jsonArray = JSONArray()
            for (acc in accounts) {
                val obj = JSONObject().apply {
                    put("issuer", acc.issuer)
                    put("accountName", acc.accountName)
                    put("secret", acc.secret)
                    put("category", acc.category)
                    put("pixelAvatar", acc.pixelAvatar)
                    put("themeColorHex", acc.themeColorHex)
                    put("isPinned", acc.isPinned)
                    put("period", acc.period)
                    put("digits", acc.digits)
                    put("algorithm", acc.algorithm)
                    put("type", acc.type)
                    put("counter", acc.counter)
                }
                jsonArray.put(obj)
            }

            val timestamp = System.currentTimeMillis()
            val email = prefs.getString(KEY_GOOGLE_EMAIL, "user@google.com") ?: "user@google.com"

            val rootObj = JSONObject().apply {
                put("version", 1)
                put("googleAccount", email)
                put("backupTimestamp", timestamp)
                put("accountCount", accounts.size)
                put("accounts", jsonArray)
            }

            val jsonString = rootObj.toString(2)

            // Save to persistent file in app filesDir (synced to Google Drive AppData via Android AutoBackup)
            backupFile.writeText(jsonString)

            // Also store in SharedPreferences
            prefs.edit()
                .putString(KEY_CLOUD_JSON, jsonString)
                .putLong(KEY_LAST_BACKUP, timestamp)
                .putInt(KEY_BACKUP_COUNT, accounts.size)
                .apply()

            Result.success(accounts.size)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Restores accounts from the Google Cloud backup payload.
     */
    suspend fun restoreGoogleCloudBackup(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            var jsonString: String? = null

            if (backupFile.exists()) {
                jsonString = backupFile.readText()
            }
            if (jsonString.isNullOrEmpty()) {
                jsonString = prefs.getString(KEY_CLOUD_JSON, null)
            }

            if (jsonString.isNullOrEmpty()) {
                return@withContext Result.failure(Exception("No Google Cloud backup found to restore."))
            }

            val rootObj = JSONObject(jsonString)
            val jsonArray = rootObj.getJSONArray("accounts")

            val restoredAccounts = mutableListOf<AccountEntity>()
            val existingAccounts = accountDao.getAllAccountsList()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val issuer = obj.optString("issuer", "Unknown")
                val accountName = obj.optString("accountName", "Account")
                val secret = obj.optString("secret", "")

                if (secret.isEmpty()) continue

                // Check if already exists in DB
                val isDuplicate = existingAccounts.any {
                    it.secret == secret || (it.issuer.equals(issuer, true) && it.accountName.equals(accountName, true))
                }

                if (!isDuplicate) {
                    restoredAccounts.add(
                        AccountEntity(
                            issuer = issuer,
                            accountName = accountName,
                            secret = secret,
                            category = obj.optString("category", "Personal"),
                            pixelAvatar = obj.optString("pixelAvatar", "KEY"),
                            themeColorHex = obj.optString("themeColorHex", "#00F0FF"),
                            isPinned = obj.optBoolean("isPinned", false),
                            period = obj.optInt("period", 30),
                            digits = obj.optInt("digits", 6),
                            algorithm = obj.optString("algorithm", "SHA1"),
                            type = obj.optString("type", "TOTP"),
                            counter = obj.optLong("counter", 0L)
                        )
                    )
                }
            }

            if (restoredAccounts.isNotEmpty()) {
                accountDao.insertAllAccounts(restoredAccounts)
            }

            Result.success(restoredAccounts.size)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Auto-restore on app startup if local database is empty and a Google backup exists.
     */
    suspend fun checkAndAutoRestoreIfEmpty(): Int = withContext(Dispatchers.IO) {
        val currentCount = accountDao.getAccountCount()
        if (currentCount == 0) {
            val result = restoreGoogleCloudBackup()
            return@withContext result.getOrDefault(0)
        }
        return@withContext 0
    }

    /**
     * Exports raw JSON string for file backup/sharing.
     */
    fun exportBackupJson(): String? {
        if (backupFile.exists()) return backupFile.readText()
        return prefs.getString(KEY_CLOUD_JSON, null)
    }

    /**
     * Imports JSON payload directly.
     */
    suspend fun importBackupJson(jsonString: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            backupFile.writeText(jsonString)
            prefs.edit().putString(KEY_CLOUD_JSON, jsonString).apply()
            restoreGoogleCloudBackup()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
