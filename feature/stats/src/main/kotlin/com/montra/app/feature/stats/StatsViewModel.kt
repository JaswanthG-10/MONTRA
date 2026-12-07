package com.montra.app.feature.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.streak.StreakCalculator
import com.montra.app.core.domain.usecase.ComputeOverallStatsUseCase
import com.montra.app.core.domain.usecase.EvaluateAchievementsUseCase
import com.montra.app.core.domain.usecase.OverallStatsSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import javax.inject.Inject

data class HabitStatRow(
    val habit: Habit,
    val currentStreak: Int,
    val bestStreak: Int,
    val completionRate: Float,
    val totalCompletions: Int
)

data class AchievementProgressItem(
    val achievement: Achievement,
    val currentProgress: Int,
    val targetThreshold: Int
) {
    val progressFraction: Float
        get() = if (achievement.isUnlocked) {
            1f
        } else if (targetThreshold <= 0) {
            0f
        } else {
            (currentProgress.toFloat() / targetThreshold.toFloat()).coerceIn(0f, 1f)
        }
}

data class StatsUiState(
    val isLoading: Boolean = true,
    val overall: OverallStatsSummary = OverallStatsSummary(0f, 0f, 0f, null, 0f, null, 0f, 0),
    val habitRows: List<HabitStatRow> = emptyList(),
    val achievements: List<AchievementProgressItem> = emptyList(),
    val totalFocusMinutes: Long = 0L,
    val activeHabitCount: Int = 0
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    habitRepository: HabitRepository,
    completionRepository: CompletionRepository,
    achievementRepository: AchievementRepository,
    focusRepository: FocusRepository,
    challengeRepository: ChallengeRepository,
    mantraRepository: MantraRepository,
    settingsRepository: SettingsRepository,
    private val computeOverallStats: ComputeOverallStatsUseCase,
    private val evaluateAchievements: EvaluateAchievementsUseCase
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        habitRepository.observeActiveHabits(),
        completionRepository.observeLogsInRange(LocalDate.now().minusDays(365), LocalDate.now()),
        achievementRepository.observeAchievements(),
        focusRepository.observeTotalFocusSeconds(),
        challengeRepository.observeAllProgress(),
        mantraRepository.observeAllMantras(),
        settingsRepository.observeSettings()
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val habits = values[0] as List<Habit>
        @Suppress("UNCHECKED_CAST")
        val logs = values[1] as List<CompletionLog>
        @Suppress("UNCHECKED_CAST")
        val achievements = values[2] as List<Achievement>
        val focusSeconds = values[3] as Long
        @Suppress("UNCHECKED_CAST")
        val challengeProgress = values[4] as List<ChallengeProgress>
        @Suppress("UNCHECKED_CAST")
        val mantras = values[5] as List<Mantra>
        val settings = values[6] as UserSettings

        val today = LocalDate.now()
        val overall = computeOverallStats(habits, logs, today, settings.firstDayOfWeek)
        val rows = habits.distinctBy { it.id }.map { h ->
            val res = StreakCalculator.calculate(
                habit = h,
                logs = logs.filter { it.habitId == h.id },
                today = today,
                firstDayOfWeek = settings.firstDayOfWeek
            )
            HabitStatRow(
                habit = h,
                currentStreak = res.currentStreak,
                bestStreak = res.bestStreak,
                completionRate = res.completionRate,
                totalCompletions = res.totalCompletions
            )
        }

        val totalFocusMinutes = focusSeconds / 60L
        val completedChallenges = challengeProgress.count {
            it.status == ChallengeStatus.COMPLETED || it.timesCompleted > 0
        }
        val maxBestStreak = rows.maxOfOrNull { it.bestStreak } ?: 0
        val hasPersonalMantra = mantras.any { it.isCustom || it.linkedHabitId != null }

        // Keep achievements evaluated in sync with stored totals
        if (overall.totalCheckIns > 0 || completedChallenges > 0 || totalFocusMinutes >= 600) {
            evaluateAchievements(
                maxBestStreak = maxBestStreak,
                totalCheckIns = overall.totalCheckIns,
                completedChallengesCount = completedChallenges,
                totalFocusMinutes = totalFocusMinutes,
                nowMs = System.currentTimeMillis()
            )
        }

        val achievementProgress = achievements.map { ach ->
            val current = when (ach.metricType) {
                "checkins" -> overall.totalCheckIns
                "streak" -> maxBestStreak
                "journey" -> completedChallenges
                "focus" -> totalFocusMinutes.toInt()
                "mantra" -> if (ach.isUnlocked || hasPersonalMantra) 1 else 0
                else -> if (ach.isUnlocked) ach.threshold else 0
            }
            AchievementProgressItem(
                achievement = ach,
                currentProgress = current.coerceAtMost(ach.threshold.coerceAtLeast(1)),
                targetThreshold = ach.threshold.coerceAtLeast(1)
            )
        }

        StatsUiState(
            isLoading = false,
            overall = overall,
            habitRows = rows,
            achievements = achievementProgress,
            totalFocusMinutes = totalFocusMinutes,
            activeHabitCount = habits.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())
}
