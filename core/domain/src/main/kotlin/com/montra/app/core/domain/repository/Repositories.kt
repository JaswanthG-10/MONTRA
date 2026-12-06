package com.montra.app.core.domain.repository

import com.montra.app.core.domain.model.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface HabitRepository {
    fun observeActiveHabits(): Flow<List<Habit>>
    fun observeActiveHabitCount(): Flow<Int>
    fun observeHabit(habitId: Long): Flow<Habit?>
    suspend fun getHabit(habitId: Long): Habit?
    suspend fun saveHabit(habit: Habit): Long
    suspend fun reorderHabits(orderedIds: List<Long>)
    suspend fun setArchived(habitId: Long, archived: Boolean)
    suspend fun deleteHabit(habitId: Long)
}

interface CompletionRepository {
    fun observeLogsForDate(date: LocalDate): Flow<List<CompletionLog>>
    fun observeLogsInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<CompletionLog>>
    fun observeLogsForHabit(habitId: Long): Flow<List<CompletionLog>>
    suspend fun getLogsForHabit(habitId: Long): List<CompletionLog>
    suspend fun getLog(habitId: Long, date: LocalDate): CompletionLog?
    suspend fun upsertLog(log: CompletionLog)
    suspend fun deleteLog(habitId: Long, date: LocalDate)
}

interface ReminderRepository {
    suspend fun getAllEnabledReminders(): List<Reminder>
    suspend fun getById(reminderId: Long): Reminder?
    suspend fun replaceHabitReminders(habitId: Long, reminders: List<Reminder>)
    suspend fun setSnoozeUntil(reminderId: Long, snoozeUntilMs: Long?)
}

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    fun observePresets(): Flow<List<PresetHabit>>
}

interface ChallengeRepository {
    fun observeChallenges(): Flow<List<Challenge>>
    fun observeAllProgress(): Flow<List<ChallengeProgress>>
    fun observeDays(challengeId: String): Flow<List<ChallengeDay>>
    fun observeProgress(challengeId: String): Flow<ChallengeProgress?>
    suspend fun startOrContinue(challengeId: String, today: LocalDate)
    suspend fun toggleDayTask(challengeId: String, dayNumber: Int, taskIndex: Int)
    suspend fun completeDay(challengeId: String, dayNumber: Int, today: LocalDate): Boolean
    suspend fun restartChallenge(challengeId: String, today: LocalDate)
}

interface TaskRepository {
    fun observeActiveTasks(horizon: TaskHorizon): Flow<List<TaskItem>>
    fun observeArchivedTasks(): Flow<List<TaskItem>>
    suspend fun saveTask(task: TaskItem): Long
    suspend fun toggleSubtask(subtaskId: Long, done: Boolean)
    suspend fun setTaskCompleted(taskId: Long, completed: Boolean)
    suspend fun archiveTask(taskId: Long)
    suspend fun deleteTask(taskId: Long)
}

interface FocusRepository {
    fun observeRecentSessions(limit: Int = 30): Flow<List<FocusSession>>
    fun observeTotalFocusSeconds(): Flow<Long>
    suspend fun recordSession(session: FocusSession): Long
}

interface AchievementRepository {
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun unlockAchievement(id: String, unlockedAtMs: Long)
}

interface MantraRepository {
    fun observeActiveHomeMantra(): Flow<Mantra?>
    fun observeAllMantras(): Flow<List<Mantra>>
    fun observeMantraForHabit(habitId: Long): Flow<Mantra?>
    suspend fun setActiveHomeMantra(mantraId: Long)
    suspend fun saveMantra(mantra: Mantra): Long
    suspend fun deleteCustomMantra(mantraId: Long)
}

interface SettingsRepository {
    fun observeSettings(): Flow<UserSettings>
    suspend fun getSettings(): UserSettings
    suspend fun updateSettings(transform: (UserSettings) -> UserSettings)
}

interface BackupRepository {
    suspend fun exportToJson(): String
    suspend fun exportToCsv(): String
    suspend fun restoreFromJson(jsonPayload: String): Result<Unit>
    suspend fun deleteAllUserData()
}

/**
 * Clean Phase-2 cloud backup boundary.
 * MVP binds [NoOpCloudBackupRepository]; Phase 2 swaps in Firebase implementation.
 */
interface CloudBackupRepository {
    val isAvailable: Boolean
    suspend fun uploadBackup(jsonPayload: String): Result<Unit>
    suspend fun downloadLatestBackup(): Result<String?>
}

sealed interface PremiumEntitlement {
    data object Free : PremiumEntitlement
    data class Premium(val productId: String, val isLifetime: Boolean) : PremiumEntitlement
}

interface BillingRepository {
    val entitlement: Flow<PremiumEntitlement>
    val maxFreeActiveHabits: Int get() = 5
    suspend fun refreshEntitlements()
}
