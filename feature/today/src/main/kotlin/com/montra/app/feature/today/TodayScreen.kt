package com.montra.app.feature.today

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.CelebrationBurstOverlay
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.components.MontraProgressRing
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.*
import com.montra.app.core.ui.DateFormatters
import com.montra.app.core.ui.rememberMontraHaptics
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TodayScreen(
    onAddHabit: () -> Unit,
    onEditHabit: (Long) -> Unit,
    onOpenHabitDetail: (Long) -> Unit,
    onLaunchTimerForHabit: (Long) -> Unit,
    onOpenMantraHub: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPaywall: (String) -> Unit,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberMontraHaptics(state.hapticsEnabled)

    var contextItem by remember { mutableStateOf<TodayHabitItem?>(null) }
    var noteDialogItem by remember { mutableStateOf<TodayHabitItem?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Montra", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                DateFormatters.formatHeaderDate(state.selectedDate, state.today),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        if (state.selectedDate != state.today) {
                            TextButton(onClick = { viewModel.selectDate(state.today) }) {
                                Text("Today")
                            }
                        }
                        if (!state.isPremium) {
                            IconButton(onClick = { onOpenPaywall("today_top_bar") }) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = "Montra Premium")
                            }
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (!state.isPremium && state.activeHabitCount >= 5) {
                            onOpenPaywall("habit_limit")
                        } else {
                            onAddHabit()
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add habit")
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = MontraSpacing.md,
                    end = MontraSpacing.md,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
            ) {
                item {
                    WeekDateStrip(
                        weekDates = state.weekDates,
                        selectedDate = state.selectedDate,
                        today = state.today,
                        onSelectDate = viewModel::selectDate,
                        onPrevWeek = { viewModel.shiftWeek(-1) },
                        onNextWeek = { viewModel.shiftWeek(1) }
                    )
                }

                item {
                    DailyMantraCard(
                        mantra = state.activeMantra,
                        onCycle = viewModel::cycleHomeMantra,
                        onOpenHub = onOpenMantraHub
                    )
                }

                item {
                    DailyProgressSummaryCard(
                        completed = state.completedCount,
                        total = state.scheduledCount,
                        fraction = state.completionFraction
                    )
                }

                if (state.groupedHabits.isEmpty()) {
                    item {
                        MontraCard {
                            Text(
                                "A quiet day awaits",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Tap + to add your first habit or choose from Montra's calm preset library.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    state.groupedHabits.forEach { (group, habits) ->
                        item(key = "header_${group.name}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = MontraSpacing.xs),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = group.name.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (habits.size > 1) {
                                    TextButton(onClick = { viewModel.toggleReorderMode(group) }) {
                                        Text(if (state.reorderingGroup == group) "Done" else "Reorder")
                                    }
                                }
                            }
                        }

                        itemsIndexed(
                            items = habits,
                            key = { _, item -> "habit_${item.habit.id}" }
                        ) { index, item ->
                            val isReordering = state.reorderingGroup == group
                            HabitTodayRow(
                                item = item,
                                isReordering = isReordering,
                                canMoveUp = index > 0,
                                canMoveDown = index < habits.lastIndex,
                                onMoveUp = { viewModel.moveHabitInGroup(group, index, index - 1) },
                                onMoveDown = { viewModel.moveHabitInGroup(group, index, index + 1) },
                                onPrimaryTap = {
                                    when (item.habit.goalType) {
                                        GoalType.CHECK -> {
                                            haptics.performCheckOff()
                                            viewModel.toggleSimpleHabit(item)
                                        }
                                        GoalType.DURATION -> onLaunchTimerForHabit(item.habit.id)
                                        GoalType.COUNT -> {
                                            haptics.performCheckOff()
                                            viewModel.stepCountHabit(item, +1)
                                        }
                                    }
                                },
                                onStep = { delta ->
                                    haptics.performCheckOff()
                                    viewModel.stepCountHabit(item, delta)
                                },
                                onLongPress = { contextItem = item }
                            )
                        }
                    }
                }
            }
        }

        CelebrationBurstOverlay(
            triggerKey = state.celebrationTick,
            enabled = state.celebrationsEnabled
        )
    }

    contextItem?.let { item ->
        ModalBottomSheet(onDismissRequest = { contextItem = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MontraSpacing.md, vertical = MontraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(item.habit.name, style = MaterialTheme.typography.titleMedium)
                if (item.habit.notes.isNotBlank()) {
                    Text(
                        item.habit.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                SheetActionRow(Icons.Rounded.CheckCircle, "Toggle Done") {
                    viewModel.toggleSimpleHabit(item)
                    contextItem = null
                }
                SheetActionRow(Icons.Rounded.SkipNext, "Skip Today (preserves streak)") {
                    viewModel.skipHabitForDay(item.habit.id)
                    contextItem = null
                }
                if (item.habit.polarity == HabitPolarity.QUIT) {
                    SheetActionRow(Icons.Rounded.RestartAlt, "Log Slip") {
                        viewModel.logSlip(item.habit.id)
                        contextItem = null
                    }
                }
                SheetActionRow(Icons.Rounded.EditNote, "Add / Edit Day Note") {
                    noteDialogItem = item
                    contextItem = null
                }
                SheetActionRow(Icons.Rounded.BarChart, "View Habit Stats") {
                    onOpenHabitDetail(item.habit.id)
                    contextItem = null
                }
                SheetActionRow(Icons.Rounded.Edit, "Edit Habit") {
                    onEditHabit(item.habit.id)
                    contextItem = null
                }
                SheetActionRow(Icons.Rounded.Archive, "Archive Habit") {
                    viewModel.archiveHabit(item.habit.id)
                    contextItem = null
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    noteDialogItem?.let { item ->
        var noteText by remember(item) { mutableStateOf(item.log?.note.orEmpty()) }
        AlertDialog(
            onDismissRequest = { noteDialogItem = null },
            title = { Text("Note for ${item.habit.name}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Reflection or trigger note") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveDayNote(item.habit.id, noteText.trim())
                    noteDialogItem = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { noteDialogItem = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun WeekDateStrip(
    weekDates: List<LocalDate>,
    selectedDate: LocalDate,
    today: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevWeek) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous week")
        }
        weekDates.forEach { date ->
            val isSelected = date == selectedDate
            val isFuture = date.isAfter(today)
            Column(
                modifier = Modifier
                    .sizeIn(minWidth = 40.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                    )
                    .clickable(enabled = !isFuture) { onSelectDate(date) }
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .semantics {
                        contentDescription = "${date.dayOfWeek.name} ${date.dayOfMonth}"
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    DateFormatters.shortWeekday(date),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFuture) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        isFuture -> MaterialTheme.colorScheme.outline
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
        IconButton(onClick = onNextWeek, enabled = selectedDate.isBefore(today)) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Next week")
        }
    }
}

@Composable
private fun DailyMantraCard(
    mantra: Mantra?,
    onCycle: () -> Unit,
    onOpenHub: () -> Unit
) {
    MontraCard(
        modifier = Modifier.clickable(onClick = onOpenHub),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "TODAY'S MANTRA",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(
                onClick = onCycle,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Next mantra")
            }
        }
        Text(
            text = "“${mantra?.text ?: "Small promises, kept gently."}”",
            style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DailyProgressSummaryCard(
    completed: Int,
    total: Int,
    fraction: Float
) {
    val pct = (fraction * 100).toInt()
    MontraCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MontraSpacing.md)
        ) {
            MontraProgressRing(
                progress = fraction,
                percentageText = "$pct%",
                accessibilityLabel = "$completed of $total habits completed today, $pct percent"
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "$completed of $total scheduled done",
                    style = MaterialTheme.typography.titleMedium
                )
                val remaining = (total - completed).coerceAtLeast(0)
                Text(
                    if (total == 0) "No scheduled habits for this day"
                    else if (remaining == 0) "Every promise kept for today."
                    else "$remaining remaining today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HabitTodayRow(
    item: TodayHabitItem,
    isReordering: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onPrimaryTap: () -> Unit,
    onStep: (Int) -> Unit,
    onLongPress: () -> Unit
) {
    val habit = item.habit
    val status = item.log?.status
    val tint = MontraAccents.habitTint(habit.colorToken)
    val statusLabel = when (status) {
        CompletionStatus.DONE -> if (habit.polarity == HabitPolarity.QUIT) "Clean day" else "Completed"
        CompletionStatus.SKIPPED -> "Skipped"
        CompletionStatus.SLIP -> "Slipped"
        CompletionStatus.MISSED, null -> "Pending"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { if (!isReordering) onPrimaryTap() },
                onLongClick = onLongPress
            )
            .semantics {
                contentDescription = "${habit.name}, $statusLabel, ${item.currentStreak} day streak"
                if (isReordering) {
                    customActions = buildList {
                        if (canMoveUp) add(CustomAccessibilityAction("Move up") { onMoveUp(); true })
                        if (canMoveDown) add(CustomAccessibilityAction("Move down") { onMoveDown(); true })
                    }
                }
            },
        shape = RoundedCornerShape(MontraSpacing.cardCorner),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MontraSpacing.md, vertical = MontraSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MontraIcons.resolve(habit.iconKey),
                    contentDescription = null,
                    tint = tint
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = buildString {
                    append(statusLabel)
                    if (item.currentStreak > 0) append(" · ${item.currentStreak}d streak")
                    if (habit.goalType == GoalType.DURATION) {
                        val loggedMin = (item.log?.value ?: 0) / 60
                        val targetMin = (habit.targetValue / 60).coerceAtLeast(1)
                        append(" · $loggedMin/${targetMin}m")
                    } else if (habit.goalType == GoalType.COUNT) {
                        append(" · ${item.log?.value ?: 0}/${habit.targetValue} ${habit.unitLabel}")
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!item.linkedMantraText.isNullOrBlank()) {
                    Text(
                        text = "“${item.linkedMantraText}”",
                        style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isReordering) {
                Row {
                    IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up")
                    }
                    IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down")
                    }
                }
            } else {
                when (habit.goalType) {
                    GoalType.CHECK -> {
                        IconButton(
                            onClick = onPrimaryTap,
                            modifier = Modifier.size(48.dp)
                        ) {
                            val icon = when (status) {
                                CompletionStatus.DONE -> Icons.Rounded.CheckCircle
                                CompletionStatus.SKIPPED -> Icons.Rounded.RemoveCircleOutline
                                CompletionStatus.SLIP -> Icons.Rounded.Cancel
                                else -> Icons.Rounded.RadioButtonUnchecked
                            }
                            val iconTint = when (status) {
                                CompletionStatus.DONE -> MontraColors.DoneGreen
                                CompletionStatus.SKIPPED -> MontraColors.SkippedAmber
                                CompletionStatus.SLIP -> MontraColors.SlipRose
                                else -> MaterialTheme.colorScheme.outline
                            }
                            Icon(icon, contentDescription = statusLabel, tint = iconTint)
                        }
                    }
                    GoalType.DURATION -> {
                        IconButton(
                            onClick = onPrimaryTap,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (status == CompletionStatus.DONE) Icons.Rounded.CheckCircle else Icons.Rounded.PlayCircle,
                                contentDescription = "Start focus timer for ${habit.name}",
                                tint = if (status == CompletionStatus.DONE) MontraColors.DoneGreen else tint
                            )
                        }
                    }
                    GoalType.COUNT -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onStep(-1) }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease ${habit.name}")
                            }
                            IconButton(onClick = { onStep(+1) }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase ${habit.name}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
