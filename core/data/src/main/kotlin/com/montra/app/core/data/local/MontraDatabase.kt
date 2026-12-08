package com.montra.app.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 4,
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

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_settings ADD COLUMN display_name TEXT NOT NULL DEFAULT 'Friend'")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN profile_tagline TEXT NOT NULL DEFAULT 'Build better habits'")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN avatar_key TEXT NOT NULL DEFAULT 'sprout'")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN pin_code TEXT")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN app_lock_enabled INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("PRAGMA foreign_keys=OFF")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `challenges_new` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `category_slug` TEXT NOT NULL,
                        `badge_icon_key` TEXT NOT NULL,
                        `total_days` INTEGER NOT NULL,
                        `sort_order` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `challenges_new` (`id`, `title`, `subtitle`, `category_slug`, `badge_icon_key`, `total_days`, `sort_order`)
                    SELECT `id`, `title`, `subtitle`, `category_slug`, `badge_icon_key`, `total_days`, `sort_order` FROM `challenges`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `challenges`")
                db.execSQL("ALTER TABLE `challenges_new` RENAME TO `challenges`")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_settings_new` (
                        `id` INTEGER NOT NULL,
                        `theme_mode` TEXT NOT NULL,
                        `accent_key` TEXT NOT NULL,
                        `first_day_of_week` TEXT NOT NULL,
                        `language_tag` TEXT NOT NULL,
                        `notifications_enabled` INTEGER NOT NULL,
                        `quiet_start_minutes` INTEGER NOT NULL,
                        `quiet_end_minutes` INTEGER NOT NULL,
                        `morning_mantra_enabled` INTEGER NOT NULL,
                        `morning_mantra_minutes` INTEGER NOT NULL,
                        `haptics_enabled` INTEGER NOT NULL,
                        `celebrations_enabled` INTEGER NOT NULL,
                        `has_completed_onboarding` INTEGER NOT NULL,
                        `display_name` TEXT NOT NULL,
                        `profile_tagline` TEXT NOT NULL,
                        `avatar_key` TEXT NOT NULL,
                        `pin_code` TEXT,
                        `app_lock_enabled` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `user_settings_new` (
                        `id`, `theme_mode`, `accent_key`, `first_day_of_week`, `language_tag`,
                        `notifications_enabled`, `quiet_start_minutes`, `quiet_end_minutes`,
                        `morning_mantra_enabled`, `morning_mantra_minutes`, `haptics_enabled`,
                        `celebrations_enabled`, `has_completed_onboarding`, `display_name`,
                        `profile_tagline`, `avatar_key`, `pin_code`, `app_lock_enabled`
                    )
                    SELECT
                        `id`, `theme_mode`, `accent_key`, `first_day_of_week`,
                        CASE WHEN `language_tag` IN ('en', 'ta', 'hi') THEN `language_tag` ELSE 'en' END,
                        `notifications_enabled`, `quiet_start_minutes`, `quiet_end_minutes`,
                        `morning_mantra_enabled`, `morning_mantra_minutes`, `haptics_enabled`,
                        `celebrations_enabled`, `has_completed_onboarding`, `display_name`,
                        `profile_tagline`, `avatar_key`, `pin_code`, `app_lock_enabled`
                    FROM `user_settings`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `user_settings`")
                db.execSQL("ALTER TABLE `user_settings_new` RENAME TO `user_settings`")
                db.execSQL("PRAGMA foreign_keys=ON")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `user_settings` ADD COLUMN `has_entered_name` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `user_settings` ADD COLUMN `onboarding_targets_json` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("UPDATE `user_settings` SET `has_entered_name` = 1 WHERE `has_completed_onboarding` = 1")
            }
        }
    }
}
