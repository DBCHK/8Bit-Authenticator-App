package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountEntity
import com.example.data.AccountRepository
import com.example.data.AppDatabase
import com.example.totp.TotpGenerator
import com.example.ui.theme.GeometricBalancePalette
import com.example.ui.theme.RetroPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ViewMode {
    CARDS_3D,
    CUBE_3D,
    LIST_COMPACT
}

data class AuthenticatorUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "ALL",
    val viewMode: ViewMode = ViewMode.CARDS_3D,
    val remainingSeconds: Int = 30,
    val progressFraction: Float = 1.0f,
    val selectedTheme: RetroPalette = GeometricBalancePalette,
    val isSoundEnabled: Boolean = true,
    val isMasterPinEnabled: Boolean = false,
    val isVaultUnlocked: Boolean = true,
    val securityXp: Int = 250,
    val isAddingAccount: Boolean = false,
    val isScanningQr: Boolean = false,
    val isSecurityCheckupOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val activeDetailAccount: AccountEntity? = null
)

class AuthenticatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AccountRepository

    private val _uiState = MutableStateFlow(AuthenticatorUiState())
    val uiState: StateFlow<AuthenticatorUiState> = _uiState.asStateFlow()

    val accounts: StateFlow<List<AccountEntity>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AccountRepository(database.accountDao())

        // Clear any sample/preset accounts from database
        viewModelScope.launch {
            repository.clearPresetAccounts()
        }

        val categoryFlow = _uiState.map { it.selectedCategory }.distinctUntilChanged()
        val searchFlow = _uiState.map { it.searchQuery }.distinctUntilChanged()

        accounts = categoryFlow.flatMapLatest { cat ->
            repository.getAccountsByCategory(cat)
        }.combine(searchFlow) { list, query ->
            if (query.isBlank()) list
            else list.filter {
                it.issuer.contains(query, ignoreCase = true) ||
                        it.accountName.contains(query, ignoreCase = true)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Ticking timer loop for remaining TOTP seconds calculation
        viewModelScope.launch {
            while (true) {
                val rem = TotpGenerator.getRemainingSeconds(30)
                val frac = TotpGenerator.getProgressFraction(30)
                _uiState.update {
                    it.copy(
                        remainingSeconds = rem,
                        progressFraction = frac
                    )
                }
                delay(500)
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun setViewMode(mode: ViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun setTheme(palette: RetroPalette) {
        _uiState.update { it.copy(selectedTheme = palette) }
    }

    fun toggleSound(enabled: Boolean) {
        com.example.audio.RetroAudioEngine.soundEnabled = enabled
        _uiState.update { it.copy(isSoundEnabled = enabled) }
    }

    fun toggleMasterPin(enabled: Boolean) {
        _uiState.update { it.copy(isMasterPinEnabled = enabled) }
    }

    fun setAddingAccount(isOpen: Boolean) {
        _uiState.update { it.copy(isAddingAccount = isOpen) }
    }

    fun setScanningQr(isOpen: Boolean) {
        _uiState.update { it.copy(isScanningQr = isOpen) }
    }

    fun setSecurityCheckupOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isSecurityCheckupOpen = isOpen) }
    }

    fun setSettingsOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isSettingsOpen = isOpen) }
    }

    fun setActiveDetailAccount(account: AccountEntity?) {
        _uiState.update { it.copy(activeDetailAccount = account) }
    }

    fun addAccount(
        issuer: String,
        accountName: String,
        secret: String,
        category: String,
        pixelAvatar: String,
        algorithm: String = "SHA1",
        digits: Int = 6,
        period: Int = 30
    ) {
        viewModelScope.launch {
            val entity = AccountEntity(
                issuer = issuer.ifBlank { "Account" },
                accountName = accountName.ifBlank { "user@retro.zone" },
                secret = secret.replace(" ", "").uppercase(),
                category = category,
                pixelAvatar = pixelAvatar,
                algorithm = algorithm,
                digits = digits,
                period = period
            )
            repository.insertAccount(entity)
            addXp(50)
            setAddingAccount(false)
        }
    }

    fun parseAndAddOtpAuthUri(rawUri: String): Boolean {
        val parsed = TotpGenerator.parseOtpAuthUri(rawUri) ?: return false
        viewModelScope.launch {
            val entity = AccountEntity(
                issuer = parsed.issuer,
                accountName = parsed.accountName,
                secret = parsed.secret,
                type = parsed.type,
                algorithm = parsed.algorithm,
                digits = parsed.digits,
                period = parsed.period,
                counter = parsed.counter,
                category = "Personal",
                pixelAvatar = when (parsed.issuer.uppercase()) {
                    "GOOGLE" -> "GOOGLE"
                    "GITHUB" -> "GITHUB"
                    "DISCORD" -> "DISCORD"
                    "NINTENDO" -> "NINTENDO"
                    else -> "KEY"
                }
            )
            repository.insertAccount(entity)
            addXp(100)
            setScanningQr(false)
        }
        return true
    }

    fun togglePin(accountId: Int) {
        viewModelScope.launch {
            repository.togglePin(accountId)
        }
    }

    fun deleteAccount(account: AccountEntity) {
        viewModelScope.launch {
            repository.deleteAccount(account)
        }
    }

    fun deleteAllAccounts() {
        viewModelScope.launch {
            repository.deleteAllAccounts()
        }
    }

    fun addXp(amount: Int) {
        _uiState.update { it.copy(securityXp = it.securityXp + amount) }
    }
}
