package com.montra.app.core.domain.streak

import com.google.common.truth.Truth.assertThat
import com.montra.app.core.domain.model.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class StreakCalculatorTest {

    private fun habit(
        frequencyType: FrequencyType = FrequencyType.EVERY_DAY,
        weekdays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
        timesPerWeek: Int = 7,
        monthDays: Set<Int> = emptySet(),
        yearlyMonth: Int? = null,
        yearlyDay: Int? = null,
        startDate: LocalDate = LocalDate.of(2026, 11, 1),
        endDate: LocalDate? = null,
        polarity: HabitPolarity = HabitPolarity.BUILD
    ) = Habit(
        id = 1L,
        name = "Test Habit",
        polarity = polarity,
        schedule = HabitSchedule(
            id = 1L,
            habitId = 1L,
            frequencyType = frequencyType,
            weekdays = weekdays,
            timesPerWeek = timesPerWeek,
            monthDays = monthDays,
            yearlyMonth = yearlyMonth,
            yearlyDay = yearlyDay,
            startDate = startDate,
            endDate = endDate
        )
    )

    private fun log(date: LocalDate, status: CompletionStatus = CompletionStatus.DONE) =
        CompletionLog(habitId = 1L, localDate = date, status = status)

    @Test
    fun `daily streak counts consecutive days and keeps streak alive before today check-in`() {
        val h = habit(startDate = LocalDate.of(2026, 12, 1))
        val today = LocalDate.of(2026, 12, 5)
        val logs = listOf(
            log(LocalDate.of(2026, 12, 1)),
            log(LocalDate.of(2026, 12, 2)),
            log(LocalDate.of(2026, 12, 3)),
            log(LocalDate.of(2026, 12, 4))
        )

        val result = StreakCalculator.calculate(h, logs, today)
        assertThat(result.currentStreak).isEqualTo(4)
        assertThat(result.bestStreak).isEqualTo(4)
        assertThat(result.completionRate).isWithin(0.001f).of(1.0f)
    }

    @Test
    fun `non-scheduled weekdays do not break specific-weekday streak`() {
        // Mon, Wed, Fri habit starting Mon 2026-11-30
        val h = habit(
            frequencyType = FrequencyType.SPECIFIC_WEEKDAYS,
            weekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
            startDate = LocalDate.of(2026, 11, 30)
        )
        val today = LocalDate.of(2026, 12, 7) // Next Monday
        val logs = listOf(
            log(LocalDate.of(2026, 11, 30)), // Mon
            log(LocalDate.of(2026, 12, 2)),  // Wed
            log(LocalDate.of(2026, 12, 4)),  // Fri
            log(LocalDate.of(2026, 12, 7))   // Mon
        )

        val result = StreakCalculator.calculate(h, logs, today)
        assertThat(result.currentStreak).isEqualTo(4)
        assertThat(result.bestStreak).isEqualTo(4)
        assertThat(result.completionRate).isWithin(0.001f).of(1.0f)
    }

    @Test
    fun `skipped day preserves streak without incrementing or hurting rate`() {
        val h = habit(startDate = LocalDate.of(2026, 12, 1))
        val today = LocalDate.of(2026, 12, 4)
        val logs = listOf(
            log(LocalDate.of(2026, 12, 1), CompletionStatus.DONE),
            log(LocalDate.of(2026, 12, 2), CompletionStatus.SKIPPED),
            log(LocalDate.of(2026, 12, 3), CompletionStatus.DONE),
            log(LocalDate.of(2026, 12, 4), CompletionStatus.DONE)
        )

        val result = StreakCalculator.calculate(h, logs, today)
        assertThat(result.currentStreak).isEqualTo(3)
        assertThat(result.totalSkipped).isEqualTo(1)
        assertThat(result.completionRate).isWithin(0.001f).of(1.0f)
    }

    @Test
    fun `back-filling a missed past day restores uninterrupted streak`() {
        val h = habit(startDate = LocalDate.of(2026, 12, 1))
        val today = LocalDate.of(2026, 12, 4)
        val initialLogs = listOf(
            log(LocalDate.of(2026, 12, 1)),
            log(LocalDate.of(2026, 12, 3)),
            log(LocalDate.of(2026, 12, 4))
        )

        val beforeBackfill = StreakCalculator.calculate(h, initialLogs, today)
        assertThat(beforeBackfill.currentStreak).isEqualTo(2)

        val backfilledLogs = initialLogs + log(LocalDate.of(2026, 12, 2))
        val afterBackfill = StreakCalculator.calculate(h, backfilledLogs, today)
        assertThat(afterBackfill.currentStreak).isEqualTo(4)
        assertThat(afterBackfill.bestStreak).isEqualTo(4)
    }

    @Test
    fun `quit habit slip resets current streak while preserving best streak`() {
        val h = habit(
            startDate = LocalDate.of(2026, 12, 1),
            polarity = HabitPolarity.QUIT
        )
        val today = LocalDate.of(2026, 12, 6)
        val logs = listOf(
            log(LocalDate.of(2026, 12, 1), CompletionStatus.DONE),
            log(LocalDate.of(2026, 12, 2), CompletionStatus.DONE),
            log(LocalDate.of(2026, 12, 3), CompletionStatus.DONE),
            log(LocalDate.of(2026, 12, 4), CompletionStatus.SLIP),
            log(LocalDate.of(2026, 12, 5), CompletionStatus.DONE),
            log(LocalDate.of(2026, 12, 6), CompletionStatus.DONE)
        )

        val result = StreakCalculator.calculate(h, logs, today)
        assertThat(result.currentStreak).isEqualTo(2)
        assertThat(result.bestStreak).isEqualTo(3)
    }

    @Test
    fun `x times per week respects firstDayOfWeek and bridges completed weeks`() {
        // Week 1: Mon 2026-11-23 .. Sun 2026-11-29 (3 done -> meets 3x/wk)
        // Week 2: Mon 2026-11-30 .. Sun 2026-12-06 (3 done -> meets 3x/wk)
        // Week 3 (current): Mon 2026-12-07 (1 done so far -> keeps streak alive)
        val h = habit(
            frequencyType = FrequencyType.X_TIMES_PER_WEEK,
            timesPerWeek = 3,
            startDate = LocalDate.of(2026, 11, 23)
        )
        val today = LocalDate.of(2026, 12, 7)
        val logs = listOf(
            log(LocalDate.of(2026, 11, 23)),
            log(LocalDate.of(2026, 11, 25)),
            log(LocalDate.of(2026, 11, 28)),
            log(LocalDate.of(2026, 12, 1)),
            log(LocalDate.of(2026, 12, 3)),
            log(LocalDate.of(2026, 12, 5)),
            log(LocalDate.of(2026, 12, 7))
        )

        val result = StreakCalculator.calculate(h, logs, today, DayOfWeek.MONDAY)
        assertThat(result.currentStreak).isEqualTo(7)
        assertThat(result.bestStreak).isEqualTo(7)
    }

    @Test
    fun `x times per week resets when a past week misses quota`() {
        val h = habit(
            frequencyType = FrequencyType.X_TIMES_PER_WEEK,
            timesPerWeek = 3,
            startDate = LocalDate.of(2026, 11, 23)
        )
        val today = LocalDate.of(2026, 12, 7)
        val logs = listOf(
            // Week 1: only 2 completions (< 3) -> breaks at end of week 1
            log(LocalDate.of(2026, 11, 23)),
            log(LocalDate.of(2026, 11, 25)),
            // Week 2: 3 completions
            log(LocalDate.of(2026, 11, 30)),
            log(LocalDate.of(2026, 12, 2)),
            log(LocalDate.of(2026, 12, 4))
        )

        val result = StreakCalculator.calculate(h, logs, today, DayOfWeek.MONDAY)
        assertThat(result.currentStreak).isEqualTo(3)
        assertThat(result.bestStreak).isEqualTo(3)
    }

    @Test
    fun `monthly habit clamps 31st cleanly onto shorter months`() {
        val h = habit(
            frequencyType = FrequencyType.MONTHLY,
            monthDays = setOf(31),
            startDate = LocalDate.of(2026, 1, 1)
        )
        assertThat(StreakCalculator.isScheduledOn(h.schedule, LocalDate.of(2026, 1, 31))).isTrue()
        assertThat(StreakCalculator.isScheduledOn(h.schedule, LocalDate.of(2026, 2, 28))).isTrue()
        assertThat(StreakCalculator.isScheduledOn(h.schedule, LocalDate.of(2026, 4, 30))).isTrue()
        assertThat(StreakCalculator.isScheduledOn(h.schedule, LocalDate.of(2026, 4, 15))).isFalse()
    }

    @Test
    fun `yearly leap day habit falls back to feb 28 on non-leap years`() {
        val h = habit(
            frequencyType = FrequencyType.YEARLY,
            yearlyMonth = 2,
            yearlyDay = 29,
            startDate = LocalDate.of(2024, 2, 29)
        )
        assertThat(StreakCalculator.isScheduledOn(h.schedule, LocalDate.of(2024, 2, 29))).isTrue()
        assertThat(StreakCalculator.isScheduledOn(h.schedule, LocalDate.of(2025, 2, 28))).isTrue()
    }

    @Test
    fun `future dated logs after backward clock shift are ignored and flagged`() {
        val h = habit(startDate = LocalDate.of(2026, 12, 1))
        val today = LocalDate.of(2026, 12, 3)
        val logs = listOf(
            log(LocalDate.of(2026, 12, 1)),
            log(LocalDate.of(2026, 12, 2)),
            log(LocalDate.of(2026, 12, 10)) // future relative to device date
        )

        val result = StreakCalculator.calculate(h, logs, today)
        assertThat(result.hasFutureDatedLogs).isTrue()
        assertThat(result.currentStreak).isEqualTo(2)
        assertThat(result.totalCompletions).isEqualTo(2)
    }
}
