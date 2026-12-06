package com.montra.app.feature.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.TaskHorizon
import com.montra.app.core.domain.model.TaskItem
import com.montra.app.core.domain.model.TaskPriority
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    viewModel: TasksViewModel = hiltViewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Tasks") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showEditor = true }) {
                Icon(Icons.Rounded.Add, contentDescription = "New task")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab.ordinal) {
                TaskFilterTab.entries.forEach { tab ->
                    val label = when (tab) {
                        TaskFilterTab.ONE_TIME -> "One-Time"
                        TaskFilterTab.MONTHLY -> "Monthly"
                        TaskFilterTab.YEARLY -> "Yearly"
                        TaskFilterTab.ARCHIVE -> "Archive"
                    }
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        text = { Text(label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(MontraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
            ) {
                if (tasks.isEmpty()) {
                    item {
                        MontraCard {
                            Text("No tasks here yet", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Capture one-time tasks, monthly focus items, or yearly milestones.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(tasks, key = { it.id }) { task ->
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
    MontraCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.isCompleted, onCheckedChange = { onToggleComplete() })
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium)
                val meta = buildString {
                    append(task.priority.name.lowercase().replaceFirstChar { it.uppercase() })
                    append(" priority")
                    task.dueLocalDate?.let { append(" · Due $it") }
                }
                Text(
                    meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isArchive) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete archived task")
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
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var horizon by remember { mutableStateOf(initialHorizon) }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var subtasksRaw by remember { mutableStateOf("") }
    var dueToday by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskHorizon.entries.forEach { h ->
                        FilterChip(
                            selected = horizon == h,
                            onClick = { horizon = h },
                            label = { Text(h.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = dueToday, onCheckedChange = { dueToday = it })
                    Text("Set due date to today")
                }
                OutlinedTextField(
                    value = subtasksRaw,
                    onValueChange = { subtasksRaw = it },
                    label = { Text("Subtasks (one per line)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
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
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
