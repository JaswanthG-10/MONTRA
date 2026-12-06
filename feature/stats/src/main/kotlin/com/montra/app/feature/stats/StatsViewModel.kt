package com.montra.app.feature.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.streak.StreakCalculator
import com.montra.app.core.domain.usecase.ComputeOverallStatsUseCase
import com.montra.app.core.domain.usecase.OverallStatsSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HabitStatRow(
    val habit: Habit,
    val currentStreak: Int,
    val bestStreak: Int,
    val completionRate: Float,
    val totalCompletions: Int
)

data class StatsUiState(
    val overall: OverallStatsSummary = OverallStatsSummary(0f, 0f, 0f, null, 0f, null, 0f, 0),
    val habitRows: List<HabitStatRow> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val totalFocusMinutes: Long = 0L
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    habitRepository: HabitRepository,
    completionRepository: CompletionRepository,
    achievementRepository: AchievementRepository,
    focusRepository: FocusRepository,
    settingsRepository: SettingsRepository,
    private val backupRepository: BackupRepository,
    private val computeOverallStats: ComputeOverallStatsUseCase
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        habitRepository.observeActiveHabits(),
        completionRepository.observeLogsInRange(LocalDate.now().minusDays(365), LocalDate.now()),
        achievementRepository.observeAchievements(),
        focusRepository.observeTotalFocusSeconds(),
        settingsRepository.observeSettings()
    ) { habits, logs, achievements, focusSeconds, settings ->
        val today = LocalDate.now()
        val overall = computeOverallStats(habits, logs, today, settings.firstDayOfWeek)
        val rows = habits.map { h ->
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
        StatsUiState(
            overall = overall,
            habitRows = rows,
            achievements = achievements,
            totalFocusMinutes = focusSeconds / 60L
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    fun buildExportPayload(isCsv: Boolean, onReady: (String) -> Unit) {
        viewModelScope.launch {
            val payload = if (isCsv) backupRepository.exportToCsv() else backupRepository.exportToJson()
            onReady(payload)
        }
    }
}
