package com.montra.app.core.data.backup

import androidx.room.withTransaction
import com.montra.app.core.data.local.MontraDatabase
import com.montra.app.core.data.local.converter.*
import com.montra.app.core.data.local.entity.*
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.BackupRepository
import com.montra.app.core.domain.repository.CloudBackupRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class MontraBackupSnapshot(
    val schemaVersion: Int = 1,
    val exportedAtMs: Long,
    val habits: List<BackupHabit> = emptyList(),
    val logs: List<BackupLog> = emptyList(),
    val challengeProgress: List<BackupChallengeProgress> = emptyList(),
    val tasks: List<BackupTask> = emptyList(),
    val focusSessions: List<BackupFocusSession> = emptyList(),
    val customMantras: List<BackupMantra> = emptyList(),
    val settings: BackupSettings? = null
)

@Serializable
data class BackupHabit(
    val id: Long,
    val name: String,
    val polarity: String,
    val iconKey: String,
    val colorToken: String,
    val timeOfDay: String,
    val goalType: String,
    val targetValue: Int,
    val unitLabel: String,
    val notes: String,
    val sortOrder: Int,
    val isArchived: Boolean,
    val frequencyType: String,
    val weekdaysMask: Int,
    val timesPerWeek: Int,
    val monthDaysCsv: String,
    val yearlyMonth: Int?,
    val yearlyDay: Int?,
    val startDate: String,
    val endDate: String?,
    val reminderMinutes: List<Int> = emptyList()
)

@Serializable
data class BackupLog(
    val habitId: Long,
    val localDate: String,
    val status: String,
    val value: Int,
    val note: String,
    val updatedAtMs: Long
)

@Serializable
data class BackupChallengeProgress(
    val challengeId: String,
    val status: String,
    val currentDay: Int,
    val startedLocalDate: String?,
    val completedLocalDate: String?,
    val completedDaysJson: String,
    val dayTasksStateJson: String,
    val timesCompleted: Int
)

@Serializable
data class BackupTask(
    val title: String,
    val notes: String,
    val horizon: String,
    val priority: String,
    val dueLocalDate: String?,
    val dueTimeMinutes: Int?,
    val isCompleted: Boolean,
    val isArchived: Boolean,
    val completedAtMs: Long?,
    val createdAtMs: Long,
    val subtasks: List<BackupSubtask> = emptyList()
)

@Serializable
data class BackupSubtask(
    val title: String,
    val isDone: Boolean,
    val sortOrder: Int
)

@Serializable
data class BackupFocusSession(
    val habitId: Long?,
    val mode: String,
    val targetSeconds: Int,
    val actualSeconds: Int,
    val ambientSound: String?,
    val localDate: String,
    val startedAtMs: Long,
    val endedAtMs: Long,
    val autoLogged: Boolean
)

@Serializable
data class BackupMantra(
    val text: String,
    val moodTag: String,
    val isFavorite: Boolean,
    val isActiveOnHome: Boolean,
    val linkedHabitId: Long?,
    val createdAtMs: Long
)

@Serializable
data class BackupSettings(
    val themeMode: String,
    val accentKey: String,
    val firstDayOfWeek: String,
    val languageTag: String,
    val notificationsEnabled: Boolean,
    val quietStartMinutes: Int,
    val quietEndMinutes: Int,
    val morningMantraEnabled: Boolean,
    val morningMantraMinutes: Int,
    val hapticsEnabled: Boolean,
    val celebrationsEnabled: Boolean
)

@Singleton
class LocalBackupManager @Inject constructor(
    private val db: MontraDatabase
) : BackupRepository {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    override suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val habitsWithSchedules = db.habitDao().getAllHabitsWithSchedules()
        val logs = db.completionLogDao().getAllLogs()
        val challenges = db.challengeDao().getAllProgress()
        val tasks = db.taskDao().getAllTasks()
        val sessions = db.focusSessionDao().getAllSessions()
        val customMantras = db.mantraDao().getCustomMantras()
        val settings = db.userSettingsDao().getSettings()
        val now = System.currentTimeMillis()

        val snapshot = MontraBackupSnapshot(
            exportedAtMs = now,
            habits = habitsWithSchedules.map { item ->
                val s = item.schedule
                BackupHabit(
                    id = item.habit.id,
                    name = item.habit.name,
                    polarity = item.habit.polarity.name,
                    iconKey = item.habit.iconKey,
                    colorToken = item.habit.colorToken,
                    timeOfDay = item.habit.timeOfDay.name,
                    goalType = item.habit.goalType.name,
                    targetValue = item.habit.targetValue,
                    unitLabel = item.habit.unitLabel,
                    notes = item.habit.notes,
                    sortOrder = item.habit.sortOrder,
                    isArchived = item.habit.isArchived,
                    frequencyType = (s?.frequencyType ?: FrequencyType.EVERY_DAY).name,
                    weekdaysMask = s?.weekdaysMask ?: 0b1111111,
                    timesPerWeek = s?.timesPerWeek ?: 7,
                    monthDaysCsv = s?.monthDaysCsv ?: "",
                    yearlyMonth = s?.yearlyMonth,
                    yearlyDay = s?.yearlyDay,
                    startDate = (s?.startDate ?: LocalDate.now()).toString(),
                    endDate = s?.endDate?.toString(),
                    reminderMinutes = item.reminders.filter { it.isEnabled }.map { it.timeMinutes }
                )
            },
            logs = logs.map {
                BackupLog(it.habitId, it.localDate.toString(), it.status.name, it.value, it.note, it.updatedAtMs)
            },
            challengeProgress = challenges.map {
                BackupChallengeProgress(
                    it.challengeId,
                    it.status.name,
                    it.currentDay,
                    it.startedLocalDate?.toString(),
                    it.completedLocalDate?.toString(),
                    it.completedDaysJson,
                    it.dayTasksStateJson,
                    it.timesCompleted
                )
            },
            tasks = tasks.map { tws ->
                BackupTask(
                    title = tws.task.title,
                    notes = tws.task.notes,
                    horizon = tws.task.horizon.name,
                    priority = tws.task.priority.name,
                    dueLocalDate = tws.task.dueLocalDate?.toString(),
                    dueTimeMinutes = tws.task.dueTimeMinutes,
                    isCompleted = tws.task.isCompleted,
                    isArchived = tws.task.isArchived,
                    completedAtMs = tws.task.completedAtMs,
                    createdAtMs = tws.task.createdAtMs,
                    subtasks = tws.subtasks.map { BackupSubtask(it.title, it.isDone, it.sortOrder) }
                )
            },
            focusSessions = sessions.map {
                BackupFocusSession(
                    it.habitId, it.mode.name, it.targetSeconds, it.actualSeconds,
                    it.ambientSound, it.localDate.toString(), it.startedAtMs, it.endedAtMs, it.autoLogged
                )
            },
            customMantras = customMantras.map {
                BackupMantra(it.text, it.moodTag, it.isFavorite, it.isActiveOnHome, it.linkedHabitId, it.createdAtMs)
            },
            settings = settings?.let {
                BackupSettings(
                    it.themeMode.name, it.accentKey, it.firstDayOfWeek.name, it.languageTag,
                    it.notificationsEnabled, it.quietStartMinutes, it.quietEndMinutes,
                    it.morningMantraEnabled, it.morningMantraMinutes, it.hapticsEnabled, it.celebrationsEnabled
                )
            }
        )

        settings?.let {
            db.userSettingsDao().upsertSettings(it.copy(lastLocalBackupMs = now))
        }
        json.encodeToString(snapshot)
    }

    override suspend fun exportToCsv(): String = withContext(Dispatchers.IO) {
        val habitsById = db.habitDao().getAllHabitsWithSchedules().associateBy { it.habit.id }
        val logs = db.completionLogDao().getAllLogs()
        val sb = StringBuilder()
        sb.appendLine("habit_id,habit_name,polarity,date,status,value,note")
        logs.forEach { log ->
            val habit = habitsById[log.habitId]?.habit
            val name = csvEscape(habit?.name ?: "Deleted Habit")
            val polarity = habit?.polarity?.name ?: ""
            val note = csvEscape(log.note)
            sb.appendLine("${log.habitId},$name,$polarity,${log.localDate},${log.status.name},${log.value},$note")
        }
        sb.toString()
    }

    override suspend fun restoreFromJson(jsonPayload: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val snapshot = json.decodeFromString<MontraBackupSnapshot>(jsonPayload)
            require(snapshot.schemaVersion >= 1) { "Unsupported backup schema version" }

            val now = System.currentTimeMillis()
            db.withTransaction {
                clearUserTables()

                val habitIdMap = mutableMapOf<Long, Long>()
                snapshot.habits.forEach { bh ->
                    val newId = db.habitDao().insertHabit(
                        HabitEntity(
                            categoryId = null,
                            name = bh.name,
                            polarity = HabitPolarity.valueOf(bh.polarity),
                            iconKey = bh.iconKey,
                            colorToken = bh.colorToken,
                            timeOfDay = TimeOfDayGroup.valueOf(bh.timeOfDay),
                            goalType = GoalType.valueOf(bh.goalType),
                            targetValue = bh.targetValue,
                            unitLabel = bh.unitLabel,
                            notes = bh.notes,
                            sortOrder = bh.sortOrder,
                            isArchived = bh.isArchived,
                            createdAtMs = now,
                            updatedAtMs = now
                        )
                    )
                    habitIdMap[bh.id] = newId
                    db.habitDao().upsertSchedule(
                        HabitScheduleEntity(
                            habitId = newId,
                            frequencyType = FrequencyType.valueOf(bh.frequencyType),
                            weekdaysMask = bh.weekdaysMask,
                            timesPerWeek = bh.timesPerWeek,
                            monthDaysCsv = bh.monthDaysCsv,
                            yearlyMonth = bh.yearlyMonth,
                            yearlyDay = bh.yearlyDay,
                            startDate = LocalDate.parse(bh.startDate),
                            endDate = bh.endDate?.let(LocalDate::parse)
                        )
                    )
                    bh.reminderMinutes.forEachIndexed { idx, mins ->
                        db.reminderDao().upsertReminder(
                            ReminderEntity(
                                ownerType = ReminderOwnerType.HABIT,
                                habitId = newId,
                                timeMinutes = mins,
                                isEnabled = true,
                                requestCode = (newId * 100 + idx).toInt()
                            )
                        )
                    }
                }

                snapshot.logs.forEach { bl ->
                    val mappedHabitId = habitIdMap[bl.habitId] ?: return@forEach
                    db.completionLogDao().upsertLog(
                        CompletionLogEntity(
                            habitId = mappedHabitId,
                            localDate = LocalDate.parse(bl.localDate),
                            status = CompletionStatus.valueOf(bl.status),
                            value = bl.value,
                            note = bl.note,
                            updatedAtMs = bl.updatedAtMs
                        )
                    )
                }

                snapshot.challengeProgress.forEach { cp ->
                    db.challengeDao().upsertProgress(
                        ChallengeProgressEntity(
                            challengeId = cp.challengeId,
                            status = ChallengeStatus.valueOf(cp.status),
                            currentDay = cp.currentDay,
                            startedLocalDate = cp.startedLocalDate?.let(LocalDate::parse),
                            completedLocalDate = cp.completedLocalDate?.let(LocalDate::parse),
                            completedDaysJson = cp.completedDaysJson,
                            dayTasksStateJson = cp.dayTasksStateJson,
                            timesCompleted = cp.timesCompleted
                        )
                    )
                }

                snapshot.tasks.forEach { bt ->
                    val newTaskId = db.taskDao().upsertTask(
                        TaskEntity(
                            title = bt.title,
                            notes = bt.notes,
                            horizon = TaskHorizon.valueOf(bt.horizon),
                            priority = TaskPriority.valueOf(bt.priority),
                            dueLocalDate = bt.dueLocalDate?.let(LocalDate::parse),
                            dueTimeMinutes = bt.dueTimeMinutes,
                            isCompleted = bt.isCompleted,
                            isArchived = bt.isArchived,
                            completedAtMs = bt.completedAtMs,
                            createdAtMs = bt.createdAtMs
                        )
                    )
                    db.taskDao().insertSubtasks(
                        bt.subtasks.map {
                            TaskSubtaskEntity(taskId = newTaskId, title = it.title, isDone = it.isDone, sortOrder = it.sortOrder)
                        }
                    )
                }

                snapshot.focusSessions.forEach { fs ->
                    db.focusSessionDao().insertSession(
                        FocusSessionEntity(
                            habitId = fs.habitId?.let { habitIdMap[it] },
                            mode = FocusMode.valueOf(fs.mode),
                            targetSeconds = fs.targetSeconds,
                            actualSeconds = fs.actualSeconds,
                            ambientSound = fs.ambientSound,
                            localDate = LocalDate.parse(fs.localDate),
                            startedAtMs = fs.startedAtMs,
                            endedAtMs = fs.endedAtMs,
                            autoLogged = fs.autoLogged
                        )
                    )
                }

                snapshot.customMantras.forEach { bm ->
                    val newMantraId = db.mantraDao().upsertMantra(
                        MantraEntity(
                            text = bm.text,
                            moodTag = bm.moodTag,
                            isCustom = true,
                            isFavorite = bm.isFavorite,
                            isActiveOnHome = bm.isActiveOnHome,
                            linkedHabitId = bm.linkedHabitId?.let { habitIdMap[it] },
                            createdAtMs = bm.createdAtMs
                        )
                    )
                    if (bm.isActiveOnHome) {
                        db.mantraDao().setActiveHomeMantra(newMantraId)
                    }
                }

                snapshot.settings?.let { bs ->
                    db.userSettingsDao().upsertSettings(
                        UserSettingsEntity(
                            id = 1,
                            themeMode = ThemeMode.valueOf(bs.themeMode),
                            accentKey = bs.accentKey,
                            firstDayOfWeek = DayOfWeek.valueOf(bs.firstDayOfWeek),
                            languageTag = bs.languageTag,
                            notificationsEnabled = bs.notificationsEnabled,
                            quietStartMinutes = bs.quietStartMinutes,
                            quietEndMinutes = bs.quietEndMinutes,
                            morningMantraEnabled = bs.morningMantraEnabled,
                            morningMantraMinutes = bs.morningMantraMinutes,
                            hapticsEnabled = bs.hapticsEnabled,
                            celebrationsEnabled = bs.celebrationsEnabled,
                            hasCompletedOnboarding = true,
                            lastLocalBackupMs = now
                        )
                    )
                }
            }
            Unit
        }
    }

    override suspend fun deleteAllUserData() = withContext(Dispatchers.IO) {
        db.withTransaction {
            clearUserTables()
            db.achievementDao().resetAll()
            db.userSettingsDao().upsertSettings(UserSettingsEntity(hasCompletedOnboarding = false))
        }
    }

    private suspend fun clearUserTables() {
        db.reminderDao().deleteAllReminders()
        db.focusSessionDao().deleteAllSessions()
        db.habitDao().deleteAllHabits()
        db.challengeDao().deleteAllProgress()
        db.taskDao().deleteAllTasks()
        db.mantraDao().deleteAllCustomMantras()
    }

    private fun csvEscape(raw: String): String {
        val escaped = raw.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}

@Singleton
class NoOpCloudBackupRepository @Inject constructor() : CloudBackupRepository {
    override val isAvailable: Boolean = false

    override suspend fun uploadBackup(jsonPayload: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Firebase Cloud Backup is scheduled for Phase 2."))

    override suspend fun downloadLatestBackup(): Result<String?> =
        Result.failure(UnsupportedOperationException("Firebase Cloud Backup is scheduled for Phase 2."))
}
