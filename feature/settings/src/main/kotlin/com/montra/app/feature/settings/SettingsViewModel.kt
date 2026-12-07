package com.montra.app.feature.settings

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.i18n.MontraI18n
import com.montra.app.core.domain.i18n.MontraLanguage
import com.montra.app.core.domain.model.ThemeMode
import com.montra.app.core.domain.model.UserSettings
import com.montra.app.core.domain.repository.SettingsRepository
import com.montra.app.core.notifications.NotificationChannels
import com.montra.app.core.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import javax.inject.Inject

enum class SettingsFeedback {
    PROFILE_UPDATED,
    PIN_ENABLED,
    PIN_DISABLED,
    DATA_DELETED
}

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val feedback: SettingsFeedback? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val feedbackFlow = MutableStateFlow<SettingsFeedback?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.observeSettings(),
        feedbackFlow
    ) { settings, fb ->
        SettingsUiState(
            settings = settings,
            feedback = fb
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun updateProfile(displayName: String, tagline: String, avatarKey: String) {
        viewModelScope.launch {
            val lang = MontraLanguage.fromTag(uiState.value.settings.languageTag)
            val s = MontraI18n.forLanguage(lang)
            settingsRepository.updateSettings {
                it.copy(
                    displayName = displayName.trim().ifBlank { s.defaultDisplayName },
                    profileTagline = tagline.trim().ifBlank { s.defaultTagline },
                    avatarKey = avatarKey
                )
            }
            feedbackFlow.value = SettingsFeedback.PROFILE_UPDATED
        }
    }

    fun setPinLock(enabled: Boolean, pin: String?) {
        update {
            it.copy(
                appLockEnabled = enabled && !pin.isNullOrBlank(),
                pinCode = if (enabled) pin else null
            )
        }
        feedbackFlow.value = if (enabled) SettingsFeedback.PIN_ENABLED else SettingsFeedback.PIN_DISABLED
    }

    fun setTheme(mode: ThemeMode) = update { it.copy(themeMode = mode) }
    fun setAccent(key: String) = update { it.copy(accentKey = key) }
    fun setFirstDayOfWeek(day: DayOfWeek) = update { it.copy(firstDayOfWeek = day) }
    fun setHaptics(enabled: Boolean) = update { it.copy(hapticsEnabled = enabled) }
    fun setCelebrations(enabled: Boolean) = update { it.copy(celebrationsEnabled = enabled) }

    fun setLanguage(language: MontraLanguage) {
        update { it.copy(languageTag = language.tag) }
        NotificationChannels.ensureCreated(context, language.tag)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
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

    fun deleteAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.deleteAllUserData()
            reminderScheduler.cancelMorningMantra()
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(MontraLanguage.ENGLISH.tag))
            feedbackFlow.value = SettingsFeedback.DATA_DELETED
            onComplete()
        }
    }

    private fun update(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch { settingsRepository.updateSettings(transform) }
    }
}
