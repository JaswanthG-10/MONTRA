package com.montra.app.core.domain.model

import java.time.DayOfWeek
import java.time.LocalDate

enum class HabitPolarity { BUILD, QUIT }
enum class TimeOfDayGroup { MORNING, AFTERNOON, EVENING, ANYTIME }
enum class GoalType { CHECK, DURATION, COUNT }
enum class FrequencyType { EVERY_DAY, SPECIFIC_WEEKDAYS, X_TIMES_PER_WEEK, MONTHLY, YEARLY }
enum class CompletionStatus { DONE, SKIPPED, MISSED, SLIP }
enum class ReminderOwnerType { HABIT, TASK }
enum class ChallengeStatus { NOT_STARTED, ACTIVE, COMPLETED }
enum class TaskHorizon { ONE_TIME, MONTHLY, YEARLY }
enum class TaskPriority { LOW, MEDIUM, HIGH }
enum class FocusMode { COUNTDOWN, STOPWATCH, SOUND }
enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Category(
    val id: Long = 0,
    val slug: String,
    val name: String,
    val iconKey: String,
    val colorToken: String,
    val sortOrder: Int
)

data class HabitSchedule(
    val id: Long = 0,
    val habitId: Long = 0,
    val frequencyType: FrequencyType = FrequencyType.EVERY_DAY,
    val weekdays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val timesPerWeek: Int = 7,
    val monthDays: Set<Int> = emptySet(),
    val yearlyMonth: Int? = null,
    val yearlyDay: Int? = null,
    val startDate: LocalDate,
    val endDate: LocalDate? = null
)

data class Habit(
    val id: Long = 0,
    val categoryId: Long? = null,
    val name: String,
    val polarity: HabitPolarity = HabitPolarity.BUILD,
    val iconKey: String = "leaf",
    val colorToken: String = "eucalyptus",
    val timeOfDay: TimeOfDayGroup = TimeOfDayGroup.ANYTIME,
    val goalType: GoalType = GoalType.CHECK,
    val targetValue: Int = 1,
    val unitLabel: String = "",
    val notes: String = "",
    val sortOrder: Int = 0,
    val isArchived: Boolean = false,
    val schedule: HabitSchedule,
    val reminders: List<Reminder> = emptyList(),
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class CompletionLog(
    val id: Long = 0,
    val habitId: Long,
    val localDate: LocalDate,
    val status: CompletionStatus,
    val value: Int = 1,
    val note: String = "",
    val updatedAtMs: Long = 0L
)

data class Reminder(
    val id: Long = 0,
    val ownerType: ReminderOwnerType,
    val habitId: Long? = null,
    val taskId: Long? = null,
    val timeMinutes: Int,
    val isEnabled: Boolean = true,
    val snoozeUntilMs: Long? = null,
    val requestCode: Int
)

data class Challenge(
    val id: String,
    val title: String,
    val subtitle: String,
    val categorySlug: String,
    val badgeIconKey: String,
    val totalDays: Int = 30,
    val sortOrder: Int
)

data class ChallengeDay(
    val id: Long = 0,
    val challengeId: String,
    val dayNumber: Int,
    val stageNumber: Int,
    val stageTitle: String,
    val guidanceNote: String,
    val tasks: List<String>
)

data class ChallengeProgress(
    val challengeId: String,
    val status: ChallengeStatus = ChallengeStatus.NOT_STARTED,
    val currentDay: Int = 1,
    val startedLocalDate: LocalDate? = null,
    val completedLocalDate: LocalDate? = null,
    val completedDays: Set<Int> = emptySet(),
    val dayTasksState: Map<Int, Set<Int>> = emptyMap(),
    val timesCompleted: Int = 0
)

data class TaskSubtask(
    val id: Long = 0,
    val taskId: Long = 0,
    val title: String,
    val isDone: Boolean = false,
    val sortOrder: Int = 0
)

data class TaskItem(
    val id: Long = 0,
    val title: String,
    val notes: String = "",
    val horizon: TaskHorizon = TaskHorizon.ONE_TIME,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueLocalDate: LocalDate? = null,
    val dueTimeMinutes: Int? = null,
    val isCompleted: Boolean = false,
    val isArchived: Boolean = false,
    val completedAtMs: Long? = null,
    val createdAtMs: Long = 0L,
    val subtasks: List<TaskSubtask> = emptyList()
)

data class FocusSession(
    val id: Long = 0,
    val habitId: Long? = null,
    val mode: FocusMode,
    val targetSeconds: Int,
    val actualSeconds: Int,
    val ambientSound: String? = null,
    val localDate: LocalDate,
    val startedAtMs: Long,
    val endedAtMs: Long,
    val autoLogged: Boolean = false
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val metricType: String,
    val threshold: Int,
    val iconKey: String,
    val isUnlocked: Boolean = false,
    val unlockedAtMs: Long? = null
)

data class Mantra(
    val id: Long = 0,
    val text: String,
    val moodTag: String,
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false,
    val isActiveOnHome: Boolean = false,
    val linkedHabitId: Long? = null,
    val createdAtMs: Long = 0L
)

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val accentKey: String = "eucalyptus",
    val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val languageTag: String = "en",
    val notificationsEnabled: Boolean = true,
    val quietStartMinutes: Int = 22 * 60,
    val quietEndMinutes: Int = 7 * 60,
    val morningMantraEnabled: Boolean = true,
    val morningMantraMinutes: Int = 7 * 60 + 30,
    val hapticsEnabled: Boolean = true,
    val celebrationsEnabled: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val hasEnteredName: Boolean = false,
    val onboardingTargets: Set<String> = emptySet(),
    val displayName: String = "Friend",
    val profileTagline: String = "Build better habits",
    val avatarKey: String = "sprout",
    val pinCode: String? = null,
    val appLockEnabled: Boolean = false
)

data class PresetHabit(
    val id: String,
    val categorySlug: String,
    val name: String,
    val polarity: HabitPolarity,
    val iconKey: String,
    val colorToken: String,
    val timeOfDay: TimeOfDayGroup,
    val goalType: GoalType,
    val targetValue: Int,
    val unitLabel: String,
    val notes: String,
    val frequencyType: FrequencyType = FrequencyType.EVERY_DAY
)
