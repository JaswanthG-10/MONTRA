package com.montra.app.core.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.montra.app.core.data.local.MontraDatabase
import com.montra.app.core.data.local.entity.CompletionLogEntity
import com.montra.app.core.data.local.entity.HabitEntity
import com.montra.app.core.data.local.entity.HabitScheduleEntity
import com.montra.app.core.domain.model.CompletionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class MontraDatabaseTest {

    private lateinit var db: MontraDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MontraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun insertHabitAndCompletionLogRoundTripsCleanly() = runBlocking {
        val now = System.currentTimeMillis()
        val habitId = db.habitDao().insertHabit(
            HabitEntity(
                categoryId = null,
                name = "Morning Water",
                iconKey = "water",
                colorToken = "eucalyptus",
                createdAtMs = now,
                updatedAtMs = now
            )
        )
        db.habitDao().upsertSchedule(
            HabitScheduleEntity(habitId = habitId, startDate = LocalDate.of(2026, 12, 1))
        )
        val today = LocalDate.of(2026, 12, 6)
        db.completionLogDao().upsertLog(
            CompletionLogEntity(
                habitId = habitId,
                localDate = today,
                status = CompletionStatus.DONE,
                value = 1,
                updatedAtMs = now
            )
        )

        val habits = db.habitDao().observeActiveHabitsWithSchedules().first()
        val logs = db.completionLogDao().observeLogsForDate(today).first()
        assertThat(habits).hasSize(1)
        assertThat(habits.first().schedule?.startDate).isEqualTo(LocalDate.of(2026, 12, 1))
        assertThat(logs).hasSize(1)
        assertThat(logs.first().status).isEqualTo(CompletionStatus.DONE)
    }
}
