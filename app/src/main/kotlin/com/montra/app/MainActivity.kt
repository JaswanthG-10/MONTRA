package com.montra.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.icons.MontraLeafMark
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.designsystem.theme.MontraTheme
import com.montra.app.core.domain.model.ThemeMode
import com.montra.app.core.domain.model.UserSettings
import com.montra.app.core.domain.repository.SettingsRepository
import com.montra.app.core.ui.LocalStrings
import com.montra.app.core.ui.MontraLocalizedStrings
import com.montra.app.navigation.MontraNavHost
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val isSettingsLoaded: Boolean = false,
    val isSavingOnboarding: Boolean = false,
    val settings: UserSettings = UserSettings()
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val isSaving = MutableStateFlow(false)

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.observeSettings().map { true to it },
        isSaving
    ) { (loaded, settings), saving ->
        MainUiState(
            isSettingsLoaded = loaded,
            isSavingOnboarding = saving,
            settings = settings
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState())

    fun saveOnboardingName(displayName: String, onSaved: () -> Unit) {
        val cleanName = displayName.trim()
        if (cleanName.isBlank() || isSaving.value) return
        viewModelScope.launch {
            isSaving.value = true
            try {
                settingsRepository.updateSettings {
                    it.copy(
                        displayName = cleanName,
                        hasEnteredName = true
                    )
                }
                onSaved()
            } finally {
                isSaving.value = false
            }
        }
    }

    fun completeOnboardingTargets(targets: Set<String>, onSaved: () -> Unit) {
        if (targets.isEmpty() || isSaving.value) return
        viewModelScope.launch {
            isSaving.value = true
            try {
                settingsRepository.updateSettings {
                    it.copy(
                        onboardingTargets = targets,
                        hasCompletedOnboarding = true
                    )
                }
                onSaved()
            } finally {
                isSaving.value = false
            }
        }
    }
}

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val settings = uiState.settings
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            var welcomeCompleted by rememberSaveable { mutableStateOf(false) }
            var unlocked by rememberSaveable { mutableStateOf(false) }
            val needsPin = welcomeCompleted &&
                settings.appLockEnabled &&
                !settings.pinCode.isNullOrBlank() &&
                !unlocked

            MontraLocalizedStrings(languageTag = settings.languageTag) {
                MontraTheme(darkTheme = darkTheme, accentKey = settings.accentKey) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        MontraNavHost(
                            settings = settings,
                            isSettingsLoaded = uiState.isSettingsLoaded,
                            isSavingOnboarding = uiState.isSavingOnboarding,
                            onWelcomeCompleted = { welcomeCompleted = true },
                            onSaveOnboardingName = mainViewModel::saveOnboardingName,
                            onCompleteOnboardingTargets = mainViewModel::completeOnboardingTargets
                        )
                        if (needsPin) {
                            PinLockGate(
                                expectedPin = settings.pinCode.orEmpty(),
                                onUnlocked = { unlocked = true }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinLockGate(
    expectedPin: String,
    onUnlocked: () -> Unit
) {
    val s = LocalStrings.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    MontraBotanicalBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(MontraSpacing.lg),
            contentAlignment = Alignment.Center
        ) {
            MontraCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MontraLeafMark(size = 40.dp)
                    Text(s.welcomeBackTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        s.enterPinPrompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { next ->
                            val clean = next.filter { it.isDigit() }.take(4)
                            pin = clean
                            error = false
                            if (clean.length == 4) {
                                if (clean == expectedPin) onUnlocked()
                                else error = true
                            }
                        },
                        isError = error,
                        label = { Text(s.pinInputLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error) {
                        Text(s.incorrectPinError, color = MontraColors.SlipRose, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = {
                            if (pin == expectedPin) onUnlocked() else error = true
                        },
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.unlockBtn)
                    }
                }
            }
        }
    }
}
