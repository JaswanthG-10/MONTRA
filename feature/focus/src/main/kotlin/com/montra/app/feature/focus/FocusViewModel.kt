package com.montra.app.feature.focus

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.i18n.MontraI18n
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.streak.StreakCalculator
import com.montra.app.core.domain.usecase.EvaluateAchievementsUseCase
import com.montra.app.core.notifications.NotificationHelper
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
    val recentSessions: List<FocusSession> = emptyList(),
    val recentSoundSessions: List<FocusSession> = emptyList(),
    val todaySessionCount: Int = 0,
    val todayFocusMinutes: Int = 0,
    val selectedSound: AmbientSound = AmbientSound.NONE,
    val isSoundPlaying: Boolean = false,
    val soundVolume: Float = 0.55f,
    val lastLoggedBanner: String? = null
) {
    val displaySeconds: Int
        get() = if (mode == FocusMode.COUNTDOWN) (targetSeconds - elapsedSeconds).coerceAtLeast(0) else elapsedSeconds

    val progressFraction: Float
        get() = if (mode == FocusMode.COUNTDOWN) {
            if (targetSeconds <= 0) 0f else (displaySeconds / targetSeconds.toFloat()).coerceIn(0f, 1f)
        } else {
            ((elapsedSeconds % 3600) / 3600f).coerceIn(0f, 1f)
        }
}

@HiltViewModel
class FocusViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val habitRepository: HabitRepository,
    private val completionRepository: CompletionRepository,
    private val focusRepository: FocusRepository,
    private val challengeRepository: ChallengeRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationHelper: NotificationHelper,
    private val evaluateAchievements: EvaluateAchievementsUseCase
) : ViewModel() {

    private val audioEngine = AmbientAudioEngine()
    private var timerJob: Job? = null
    private var sessionStartMs: Long = 0L
    private var runStartElapsedMs: Long = 0L
    private var accumulatedSecondsBeforeRun: Int = 0
    private var completionGuard = false
    private var activeSoundStartedMs: Long = 0L
    private var activeSoundType: AmbientSound = AmbientSound.NONE

    private val _state = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = combine(
        _state,
        habitRepository.observeActiveHabits(),
        focusRepository.observeRecentSessions(50),
        focusRepository.observeRecentFocusHistory(3),
        focusRepository.observeRecentSoundHistory(3)
    ) { s, habits, allFocusSessions, recentFocus, recentSound ->
        val today = LocalDate.now()
        val todaySessions = allFocusSessions.filter { it.localDate == today && it.mode != FocusMode.SOUND }
        val todayMinutes = (todaySessions.sumOf { it.actualSeconds } / 60).coerceAtLeast(0)
        s.copy(
            habits = habits,
            recentSessions = recentFocus.take(3),
            recentSoundSessions = recentSound.take(3),
            todaySessionCount = todaySessions.size,
            todayFocusMinutes = todayMinutes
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
        stopTimer(saveSession = false, completedNaturally = false)
        _state.update { it.copy(mode = mode, elapsedSeconds = 0, lastLoggedBanner = null) }
    }

    fun setPresetMinutes(minutes: Int) {
        if (_state.value.isRunning) return
        val clamped = minutes.coerceIn(1, 240)
        accumulatedSecondsBeforeRun = 0
        runStartElapsedMs = 0L
        _state.update {
            it.copy(
                mode = FocusMode.COUNTDOWN,
                targetSeconds = clamped * 60,
                elapsedSeconds = 0,
                lastLoggedBanner = null
            )
        }
    }

    fun setCustomDuration(hours: Int, minutes: Int): Boolean {
        if (_state.value.isRunning) return false
        val totalMinutes = hours * 60 + minutes
        if (totalMinutes !in 1..240) return false
        accumulatedSecondsBeforeRun = 0
        runStartElapsedMs = 0L
        _state.update {
            it.copy(
                mode = FocusMode.COUNTDOWN,
                targetSeconds = totalMinutes * 60,
                elapsedSeconds = 0,
                lastLoggedBanner = null
            )
        }
        return true
    }

    fun linkHabit(habitId: Long?) {
        _state.update { it.copy(linkedHabitId = habitId) }
    }

    /**
     * Toggles independent ambient sound playback so users can preview/listen to Rain, Ocean,
     * Forest, or Fireplace at any time, or keep it playing smoothly throughout a focus session.
     */
    fun toggleAmbientSound(sound: AmbientSound) {
        val current = _state.value
        if (sound == AmbientSound.NONE) {
            completeActiveSoundSession()
            audioEngine.stop()
            _state.update { it.copy(selectedSound = AmbientSound.NONE, isSoundPlaying = false) }
            return
        }
        if (current.selectedSound == sound && current.isSoundPlaying) {
            completeActiveSoundSession()
            audioEngine.stop()
            _state.update { it.copy(isSoundPlaying = false) }
        } else {
            beginSoundSession(sound)
            audioEngine.setSound(sound, current.soundVolume)
            _state.update { it.copy(selectedSound = sound, isSoundPlaying = true) }
        }
    }

    fun toggleCurrentSoundPlayback() {
        val current = _state.value
        if (current.isSoundPlaying) {
            completeActiveSoundSession()
            audioEngine.stop()
            _state.update { it.copy(isSoundPlaying = false) }
        } else {
            val sound = if (current.selectedSound == AmbientSound.NONE) AmbientSound.RAIN else current.selectedSound
            beginSoundSession(sound)
            audioEngine.setSound(sound, current.soundVolume)
            _state.update { it.copy(selectedSound = sound, isSoundPlaying = true) }
        }
    }

    private fun beginSoundSession(sound: AmbientSound) {
        if (activeSoundStartedMs > 0L && activeSoundType != AmbientSound.NONE && activeSoundType != sound) {
            completeActiveSoundSession()
        }
        if (activeSoundStartedMs == 0L || activeSoundType != sound) {
            activeSoundStartedMs = System.currentTimeMillis()
            activeSoundType = sound
        }
    }

    private fun completeActiveSoundSession() {
        val startMs = activeSoundStartedMs
        val sound = activeSoundType
        if (startMs <= 0L || sound == AmbientSound.NONE) return
        activeSoundStartedMs = 0L
        activeSoundType = AmbientSound.NONE
        val endMs = System.currentTimeMillis()
        val elapsedSec = ((endMs - startMs) / 1000L).toInt().coerceAtLeast(1)
        viewModelScope.launch {
            focusRepository.recordSession(
                FocusSession(
                    habitId = null,
                    mode = FocusMode.SOUND,
                    targetSeconds = 0,
                    actualSeconds = elapsedSec,
                    ambientSound = sound.name,
                    localDate = LocalDate.now(),
                    startedAtMs = startMs,
                    endedAtMs = endMs,
                    autoLogged = false
                )
            )
        }
    }

    fun setSoundVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _state.update { it.copy(soundVolume = clamped) }
        audioEngine.setVolume(clamped)
    }

    fun toggleStartPause() {
        if (_state.value.isRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    fun resetTimer() {
        stopTimer(saveSession = false, completedNaturally = false)
    }

    /**
     * Reconciles wall-clock elapsed time when app returns from background so countdowns stay exact.
     */
    fun syncWithClock() {
        val current = _state.value
        if (!current.isRunning || runStartElapsedMs == 0L) return
        val nowSeconds = accumulatedSecondsBeforeRun +
            ((System.currentTimeMillis() - runStartElapsedMs) / 1000L).toInt().coerceAtLeast(0)
        if (current.mode == FocusMode.COUNTDOWN && nowSeconds >= current.targetSeconds) {
            _state.update { it.copy(elapsedSeconds = current.targetSeconds) }
            stopTimer(saveSession = true, completedNaturally = true)
        } else {
            _state.update { it.copy(elapsedSeconds = nowSeconds) }
        }
    }

    private fun startTimer() {
        val now = System.currentTimeMillis()
        if (sessionStartMs == 0L) sessionStartMs = now
        val s = _state.value
        accumulatedSecondsBeforeRun = s.elapsedSeconds
        runStartElapsedMs = now
        completionGuard = false

        val habitName = uiState.value.habits.firstOrNull { it.id == s.linkedHabitId }?.name
        _state.update { it.copy(isRunning = true, lastLoggedBanner = null) }
        runCatching { FocusTimerService.start(context, habitName ?: "Stay present") }

        if (s.selectedSound != AmbientSound.NONE && !s.isSoundPlaying) {
            beginSoundSession(s.selectedSound)
            audioEngine.setSound(s.selectedSound, s.soundVolume)
            _state.update { it.copy(isSoundPlaying = true) }
        }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val current = _state.value
                if (!current.isRunning) break
                val computedElapsed = accumulatedSecondsBeforeRun +
                    ((System.currentTimeMillis() - runStartElapsedMs) / 1000L).toInt().coerceAtLeast(0)
                if (current.mode == FocusMode.COUNTDOWN && computedElapsed >= current.targetSeconds) {
                    _state.update { it.copy(elapsedSeconds = current.targetSeconds) }
                    stopTimer(saveSession = true, completedNaturally = true)
                    break
                } else {
                    _state.update { it.copy(elapsedSeconds = computedElapsed) }
                }
            }
        }
    }

    private fun pauseTimer() {
        syncWithClock()
        timerJob?.cancel()
        accumulatedSecondsBeforeRun = _state.value.elapsedSeconds
        runStartElapsedMs = 0L
        runCatching { FocusTimerService.stop(context) }
        _state.update { it.copy(isRunning = false) }
    }

    fun stopAndSave() {
        stopTimer(saveSession = _state.value.elapsedSeconds >= 10, completedNaturally = false)
    }

    private fun stopTimer(saveSession: Boolean, completedNaturally: Boolean) {
        if (completedNaturally && completionGuard) return
        if (completedNaturally) completionGuard = true

        timerJob?.cancel()
        if (completedNaturally) {
            completeActiveSoundSession()
            audioEngine.stop()
            _state.update { it.copy(isSoundPlaying = false) }
        }
        runCatching { FocusTimerService.stop(context) }

        val snapshot = _state.value
        val elapsed = snapshot.elapsedSeconds
        accumulatedSecondsBeforeRun = 0
        runStartElapsedMs = 0L
        _state.update { it.copy(isRunning = false, elapsedSeconds = 0) }

        if (!saveSession || elapsed <= 0) {
            sessionStartMs = 0L
            return
        }

        val startMs = if (sessionStartMs > 0L) sessionStartMs else System.currentTimeMillis() - elapsed * 1000L
        val endMs = System.currentTimeMillis()
        sessionStartMs = 0L

        viewModelScope.launch {
            val settings = settingsRepository.getSettings()
            val strings = MontraI18n.forTag(settings.languageTag)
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

            var banner = strings.savedSessionBannerFormat.format(elapsed / 60, elapsed % 60)
            var linkedHabitName: String? = null
            if (habitId != null) {
                val habit = habitRepository.getHabit(habitId)
                if (habit != null) {
                    linkedHabitName = habit.name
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
                    banner = strings.loggedHabitBannerFormat.format((elapsed / 60).coerceAtLeast(1), habit.name)
                }
            }
            if (completedNaturally && settings.notificationsEnabled) {
                notificationHelper.showFocusCompletedNotification(
                    durationMinutes = (snapshot.targetSeconds / 60).coerceAtLeast(1),
                    linkedHabitName = linkedHabitName,
                    languageTag = settings.languageTag
                )
            }
            val activeHabits = habitRepository.observeActiveHabits().first()
            val allLogs = completionRepository.observeLogsInRange(today.minusDays(365), today).first()
            val maxBest = activeHabits.maxOfOrNull { h ->
                StreakCalculator.calculate(h, allLogs.filter { it.habitId == h.id }, today, settings.firstDayOfWeek).bestStreak
            } ?: 0
            val totalDone = allLogs.count { it.status == CompletionStatus.DONE }
            val completedChallenges = challengeRepository.observeAllProgress().first()
                .count { it.status == ChallengeStatus.COMPLETED || it.timesCompleted > 0 }
            val totalFocusMin = focusRepository.observeTotalFocusSeconds().first() / 60L
            evaluateAchievements(
                maxBestStreak = maxBest,
                totalCheckIns = totalDone,
                completedChallengesCount = completedChallenges,
                totalFocusMinutes = totalFocusMin,
                nowMs = System.currentTimeMillis()
            )
            _state.update { it.copy(lastLoggedBanner = banner) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        val startMs = activeSoundStartedMs
        val sound = activeSoundType
        if (startMs > 0L && sound != AmbientSound.NONE) {
            activeSoundStartedMs = 0L
            activeSoundType = AmbientSound.NONE
            val endMs = System.currentTimeMillis()
            val elapsedSec = ((endMs - startMs) / 1000L).toInt().coerceAtLeast(1)
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                focusRepository.recordSession(
                    FocusSession(
                        habitId = null,
                        mode = FocusMode.SOUND,
                        targetSeconds = 0,
                        actualSeconds = elapsedSec,
                        ambientSound = sound.name,
                        localDate = LocalDate.now(),
                        startedAtMs = startMs,
                        endedAtMs = endMs,
                        autoLogged = false
                    )
                )
            }
        }
        audioEngine.stop()
        runCatching { FocusTimerService.stop(context) }
    }
}
