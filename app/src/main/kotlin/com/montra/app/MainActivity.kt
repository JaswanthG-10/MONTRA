package com.montra.app

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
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
import com.montra.app.core.designsystem.components.MontraBrandLogo
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.components.MontraLogoVariant
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.designsystem.theme.MontraTheme
import com.montra.app.core.domain.i18n.MontraI18n
import com.montra.app.core.domain.model.FrequencyType
import com.montra.app.core.domain.model.GoalType
import com.montra.app.core.domain.model.Habit
import com.montra.app.core.domain.model.HabitPolarity
import com.montra.app.core.domain.model.HabitSchedule
import com.montra.app.core.domain.model.ThemeMode
import com.montra.app.core.domain.model.TimeOfDayGroup
import com.montra.app.core.domain.model.UserSettings
import com.montra.app.core.domain.repository.HabitRepository
import com.montra.app.core.domain.repository.SettingsRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.first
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
    private val settingsRepository: SettingsRepository,
    private val habitRepository: HabitRepository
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

    fun saveOnboardingTargets(targets: Set<String>, onSaved: () -> Unit) {
        if (targets.isEmpty() || isSaving.value) return
        viewModelScope.launch {
            isSaving.value = true
            try {
                settingsRepository.updateSettings {
                    it.copy(onboardingTargets = targets)
                }
                onSaved()
            } finally {
                isSaving.value = false
            }
        }
    }

    fun completeOnboardingGoals(goalKeys: Set<String>, onSaved: () -> Unit) {
        val selected = goalKeys.take(5)
        if (selected.isEmpty() || isSaving.value) return
        viewModelScope.launch {
            isSaving.value = true
            try {
                val settings = settingsRepository.getSettings()
                val strings = MontraI18n.forTag(settings.languageTag)
                val existingHabits = habitRepository.observeActiveHabits().first()
                val existingNames = existingHabits.map { it.name.trim().lowercase() }.toMutableSet()
                val today = LocalDate.now()

                selected.forEach { key ->
                    val template = buildOnboardingGoalHabit(key, strings, today) ?: return@forEach
                    val normalized = template.name.trim().lowercase()
                    if (existingNames.add(normalized)) {
                        habitRepository.saveHabit(template)
                    }
                }
                settingsRepository.updateSettings {
                    it.copy(hasCompletedOnboarding = true)
                }
                onSaved()
            } finally {
                isSaving.value = false
            }
        }
    }

    private fun buildOnboardingGoalHabit(
        key: String,
        s: com.montra.app.core.domain.i18n.MontraStrings,
        startDate: LocalDate
    ): Habit? {
        data class Spec(
            val name: String,
            val iconKey: String,
            val colorToken: String,
            val timeOfDay: TimeOfDayGroup
        )
        val spec = when (key) {
            "exercise" -> Spec(s.goalExercise, "run", "terracotta", TimeOfDayGroup.MORNING)
            "read_books" -> Spec(s.goalReadBooks, "book", "amber_sand", TimeOfDayGroup.EVENING)
            "drink_water" -> Spec(s.goalDrinkWater, "water", "water", TimeOfDayGroup.MORNING)
            "learn_new" -> Spec(s.goalLearnNew, "compass", "indigo_mist", TimeOfDayGroup.AFTERNOON)
            "meditate" -> Spec(s.goalMeditate, "lotus", "sage_teal", TimeOfDayGroup.MORNING)
            "track_expenses" -> Spec(s.goalTrackExpenses, "journal", "olive", TimeOfDayGroup.EVENING)
            "complete_daily_tasks" -> Spec(s.goalCompleteDailyTasks, "spark", "eucalyptus", TimeOfDayGroup.AFTERNOON)
            "improve_sleep" -> Spec(s.goalImproveSleep, "moon", "indigo_mist", TimeOfDayGroup.EVENING)
            else -> return null
        }
        return Habit(
            name = spec.name,
            polarity = HabitPolarity.BUILD,
            iconKey = spec.iconKey,
            colorToken = spec.colorToken,
            timeOfDay = spec.timeOfDay,
            goalType = GoalType.CHECK,
            targetValue = 1,
            schedule = HabitSchedule(
                frequencyType = FrequencyType.EVERY_DAY,
                startDate = startDate
            )
        )
    }
}

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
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

            DisposableEffect(darkTheme) {
                val barStyle = SystemBarStyle.auto(
                    AndroidColor.TRANSPARENT,
                    AndroidColor.TRANSPARENT
                ) { darkTheme }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                onDispose {}
            }

            MontraLocalizedStrings(languageTag = settings.languageTag) {
                MontraTheme(darkTheme = darkTheme, accentKey = settings.accentKey) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        MontraNavHost(
                            settings = settings,
                            isSettingsLoaded = uiState.isSettingsLoaded,
                            isSavingOnboarding = uiState.isSavingOnboarding,
                            onWelcomeCompleted = { welcomeCompleted = true },
                            onSaveOnboardingName = mainViewModel::saveOnboardingName,
                            onSaveOnboardingTargets = mainViewModel::saveOnboardingTargets,
                            onCompleteOnboardingGoals = mainViewModel::completeOnboardingGoals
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
                    MontraBrandLogo(
                        variant = MontraLogoVariant.Full,
                        cornerRadius = 20.dp,
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(84.dp)
                    )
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
