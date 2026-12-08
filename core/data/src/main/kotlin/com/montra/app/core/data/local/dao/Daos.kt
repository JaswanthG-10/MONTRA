package com.montra.app.core.data.local.dao

import androidx.room.*
import com.montra.app.core.data.local.entity.*
import com.montra.app.core.domain.model.ChallengeStatus
import com.montra.app.core.domain.model.TaskHorizon
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

data class HabitWithSchedule(
    @Embedded val habit: HabitEntity,
    @Relation(parentColumn = "id", entityColumn = "habit_id")
    val schedule: HabitScheduleEntity?,
    @Relation(parentColumn = "id", entityColumn = "habit_id")
    val reminders: List<ReminderEntity>
)

data class TaskWithSubtasks(
    @Embedded val task: TaskEntity,
    @Relation(parentColumn = "id", entityColumn = "task_id")
    val subtasks: List<TaskSubtaskEntity>
)

@Dao
interface HabitDao {
    @Transaction
    @Query("SELECT * FROM habits WHERE is_archived = 0 ORDER BY time_of_day ASC, sort_order ASC, id ASC")
    fun observeActiveHabitsWithSchedules(): Flow<List<HabitWithSchedule>>

    @Transaction
    @Query("SELECT * FROM habits ORDER BY id ASC")
    suspend fun getAllHabitsWithSchedules(): List<HabitWithSchedule>

    @Query("SELECT COUNT(*) FROM habits WHERE is_archived = 0")
    fun observeActiveHabitCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM habits WHERE id = :habitId")
    fun observeHabitWithSchedule(habitId: Long): Flow<HabitWithSchedule?>

    @Transaction
    @Query("SELECT * FROM habits WHERE id = :habitId")
    suspend fun getHabitWithSchedule(habitId: Long): HabitWithSchedule?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: HabitScheduleEntity): Long

    @Query("UPDATE habits SET sort_order = :sortOrder, updated_at_ms = :updatedAt WHERE id = :habitId")
    suspend fun updateSortOrder(habitId: Long, sortOrder: Int, updatedAt: Long)

    @Transaction
    suspend fun reorderHabits(orderedIds: List<Long>, updatedAt: Long) {
        orderedIds.forEachIndexed { index, id -> updateSortOrder(id, index, updatedAt) }
    }

    @Query("UPDATE habits SET is_archived = :archived, updated_at_ms = :updatedAt WHERE id = :habitId")
    suspend fun setArchived(habitId: Long, archived: Boolean, updatedAt: Long)

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabit(habitId: Long)

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()
}

@Dao
interface CompletionLogDao {
    @Query("SELECT * FROM completion_logs WHERE local_date = :date")
    fun observeLogsForDate(date: LocalDate): Flow<List<CompletionLogEntity>>

    @Query("SELECT * FROM completion_logs WHERE local_date BETWEEN :startDate AND :endDate")
    fun observeLogsInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<CompletionLogEntity>>

    @Query("SELECT * FROM completion_logs WHERE habit_id = :habitId ORDER BY local_date ASC")
    fun observeLogsForHabit(habitId: Long): Flow<List<CompletionLogEntity>>

    @Query("SELECT * FROM completion_logs ORDER BY local_date ASC")
    suspend fun getAllLogs(): List<CompletionLogEntity>

    @Query("SELECT * FROM completion_logs WHERE habit_id = :habitId ORDER BY local_date ASC")
    suspend fun getLogsForHabit(habitId: Long): List<CompletionLogEntity>

    @Query("SELECT * FROM completion_logs WHERE habit_id = :habitId AND local_date = :date LIMIT 1")
    suspend fun getLog(habitId: Long, date: LocalDate): CompletionLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: CompletionLogEntity): Long

    @Query("DELETE FROM completion_logs WHERE habit_id = :habitId AND local_date = :date")
    suspend fun deleteLog(habitId: Long, date: LocalDate)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE is_enabled = 1")
    suspend fun getAllEnabledReminders(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE habit_id = :habitId ORDER BY time_minutes ASC")
    fun observeRemindersForHabit(habitId: Long): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity): Long

    @Query("DELETE FROM reminders WHERE habit_id = :habitId")
    suspend fun deleteRemindersForHabit(habitId: Long)

    @Query("UPDATE reminders SET snooze_until_ms = :snoozeUntilMs WHERE id = :reminderId")
    suspend fun setSnoozeUntil(reminderId: Long, snoozeUntilMs: Long?)

    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sort_order ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sort_order ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>)
}

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges ORDER BY sort_order ASC")
    fun observeChallenges(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenge_progress")
    fun observeAllProgress(): Flow<List<ChallengeProgressEntity>>

    @Query("SELECT * FROM challenge_progress")
    suspend fun getAllProgress(): List<ChallengeProgressEntity>

    @Query("SELECT * FROM challenge_days WHERE challenge_id = :challengeId ORDER BY day_number ASC")
    fun observeDays(challengeId: String): Flow<List<ChallengeDayEntity>>

    @Query("SELECT * FROM challenge_progress WHERE challenge_id = :challengeId LIMIT 1")
    fun observeProgress(challengeId: String): Flow<ChallengeProgressEntity?>

    @Query("SELECT * FROM challenge_progress WHERE challenge_id = :challengeId LIMIT 1")
    suspend fun getProgress(challengeId: String): ChallengeProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenges(items: List<ChallengeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDays(days: List<ChallengeDayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: ChallengeProgressEntity)

    @Query("SELECT COUNT(*) FROM challenge_progress WHERE status = :status OR times_completed > 0")
    suspend fun countCompletedChallenges(status: ChallengeStatus = ChallengeStatus.COMPLETED): Int

    @Query("DELETE FROM challenge_progress")
    suspend fun deleteAllProgress()
}

@Dao
interface TaskDao {
    @Transaction
    @Query("SELECT * FROM tasks WHERE is_archived = 0 AND horizon = :horizon ORDER BY is_completed ASC, priority DESC, due_local_date ASC")
    fun observeActiveTasksByHorizon(horizon: TaskHorizon): Flow<List<TaskWithSubtasks>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE is_archived = 1 ORDER BY completed_at_ms DESC")
    fun observeArchivedTasks(): Flow<List<TaskWithSubtasks>>

    @Transaction
    @Query("SELECT * FROM tasks ORDER BY id ASC")
    suspend fun getAllTasks(): List<TaskWithSubtasks>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtasks(subtasks: List<TaskSubtaskEntity>)

    @Query("DELETE FROM task_subtasks WHERE task_id = :taskId")
    suspend fun clearSubtasks(taskId: Long)

    @Query("UPDATE task_subtasks SET is_done = :isDone WHERE id = :subtaskId")
    suspend fun setSubtaskDone(subtaskId: Long, isDone: Boolean)

    @Query("UPDATE tasks SET is_completed = :completed, completed_at_ms = :completedAtMs WHERE id = :taskId")
    suspend fun setTaskCompletionOnly(taskId: Long, completed: Boolean, completedAtMs: Long?)

    @Query("UPDATE tasks SET is_completed = :completed, is_archived = :archived, completed_at_ms = :completedAtMs WHERE id = :taskId")
    suspend fun setTaskStatus(taskId: Long, completed: Boolean, archived: Boolean, completedAtMs: Long?)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions WHERE mode != 'SOUND' ORDER BY ended_at_ms DESC, id DESC LIMIT :limit")
    fun observeRecentSessions(limit: Int = 30): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE mode != 'SOUND' ORDER BY ended_at_ms DESC, id DESC LIMIT :limit")
    fun observeRecentFocusHistory(limit: Int = 3): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE mode = 'SOUND' ORDER BY ended_at_ms DESC, id DESC LIMIT :limit")
    fun observeRecentSoundHistory(limit: Int = 3): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY started_at_ms DESC")
    suspend fun getAllSessions(): List<FocusSessionEntity>

    @Query("SELECT COALESCE(SUM(actual_seconds), 0) FROM focus_sessions WHERE mode != 'SOUND'")
    fun observeTotalFocusSeconds(): Flow<Long>

    @Insert
    suspend fun insertSession(session: FocusSessionEntity): Long

    @Query("DELETE FROM focus_sessions WHERE mode = 'SOUND' AND id NOT IN (SELECT id FROM focus_sessions WHERE mode = 'SOUND' ORDER BY ended_at_ms DESC, id DESC LIMIT :keepCount)")
    suspend fun pruneSoundHistory(keepCount: Int = 3)

    @Query("UPDATE focus_sessions SET habit_id = :toHabitId WHERE habit_id = :fromHabitId")
    suspend fun reassignHabit(fromHabitId: Long, toHabitId: Long)

    @Query("DELETE FROM focus_sessions")
    suspend fun deleteAllSessions()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY is_unlocked DESC, threshold ASC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seedAll(items: List<AchievementEntity>)

    @Query("UPDATE achievements SET is_unlocked = 1, unlocked_at_ms = :unlockedAtMs WHERE id = :id AND is_unlocked = 0")
    suspend fun unlock(id: String, unlockedAtMs: Long)

    @Query("UPDATE achievements SET is_unlocked = 0, unlocked_at_ms = NULL")
    suspend fun resetAll()
}

@Dao
interface MantraDao {
    @Query("SELECT * FROM mantras WHERE is_active_on_home = 1 LIMIT 1")
    fun observeActiveHomeMantra(): Flow<MantraEntity?>

    @Query("SELECT * FROM mantras ORDER BY is_favorite DESC, is_custom DESC, id ASC")
    fun observeAllMantras(): Flow<List<MantraEntity>>

    @Query("SELECT * FROM mantras WHERE is_custom = 1 ORDER BY id ASC")
    suspend fun getCustomMantras(): List<MantraEntity>

    @Query("SELECT * FROM mantras WHERE linked_habit_id = :habitId LIMIT 1")
    fun observeMantraForHabit(habitId: Long): Flow<MantraEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMantra(mantra: MantraEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSeedMantras(mantras: List<MantraEntity>)

    @Transaction
    suspend fun setActiveHomeMantra(mantraId: Long) {
        clearHomeMantra()
        markHomeMantra(mantraId)
    }

    @Query("UPDATE mantras SET is_active_on_home = 0")
    suspend fun clearHomeMantra()

    @Query("UPDATE mantras SET is_active_on_home = 1 WHERE id = :mantraId")
    suspend fun markHomeMantra(mantraId: Long)

    @Query("DELETE FROM mantras WHERE id = :mantraId AND is_custom = 1")
    suspend fun deleteCustomMantra(mantraId: Long)

    @Query("DELETE FROM mantras WHERE is_custom = 1")
    suspend fun deleteAllCustomMantras()

    @Query("UPDATE mantras SET linked_habit_id = :toHabitId WHERE linked_habit_id = :fromHabitId")
    suspend fun reassignHabit(fromHabitId: Long, toHabitId: Long)
}

@Dao
interface UserSettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: UserSettingsEntity)
}
