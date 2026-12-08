package com.montra.app.core.data.repository

import androidx.room.withTransaction
import com.montra.app.core.data.local.MontraDatabase
import com.montra.app.core.data.local.entity.ChallengeProgressEntity
import com.montra.app.core.data.local.entity.UserSettingsEntity
import com.montra.app.core.data.mapper.*
import com.montra.app.core.data.seed.AssetDataSeeder
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val db: MontraDatabase
) : HabitRepository {

    override fun observeActiveHabits(): Flow<List<Habit>> =
        db.habitDao().observeActiveHabitsWithSchedules().map { list -> list.map { it.toDomain() } }

    override fun observeActiveHabitCount(): Flow<Int> =
        db.habitDao().observeActiveHabitCount()

    override fun observeHabit(habitId: Long): Flow<Habit?> =
        db.habitDao().observeHabitWithSchedule(habitId).map { it?.toDomain() }

    override suspend fun getHabit(habitId: Long): Habit? =
        db.habitDao().getHabitWithSchedule(habitId)?.toDomain()

    override suspend fun saveHabit(habit: Habit): Long {
        val now = System.currentTimeMillis()
        return db.withTransaction {
            val entity = habit.copy(
                createdAtMs = if (habit.id == 0L) now else habit.createdAtMs,
                updatedAtMs = now
            ).toEntity()
            val savedId = db.habitDao().insertHabit(entity)
            val resolvedId = if (habit.id == 0L) savedId else habit.id
            db.habitDao().upsertSchedule(habit.schedule.toEntity(resolvedId))

            db.reminderDao().deleteRemindersForHabit(resolvedId)
            habit.reminders.forEachIndexed { idx, reminder ->
                val code = if (reminder.requestCode != 0) reminder.requestCode else ((resolvedId * 1000) + idx).toInt()
                db.reminderDao().upsertReminder(
                    reminder.copy(
                        id = 0L,
                        habitId = resolvedId,
                        ownerType = ReminderOwnerType.HABIT,
                        requestCode = code
                    ).toEntity()
                )
            }
            resolvedId
        }
    }

    override suspend fun reorderHabits(orderedIds: List<Long>) {
        db.habitDao().reorderHabits(orderedIds, System.currentTimeMillis())
    }

    override suspend fun setArchived(habitId: Long, archived: Boolean) {
        db.habitDao().setArchived(habitId, archived, System.currentTimeMillis())
    }

    override suspend fun deleteHabit(habitId: Long) {
        db.habitDao().deleteHabit(habitId)
    }
}

@Singleton
class CompletionRepositoryImpl @Inject constructor(
    private val db: MontraDatabase
) : CompletionRepository {
    override fun observeLogsForDate(date: LocalDate): Flow<List<CompletionLog>> =
        db.completionLogDao().observeLogsForDate(date).map { it.map { e -> e.toDomain() } }

    override fun observeLogsInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<CompletionLog>> =
        db.completionLogDao().observeLogsInRange(startDate, endDate).map { it.map { e -> e.toDomain() } }

    override fun observeLogsForHabit(habitId: Long): Flow<List<CompletionLog>> =
        db.completionLogDao().observeLogsForHabit(habitId).map { it.map { e -> e.toDomain() } }

    override suspend fun getLogsForHabit(habitId: Long): List<CompletionLog> =
        db.completionLogDao().getLogsForHabit(habitId).map { it.toDomain() }

    override suspend fun getLog(habitId: Long, date: LocalDate): CompletionLog? =
        db.completionLogDao().getLog(habitId, date)?.toDomain()

    override suspend fun upsertLog(log: CompletionLog) {
        val existing = db.completionLogDao().getLog(log.habitId, log.localDate)
        val merged = log.copy(
            id = existing?.id ?: log.id,
            updatedAtMs = System.currentTimeMillis()
        )
        db.completionLogDao().upsertLog(merged.toEntity())
    }

    override suspend fun deleteLog(habitId: Long, date: LocalDate) {
        db.completionLogDao().deleteLog(habitId, date)
    }
}

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val db: MontraDatabase
) : ReminderRepository {
    override suspend fun getAllEnabledReminders(): List<Reminder> =
        db.reminderDao().getAllEnabledReminders().map { it.toDomain() }

    override suspend fun getById(reminderId: Long): Reminder? =
        db.reminderDao().getById(reminderId)?.toDomain()

    override suspend fun replaceHabitReminders(habitId: Long, reminders: List<Reminder>) {
        db.withTransaction {
            db.reminderDao().deleteRemindersForHabit(habitId)
            reminders.forEachIndexed { idx, r ->
                val code = if (r.requestCode != 0) r.requestCode else ((habitId * 1000) + idx).toInt()
                db.reminderDao().upsertReminder(r.copy(id = 0, habitId = habitId, requestCode = code).toEntity())
            }
        }
    }

    override suspend fun setSnoozeUntil(reminderId: Long, snoozeUntilMs: Long?) {
        db.reminderDao().setSnoozeUntil(reminderId, snoozeUntilMs)
    }
}

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val db: MontraDatabase,
    private val seeder: AssetDataSeeder
) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> =
        db.categoryDao().observeAll().map { it.map { e -> e.toDomain() } }

    override fun observePresets(): Flow<List<PresetHabit>> = flow {
        emit(seeder.loadPresets())
    }
}

@Singleton
class ChallengeRepositoryImpl @Inject constructor(
    private val db: MontraDatabase
) : ChallengeRepository {
    private val json = Json { ignoreUnknownKeys = true }

    override fun observeChallenges(): Flow<List<Challenge>> =
        db.challengeDao().observeChallenges().map { it.map { e -> e.toDomain() } }

    override fun observeAllProgress(): Flow<List<ChallengeProgress>> =
        db.challengeDao().observeAllProgress().map { it.map { e -> e.toDomain() } }

    override fun observeDays(challengeId: String): Flow<List<ChallengeDay>> =
        db.challengeDao().observeDays(challengeId).map { it.map { e -> e.toDomain() } }

    override fun observeProgress(challengeId: String): Flow<ChallengeProgress?> =
        db.challengeDao().observeProgress(challengeId).map { it?.toDomain() }

    override suspend fun startOrContinue(challengeId: String, today: LocalDate) {
        val current = db.challengeDao().getProgress(challengeId)?.toDomain()
        if (current == null || current.status == ChallengeStatus.NOT_STARTED) {
            db.challengeDao().upsertProgress(
                ChallengeProgressEntity(
                    challengeId = challengeId,
                    status = ChallengeStatus.ACTIVE,
                    currentDay = 1,
                    startedLocalDate = today,
                    timesCompleted = current?.timesCompleted ?: 0
                )
            )
        }
    }

    override suspend fun toggleDayTask(challengeId: String, dayNumber: Int, taskIndex: Int) {
        val existing = db.challengeDao().getProgress(challengeId)?.toDomain()
            ?: ChallengeProgress(challengeId = challengeId, status = ChallengeStatus.ACTIVE, startedLocalDate = LocalDate.now())
        val currentSet = existing.dayTasksState[dayNumber].orEmpty().toMutableSet()
        if (!currentSet.add(taskIndex)) currentSet.remove(taskIndex)
        val updatedMap = existing.dayTasksState.toMutableMap().apply { put(dayNumber, currentSet) }
        db.challengeDao().upsertProgress(existing.copy(dayTasksState = updatedMap).toEntity())
    }

    override suspend fun completeDay(challengeId: String, dayNumber: Int, today: LocalDate): Boolean {
        val existing = db.challengeDao().getProgress(challengeId)?.toDomain()
            ?: ChallengeProgress(challengeId = challengeId, status = ChallengeStatus.ACTIVE, startedLocalDate = today)

        val completedDays = (existing.completedDays + dayNumber).toSortedSet()
        val isFinished = dayNumber >= 30 || completedDays.size >= 30
        val updated = existing.copy(
            status = if (isFinished) ChallengeStatus.COMPLETED else ChallengeStatus.ACTIVE,
            currentDay = if (isFinished) 30 else (dayNumber + 1).coerceAtMost(30),
            completedLocalDate = if (isFinished) today else existing.completedLocalDate,
            completedDays = completedDays,
            timesCompleted = if (isFinished) existing.timesCompleted + 1 else existing.timesCompleted
        )
        db.challengeDao().upsertProgress(updated.toEntity())
        return isFinished
    }

    override suspend fun restartChallenge(challengeId: String, today: LocalDate) {
        val prevCount = db.challengeDao().getProgress(challengeId)?.timesCompleted ?: 0
        db.challengeDao().upsertProgress(
            ChallengeProgressEntity(
                challengeId = challengeId,
                status = ChallengeStatus.ACTIVE,
                currentDay = 1,
                startedLocalDate = today,
                completedLocalDate = null,
                completedDaysJson = json.encodeToString(emptyList<Int>()),
                dayTasksStateJson = "{}",
                timesCompleted = prevCount
            )
        )
    }
}

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val db: MontraDatabase
) : TaskRepository {
    override fun observeActiveTasks(horizon: TaskHorizon): Flow<List<TaskItem>> =
        db.taskDao().observeActiveTasksByHorizon(horizon).map { it.map { tws -> tws.toDomain() } }

    override fun observeArchivedTasks(): Flow<List<TaskItem>> =
        db.taskDao().observeArchivedTasks().map { it.map { tws -> tws.toDomain() } }

    override suspend fun saveTask(task: TaskItem): Long = db.withTransaction {
        val now = System.currentTimeMillis()
        val taskId = db.taskDao().upsertTask(
            task.copy(createdAtMs = if (task.id == 0L) now else task.createdAtMs).toEntity()
        )
        val resolvedId = if (task.id == 0L) taskId else task.id
        db.taskDao().clearSubtasks(resolvedId)
        db.taskDao().insertSubtasks(
            task.subtasks.mapIndexed { idx, sub -> sub.copy(id = 0, sortOrder = idx).toEntity(resolvedId) }
        )
        resolvedId
    }

    override suspend fun toggleSubtask(subtaskId: Long, done: Boolean) {
        db.taskDao().setSubtaskDone(subtaskId, done)
    }

    override suspend fun setTaskCompleted(taskId: Long, completed: Boolean) {
        db.taskDao().setTaskCompletionOnly(
            taskId = taskId,
            completed = completed,
            completedAtMs = if (completed) System.currentTimeMillis() else null
        )
    }

    override suspend fun archiveTask(taskId: Long) {
        db.taskDao().setTaskStatus(taskId, completed = true, archived = true, completedAtMs = System.currentTimeMillis())
    }

    override suspend fun unarchiveTask(taskId: Long) {
        db.taskDao().setTaskStatus(taskId, completed = false, archived = false, completedAtMs = null)
    }

    override suspend fun deleteTask(taskId: Long) {
        db.taskDao().deleteTask(taskId)
    }
}

@Singleton
class FocusRepositoryImpl @Inject constructor(
    private val db: MontraDatabase
) : FocusRepository {
    override fun observeRecentSessions(limit: Int): Flow<List<FocusSession>> =
        db.focusSessionDao().observeRecentSessions(limit).map { it.map { e -> e.toDomain() } }

    override fun observeRecentFocusHistory(limit: Int): Flow<List<FocusSession>> =
        db.focusSessionDao().observeRecentFocusHistory(limit).map { it.map { e -> e.toDomain() } }

    override fun observeRecentSoundHistory(limit: Int): Flow<List<FocusSession>> =
        db.focusSessionDao().observeRecentSoundHistory(limit).map { it.map { e -> e.toDomain() } }

    override fun observeTotalFocusSeconds(): Flow<Long> =
        db.focusSessionDao().observeTotalFocusSeconds()

    override suspend fun recordSession(session: FocusSession): Long = db.withTransaction {
        val id = db.focusSessionDao().insertSession(session.toEntity())
        if (session.mode == FocusMode.SOUND) {
            db.focusSessionDao().pruneSoundHistory(keepCount = 3)
        }
        id
    }
}

@Singleton
class AchievementRepositoryImpl @Inject constructor(
    private val db: MontraDatabase
) : AchievementRepository {
    override fun observeAchievements(): Flow<List<Achievement>> =
        db.achievementDao().observeAll().map { it.map { e -> e.toDomain() } }

    override suspend fun unlockAchievement(id: String, unlockedAtMs: Long) {
        db.achievementDao().unlock(id, unlockedAtMs)
    }
}

@Singleton
class MantraRepositoryImpl @Inject constructor(
    private val db: MontraDatabase
) : MantraRepository {
    override fun observeActiveHomeMantra(): Flow<Mantra?> =
        db.mantraDao().observeActiveHomeMantra().map { it?.toDomain() }

    override fun observeAllMantras(): Flow<List<Mantra>> =
        db.mantraDao().observeAllMantras().map { it.map { e -> e.toDomain() } }

    override fun observeMantraForHabit(habitId: Long): Flow<Mantra?> =
        db.mantraDao().observeMantraForHabit(habitId).map { it?.toDomain() }

    override suspend fun setActiveHomeMantra(mantraId: Long) {
        db.mantraDao().setActiveHomeMantra(mantraId)
    }

    override suspend fun saveMantra(mantra: Mantra): Long {
        val now = System.currentTimeMillis()
        val id = db.mantraDao().upsertMantra(
            mantra.copy(createdAtMs = if (mantra.id == 0L) now else mantra.createdAtMs).toEntity()
        )
        val resolvedId = if (mantra.id == 0L) id else mantra.id
        if (mantra.isActiveOnHome) {
            db.mantraDao().setActiveHomeMantra(resolvedId)
        }
        return resolvedId
    }

    override suspend fun deleteCustomMantra(mantraId: Long) {
        db.mantraDao().deleteCustomMantra(mantraId)
    }
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val db: MontraDatabase
) : SettingsRepository {
    override fun observeSettings(): Flow<UserSettings> =
        db.userSettingsDao().observeSettings().map { (it ?: UserSettingsEntity()).toDomain() }

    override suspend fun getSettings(): UserSettings =
        (db.userSettingsDao().getSettings() ?: UserSettingsEntity()).toDomain()

    override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        val current = getSettings()
        db.userSettingsDao().upsertSettings(transform(current).toEntity())
    }

    override suspend fun deleteAllUserData() {
        db.withTransaction {
            db.reminderDao().deleteAllReminders()
            db.focusSessionDao().deleteAllSessions()
            db.habitDao().deleteAllHabits()
            db.challengeDao().deleteAllProgress()
            db.taskDao().deleteAllTasks()
            db.mantraDao().deleteAllCustomMantras()
            db.achievementDao().resetAll()
            db.userSettingsDao().upsertSettings(UserSettingsEntity(hasCompletedOnboarding = false))
        }
    }
}
