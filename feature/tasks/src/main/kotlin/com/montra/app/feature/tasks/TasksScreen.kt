package com.montra.app.feature.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.BotanicalEmptyState
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.components.MontraPillChip
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.TaskHorizon
import com.montra.app.core.domain.model.TaskItem
import com.montra.app.core.domain.model.TaskPriority
import com.montra.app.core.ui.LocalStrings
import java.time.LocalDate

@Composable
fun TasksScreen(
    viewModel: TasksViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    var showEditor by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val visibleTasks = remember(tasks, query) {
        if (query.isBlank()) tasks else tasks.filter { it.title.contains(query, ignoreCase = true) }
    }

    MontraBotanicalBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MontraSpacing.md, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.tasksTitle, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        s.tasksSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = { showSearch = !showSearch }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Search, contentDescription = s.searchTasksDesc)
                    }
                    IconButton(onClick = { showEditor = true }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.AddCircleOutline, contentDescription = s.newTaskDesc)
                    }
                }
            }

            if (showSearch) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(s.searchTasksPlaceholder) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MontraSpacing.md, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = MontraSpacing.md, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskFilterTab.entries.forEach { tab ->
                    val label = when (tab) {
                        TaskFilterTab.ONE_TIME -> s.filterToday
                        TaskFilterTab.MONTHLY -> s.filterMonthly
                        TaskFilterTab.YEARLY -> s.filterYearly
                        TaskFilterTab.ARCHIVE -> s.filterArchive
                    }
                    MontraPillChip(
                        label = label,
                        selected = selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = MontraSpacing.md,
                    end = MontraSpacing.md,
                    top = MontraSpacing.sm,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
            ) {
                if (visibleTasks.isEmpty()) {
                    item {
                        BotanicalEmptyState(
                            title = s.noTasksTitle,
                            subtitle = s.noTasksSubtitle,
                            actionLabel = if (selectedTab == TaskFilterTab.ARCHIVE) null else s.addTaskBtn,
                            onAction = { showEditor = true }
                        )
                    }
                } else {
                    items(visibleTasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            isArchive = selectedTab == TaskFilterTab.ARCHIVE,
                            onToggleComplete = { viewModel.setTaskCompleted(task.id, !task.isCompleted) },
                            onToggleSubtask = { subId, done -> viewModel.toggleSubtask(subId, done) },
                            onDelete = { viewModel.deleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        val defaultHorizon = when (selectedTab) {
            TaskFilterTab.MONTHLY -> TaskHorizon.MONTHLY
            TaskFilterTab.YEARLY -> TaskHorizon.YEARLY
            else -> TaskHorizon.ONE_TIME
        }
        TaskEditorDialog(
            initialHorizon = defaultHorizon,
            onDismiss = { showEditor = false },
            onSave = { title, notes, horizon, priority, dueDate, subtasks ->
                viewModel.saveTask(0L, title, notes, horizon, priority, dueDate, subtasks)
                showEditor = false
            }
        )
    }
}

@Composable
private fun TaskCard(
    task: TaskItem,
    isArchive: Boolean,
    onToggleComplete: () -> Unit,
    onToggleSubtask: (Long, Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalStrings.current
    MontraCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.isCompleted, onCheckedChange = { onToggleComplete() })
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium)
                val meta = buildString {
                    append(s.priorityFormat.format(s.priorityLabel(task.priority.name)))
                    task.dueLocalDate?.let { append(" · ${s.dueDateFormat.format(it.toString())}") }
                }
                Text(
                    meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isArchive) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = s.deleteTaskDesc)
                }
            }
        }
        if (task.subtasks.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            task.subtasks.forEach { sub ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 28.dp)
                        .clickable { onToggleSubtask(sub.id, !sub.isDone) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = sub.isDone, onCheckedChange = { onToggleSubtask(sub.id, it) })
                    Text(sub.title, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    initialHorizon: TaskHorizon,
    onDismiss: () -> Unit,
    onSave: (String, String, TaskHorizon, TaskPriority, LocalDate?, List<String>) -> Unit
) {
    val s = LocalStrings.current
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var horizon by remember { mutableStateOf(initialHorizon) }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var subtasksRaw by remember { mutableStateOf("") }
    var dueToday by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.newTask, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(s.titleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TaskHorizon.entries.forEach { h ->
                        FilterChip(
                            selected = horizon == h,
                            onClick = { horizon = h },
                            label = { Text(s.taskHorizonLabel(h.name), maxLines = 1) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(s.priorityLabel(p.name), maxLines = 1) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = dueToday, onCheckedChange = { dueToday = it })
                    Text(s.setDueDateToday)
                }
                OutlinedTextField(
                    value = subtasksRaw,
                    onValueChange = { subtasksRaw = it },
                    label = { Text(s.subtasksLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(s.notesLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        notes,
                        horizon,
                        priority,
                        if (dueToday) LocalDate.now() else null,
                        subtasksRaw.lines()
                    )
                },
                enabled = title.isNotBlank()
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
