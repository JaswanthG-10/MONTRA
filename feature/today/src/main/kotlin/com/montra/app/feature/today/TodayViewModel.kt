package com.montra.app.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.streak.StreakCalculator
import com.montra.app.core.domain.usecase.EvaluateAchievementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

data class TodayHabitItem(
    val habit: Habit,
    val log: CompletionLog?,
    val currentStreak: Int,
    val linkedMantraText: String?
)

data class TodayUiState(
    val displayName: String = "Friend",
    val avatarKey: String = "sprout",
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val weekDates: List<LocalDate> = emptyList(),
    val activeMantra: Mantra? = null,
    val groupedHabits: Map<TimeOfDayGroup, List<TodayHabitItem>> = emptyMap(),
    val upcomingTasks: List<TaskItem> = emptyList(),
    val completedCount: Int = 0,
    val scheduledCount: Int = 0,
    val hapticsEnabled: Boolean = true,
    val celebrationsEnabled: Boolean = true,
    val celebrationTick: Int = 0,
    val reorderingGroup: TimeOfDayGroup? = null,
    val activeHabitCount: Int = 0
) {
    val completionFraction: Float
        get() = if (scheduledCount == 0) 0f else (completedCount.toFloat() / scheduledCount).coerceIn(0f, 1f)
}

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val completionRepository: CompletionRepository,
    private val mantraRepository: MantraRepository,
    private val settingsRepository: SettingsRepository,
    private val taskRepository: TaskRepository,
    private val challengeRepository: ChallengeRepository,
    private val focusRepository: FocusRepository,
    private val evaluateAchievements: EvaluateAchievementsUseCase
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val optimisticLogs = MutableStateFlow<Map<Pair<Long, LocalDate>, CompletionLog>>(emptyMap())
    private val reorderingGroup = MutableStateFlow<TimeOfDayGroup?>(null)
    private val celebrationTick = MutableStateFlow(0)

    private val allLogsFlow = completionRepository.observeLogsInRange(
        LocalDate.now().minusDays(365),
        LocalDate.now().plusDays(1)
    )

    val uiState: StateFlow<TodayUiState> = combine(
        selectedDate,
        habitRepository.observeActiveHabits(),
        allLogsFlow,
        optimisticLogs,
        mantraRepository.observeActiveHomeMantra(),
        mantraRepository.observeAllMantras(),
        settingsRepository.observeSettings(),
        reorderingGroup,
        celebrationTick,
        taskRepository.observeActiveTasks(TaskHorizon.ONE_TIME)
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val date = values[0] as LocalDate
        val habits = values[1] as List<Habit>
        val persistedLogs = values[2] as List<CompletionLog>
        val optimistic = values[3] as Map<Pair<Long, LocalDate>, CompletionLog>
        val homeMantra = values[4] as Mantra?
        val allMantras = values[5] as List<Mantra>
        val settings = values[6] as UserSettings
        val reorderGrp = values[7] as TimeOfDayGroup?
        val celeb = values[8] as Int
        val activeTasks = values[9] as List<TaskItem>

        val today = LocalDate.now()
        val weekStart = date.with(TemporalAdjusters.previousOrSame(settings.firstDayOfWeek))
        val weekDates = (0L..6L).map { weekStart.plusDays(it) }

        val mergedLogsByHabit = persistedLogs.groupBy { it.habitId }.mapValues { (habitId, list) ->
            val byDate = list.associateBy { it.localDate }.toMutableMap()
            optimistic.filterKeys { it.first == habitId }.forEach { (key, log) ->
                byDate[key.second] = log
            }
            byDate.values.toList()
        }

        val scheduledForDate = habits
            .distinctBy { it.id }
            .filter { StreakCalculator.isScheduledOn(it.schedule, date) }
        val items = scheduledForDate.map { habit ->
            val habitLogs = mergedLogsByHabit[habit.id].orEmpty()
            val logForDate = optimistic[habit.id to date] ?: habitLogs.firstOrNull { it.localDate == date }
            val streak = StreakCalculator.calculate(habit, habitLogs, today, settings.firstDayOfWeek)
            val linkedMantra = allMantras.firstOrNull { it.linkedHabitId == habit.id }?.text
            TodayHabitItem(
                habit = habit,
                log = logForDate,
                currentStreak = streak.currentStreak,
                linkedMantraText = linkedMantra
            )
        }

        val grouped = TimeOfDayGroup.entries.associateWith { group ->
            items.filter { it.habit.timeOfDay == group }.sortedBy { it.habit.sortOrder }
        }.filterValues { it.isNotEmpty() }

        val nonSkipped = items.filter { it.log?.status != CompletionStatus.SKIPPED }
        val completed = nonSkipped.count { it.log?.status == CompletionStatus.DONE }

        TodayUiState(
            displayName = settings.displayName.ifBlank { "Friend" },
            avatarKey = settings.avatarKey,
            selectedDate = date,
            today = today,
            weekDates = weekDates,
            activeMantra = homeMantra,
            groupedHabits = grouped,
            upcomingTasks = activeTasks.filter { !it.isCompleted }.take(3),
            completedCount = completed,
            scheduledCount = nonSkipped.size,
            hapticsEnabled = settings.hapticsEnabled,
            celebrationsEnabled = settings.celebrationsEnabled,
            celebrationTick = celeb,
            reorderingGroup = reorderGrp,
            activeHabitCount = habits.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState()
    )

    fun selectDate(date: LocalDate) {
        if (!date.isAfter(LocalDate.now())) {
            selectedDate.value = date
        }
    }

    fun shiftWeek(deltaWeeks: Long) {
        val target = selectedDate.value.plusWeeks(deltaWeeks)
        selectedDate.value = if (target.isAfter(LocalDate.now())) LocalDate.now() else target
    }

    fun toggleSimpleHabit(item: TodayHabitItem) {
        val date = selectedDate.value
        val currentDone = item.log?.status == CompletionStatus.DONE
        val newStatus = if (currentDone) CompletionStatus.MISSED else CompletionStatus.DONE
        val newValue = if (currentDone) 0 else item.habit.targetValue

        applyOptimisticAndPersist(item.habit.id, date, newStatus, newValue, item.log?.note.orEmpty())
        if (!currentDone) {
            celebrationTick.value += 1
        }
    }

    fun stepCountHabit(item: TodayHabitItem, delta: Int) {
        val date = selectedDate.value
        val currentVal = (item.log?.value ?: 0).coerceAtLeast(0)
        val nextVal = (currentVal + delta).coerceAtLeast(0)
        val reached = nextVal >= item.habit.targetValue
        val status = if (reached) CompletionStatus.DONE else CompletionStatus.MISSED

        applyOptimisticAndPersist(item.habit.id, date, status, nextVal, item.log?.note.orEmpty())
        if (reached && item.log?.status != CompletionStatus.DONE) {
            celebrationTick.value += 1
        }
    }

    fun skipHabitForDay(habitId: Long) {
        val date = selectedDate.value
        applyOptimisticAndPersist(habitId, date, CompletionStatus.SKIPPED, 0, "")
    }

    fun logSlip(habitId: Long) {
        val date = selectedDate.value
        applyOptimisticAndPersist(habitId, date, CompletionStatus.SLIP, 0, "")
    }

    fun saveDayNote(habitId: Long, note: String) {
        val date = selectedDate.value
        val existing = uiState.value.groupedHabits.values.flatten()
            .firstOrNull { it.habit.id == habitId }?.log
        applyOptimisticAndPersist(
            habitId = habitId,
            date = date,
            status = existing?.status ?: CompletionStatus.MISSED,
            value = existing?.value ?: 0,
            note = note
        )
    }

    fun toggleTaskDone(taskId: Long) {
        viewModelScope.launch {
            taskRepository.setTaskCompleted(taskId, true)
        }
    }

    fun toggleReorderMode(group: TimeOfDayGroup) {
        reorderingGroup.value = if (reorderingGroup.value == group) null else group
    }

    fun moveHabitInGroup(group: TimeOfDayGroup, fromIndex: Int, toIndex: Int) {
        val list = uiState.value.groupedHabits[group]?.map { it.habit.id }?.toMutableList() ?: return
        if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) return
        val moved = list.removeAt(fromIndex)
        list.add(toIndex, moved)
        viewModelScope.launch {
            habitRepository.reorderHabits(list)
        }
    }

    fun cycleHomeMantra() {
        viewModelScope.launch {
            val all = mantraRepository.observeAllMantras().first()
            if (all.isEmpty()) return@launch
            val currentId = uiState.value.activeMantra?.id
            val nextIdx = (all.indexOfFirst { it.id == currentId } + 1) % all.size
            mantraRepository.setActiveHomeMantra(all[nextIdx].id)
        }
    }

    fun archiveHabit(habitId: Long) {
        viewModelScope.launch { habitRepository.setArchived(habitId, true) }
    }

    private fun applyOptimisticAndPersist(
        habitId: Long,
        date: LocalDate,
        status: CompletionStatus,
        value: Int,
        note: String
    ) {
        val log = CompletionLog(
            habitId = habitId,
            localDate = date,
            status = status,
            value = value,
            note = note,
            updatedAtMs = System.currentTimeMillis()
        )
        optimisticLogs.update { it + ((habitId to date) to log) }

        viewModelScope.launch {
            if (status == CompletionStatus.MISSED && value == 0 && note.isBlank()) {
                completionRepository.deleteLog(habitId, date)
            } else {
                completionRepository.upsertLog(log)
            }
            optimisticLogs.update { it - (habitId to date) }
            evaluateAchievementsSnapshot()
        }
    }

    private suspend fun evaluateAchievementsSnapshot() {
        val habits = habitRepository.observeActiveHabits().first()
        val allLogs = completionRepository.observeLogsInRange(
            LocalDate.now().minusDays(365),
            LocalDate.now()
        ).first()
        val settings = settingsRepository.getSettings()
        val maxBest = habits.maxOfOrNull { h ->
            StreakCalculator.calculate(
                h,
                allLogs.filter { it.habitId == h.id },
                LocalDate.now(),
                settings.firstDayOfWeek
            ).bestStreak
        } ?: 0
        val totalDone = allLogs.count { it.status == CompletionStatus.DONE }
        val completedChallenges = challengeRepository.observeAllProgress().first()
            .count { it.status == ChallengeStatus.COMPLETED || it.timesCompleted > 0 }
        val focusMinutes = focusRepository.observeTotalFocusSeconds().first() / 60L

        evaluateAchievements(
            maxBestStreak = maxBest,
            totalCheckIns = totalDone,
            completedChallengesCount = completedChallenges,
            totalFocusMinutes = focusMinutes,
            nowMs = System.currentTimeMillis()
        )
    }
}
