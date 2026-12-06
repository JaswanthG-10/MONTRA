package com.montra.app.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.montra.app.core.data.local.converter.MontraTypeConverters
import com.montra.app.core.data.local.dao.*
import com.montra.app.core.data.local.entity.*

@Database(
    entities = [
        CategoryEntity::class,
        HabitEntity::class,
        HabitScheduleEntity::class,
        CompletionLogEntity::class,
        ReminderEntity::class,
        ChallengeEntity::class,
        ChallengeDayEntity::class,
        ChallengeProgressEntity::class,
        TaskEntity::class,
        TaskSubtaskEntity::class,
        FocusSessionEntity::class,
        AchievementEntity::class,
        MantraEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(MontraTypeConverters::class)
abstract class MontraDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun habitDao(): HabitDao
    abstract fun completionLogDao(): CompletionLogDao
    abstract fun reminderDao(): ReminderDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun taskDao(): TaskDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun achievementDao(): AchievementDao
    abstract fun mantraDao(): MantraDao
    abstract fun userSettingsDao(): UserSettingsDao
}
