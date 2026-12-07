package com.montra.app.core.domain.usecase

import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.streak.StreakCalculator
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class StatBarBucket(
    val label: String,
    val rate: Float,
    val scheduledCount: Int = 0,
    val completedCount: Int = 0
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
    val yearlyBars: List<StatBarBucket> = emptyList(),
    val yearlyRate: Float = 0f,
    val weeklyDeltaPercent: Int? = null,
    val monthlyDeltaPercent: Int? = null,
    val yearlyDeltaPercent: Int? = null,
    val currentBestStreak: Int = 0,
    val maxBestStreak: Int = 0,
    val bestTimeOfDay: TimeOfDayGroup? = null,
    val bestTimeOfDayRate: Float = 0f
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
        val yearlyRate = computeWindowRate(habits, logsByHabit, today.minusDays(364), today)

        val prevWeeklyCounts = computeWindowCounts(habits, logsByHabit, today.minusDays(13), today.minusDays(7))
        val prevMonthlyCounts = computeWindowCounts(habits, logsByHabit, today.minusDays(59), today.minusDays(30))
        val weeklyDelta = if (prevWeeklyCounts.first > 0) {
            ((weeklyRate - prevWeeklyCounts.second.toFloat() / prevWeeklyCounts.first) * 100).toInt()
        } else null
        val monthlyDelta = if (prevMonthlyCounts.first > 0) {
            ((monthlyRate - prevMonthlyCounts.second.toFloat() / prevMonthlyCounts.first) * 100).toInt()
        } else null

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
            .filterValues { hits -> hits.isNotEmpty() && hits.any { it } }
            .maxByOrNull { (_, hits) -> hits.count { it }.toFloat() / hits.size }

        val bestDayRate = bestDayEntry?.value?.let { hits ->
            hits.count { it }.toFloat() / hits.size
        } ?: 0f

        val streakResults = habits.map { habit ->
            habit to StreakCalculator.calculate(
                habit = habit,
                logs = logsByHabit[habit.id].orEmpty(),
                today = today,
                firstDayOfWeek = firstDayOfWeek
            )
        }
        val topHabit = streakResults
            .filter { it.second.totalCompletions > 0 }
            .maxByOrNull { it.second.completionRate }
        val currentBestStreak = streakResults.maxOfOrNull { it.second.currentStreak } ?: 0
        val maxBestStreak = streakResults.maxOfOrNull { it.second.bestStreak } ?: 0

        val routineStats = listOf(TimeOfDayGroup.MORNING, TimeOfDayGroup.AFTERNOON, TimeOfDayGroup.EVENING)
            .mapNotNull { group ->
                val groupHabits = habits.filter { it.timeOfDay == group }
                if (groupHabits.isEmpty()) return@mapNotNull null
                val (due, done) = computeWindowCounts(groupHabits, logsByHabit, today.minusDays(29), today)
                if (due == 0 || done == 0) null else group to (done.toFloat() / due.toFloat()).coerceIn(0f, 1f)
            }
            .maxByOrNull { it.second }

        val weekStart = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val weeklyBars = (0L..6L).map { offset ->
            val d = weekStart.plusDays(offset)
            val label = d.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            if (d.isAfter(today)) {
                StatBarBucket(label, 0f, 0, 0)
            } else {
                val (due, done) = computeWindowCounts(habits, logsByHabit, d, d)
                val rate = if (due == 0) 0f else (done.toFloat() / due.toFloat()).coerceIn(0f, 1f)
                StatBarBucket(label, rate, due, done)
            }
        }

        val monthlyBars = (3L downTo 0L).map { w ->
            val end = today.minusDays(w * 7)
            val start = end.minusDays(6)
            val (due, done) = computeWindowCounts(habits, logsByHabit, start, end)
            val rate = if (due == 0) 0f else (done.toFloat() / due.toFloat()).coerceIn(0f, 1f)
            StatBarBucket("Wk ${4 - w}", rate, due, done)
        }

        val yearlyBars = (5L downTo 0L).map { m ->
            val monthDate = today.minusMonths(m)
            val mStart = monthDate.withDayOfMonth(1)
            val mEnd = if (m == 0L) today else monthDate.withDayOfMonth(monthDate.lengthOfMonth())
            val label = monthDate.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            val (due, done) = computeWindowCounts(habits, logsByHabit, mStart, mEnd)
            val rate = if (due == 0) 0f else (done.toFloat() / due.toFloat()).coerceIn(0f, 1f)
            StatBarBucket(label, rate, due, done)
        }

        return OverallStatsSummary(
            dailyRate = dailyRate,
            weeklyRate = weeklyRate,
            monthlyRate = monthlyRate,
            bestDayOfWeek = bestDayEntry?.key,
            bestDayRate = bestDayRate,
            mostConsistentHabitName = topHabit?.first?.name,
            mostConsistentHabitRate = topHabit?.second?.completionRate ?: 0f,
            totalCheckIns = logs.count { it.status == CompletionStatus.DONE },
            weeklyBars = weeklyBars,
            monthlyBars = monthlyBars,
            yearlyBars = yearlyBars,
            yearlyRate = yearlyRate,
            weeklyDeltaPercent = weeklyDelta,
            monthlyDeltaPercent = monthlyDelta,
            yearlyDeltaPercent = null,
            currentBestStreak = currentBestStreak,
            maxBestStreak = maxBestStreak,
            bestTimeOfDay = routineStats?.first,
            bestTimeOfDayRate = routineStats?.second ?: 0f
        )
    }

    private fun computeWindowRate(
        habits: List<Habit>,
        logsByHabit: Map<Long, List<CompletionLog>>,
        start: LocalDate,
        end: LocalDate
    ): Float {
        val (due, done) = computeWindowCounts(habits, logsByHabit, start, end)
        return if (due == 0) 0f else (done.toFloat() / due.toFloat()).coerceIn(0f, 1f)
    }

    private fun computeWindowCounts(
        habits: List<Habit>,
        logsByHabit: Map<Long, List<CompletionLog>>,
        start: LocalDate,
        end: LocalDate
    ): Pair<Int, Int> {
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
        return due to done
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
