package com.montra.app.core.data.local.entity

import androidx.room.*
import com.montra.app.core.domain.model.*
import java.time.DayOfWeek
import java.time.LocalDate

@Entity(
    tableName = "categories",
    indices = [Index(value = ["slug"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val slug: String,
    val name: String,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "color_token") val colorToken: String,
    @ColumnInfo(name = "sort_order") val sortOrder: Int
)

@Entity(
    tableName = "habits",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["category_id"]),
        Index(value = ["is_archived", "time_of_day", "sort_order"])
    ]
)
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "category_id") val categoryId: Long?,
    val name: String,
    val polarity: HabitPolarity = HabitPolarity.BUILD,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "color_token") val colorToken: String,
    @ColumnInfo(name = "time_of_day") val timeOfDay: TimeOfDayGroup = TimeOfDayGroup.ANYTIME,
    @ColumnInfo(name = "goal_type") val goalType: GoalType = GoalType.CHECK,
    @ColumnInfo(name = "target_value") val targetValue: Int = 1,
    @ColumnInfo(name = "unit_label") val unitLabel: String = "",
    val notes: String = "",
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
    @ColumnInfo(name = "is_archived") val isArchived: Boolean = false,
    @ColumnInfo(name = "created_at_ms") val createdAtMs: Long,
    @ColumnInfo(name = "updated_at_ms") val updatedAtMs: Long
)

@Entity(
    tableName = "habit_schedules",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habit_id"], unique = true)]
)
data class HabitScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "habit_id") val habitId: Long,
    @ColumnInfo(name = "frequency_type") val frequencyType: FrequencyType = FrequencyType.EVERY_DAY,
    @ColumnInfo(name = "weekdays_mask") val weekdaysMask: Int = 0b1111111,
    @ColumnInfo(name = "times_per_week") val timesPerWeek: Int = 7,
    @ColumnInfo(name = "month_days_csv") val monthDaysCsv: String = "",
    @ColumnInfo(name = "yearly_month") val yearlyMonth: Int? = null,
    @ColumnInfo(name = "yearly_day") val yearlyDay: Int? = null,
    @ColumnInfo(name = "start_date") val startDate: LocalDate,
    @ColumnInfo(name = "end_date") val endDate: LocalDate? = null
)

@Entity(
    tableName = "completion_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habit_id", "local_date"], unique = true),
        Index(value = ["local_date"])
    ]
)
data class CompletionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "habit_id") val habitId: Long,
    @ColumnInfo(name = "local_date") val localDate: LocalDate,
    val status: CompletionStatus,
    val value: Int = 1,
    val note: String = "",
    @ColumnInfo(name = "updated_at_ms") val updatedAtMs: Long
)

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habit_id"]),
        Index(value = ["task_id"]),
        Index(value = ["request_code"], unique = true)
    ]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "owner_type") val ownerType: ReminderOwnerType,
    @ColumnInfo(name = "habit_id") val habitId: Long? = null,
    @ColumnInfo(name = "task_id") val taskId: Long? = null,
    @ColumnInfo(name = "time_minutes") val timeMinutes: Int,
    @ColumnInfo(name = "is_enabled") val isEnabled: Boolean = true,
    @ColumnInfo(name = "snooze_until_ms") val snoozeUntilMs: Long? = null,
    @ColumnInfo(name = "request_code") val requestCode: Int
)

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    @ColumnInfo(name = "category_slug") val categorySlug: String,
    @ColumnInfo(name = "badge_icon_key") val badgeIconKey: String,
    @ColumnInfo(name = "total_days") val totalDays: Int = 30,
    @ColumnInfo(name = "sort_order") val sortOrder: Int
)

@Entity(
    tableName = "challenge_days",
    foreignKeys = [
        ForeignKey(
            entity = ChallengeEntity::class,
            parentColumns = ["id"],
            childColumns = ["challenge_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["challenge_id", "day_number"], unique = true)]
)
data class ChallengeDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "challenge_id") val challengeId: String,
    @ColumnInfo(name = "day_number") val dayNumber: Int,
    @ColumnInfo(name = "stage_number") val stageNumber: Int,
    @ColumnInfo(name = "stage_title") val stageTitle: String,
    @ColumnInfo(name = "guidance_note") val guidanceNote: String,
    @ColumnInfo(name = "tasks_json") val tasksJson: String
)

@Entity(
    tableName = "challenge_progress",
    foreignKeys = [
        ForeignKey(
            entity = ChallengeEntity::class,
            parentColumns = ["id"],
            childColumns = ["challenge_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ChallengeProgressEntity(
    @PrimaryKey @ColumnInfo(name = "challenge_id") val challengeId: String,
    val status: ChallengeStatus = ChallengeStatus.NOT_STARTED,
    @ColumnInfo(name = "current_day") val currentDay: Int = 1,
    @ColumnInfo(name = "started_local_date") val startedLocalDate: LocalDate? = null,
    @ColumnInfo(name = "completed_local_date") val completedLocalDate: LocalDate? = null,
    @ColumnInfo(name = "completed_days_json") val completedDaysJson: String = "[]",
    @ColumnInfo(name = "day_tasks_state_json") val dayTasksStateJson: String = "{}",
    @ColumnInfo(name = "times_completed") val timesCompleted: Int = 0
)

@Entity(
    tableName = "tasks",
    indices = [Index(value = ["is_archived", "horizon", "due_local_date"])]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val horizon: TaskHorizon = TaskHorizon.ONE_TIME,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    @ColumnInfo(name = "due_local_date") val dueLocalDate: LocalDate? = null,
    @ColumnInfo(name = "due_time_minutes") val dueTimeMinutes: Int? = null,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean = false,
    @ColumnInfo(name = "is_archived") val isArchived: Boolean = false,
    @ColumnInfo(name = "completed_at_ms") val completedAtMs: Long? = null,
    @ColumnInfo(name = "created_at_ms") val createdAtMs: Long
)

@Entity(
    tableName = "task_subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["task_id", "sort_order"])]
)
data class TaskSubtaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "task_id") val taskId: Long,
    val title: String,
    @ColumnInfo(name = "is_done") val isDone: Boolean = false,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0
)

@Entity(
    tableName = "focus_sessions",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["habit_id"]), Index(value = ["local_date"])]
)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "habit_id") val habitId: Long? = null,
    val mode: FocusMode,
    @ColumnInfo(name = "target_seconds") val targetSeconds: Int,
    @ColumnInfo(name = "actual_seconds") val actualSeconds: Int,
    @ColumnInfo(name = "ambient_sound") val ambientSound: String? = null,
    @ColumnInfo(name = "local_date") val localDate: LocalDate,
    @ColumnInfo(name = "started_at_ms") val startedAtMs: Long,
    @ColumnInfo(name = "ended_at_ms") val endedAtMs: Long,
    @ColumnInfo(name = "auto_logged") val autoLogged: Boolean = false
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    @ColumnInfo(name = "metric_type") val metricType: String,
    val threshold: Int,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "is_unlocked") val isUnlocked: Boolean = false,
    @ColumnInfo(name = "unlocked_at_ms") val unlockedAtMs: Long? = null
)

@Entity(
    tableName = "mantras",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["linked_habit_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["linked_habit_id"]), Index(value = ["is_active_on_home"])]
)
data class MantraEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    @ColumnInfo(name = "mood_tag") val moodTag: String,
    @ColumnInfo(name = "is_custom") val isCustom: Boolean = false,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "is_active_on_home") val isActiveOnHome: Boolean = false,
    @ColumnInfo(name = "linked_habit_id") val linkedHabitId: Long? = null,
    @ColumnInfo(name = "created_at_ms") val createdAtMs: Long
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "theme_mode") val themeMode: ThemeMode = ThemeMode.LIGHT,
    @ColumnInfo(name = "accent_key") val accentKey: String = "eucalyptus",
    @ColumnInfo(name = "first_day_of_week") val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    @ColumnInfo(name = "language_tag") val languageTag: String = "en",
    @ColumnInfo(name = "notifications_enabled") val notificationsEnabled: Boolean = true,
    @ColumnInfo(name = "quiet_start_minutes") val quietStartMinutes: Int = 22 * 60,
    @ColumnInfo(name = "quiet_end_minutes") val quietEndMinutes: Int = 7 * 60,
    @ColumnInfo(name = "morning_mantra_enabled") val morningMantraEnabled: Boolean = true,
    @ColumnInfo(name = "morning_mantra_minutes") val morningMantraMinutes: Int = 7 * 60 + 30,
    @ColumnInfo(name = "haptics_enabled") val hapticsEnabled: Boolean = true,
    @ColumnInfo(name = "celebrations_enabled") val celebrationsEnabled: Boolean = true,
    @ColumnInfo(name = "has_completed_onboarding") val hasCompletedOnboarding: Boolean = false,
    @ColumnInfo(name = "has_entered_name") val hasEnteredName: Boolean = false,
    @ColumnInfo(name = "onboarding_targets_json") val onboardingTargetsJson: String = "[]",
    @ColumnInfo(name = "display_name") val displayName: String = "Friend",
    @ColumnInfo(name = "profile_tagline") val profileTagline: String = "Build better habits",
    @ColumnInfo(name = "avatar_key") val avatarKey: String = "sprout",
    @ColumnInfo(name = "pin_code") val pinCode: String? = null,
    @ColumnInfo(name = "app_lock_enabled") val appLockEnabled: Boolean = false
)
