package com.montra.app.core.data.mapper

import com.montra.app.core.data.local.dao.HabitWithSchedule
import com.montra.app.core.data.local.dao.TaskWithSubtasks
import com.montra.app.core.data.local.entity.*
import com.montra.app.core.domain.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.DayOfWeek
import java.time.LocalDate

private val mapperJson = Json { ignoreUnknownKeys = true }

fun weekdaysToMask(days: Set<DayOfWeek>): Int {
    var mask = 0
    days.forEach { day -> mask = mask or (1 shl (day.value - 1)) }
    return mask
}

fun maskToWeekdays(mask: Int): Set<DayOfWeek> =
    DayOfWeek.entries.filter { (mask and (1 shl (it.value - 1))) != 0 }.toSet()

fun CategoryEntity.toDomain() = Category(id, slug, name, iconKey, colorToken, sortOrder)

fun ReminderEntity.toDomain() = Reminder(
    id = id,
    ownerType = ownerType,
    habitId = habitId,
    taskId = taskId,
    timeMinutes = timeMinutes,
    isEnabled = isEnabled,
    snoozeUntilMs = snoozeUntilMs,
    requestCode = requestCode
)

fun Reminder.toEntity() = ReminderEntity(
    id = id,
    ownerType = ownerType,
    habitId = habitId,
    taskId = taskId,
    timeMinutes = timeMinutes,
    isEnabled = isEnabled,
    snoozeUntilMs = snoozeUntilMs,
    requestCode = requestCode
)

fun HabitScheduleEntity.toDomain() = HabitSchedule(
    id = id,
    habitId = habitId,
    frequencyType = frequencyType,
    weekdays = maskToWeekdays(weekdaysMask),
    timesPerWeek = timesPerWeek,
    monthDays = monthDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet(),
    yearlyMonth = yearlyMonth,
    yearlyDay = yearlyDay,
    startDate = startDate,
    endDate = endDate
)

fun HabitSchedule.toEntity(habitId: Long) = HabitScheduleEntity(
    id = id,
    habitId = habitId,
    frequencyType = frequencyType,
    weekdaysMask = weekdaysToMask(weekdays),
    timesPerWeek = timesPerWeek,
    monthDaysCsv = monthDays.sorted().joinToString(","),
    yearlyMonth = yearlyMonth,
    yearlyDay = yearlyDay,
    startDate = startDate,
    endDate = endDate
)

fun HabitWithSchedule.toDomain(): Habit {
    val sched = schedule?.toDomain() ?: HabitSchedule(
        habitId = habit.id,
        startDate = LocalDate.now()
    )
    return Habit(
        id = habit.id,
        categoryId = habit.categoryId,
        name = habit.name,
        polarity = habit.polarity,
        iconKey = habit.iconKey,
        colorToken = habit.colorToken,
        timeOfDay = habit.timeOfDay,
        goalType = habit.goalType,
        targetValue = habit.targetValue,
        unitLabel = habit.unitLabel,
        notes = habit.notes,
        sortOrder = habit.sortOrder,
        isArchived = habit.isArchived,
        schedule = sched,
        reminders = reminders.map { it.toDomain() },
        createdAtMs = habit.createdAtMs,
        updatedAtMs = habit.updatedAtMs
    )
}

fun Habit.toEntity() = HabitEntity(
    id = id,
    categoryId = categoryId,
    name = name,
    polarity = polarity,
    iconKey = iconKey,
    colorToken = colorToken,
    timeOfDay = timeOfDay,
    goalType = goalType,
    targetValue = targetValue,
    unitLabel = unitLabel,
    notes = notes,
    sortOrder = sortOrder,
    isArchived = isArchived,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun CompletionLogEntity.toDomain() = CompletionLog(
    id = id,
    habitId = habitId,
    localDate = localDate,
    status = status,
    value = value,
    note = note,
    updatedAtMs = updatedAtMs
)

fun CompletionLog.toEntity() = CompletionLogEntity(
    id = id,
    habitId = habitId,
    localDate = localDate,
    status = status,
    value = value,
    note = note,
    updatedAtMs = updatedAtMs
)

fun ChallengeEntity.toDomain() = Challenge(
    id = id,
    title = title,
    subtitle = subtitle,
    categorySlug = categorySlug,
    badgeIconKey = badgeIconKey,
    totalDays = totalDays,
    sortOrder = sortOrder
)

fun ChallengeDayEntity.toDomain(): ChallengeDay {
    val parsedTasks = runCatching { mapperJson.decodeFromString<List<String>>(tasksJson) }.getOrDefault(emptyList())
    return ChallengeDay(
        id = id,
        challengeId = challengeId,
        dayNumber = dayNumber,
        stageNumber = stageNumber,
        stageTitle = stageTitle,
        guidanceNote = guidanceNote,
        tasks = parsedTasks
    )
}

fun ChallengeProgressEntity.toDomain(): ChallengeProgress {
    val completedDays = runCatching { mapperJson.decodeFromString<Set<Int>>(completedDaysJson) }.getOrDefault(emptySet())
    val dayTasks = runCatching { mapperJson.decodeFromString<Map<Int, Set<Int>>>(dayTasksStateJson) }.getOrDefault(emptyMap())
    return ChallengeProgress(
        challengeId = challengeId,
        status = status,
        currentDay = currentDay,
        startedLocalDate = startedLocalDate,
        completedLocalDate = completedLocalDate,
        completedDays = completedDays,
        dayTasksState = dayTasks,
        timesCompleted = timesCompleted
    )
}

fun ChallengeProgress.toEntity() = ChallengeProgressEntity(
    challengeId = challengeId,
    status = status,
    currentDay = currentDay,
    startedLocalDate = startedLocalDate,
    completedLocalDate = completedLocalDate,
    completedDaysJson = mapperJson.encodeToString(completedDays),
    dayTasksStateJson = mapperJson.encodeToString(dayTasksState),
    timesCompleted = timesCompleted
)

fun TaskSubtaskEntity.toDomain() = TaskSubtask(id, taskId, title, isDone, sortOrder)
fun TaskSubtask.toEntity(parentId: Long) = TaskSubtaskEntity(id, parentId, title, isDone, sortOrder)

fun TaskWithSubtasks.toDomain() = TaskItem(
    id = task.id,
    title = task.title,
    notes = task.notes,
    horizon = task.horizon,
    priority = task.priority,
    dueLocalDate = task.dueLocalDate,
    dueTimeMinutes = task.dueTimeMinutes,
    isCompleted = task.isCompleted,
    isArchived = task.isArchived,
    completedAtMs = task.completedAtMs,
    createdAtMs = task.createdAtMs,
    subtasks = subtasks.sortedBy { it.sortOrder }.map { it.toDomain() }
)

fun TaskItem.toEntity() = TaskEntity(
    id = id,
    title = title,
    notes = notes,
    horizon = horizon,
    priority = priority,
    dueLocalDate = dueLocalDate,
    dueTimeMinutes = dueTimeMinutes,
    isCompleted = isCompleted,
    isArchived = isArchived,
    completedAtMs = completedAtMs,
    createdAtMs = createdAtMs
)

fun FocusSessionEntity.toDomain() = FocusSession(
    id, habitId, mode, targetSeconds, actualSeconds, ambientSound, localDate, startedAtMs, endedAtMs, autoLogged
)

fun FocusSession.toEntity() = FocusSessionEntity(
    id, habitId, mode, targetSeconds, actualSeconds, ambientSound, localDate, startedAtMs, endedAtMs, autoLogged
)

fun AchievementEntity.toDomain() = Achievement(
    id, title, description, metricType, threshold, iconKey, isUnlocked, unlockedAtMs
)

fun MantraEntity.toDomain() = Mantra(
    id, text, moodTag, isCustom, isFavorite, isActiveOnHome, linkedHabitId, createdAtMs
)

fun Mantra.toEntity() = MantraEntity(
    id, text, moodTag, isCustom, isFavorite, isActiveOnHome, linkedHabitId, createdAtMs
)

fun UserSettingsEntity.toDomain() = UserSettings(
    themeMode = themeMode,
    accentKey = accentKey,
    firstDayOfWeek = firstDayOfWeek,
    languageTag = languageTag,
    notificationsEnabled = notificationsEnabled,
    quietStartMinutes = quietStartMinutes,
    quietEndMinutes = quietEndMinutes,
    morningMantraEnabled = morningMantraEnabled,
    morningMantraMinutes = morningMantraMinutes,
    hapticsEnabled = hapticsEnabled,
    celebrationsEnabled = celebrationsEnabled,
    hasCompletedOnboarding = hasCompletedOnboarding,
    hasEnteredName = hasEnteredName,
    onboardingTargets = runCatching { mapperJson.decodeFromString<Set<String>>(onboardingTargetsJson) }.getOrDefault(emptySet()),
    displayName = displayName,
    profileTagline = profileTagline,
    avatarKey = avatarKey,
    pinCode = pinCode,
    appLockEnabled = appLockEnabled
)

fun UserSettings.toEntity() = UserSettingsEntity(
    id = 1,
    themeMode = themeMode,
    accentKey = accentKey,
    firstDayOfWeek = firstDayOfWeek,
    languageTag = languageTag,
    notificationsEnabled = notificationsEnabled,
    quietStartMinutes = quietStartMinutes,
    quietEndMinutes = quietEndMinutes,
    morningMantraEnabled = morningMantraEnabled,
    morningMantraMinutes = morningMantraMinutes,
    hapticsEnabled = hapticsEnabled,
    celebrationsEnabled = celebrationsEnabled,
    hasCompletedOnboarding = hasCompletedOnboarding,
    hasEnteredName = hasEnteredName,
    onboardingTargetsJson = mapperJson.encodeToString(onboardingTargets),
    displayName = displayName,
    profileTagline = profileTagline,
    avatarKey = avatarKey,
    pinCode = pinCode,
    appLockEnabled = appLockEnabled
)
