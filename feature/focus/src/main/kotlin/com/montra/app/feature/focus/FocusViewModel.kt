package com.montra.app.feature.focus

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class FocusUiState(
    val mode: FocusMode = FocusMode.COUNTDOWN,
    val targetSeconds: Int = 15 * 60,
    val elapsedSeconds: Int = 0,
    val isRunning: Boolean = false,
    val linkedHabitId: Long? = null,
    val habits: List<Habit> = emptyList(),
    val selectedSound: AmbientSound = AmbientSound.NONE,
    val soundVolume: Float = 0.55f,
    val isPremium: Boolean = false,
    val lastLoggedBanner: String? = null
) {
    val displaySeconds: Int
        get() = if (mode == FocusMode.COUNTDOWN) (targetSeconds - elapsedSeconds).coerceAtLeast(0) else elapsedSeconds
}

@HiltViewModel
class FocusViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val habitRepository: HabitRepository,
    private val completionRepository: CompletionRepository,
    private val focusRepository: FocusRepository,
    billingRepository: BillingRepository
) : ViewModel() {

    private val audioEngine = AmbientAudioEngine()
    private var timerJob: Job? = null
    private var sessionStartMs: Long = 0L

    private val _state = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = combine(
        _state,
        habitRepository.observeActiveHabits(),
        billingRepository.entitlement
    ) { s, habits, entitlement ->
        s.copy(
            habits = habits,
            isPremium = entitlement is PremiumEntitlement.Premium
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FocusUiState())

    fun selectInitialHabit(habitId: Long?) {
        if (habitId == null || habitId <= 0L) return
        viewModelScope.launch {
            val habit = habitRepository.getHabit(habitId) ?: return@launch
            val target = if (habit.goalType == GoalType.DURATION) habit.targetValue.coerceAtLeast(60) else _state.value.targetSeconds
            _state.update {
                it.copy(
                    linkedHabitId = habitId,
                    mode = FocusMode.COUNTDOWN,
                    targetSeconds = target
                )
            }
        }
    }

    fun setMode(mode: FocusMode) {
        stopTimer(saveSession = false)
        _state.update { it.copy(mode = mode, elapsedSeconds = 0, lastLoggedBanner = null) }
    }

    fun setPresetMinutes(minutes: Int) {
        if (_state.value.isRunning) return
        _state.update { it.copy(targetSeconds = minutes * 60, elapsedSeconds = 0, lastLoggedBanner = null) }
    }

    fun linkHabit(habitId: Long?) {
        _state.update { it.copy(linkedHabitId = habitId) }
    }

    fun selectAmbientSound(sound: AmbientSound) {
        _state.update { it.copy(selectedSound = sound) }
        if (_state.value.isRunning) {
            audioEngine.setSound(sound, _state.value.soundVolume)
        }
    }

    fun setSoundVolume(vol: Float) {
        _state.update { it.copy(soundVolume = vol) }
        audioEngine.setVolume(vol)
    }

    fun toggleStartPause() {
        if (_state.value.isRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        if (sessionStartMs == 0L) sessionStartMs = System.currentTimeMillis()
        val s = _state.value
        val habitName = uiState.value.habits.firstOrNull { it.id == s.linkedHabitId }?.name
        _state.update { it.copy(isRunning = true, lastLoggedBanner = null) }
        runCatching { FocusTimerService.start(context, habitName ?: "Stay present") }
        audioEngine.setSound(s.selectedSound, s.soundVolume)

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val current = _state.value
                val nextElapsed = current.elapsedSeconds + 1
                if (current.mode == FocusMode.COUNTDOWN && nextElapsed >= current.targetSeconds) {
                    _state.update { it.copy(elapsedSeconds = current.targetSeconds) }
                    stopTimer(saveSession = true)
                    break
                } else {
                    _state.update { it.copy(elapsedSeconds = nextElapsed) }
                }
            }
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
        audioEngine.stop()
        runCatching { FocusTimerService.stop(context) }
        _state.update { it.copy(isRunning = false) }
    }

    fun stopAndSave() {
        stopTimer(saveSession = _state.value.elapsedSeconds >= 10)
    }

    private fun stopTimer(saveSession: Boolean) {
        timerJob?.cancel()
        audioEngine.stop()
        runCatching { FocusTimerService.stop(context) }
        val snapshot = _state.value
        val elapsed = snapshot.elapsedSeconds
        _state.update { it.copy(isRunning = false, elapsedSeconds = 0) }

        if (!saveSession || elapsed <= 0) {
            sessionStartMs = 0L
            return
        }

        val startMs = if (sessionStartMs > 0L) sessionStartMs else System.currentTimeMillis() - elapsed * 1000L
        val endMs = System.currentTimeMillis()
        sessionStartMs = 0L

        viewModelScope.launch {
            val today = LocalDate.now()
            val habitId = snapshot.linkedHabitId
            focusRepository.recordSession(
                FocusSession(
                    habitId = habitId,
                    mode = snapshot.mode,
                    targetSeconds = snapshot.targetSeconds,
                    actualSeconds = elapsed,
                    ambientSound = snapshot.selectedSound.name,
                    localDate = today,
                    startedAtMs = startMs,
                    endedAtMs = endMs,
                    autoLogged = habitId != null
                )
            )

            var banner = "Saved ${elapsed / 60}m ${elapsed % 60}s focus session."
            if (habitId != null) {
                val habit = habitRepository.getHabit(habitId)
                if (habit != null) {
                    val existing = completionRepository.getLog(habitId, today)
                    val totalValue = (existing?.value ?: 0) + elapsed
                    val status = if (habit.goalType != GoalType.DURATION || totalValue >= habit.targetValue) {
                        CompletionStatus.DONE
                    } else {
                        existing?.status ?: CompletionStatus.MISSED
                    }
                    completionRepository.upsertLog(
                        CompletionLog(
                            habitId = habitId,
                            localDate = today,
                            status = status,
                            value = totalValue
                        )
                    )
                    banner = "Logged ${elapsed / 60}m to ${habit.name}."
                }
            }
            _state.update { it.copy(lastLoggedBanner = banner) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        audioEngine.stop()
        runCatching { FocusTimerService.stop(context) }
    }
}
