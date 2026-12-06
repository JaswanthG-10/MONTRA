package com.montra.app.core.domain.streak

import com.montra.app.core.domain.model.CompletionLog
import com.montra.app.core.domain.model.CompletionStatus
import com.montra.app.core.domain.model.FrequencyType
import com.montra.app.core.domain.model.Habit
import com.montra.app.core.domain.model.HabitSchedule
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class StreakResult(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalCompletions: Int,
    val totalSkipped: Int,
    val completionRate: Float,
    val hasFutureDatedLogs: Boolean
)

/**
 * Pure Kotlin, timezone/DST-safe schedule and streak engine.
 *
 * All calculations operate exclusively on [LocalDate] calendar days so daylight-saving
 * transitions (23h/25h days) or timezone hops never shift check-ins across day boundaries.
 */
object StreakCalculator {

    /**
     * Returns true if [habit] is expected to be performed on [date] according to its [HabitSchedule].
     * For [FrequencyType.X_TIMES_PER_WEEK], every day within the active [startDate..endDate] window
     * is eligible to be logged until the weekly target is met.
     */
    fun isScheduledOn(schedule: HabitSchedule, date: LocalDate): Boolean {
        if (date.isBefore(schedule.startDate)) return false
        if (schedule.endDate != null && date.isAfter(schedule.endDate)) return false

        return when (schedule.frequencyType) {
            FrequencyType.EVERY_DAY -> true
            FrequencyType.SPECIFIC_WEEKDAYS -> date.dayOfWeek in schedule.weekdays
            FrequencyType.X_TIMES_PER_WEEK -> true
            FrequencyType.MONTHLY -> {
                if (schedule.monthDays.isEmpty()) {
                    date.dayOfMonth == schedule.startDate.dayOfMonth.coerceAtMost(date.lengthOfMonth())
                } else {
                    val effectiveDays = schedule.monthDays.map { it.coerceIn(1, date.lengthOfMonth()) }
                    date.dayOfMonth in effectiveDays
                }
            }
            FrequencyType.YEARLY -> {
                val targetMonth = schedule.yearlyMonth ?: schedule.startDate.monthValue
                val targetDay = schedule.yearlyDay ?: schedule.startDate.dayOfMonth
                date.monthValue == targetMonth &&
                    date.dayOfMonth == targetDay.coerceIn(1, date.lengthOfMonth())
            }
        }
    }

    /**
     * Computes current streak, best streak, total completions, completion rate, and clock-skew flag.
     */
    fun calculate(
        habit: Habit,
        logs: List<CompletionLog>,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY
    ): StreakResult {
        val schedule = habit.schedule
        val effectiveEnd = when {
            schedule.endDate != null && schedule.endDate.isBefore(today) -> schedule.endDate
            else -> today
        }

        val hasFutureDatedLogs = logs.any { it.localDate.isAfter(today) }
        val logByDate = logs
            .filter { !it.localDate.isAfter(today) }
            .associateBy { it.localDate }

        val totalCompletions = logByDate.values.count { it.status == CompletionStatus.DONE }
        val totalSkipped = logByDate.values.count { it.status == CompletionStatus.SKIPPED }

        if (effectiveEnd.isBefore(schedule.startDate)) {
            return StreakResult(
                currentStreak = 0,
                bestStreak = 0,
                totalCompletions = totalCompletions,
                totalSkipped = totalSkipped,
                completionRate = 0f,
                hasFutureDatedLogs = hasFutureDatedLogs
            )
        }

        if (schedule.frequencyType == FrequencyType.X_TIMES_PER_WEEK) {
            return calculateWeeklyQuotaStreak(
                schedule = schedule,
                logByDate = logByDate,
                today = today,
                effectiveEnd = effectiveEnd,
                firstDayOfWeek = firstDayOfWeek,
                totalCompletions = totalCompletions,
                totalSkipped = totalSkipped,
                hasFutureDatedLogs = hasFutureDatedLogs
            )
        }

        var runningStreak = 0
        var bestStreak = 0
        var scheduledCount = 0
        var completedScheduledCount = 0

        var cursor = schedule.startDate
        while (!cursor.isAfter(effectiveEnd)) {
            val scheduled = isScheduledOn(schedule, cursor)
            val log = logByDate[cursor]

            if (scheduled) {
                when (log?.status) {
                    CompletionStatus.DONE -> {
                        scheduledCount++
                        completedScheduledCount++
                        runningStreak++
                        if (runningStreak > bestStreak) bestStreak = runningStreak
                    }
                    CompletionStatus.SKIPPED -> {
                        // Skipped days neither increment nor break the streak and are excluded from denominator.
                    }
                    CompletionStatus.SLIP, CompletionStatus.MISSED -> {
                        scheduledCount++
                        runningStreak = 0
                    }
                    null -> {
                        // Today still in progress does not break the streak yet; past unlogged scheduled days do.
                        if (cursor.isBefore(today)) {
                            scheduledCount++
                            runningStreak = 0
                        }
                    }
                }
            } else if (log?.status == CompletionStatus.DONE) {
                // Bonus completion on a non-scheduled day counts positively.
                runningStreak++
                if (runningStreak > bestStreak) bestStreak = runningStreak
            } else if (log?.status == CompletionStatus.SLIP) {
                runningStreak = 0
            }

            cursor = cursor.plusDays(1)
        }

        val completionRate = if (scheduledCount == 0) {
            0f
        } else {
            (completedScheduledCount.toFloat() / scheduledCount.toFloat()).coerceIn(0f, 1f)
        }

        return StreakResult(
            currentStreak = runningStreak,
            bestStreak = maxOf(bestStreak, runningStreak),
            totalCompletions = totalCompletions,
            totalSkipped = totalSkipped,
            completionRate = completionRate,
            hasFutureDatedLogs = hasFutureDatedLogs
        )
    }

    private fun calculateWeeklyQuotaStreak(
        schedule: HabitSchedule,
        logByDate: Map<LocalDate, CompletionLog>,
        today: LocalDate,
        effectiveEnd: LocalDate,
        firstDayOfWeek: DayOfWeek,
        totalCompletions: Int,
        totalSkipped: Int,
        hasFutureDatedLogs: Boolean
    ): StreakResult {
        val targetPerWeek = schedule.timesPerWeek.coerceIn(1, 7)
        val firstWeekStart = schedule.startDate.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val endWeekStart = effectiveEnd.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))

        var runningStreak = 0
        var bestStreak = 0
        var expectedUnits = 0
        var completedUnits = 0

        var weekStart = firstWeekStart
        while (!weekStart.isAfter(endWeekStart)) {
            val weekEnd = weekStart.plusDays(6)
            val activeStart = maxOf(weekStart, schedule.startDate)
            val activeEnd = minOf(weekEnd, effectiveEnd)

            var weekDone = 0
            var weekSkipped = 0
            var weekSlipped = false

            var day = activeStart
            while (!day.isAfter(activeEnd)) {
                when (logByDate[day]?.status) {
                    CompletionStatus.DONE -> weekDone++
                    CompletionStatus.SKIPPED -> weekSkipped++
                    CompletionStatus.SLIP -> weekSlipped = true
                    CompletionStatus.MISSED, null -> Unit
                }
                day = day.plusDays(1)
            }

            val isCurrentInProgressWeek = weekStart == currentWeekStart &&
                (schedule.endDate == null || !schedule.endDate.isBefore(today))

            // Scale expectation proportionally if start/end cuts across a partial week.
            val activeDaysInWeek = (activeEnd.toEpochDay() - activeStart.toEpochDay() + 1).toInt().coerceIn(1, 7)
            val weekGoal = minOf(targetPerWeek, activeDaysInWeek)
            val effectiveGoal = (weekGoal - weekSkipped).coerceAtLeast(0)

            if (weekSlipped) {
                runningStreak = 0
            } else if (weekDone >= effectiveGoal) {
                runningStreak += weekDone
                if (runningStreak > bestStreak) bestStreak = runningStreak
            } else if (isCurrentInProgressWeek) {
                // Current week still open: keep previous streak alive and add today's done check-ins.
                runningStreak += weekDone
                if (runningStreak > bestStreak) bestStreak = runningStreak
            } else {
                runningStreak = 0
            }

            if (!isCurrentInProgressWeek || weekDone > 0) {
                expectedUnits += effectiveGoal
                completedUnits += minOf(weekDone, effectiveGoal)
            }

            weekStart = weekStart.plusWeeks(1)
        }

        val rate = if (expectedUnits == 0) {
            if (totalCompletions > 0) 1f else 0f
        } else {
            (completedUnits.toFloat() / expectedUnits.toFloat()).coerceIn(0f, 1f)
        }

        return StreakResult(
            currentStreak = runningStreak,
            bestStreak = maxOf(bestStreak, runningStreak),
            totalCompletions = totalCompletions,
            totalSkipped = totalSkipped,
            completionRate = rate,
            hasFutureDatedLogs = hasFutureDatedLogs
        )
    }

    private fun maxOf(a: LocalDate, b: LocalDate): LocalDate = if (a.isAfter(b)) a else b
    private fun minOf(a: LocalDate, b: LocalDate): LocalDate = if (a.isBefore(b)) a else b
}
