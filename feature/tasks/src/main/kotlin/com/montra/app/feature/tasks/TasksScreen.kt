package com.montra.app.feature.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.BotanicalEmptyState
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraBrandLogo
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.components.MontraLogoVariant
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.i18n.MontraStrings
import com.montra.app.core.domain.model.TaskHorizon
import com.montra.app.core.domain.model.TaskItem
import com.montra.app.core.domain.model.TaskPriority
import com.montra.app.core.ui.DateFormatters
import com.montra.app.core.ui.LocalStrings
import com.montra.app.core.ui.rememberMontraHaptics
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private enum class TaskQuickFilter {
    ALL, PENDING, COMPLETED, HIGH, MEDIUM, LOW
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    openNewTaskSignal: Int = 0,
    viewModel: TasksViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val haptics = rememberMontraHaptics(true)
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas

    var editorTarget by remember { mutableStateOf<TaskItem?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showFilterBar by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(TaskQuickFilter.ALL) }
    var pendingDeleteTask by remember { mutableStateOf<TaskItem?>(null) }

    LaunchedEffect(openNewTaskSignal) {
        if (openNewTaskSignal > 0) {
            editorTarget = null
            showSheet = true
        }
    }

    val visibleTasks = remember(tasks, query, activeFilter) {
        tasks.filter { task ->
            val matchesQuery = query.isBlank() ||
                task.title.contains(query, ignoreCase = true) ||
                task.notes.contains(query, ignoreCase = true)
            val matchesFilter = when (activeFilter) {
                TaskQuickFilter.ALL -> true
                TaskQuickFilter.PENDING -> !task.isCompleted
                TaskQuickFilter.COMPLETED -> task.isCompleted
                TaskQuickFilter.HIGH -> task.priority == TaskPriority.HIGH
                TaskQuickFilter.MEDIUM -> task.priority == TaskPriority.MEDIUM
                TaskQuickFilter.LOW -> task.priority == TaskPriority.LOW
            }
            matchesQuery && matchesFilter
        }
    }

    MontraBotanicalBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header matching reference: Leaf + Bold "Tasks" + Subtitle + Search & Filter circular buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MontraSpacing.md, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MontraBrandLogo(
                            variant = MontraLogoVariant.CompactLeaf,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = s.tasksTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = s.tasksSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HeaderIconCircle(
                        icon = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = s.searchTasksDesc,
                        active = showSearch,
                        isLight = isLight,
                        onClick = {
                            showSearch = !showSearch
                            if (!showSearch) query = ""
                        }
                    )
                    HeaderIconCircle(
                        icon = Icons.Rounded.Tune,
                        contentDescription = s.filterTasksDesc,
                        active = showFilterBar || activeFilter != TaskQuickFilter.ALL,
                        isLight = isLight,
                        onClick = { showFilterBar = !showFilterBar }
                    )
                }
            }

            // Animated Search Bar
            AnimatedVisibility(
                visible = showSearch,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MontraSpacing.md, vertical = 4.dp)
                ) {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(s.searchTasksPlaceholder) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = if (query.isNotEmpty()) {
                            {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = s.clear)
                                }
                            }
                        } else null,
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Animated Priority / Completion Filter Row
            AnimatedVisibility(
                visible = showFilterBar,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = MontraSpacing.md, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filterOptions = listOf(
                        TaskQuickFilter.ALL to s.all,
                        TaskQuickFilter.PENDING to s.statusPendingFilter,
                        TaskQuickFilter.COMPLETED to s.statusCompletedFilter,
                        TaskQuickFilter.HIGH to s.priorityHigh,
                        TaskQuickFilter.MEDIUM to s.priorityMedium,
                        TaskQuickFilter.LOW to s.priorityLow
                    )
                    filterOptions.forEach { (filter, label) ->
                        val selected = activeFilter == filter
                        Surface(
                            onClick = { activeFilter = filter },
                            shape = RoundedCornerShape(MontraSpacing.pillCorner),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            )
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Category Navigation Pills: Today, Monthly, Yearly, Archive
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = MontraSpacing.md, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                TaskFilterTab.entries.forEach { tab ->
                    val (label, icon) = when (tab) {
                        TaskFilterTab.ONE_TIME -> s.filterToday to Icons.Rounded.Check
                        TaskFilterTab.MONTHLY -> s.filterMonthly to Icons.Rounded.CalendarMonth
                        TaskFilterTab.YEARLY -> s.filterYearly to Icons.Rounded.BarChart
                        TaskFilterTab.ARCHIVE -> s.filterArchive to Icons.Rounded.Inventory2
                    }
                    val selected = selectedTab == tab
                    Surface(
                        onClick = { viewModel.selectTab(tab) },
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        color = if (selected) MontraColors.ForestPrimary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MontraColors.ForestPrimary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        ),
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Task Cards List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = MontraSpacing.md,
                    end = MontraSpacing.md,
                    top = 6.dp,
                    bottom = MontraSpacing.listBottomClearance
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (visibleTasks.isEmpty()) {
                    item(key = "empty_tasks") {
                        MontraCard(modifier = Modifier.padding(top = 12.dp)) {
                            BotanicalEmptyState(
                                title = s.noTasksTitle,
                                subtitle = s.noTasksSubtitle,
                                actionLabel = if (selectedTab == TaskFilterTab.ARCHIVE) null else s.addTaskBtn,
                                onAction = {
                                    editorTarget = null
                                    showSheet = true
                                }
                            )
                        }
                    }
                } else {
                    items(visibleTasks, key = { it.id }) { task ->
                        TaskItemCard(
                            task = task,
                            isLight = isLight,
                            s = s,
                            onToggleComplete = {
                                haptics.performCheckOff()
                                viewModel.setTaskCompleted(task.id, !task.isCompleted)
                            },
                            onToggleSubtask = { subId, done ->
                                haptics.performCheckOff()
                                viewModel.toggleSubtask(subId, done)
                            },
                            onClickEdit = {
                                editorTarget = task
                                showSheet = true
                            },
                            onRequestDelete = { pendingDeleteTask = task },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    // Add / Edit Task Modal Bottom Sheet
    if (showSheet) {
        val defaultHorizon = editorTarget?.horizon ?: when (selectedTab) {
            TaskFilterTab.MONTHLY -> TaskHorizon.MONTHLY
            TaskFilterTab.YEARLY -> TaskHorizon.YEARLY
            else -> TaskHorizon.ONE_TIME
        }
        TaskEditorBottomSheet(
            editingTask = editorTarget,
            defaultHorizon = defaultHorizon,
            isLight = isLight,
            onDismiss = {
                showSheet = false
                editorTarget = null
            },
            onSave = { title, notes, horizon, priority, dueDate, dueTimeMinutes, subtasks ->
                val existing = editorTarget
                viewModel.saveTask(
                    id = existing?.id ?: 0L,
                    title = title,
                    notes = notes,
                    horizon = horizon,
                    priority = priority,
                    dueDate = dueDate,
                    dueTimeMinutes = dueTimeMinutes,
                    subtaskTitles = subtasks,
                    existingTask = existing
                )
                haptics.performCheckOff()
                showSheet = false
                editorTarget = null
            },
            onArchiveToggle = if (editorTarget != null) {
                {
                    val t = editorTarget!!
                    if (t.isArchived) viewModel.unarchiveTask(t.id) else viewModel.archiveTask(t.id)
                    showSheet = false
                    editorTarget = null
                }
            } else null
        )
    }

    // Confirmation Dialog for Individual Task Deletion
    pendingDeleteTask?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTask = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = s.deleteTaskConfirmTitle,
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = target.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTask(target.id)
                        haptics.performCheckOff()
                        pendingDeleteTask = null
                    },
                    shape = RoundedCornerShape(MontraSpacing.pillCorner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MontraColors.SlipRose,
                        contentColor = Color.White
                    )
                ) {
                    Text(s.deleteTaskConfirmAction)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTask = null }) {
                    Text(s.cancel)
                }
            }
        )
    }
}

@Composable
private fun HeaderIconCircle(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    isLight: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = when {
            active -> MontraColors.ForestPrimary
            isLight -> MontraColors.SageWash.copy(alpha = 0.72f)
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = Modifier
            .size(44.dp)
            .semantics { this.contentDescription = contentDescription }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskItemCard(
    task: TaskItem,
    isLight: Boolean,
    s: MontraStrings,
    onToggleComplete: () -> Unit,
    onToggleSubtask: (Long, Boolean) -> Unit,
    onClickEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandSubtasks by remember(task.id) { mutableStateOf(false) }
    val cardAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.78f else 1f,
        animationSpec = tween(220),
        label = "task_card_alpha"
    )
    val checkBoxBg by animateColorAsState(
        targetValue = if (task.isCompleted) MontraColors.ForestPrimary else Color.Transparent,
        animationSpec = tween(180),
        label = "task_checkbox_bg"
    )

    val cardShape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
            .shadow(
                elevation = 3.dp,
                shape = cardShape,
                ambientColor = MontraColors.AmbientShadow,
                spotColor = MontraColors.AmbientShadow
            )
            .clip(cardShape)
            .clickable(onClick = onClickEdit),
        shape = cardShape,
        color = if (task.isCompleted && isLight) {
            MontraColors.SoftMintCompleted.copy(alpha = 0.36f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (task.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Custom rounded-square CheckBox matching reference UI
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleComplete)
                        .semantics {
                            contentDescription = "${if (task.isCompleted) s.completed else s.pending}: ${task.title}"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(checkBoxBg)
                            .border(
                                width = 1.7.dp,
                                color = if (task.isCompleted) MontraColors.ForestPrimary
                                else MontraColors.MutedInk.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(7.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Task title + Metadata (Due Date/Time, Priority, Subtask progress)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (task.isCompleted) MontraColors.MutedInk else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val dueText = formatTaskDueLabel(task.dueLocalDate, task.dueTimeMinutes, s)
                        if (dueText != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = dueText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        PriorityBadge(priority = task.priority, s = s, isLight = isLight)

                        if (task.subtasks.isNotEmpty()) {
                            val doneSubs = task.subtasks.count { it.isDone }
                            Surface(
                                onClick = { expandSubtasks = !expandSubtasks },
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Checklist,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = s.subtasksProgressFormat.format(doneSubs, task.subtasks.size),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (task.notes.isNotBlank()) {
                        Text(
                            text = task.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MontraColors.MutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Soft Red Circular Delete Button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRequestDelete)
                        .semantics { contentDescription = "${s.deleteTaskDesc}: ${task.title}" },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (isLight) Color(0xFFFCECEC)
                                else MontraColors.SlipRose.copy(alpha = 0.22f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MontraColors.SlipRose,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Subtask inline checklist (auto-shown or expanded when tapped)
            if (task.subtasks.isNotEmpty() && expandSubtasks) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Column(
                    modifier = Modifier.padding(start = 42.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    task.subtasks.forEach { sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleSubtask(sub.id, !sub.isDone) }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (sub.isDone) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (sub.isDone) MontraColors.ForestPrimary else MontraColors.MutedInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = if (sub.isDone) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (sub.isDone) MontraColors.MutedInk else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriorityBadge(
    priority: TaskPriority,
    s: MontraStrings,
    isLight: Boolean
) {
    val (bg, fg) = when (priority) {
        TaskPriority.HIGH -> if (isLight) MontraColors.WashCoral to MontraColors.SlipRose else Color(0x33C25852) to Color(0xFFEF9A9A)
        TaskPriority.MEDIUM -> if (isLight) MontraColors.WashAmber to MontraColors.SkippedAmber else Color(0x33B78232) to Color(0xFFFFD580)
        TaskPriority.LOW -> if (isLight) MontraColors.SageWash to MontraColors.ForestPrimary else Color(0x336B8E7B) to Color(0xFFA5D6B8)
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = s.priorityLabel(priority.name),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

private fun formatTaskDueLabel(
    date: LocalDate?,
    dueTimeMinutes: Int?,
    s: MontraStrings
): String? {
    if (date == null && dueTimeMinutes == null) return null
    val today = LocalDate.now()
    val datePart = when (date) {
        null -> null
        today -> s.todayLabel
        today.plusDays(1) -> s.tomorrowLabel
        else -> date.format(DateTimeFormatter.ofPattern("MMM d", s.language.toLocale()))
    }
    val timePart = dueTimeMinutes?.let { DateFormatters.formatMinutesOfDay(it, s) }
    return listOfNotNull(datePart, timePart).joinToString(", ")
}

private enum class DueDatePreset { TODAY, TOMORROW, THIS_WEEK, CUSTOM, NONE }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TaskEditorBottomSheet(
    editingTask: TaskItem?,
    defaultHorizon: TaskHorizon,
    isLight: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, TaskHorizon, TaskPriority, LocalDate?, Int?, List<String>) -> Unit,
    onArchiveToggle: (() -> Unit)? = null
) {
    val s = LocalStrings.current
    val today = remember { LocalDate.now() }
    val tomorrow = remember(today) { today.plusDays(1) }
    val thisWeek = remember(today) { today.plusDays(3) }

    var title by remember(editingTask) { mutableStateOf(editingTask?.title ?: "") }
    var notes by remember(editingTask) { mutableStateOf(editingTask?.notes ?: "") }
    var horizon by remember(editingTask, defaultHorizon) { mutableStateOf(editingTask?.horizon ?: defaultHorizon) }
    var priority by remember(editingTask) { mutableStateOf(editingTask?.priority ?: TaskPriority.MEDIUM) }
    var dueDate by remember(editingTask) { mutableStateOf(editingTask?.dueLocalDate ?: today) }
    var dueTimeMinutes by remember(editingTask) { mutableStateOf(editingTask?.dueTimeMinutes) }
    var subtasksRaw by remember(editingTask) {
        mutableStateOf(editingTask?.subtasks?.joinToString("\n") { it.title } ?: "")
    }
    var showTitleError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val selectedDuePreset = when (dueDate) {
        today -> DueDatePreset.TODAY
        tomorrow -> DueDatePreset.TOMORROW
        thisWeek -> DueDatePreset.THIS_WEEK
        null -> DueDatePreset.NONE
        else -> DueDatePreset.CUSTOM
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MontraSpacing.md, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sheet Header: Title + Circular Close (X) button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingTask == null) s.newTask else s.editTaskTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onArchiveToggle != null && editingTask != null) {
                        TextButton(onClick = onArchiveToggle) {
                            Text(if (editingTask.isArchived) s.restoreTaskAction else s.archiveTaskAction)
                        }
                    }
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = s.close,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 1. Task Title Input (soft sage fill matching reference)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isLight) MontraColors.SageWash.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    border = if (showTitleError) BorderStroke(1.5.dp, MontraColors.SlipRose)
                    else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (showTitleError && it.isNotBlank()) showTitleError = false
                        },
                        placeholder = { Text(s.enterTaskNameHint) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (showTitleError) {
                    Text(
                        text = s.taskTitleRequiredError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MontraColors.SlipRose
                    )
                }
            }

            // 2. Due Date Pills + Optional Time Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.dueDateLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = { showTimePicker = true },
                            shape = RoundedCornerShape(MontraSpacing.pillCorner),
                            color = if (dueTimeMinutes != null) MontraColors.SageWash else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = dueTimeMinutes?.let { DateFormatters.formatMinutesOfDay(it, s) } ?: s.setTimeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (dueTimeMinutes != null) {
                            IconButton(
                                onClick = { dueTimeMinutes = null },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Clear,
                                    contentDescription = s.clear,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DueDateChip(
                        label = s.todayLabel,
                        icon = Icons.Rounded.Today,
                        selected = selectedDuePreset == DueDatePreset.TODAY,
                        onClick = { dueDate = today }
                    )
                    DueDateChip(
                        label = s.tomorrowLabel,
                        icon = Icons.Rounded.Event,
                        selected = selectedDuePreset == DueDatePreset.TOMORROW,
                        onClick = { dueDate = tomorrow }
                    )
                    DueDateChip(
                        label = s.thisWeekLabel,
                        icon = Icons.Rounded.DateRange,
                        selected = selectedDuePreset == DueDatePreset.THIS_WEEK,
                        onClick = { dueDate = thisWeek }
                    )
                    DueDateChip(
                        label = if (selectedDuePreset == DueDatePreset.CUSTOM && dueDate != null) {
                            dueDate!!.format(DateTimeFormatter.ofPattern("MMM d", s.language.toLocale()))
                        } else {
                            s.customDateLabel
                        },
                        icon = Icons.Rounded.CalendarMonth,
                        selected = selectedDuePreset == DueDatePreset.CUSTOM,
                        onClick = { showDatePicker = true }
                    )
                    DueDateChip(
                        label = s.noDueDateLabel,
                        icon = Icons.Rounded.EventBusy,
                        selected = selectedDuePreset == DueDatePreset.NONE,
                        onClick = { dueDate = null }
                    )
                }
            }

            // Horizon Category Row (Today / Monthly / Yearly)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskHorizon.entries.forEach { h ->
                    val selected = horizon == h
                    Surface(
                        onClick = { horizon = h },
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        color = if (selected) MontraColors.SageWash else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) MontraColors.ForestPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                    ) {
                        Text(
                            text = s.taskHorizonLabel(h.name),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MontraColors.ForestPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // 3. Priority Selection (Low, Medium, High)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.prioritySectionLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(TaskPriority.LOW, TaskPriority.MEDIUM, TaskPriority.HIGH).forEach { p ->
                        val selected = priority == p
                        Surface(
                            onClick = { priority = p },
                            shape = RoundedCornerShape(MontraSpacing.pillCorner),
                            color = if (selected) MontraColors.ForestPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MontraColors.ForestPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = s.priorityLabel(p.name),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // 4. Subtasks (one per line)
            OutlinedTextField(
                value = subtasksRaw,
                onValueChange = { subtasksRaw = it },
                label = { Text(s.subtasksLabel) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // 5. Notes (optional)
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(s.notesLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Cancel + Add Task / Save Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(MontraSpacing.pillCorner),
                    color = if (isLight) MontraColors.SageWash else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = s.cancel,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isLight) MontraColors.ForestPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Button(
                    onClick = {
                        if (title.isBlank()) {
                            showTitleError = true
                        } else {
                            onSave(
                                title,
                                notes,
                                horizon,
                                priority,
                                dueDate,
                                dueTimeMinutes,
                                subtasksRaw.lines()
                            )
                        }
                    },
                    shape = RoundedCornerShape(MontraSpacing.pillCorner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MontraColors.ForestPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                ) {
                    Text(
                        text = if (editingTask == null) s.addTaskAction else s.save,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }

    // Custom Date Picker Dialog
    if (showDatePicker) {
        val initialMillis = remember(dueDate) {
            (dueDate ?: today).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dueDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) { Text(s.done) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(s.cancel) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Optional Due Time Picker Dialog
    if (showTimePicker) {
        val initHour = (dueTimeMinutes ?: (18 * 60)) / 60
        val initMin = (dueTimeMinutes ?: (18 * 60)) % 60
        val timePickerState = rememberTimePickerState(
            initialHour = initHour.coerceIn(0, 23),
            initialMinute = initMin.coerceIn(0, 59)
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dueTimeMinutes = timePickerState.hour * 60 + timePickerState.minute
                        showTimePicker = false
                    }
                ) { Text(s.done) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(s.cancel) }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }
}

@Composable
private fun DueDateChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(MontraSpacing.pillCorner),
        color = if (selected) MontraColors.ForestPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(
            1.dp,
            if (selected) MontraColors.ForestPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
