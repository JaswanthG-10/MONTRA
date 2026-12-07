package com.montra.app.feature.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.streak.StreakCalculator
import com.montra.app.core.domain.streak.StreakResult
import com.montra.app.core.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject

data class HabitEditorFormState(
    val habitId: Long? = null,
    val name: String = "",
    val polarity: HabitPolarity = HabitPolarity.BUILD,
    val iconKey: String = "leaf",
    val colorToken: String = "eucalyptus",
    val timeOfDay: TimeOfDayGroup = TimeOfDayGroup.MORNING,
    val frequencyType: FrequencyType = FrequencyType.EVERY_DAY,
    val weekdays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val timesPerWeek: Int = 3,
    val monthDays: Set<Int> = setOf(1),
    val yearlyMonth: Int = 1,
    val yearlyDay: Int = 1,
    val goalType: GoalType = GoalType.CHECK,
    val targetValue: Int = 1, // minutes in editor for DURATION, count for COUNT
    val unitLabel: String = "times",
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val reminderMinutes: List<Int> = emptyList(),
    val notes: String = "",
    val linkedMantraId: Long? = null,
    val categoryId: Long? = null
)

data class HabitDetailUiState(
    val habit: Habit? = null,
    val logs: List<CompletionLog> = emptyList(),
    val streakResult: StreakResult? = null,
    val linkedMantra: Mantra? = null
)

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val categoryRepository: CategoryRepository,
    private val completionRepository: CompletionRepository,
    private val mantraRepository: MantraRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val categories: StateFlow<List<Category>> = categoryRepository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val presets: StateFlow<List<PresetHabit>> = categoryRepository.observePresets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val mantras: StateFlow<List<Mantra>> = mantraRepository.observeAllMantras()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _editorForm = MutableStateFlow(HabitEditorFormState())
    val editorForm: StateFlow<HabitEditorFormState> = _editorForm.asStateFlow()

    private val saveMutex = Mutex()
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    val activeHabitKeys: StateFlow<Set<Pair<String, TimeOfDayGroup>>> = habitRepository.observeActiveHabits()
        .map { habits ->
            habits.map { it.name.trim().lowercase() to it.timeOfDay }.toSet()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun initEditor(habitId: Long?, presetId: String?) {
        viewModelScope.launch {
            if (habitId != null && habitId > 0L) {
                val habit = habitRepository.getHabit(habitId) ?: return@launch
                val linkedMantra = mantraRepository.observeMantraForHabit(habitId).firstOrNull()
                _editorForm.value = HabitEditorFormState(
                    habitId = habit.id,
                    name = habit.name,
                    polarity = habit.polarity,
                    iconKey = habit.iconKey,
                    colorToken = habit.colorToken,
                    timeOfDay = habit.timeOfDay,
                    frequencyType = habit.schedule.frequencyType,
                    weekdays = habit.schedule.weekdays,
                    timesPerWeek = habit.schedule.timesPerWeek,
                    monthDays = habit.schedule.monthDays.ifEmpty { setOf(1) },
                    yearlyMonth = habit.schedule.yearlyMonth ?: 1,
                    yearlyDay = habit.schedule.yearlyDay ?: 1,
                    goalType = habit.goalType,
                    targetValue = if (habit.goalType == GoalType.DURATION) (habit.targetValue / 60).coerceAtLeast(1) else habit.targetValue,
                    unitLabel = habit.unitLabel.ifBlank { "times" },
                    startDate = habit.schedule.startDate,
                    endDate = habit.schedule.endDate,
                    reminderMinutes = habit.reminders.filter { it.isEnabled }.map { it.timeMinutes },
                    notes = habit.notes,
                    linkedMantraId = linkedMantra?.id,
                    categoryId = habit.categoryId
                )
            } else if (!presetId.isNullOrBlank()) {
                val preset = presets.value.firstOrNull { it.id == presetId }
                    ?: categoryRepository.observePresets().first().firstOrNull { it.id == presetId }
                if (preset != null) {
                    val cat = categories.value.firstOrNull { it.slug == preset.categorySlug }
                    _editorForm.value = HabitEditorFormState(
                        name = preset.name,
                        polarity = preset.polarity,
                        iconKey = preset.iconKey,
                        colorToken = preset.colorToken,
                        timeOfDay = preset.timeOfDay,
                        frequencyType = preset.frequencyType,
                        goalType = preset.goalType,
                        targetValue = if (preset.goalType == GoalType.DURATION) (preset.targetValue / 60).coerceAtLeast(1) else preset.targetValue,
                        unitLabel = preset.unitLabel.ifBlank { "times" },
                        notes = preset.notes,
                        categoryId = cat?.id
                    )
                }
            } else {
                _editorForm.value = HabitEditorFormState()
            }
        }
    }

    fun updateForm(transform: (HabitEditorFormState) -> HabitEditorFormState) {
        _editorForm.update(transform)
    }

    fun quickAddPreset(preset: PresetHabit, onDone: () -> Unit) {
        if (_isSaving.value) return
        viewModelScope.launch {
            saveMutex.withLock {
                if (_isSaving.value) return@withLock
                _isSaving.value = true
                try {
                    val existingActive = habitRepository.observeActiveHabits().first()
                    val alreadyExists = existingActive.any {
                        it.name.trim().equals(preset.name.trim(), ignoreCase = true) &&
                            it.timeOfDay == preset.timeOfDay
                    }
                    if (alreadyExists) {
                        onDone()
                        return@withLock
                    }
                    val cat = categories.value.firstOrNull { it.slug == preset.categorySlug }
                    val habit = Habit(
                        categoryId = cat?.id,
                        name = preset.name,
                        polarity = preset.polarity,
                        iconKey = preset.iconKey,
                        colorToken = preset.colorToken,
                        timeOfDay = preset.timeOfDay,
                        goalType = preset.goalType,
                        targetValue = preset.targetValue,
                        unitLabel = preset.unitLabel,
                        notes = preset.notes,
                        schedule = HabitSchedule(
                            frequencyType = preset.frequencyType,
                            startDate = LocalDate.now()
                        )
                    )
                    habitRepository.saveHabit(habit)
                    onDone()
                } finally {
                    _isSaving.value = false
                }
            }
        }
    }

    fun saveEditorHabit(onSaved: () -> Unit) {
        val f = _editorForm.value
        if (f.name.isBlank() || _isSaving.value) return

        viewModelScope.launch {
            saveMutex.withLock {
                if (_isSaving.value) return@withLock
                _isSaving.value = true
                try {
                    val storedTarget = when (f.goalType) {
                        GoalType.CHECK -> 1
                        GoalType.DURATION -> f.targetValue.coerceAtLeast(1) * 60
                        GoalType.COUNT -> f.targetValue.coerceAtLeast(1)
                    }
                    val habitId = f.habitId ?: 0L
                    val existing = if (habitId > 0L) habitRepository.getHabit(habitId) else null
                    val trimmedName = f.name.trim()
                    val normalizedWeekdays = f.weekdays.ifEmpty { DayOfWeek.entries.toSet() }
                    val normalizedTimesPerWeek = f.timesPerWeek.coerceIn(1, 7)

                    // Guard against rapid double-tap or accidental duplicate creation when adding a new habit
                    if (habitId == 0L) {
                        val duplicateExists = habitRepository.observeActiveHabits().first().any { candidate ->
                            candidate.name.trim().equals(trimmedName, ignoreCase = true) &&
                                candidate.timeOfDay == f.timeOfDay &&
                                candidate.polarity == f.polarity &&
                                candidate.goalType == f.goalType &&
                                candidate.targetValue == storedTarget &&
                                candidate.schedule.frequencyType == f.frequencyType &&
                                candidate.schedule.weekdays == normalizedWeekdays &&
                                candidate.schedule.timesPerWeek == normalizedTimesPerWeek &&
                                candidate.schedule.monthDays == f.monthDays &&
                                candidate.schedule.yearlyMonth == f.yearlyMonth &&
                                candidate.schedule.yearlyDay == f.yearlyDay
                        }
                        if (duplicateExists) {
                            onSaved()
                            return@withLock
                        }
                    }

                    val habit = Habit(
                        id = habitId,
                        categoryId = f.categoryId,
                        name = trimmedName,
                        polarity = f.polarity,
                        iconKey = f.iconKey,
                        colorToken = f.colorToken,
                        timeOfDay = f.timeOfDay,
                        goalType = f.goalType,
                        targetValue = storedTarget,
                        unitLabel = if (f.goalType == GoalType.COUNT) f.unitLabel.trim().ifBlank { "times" } else "",
                        notes = f.notes.trim(),
                        sortOrder = existing?.sortOrder ?: 0,
                        isArchived = existing?.isArchived ?: false,
                        schedule = HabitSchedule(
                            id = existing?.schedule?.id ?: 0L,
                            habitId = habitId,
                            frequencyType = f.frequencyType,
                            weekdays = normalizedWeekdays,
                            timesPerWeek = normalizedTimesPerWeek,
                            monthDays = f.monthDays,
                            yearlyMonth = f.yearlyMonth,
                            yearlyDay = f.yearlyDay,
                            startDate = f.startDate,
                            endDate = f.endDate
                        ),
                        reminders = f.reminderMinutes.distinct().mapIndexed { idx, mins ->
                            Reminder(
                                ownerType = ReminderOwnerType.HABIT,
                                habitId = habitId,
                                timeMinutes = mins,
                                isEnabled = true,
                                requestCode = ((if (habitId > 0L) habitId else System.currentTimeMillis() % 100_000) * 100 + idx).toInt()
                            )
                        }
                    )
                    val savedId = habitRepository.saveHabit(habit)
                    if (f.linkedMantraId != null) {
                        mantras.value.firstOrNull { it.id == f.linkedMantraId }?.let { mantra ->
                            mantraRepository.saveMantra(mantra.copy(linkedHabitId = savedId))
                        }
                    }
                    reminderScheduler.rescheduleAll()
                    onSaved()
                } finally {
                    _isSaving.value = false
                }
            }
        }
    }

    fun observeHabitDetail(habitId: Long): Flow<HabitDetailUiState> = combine(
        habitRepository.observeHabit(habitId),
        completionRepository.observeLogsForHabit(habitId),
        mantraRepository.observeMantraForHabit(habitId),
        settingsRepository.observeSettings()
    ) { habit, logs, mantra, settings ->
        val streak = habit?.let {
            StreakCalculator.calculate(it, logs, LocalDate.now(), settings.firstDayOfWeek)
        }
        HabitDetailUiState(habit = habit, logs = logs, streakResult = streak, linkedMantra = mantra)
    }

    fun togglePastDayLog(habit: Habit, date: LocalDate, currentStatus: CompletionStatus?) {
        viewModelScope.launch {
            if (currentStatus == CompletionStatus.DONE) {
                completionRepository.deleteLog(habit.id, date)
            } else {
                completionRepository.upsertLog(
                    CompletionLog(
                        habitId = habit.id,
                        localDate = date,
                        status = CompletionStatus.DONE,
                        value = habit.targetValue
                    )
                )
            }
        }
    }

    fun deleteHabit(habitId: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habitId)
            reminderScheduler.rescheduleAll()
            onDeleted()
        }
    }
}
