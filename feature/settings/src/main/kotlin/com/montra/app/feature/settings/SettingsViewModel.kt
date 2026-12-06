package com.montra.app.feature.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.model.ThemeMode
import com.montra.app.core.domain.model.UserSettings
import com.montra.app.core.domain.repository.*
import com.montra.app.core.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import javax.inject.Inject

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val isPremium: Boolean = false,
    val isCloudAvailable: Boolean = false,
    val statusMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val backupRepository: BackupRepository,
    private val cloudBackupRepository: CloudBackupRepository,
    private val billingRepository: BillingRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.observeSettings(),
        billingRepository.entitlement,
        statusMessage
    ) { settings, entitlement, msg ->
        SettingsUiState(
            settings = settings,
            isPremium = entitlement is PremiumEntitlement.Premium,
            isCloudAvailable = cloudBackupRepository.isAvailable,
            statusMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setTheme(mode: ThemeMode) = update { it.copy(themeMode = mode) }
    fun setAccent(key: String) = update { it.copy(accentKey = key) }
    fun setFirstDayOfWeek(day: DayOfWeek) = update { it.copy(firstDayOfWeek = day) }
    fun setHaptics(enabled: Boolean) = update { it.copy(hapticsEnabled = enabled) }
    fun setCelebrations(enabled: Boolean) = update { it.copy(celebrationsEnabled = enabled) }

    fun setLanguage(tag: String) {
        update { it.copy(languageTag = tag) }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(notificationsEnabled = enabled) }
            reminderScheduler.rescheduleAll()
        }
    }

    fun setMorningMantraEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(morningMantraEnabled = enabled) }
            reminderScheduler.rescheduleAll()
        }
    }

    fun exportBackup(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val payload = backupRepository.exportToJson()
            onReady(payload)
            statusMessage.value = "Local backup saved."
        }
    }

    fun restoreBackup(jsonPayload: String) {
        viewModelScope.launch {
            val result = backupRepository.restoreFromJson(jsonPayload)
            if (result.isSuccess) {
                reminderScheduler.rescheduleAll()
                statusMessage.value = "Backup restored cleanly."
            } else {
                statusMessage.value = "Invalid backup file: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            billingRepository.refreshEntitlements()
            statusMessage.value = "Checked Google Play purchases."
        }
    }

    fun deleteAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            backupRepository.deleteAllUserData()
            reminderScheduler.cancelMorningMantra()
            statusMessage.value = "All local data deleted."
            onComplete()
        }
    }

    private fun update(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch { settingsRepository.updateSettings(transform) }
    }
}
