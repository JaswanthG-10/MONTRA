package com.montra.app.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class TaskFilterTab { ONE_TIME, MONTHLY, YEARLY, ARCHIVE }

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(TaskFilterTab.ONE_TIME)
    val selectedTab: StateFlow<TaskFilterTab> = _selectedTab.asStateFlow()

    val tasks: StateFlow<List<TaskItem>> = _selectedTab.flatMapLatest { tab ->
        when (tab) {
            TaskFilterTab.ONE_TIME -> taskRepository.observeActiveTasks(TaskHorizon.ONE_TIME)
            TaskFilterTab.MONTHLY -> taskRepository.observeActiveTasks(TaskHorizon.MONTHLY)
            TaskFilterTab.YEARLY -> taskRepository.observeActiveTasks(TaskHorizon.YEARLY)
            TaskFilterTab.ARCHIVE -> taskRepository.observeArchivedTasks()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectTab(tab: TaskFilterTab) {
        _selectedTab.value = tab
    }

    fun saveTask(
        id: Long,
        title: String,
        notes: String,
        horizon: TaskHorizon,
        priority: TaskPriority,
        dueDate: LocalDate?,
        subtaskTitles: List<String>
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskRepository.saveTask(
                TaskItem(
                    id = id,
                    title = title.trim(),
                    notes = notes.trim(),
                    horizon = horizon,
                    priority = priority,
                    dueLocalDate = dueDate,
                    subtasks = subtaskTitles
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .mapIndexed { idx, s -> TaskSubtask(title = s, sortOrder = idx) }
                )
            )
        }
    }

    fun toggleSubtask(subtaskId: Long, done: Boolean) {
        viewModelScope.launch { taskRepository.toggleSubtask(subtaskId, done) }
    }

    fun setTaskCompleted(taskId: Long, completed: Boolean) {
        viewModelScope.launch { taskRepository.setTaskCompleted(taskId, completed) }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch { taskRepository.deleteTask(taskId) }
    }
}
