package com.example.data

import kotlinx.coroutines.flow.Flow

class AccountRepository(private val accountDao: AccountDao) {

    val allAccounts: Flow<List<AccountEntity>> = accountDao.getAllAccounts()

    fun getAccountsByCategory(category: String): Flow<List<AccountEntity>> {
        return if (category == "ALL") {
            accountDao.getAllAccounts()
        } else {
            accountDao.getAccountsByCategory(category)
        }
    }

    suspend fun getAccountById(id: Int): AccountEntity? = accountDao.getAccountById(id)

    suspend fun insertAccount(account: AccountEntity): Long = accountDao.insertAccount(account)

    suspend fun updateAccount(account: AccountEntity) = accountDao.updateAccount(account)

    suspend fun deleteAccount(account: AccountEntity) = accountDao.deleteAccount(account)

    suspend fun deleteAccountById(id: Int) = accountDao.deleteAccountById(id)

    suspend fun deleteAllAccounts() = accountDao.deleteAllAccounts()

    suspend fun incrementHotpCounter(id: Int) = accountDao.incrementHotpCounter(id)

    suspend fun togglePin(id: Int) = accountDao.togglePinStatus(id)

    suspend fun clearPresetAccounts() {
        val presets = listOf("player1@8bit.zone", "pixel-coder@github.com", "cyber.hero@gmail.com", "ChiptuneKnight#1337")
        for (email in presets) {
            accountDao.deleteByAccountName(email)
        }
    }
}
