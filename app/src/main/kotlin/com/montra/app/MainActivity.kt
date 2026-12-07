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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    val settings: StateFlow<UserSettings> = settingsRepository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun completeOnboarding(displayName: String) {
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(
                    hasCompletedOnboarding = true,
                    displayName = displayName.trim().ifBlank { it.displayName }
                )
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
            val settings by mainViewModel.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            var unlocked by remember { mutableStateOf(false) }
            val needsPin = settings.appLockEnabled && !settings.pinCode.isNullOrBlank() && !unlocked

            MontraLocalizedStrings(languageTag = settings.languageTag) {
                MontraTheme(darkTheme = darkTheme, accentKey = settings.accentKey) {
                    if (needsPin) {
                        PinLockGate(
                            expectedPin = settings.pinCode.orEmpty(),
                            onUnlocked = { unlocked = true }
                        )
                    } else {
                        MontraNavHost(
                            hasCompletedOnboarding = settings.hasCompletedOnboarding,
                            onCompleteOnboarding = mainViewModel::completeOnboarding
                        )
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
