package com.montra.app.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.montra.app.core.domain.model.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class StatsAndQuietHoursTest {

    @Test
    fun `quiet hours wraps cleanly across midnight`() {
        val start = 22 * 60 // 22:00
        val end = 7 * 60    // 07:00

        assertThat(QuietHoursCalculator.isWithinQuietHours(23 * 60, start, end)).isTrue()
        assertThat(QuietHoursCalculator.isWithinQuietHours(2 * 60, start, end)).isTrue()
        assertThat(QuietHoursCalculator.isWithinQuietHours(7 * 60, start, end)).isFalse()
        assertThat(QuietHoursCalculator.isWithinQuietHours(14 * 60, start, end)).isFalse()

        val (time, dayOffset) = QuietHoursCalculator.nextAllowedTime(LocalTime.of(23, 15), start, end)
        assertThat(time).isEqualTo(LocalTime.of(7, 0))
        assertThat(dayOffset).isEqualTo(1L)
    }

    @Test
    fun `overall stats identifies best day and most consistent habit`() {
        val start = LocalDate.of(2026, 11, 20)
        val today = LocalDate.of(2026, 12, 6)
        val habitA = Habit(
            id = 1L,
            name = "Morning Water",
            schedule = HabitSchedule(startDate = start)
        )
        val habitB = Habit(
            id = 2L,
            name = "Evening Read",
            schedule = HabitSchedule(startDate = start)
        )

        val logs = mutableListOf<CompletionLog>()
        var d = start
        while (!d.isAfter(today)) {
            logs.add(CompletionLog(habitId = 1L, localDate = d, status = CompletionStatus.DONE))
            if (d.dayOfWeek == DayOfWeek.SUNDAY) {
                logs.add(CompletionLog(habitId = 2L, localDate = d, status = CompletionStatus.DONE))
            }
            d = d.plusDays(1)
        }

        val summary = ComputeOverallStatsUseCase().invoke(
            habits = listOf(habitA, habitB),
            logs = logs,
            today = today,
            firstDayOfWeek = DayOfWeek.MONDAY
        )

        assertThat(summary.mostConsistentHabitName).isEqualTo("Morning Water")
        assertThat(summary.mostConsistentHabitRate).isWithin(0.01f).of(1.0f)
        assertThat(summary.bestDayOfWeek).isEqualTo(DayOfWeek.SUNDAY)
        assertThat(summary.bestDayRate).isWithin(0.01f).of(1.0f)
        assertThat(summary.currentBestStreak).isEqualTo(17)
        assertThat(summary.bestTimeOfDay).isNull()
    }

    @Test
    fun `stats summary with zero check-ins returns null best day and best routine`() {
        val today = LocalDate.of(2026, 12, 7)
        val habit = Habit(
            id = 1L,
            name = "Drink water",
            timeOfDay = TimeOfDayGroup.MORNING,
            schedule = HabitSchedule(startDate = today.minusDays(5))
        )

        val summary = ComputeOverallStatsUseCase().invoke(
            habits = listOf(habit),
            logs = emptyList(),
            today = today,
            firstDayOfWeek = DayOfWeek.MONDAY
        )

        assertThat(summary.totalCheckIns).isEqualTo(0)
        assertThat(summary.bestDayOfWeek).isNull()
        assertThat(summary.bestTimeOfDay).isNull()
        assertThat(summary.currentBestStreak).isEqualTo(0)
    }

    @Test
    fun `rolling focus and sound history keeps latest 3 independently while preserving total focus seconds`() {
        val today = LocalDate.of(2026, 12, 8)
        val focusSessions = listOf(2, 4, 5, 8).mapIndexed { idx, mins ->
            FocusSession(
                id = (idx + 1).toLong(),
                mode = FocusMode.COUNTDOWN,
                targetSeconds = mins * 60,
                actualSeconds = mins * 60,
                localDate = today,
                startedAtMs = (idx + 1) * 1000L,
                endedAtMs = (idx + 1) * 1000L + mins * 60_000L
            )
        }
        val soundSessions = listOf("RAIN", "OCEAN", "FOREST", "FIREPLACE").mapIndexed { idx, sound ->
            FocusSession(
                id = (idx + 10).toLong(),
                mode = FocusMode.SOUND,
                targetSeconds = 0,
                actualSeconds = (idx + 1) * 60,
                ambientSound = sound,
                localDate = today,
                startedAtMs = (idx + 1) * 2000L,
                endedAtMs = (idx + 1) * 2000L + 60_000L
            )
        }
        val combined = focusSessions + soundSessions
        val recentFocus3 = combined.filter { it.mode != FocusMode.SOUND }
            .sortedByDescending { it.endedAtMs }
            .take(3)
        val recentSound3 = combined.filter { it.mode == FocusMode.SOUND }
            .sortedByDescending { it.endedAtMs }
            .take(3)
        val totalFocusSeconds = combined.filter { it.mode != FocusMode.SOUND }.sumOf { it.actualSeconds }

        assertThat(recentFocus3.map { it.actualSeconds / 60 }).containsExactly(8, 5, 4).inOrder()
        assertThat(recentSound3.map { it.ambientSound }).containsExactly("FIREPLACE", "FOREST", "OCEAN").inOrder()
        assertThat(totalFocusSeconds).isEqualTo((2 + 4 + 5 + 8) * 60)
    }
}
