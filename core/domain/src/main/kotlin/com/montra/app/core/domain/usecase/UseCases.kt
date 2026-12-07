package com.montra.app.core.domain.usecase

import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.streak.StreakCalculator
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class StatBarBucket(
    val label: String,
    val rate: Float
)

data class OverallStatsSummary(
    val dailyRate: Float,
    val weeklyRate: Float,
    val monthlyRate: Float,
    val bestDayOfWeek: DayOfWeek?,
    val bestDayRate: Float,
    val mostConsistentHabitName: String?,
    val mostConsistentHabitRate: Float,
    val totalCheckIns: Int,
    val weeklyBars: List<StatBarBucket> = emptyList(),
    val monthlyBars: List<StatBarBucket> = emptyList(),
    val yearlyBars: List<StatBarBucket> = emptyList()
)

class EvaluateAchievementsUseCase(
    private val achievementRepository: AchievementRepository
) {
    suspend operator fun invoke(
        maxBestStreak: Int,
        totalCheckIns: Int,
        completedChallengesCount: Int,
        totalFocusMinutes: Long,
        nowMs: Long
    ) {
        val unlocks = buildList {
            if (totalCheckIns >= 1) add("first_step")
            if (maxBestStreak >= 3) add("streak_3")
            if (maxBestStreak >= 7) add("streak_7")
            if (maxBestStreak >= 21) add("streak_21")
            if (maxBestStreak >= 30) add("streak_30")
            if (maxBestStreak >= 100) add("streak_100")
            if (totalCheckIns >= 100) add("checkins_100")
            if (completedChallengesCount >= 1) add("first_journey")
            if (totalFocusMinutes >= 600) add("deep_focus_10h")
        }
        unlocks.forEach { id -> achievementRepository.unlockAchievement(id, nowMs) }
    }
}

class ComputeOverallStatsUseCase {
    operator fun invoke(
        habits: List<Habit>,
        logs: List<CompletionLog>,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek
    ): OverallStatsSummary {
        if (habits.isEmpty()) {
            return OverallStatsSummary(0f, 0f, 0f, null, 0f, null, 0f, 0)
        }
        val logsByHabit = logs.groupBy { it.habitId }
        val dailyRate = computeWindowRate(habits, logsByHabit, today, today)
        val weeklyRate = computeWindowRate(habits, logsByHabit, today.minusDays(6), today)
        val monthlyRate = computeWindowRate(habits, logsByHabit, today.minusDays(29), today)

        val dayBuckets = DayOfWeek.entries.associateWith { mutableListOf<Boolean>() }
        var cursor = today.minusDays(29)
        while (!cursor.isAfter(today)) {
            val dow = cursor.dayOfWeek
            habits.forEach { habit ->
                if (StreakCalculator.isScheduledOn(habit.schedule, cursor)) {
                    val status = logsByHabit[habit.id]?.firstOrNull { it.localDate == cursor }?.status
                    if (status != CompletionStatus.SKIPPED) {
                        dayBuckets.getValue(dow).add(status == CompletionStatus.DONE)
                    }
                }
            }
            cursor = cursor.plusDays(1)
        }

        val bestDayEntry = dayBuckets
            .filterValues { it.isNotEmpty() }
            .maxByOrNull { (_, hits) -> hits.count { it }.toFloat() / hits.size }

        val bestDayRate = bestDayEntry?.value?.let { hits ->
            hits.count { it }.toFloat() / hits.size
        } ?: 0f

        val topHabit = habits.map { habit ->
            val result = StreakCalculator.calculate(
                habit = habit,
                logs = logsByHabit[habit.id].orEmpty(),
                today = today,
                firstDayOfWeek = firstDayOfWeek
            )
            habit to result.completionRate
        }.maxByOrNull { it.second }

        val weekStart = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val weeklyBars = (0L..6L).map { offset ->
            val d = weekStart.plusDays(offset)
            val label = d.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            val rate = if (d.isAfter(today)) 0f else computeWindowRate(habits, logsByHabit, d, d)
            StatBarBucket(label, rate)
        }

        val monthlyBars = (3L downTo 0L).map { w ->
            val end = today.minusDays(w * 7)
            val start = end.minusDays(6)
            StatBarBucket("Wk ${4 - w}", computeWindowRate(habits, logsByHabit, start, end))
        }

        val yearlyBars = (5L downTo 0L).map { m ->
            val monthDate = today.minusMonths(m)
            val mStart = monthDate.withDayOfMonth(1)
            val mEnd = if (m == 0L) today else monthDate.withDayOfMonth(monthDate.lengthOfMonth())
            val label = monthDate.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            StatBarBucket(label, computeWindowRate(habits, logsByHabit, mStart, mEnd))
        }

        return OverallStatsSummary(
            dailyRate = dailyRate,
            weeklyRate = weeklyRate,
            monthlyRate = monthlyRate,
            bestDayOfWeek = bestDayEntry?.key,
            bestDayRate = bestDayRate,
            mostConsistentHabitName = topHabit?.first?.name,
            mostConsistentHabitRate = topHabit?.second ?: 0f,
            totalCheckIns = logs.count { it.status == CompletionStatus.DONE },
            weeklyBars = weeklyBars,
            monthlyBars = monthlyBars,
            yearlyBars = yearlyBars
        )
    }

    private fun computeWindowRate(
        habits: List<Habit>,
        logsByHabit: Map<Long, List<CompletionLog>>,
        start: LocalDate,
        end: LocalDate
    ): Float {
        var due = 0
        var done = 0
        var cursor = start
        while (!cursor.isAfter(end)) {
            habits.forEach { habit ->
                if (StreakCalculator.isScheduledOn(habit.schedule, cursor)) {
                    val status = logsByHabit[habit.id]?.firstOrNull { it.localDate == cursor }?.status
                    if (status != CompletionStatus.SKIPPED) {
                        due++
                        if (status == CompletionStatus.DONE) done++
                    }
                }
            }
            cursor = cursor.plusDays(1)
        }
        return if (due == 0) 0f else (done.toFloat() / due.toFloat()).coerceIn(0f, 1f)
    }
}

object QuietHoursCalculator {
    fun isWithinQuietHours(
        timeMinutes: Int,
        quietStartMinutes: Int,
        quietEndMinutes: Int
    ): Boolean {
        if (quietStartMinutes == quietEndMinutes) return false
        return if (quietStartMinutes < quietEndMinutes) {
            timeMinutes in quietStartMinutes until quietEndMinutes
        } else {
            timeMinutes >= quietStartMinutes || timeMinutes < quietEndMinutes
        }
    }

    fun nextAllowedTime(
        candidate: LocalTime,
        quietStartMinutes: Int,
        quietEndMinutes: Int
    ): Pair<LocalTime, Long> {
        val candidateMin = candidate.hour * 60 + candidate.minute
        if (!isWithinQuietHours(candidateMin, quietStartMinutes, quietEndMinutes)) {
            return candidate to 0L
        }
        val endTime = LocalTime.of(quietEndMinutes / 60, quietEndMinutes % 60)
        val dayOffset = if (quietStartMinutes > quietEndMinutes && candidateMin >= quietStartMinutes) 1L else 0L
        return endTime to dayOffset
    }
}
