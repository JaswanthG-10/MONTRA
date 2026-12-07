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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.*
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.icons.MontraLeafMark
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.*
import com.montra.app.core.ui.DateFormatters
import com.montra.app.core.ui.LocalStrings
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
    onOpenTasks: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenJourneys: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberMontraHaptics(state.hapticsEnabled)

    var contextItem by remember { mutableStateOf<TodayHabitItem?>(null) }
    var noteDialogItem by remember { mutableStateOf<TodayHabitItem?>(null) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showDateStrip by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    MontraBotanicalBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 640.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
            ) {
                // Botanical Header + Hero Sunrise Greeting Banner
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MontraSpacing.md, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MontraLeafMark(size = 28.dp)
                                Text(
                                    text = s.appName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { showDateStrip = !showDateStrip },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CalendarMonth,
                                        contentDescription = s.toggleWeekCalendar,
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                IconButton(
                                    onClick = { showSearchDialog = true },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Search,
                                        contentDescription = s.searchHabits,
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                IconButton(
                                    onClick = onOpenProfile,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Settings,
                                        contentDescription = s.profileAndSettings,
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }

                        // Personalized Hero Sunrise Banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(188.dp)
                        ) {
                            SunriseHeroArtwork(modifier = Modifier.fillMaxSize())

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(0.58f)
                                    .padding(start = MontraSpacing.md, top = 8.dp)
                                    .clickable(onClick = onOpenMantraHub)
                            ) {
                                val shownName = if (state.displayName == "Friend") s.defaultDisplayName else state.displayName
                                Text(
                                    text = "${DateFormatters.greetingForHour(strings = s)},\n$shownName!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MontraColors.InkPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = state.activeMantra?.text ?: s.tapSetMantra,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                    color = MontraColors.InkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Overlapping Progress Summary Card
                        val pct = (state.completionFraction * 100).toInt()
                        Box(
                            modifier = Modifier
                                .padding(horizontal = MontraSpacing.md)
                                .offset(y = (-24).dp)
                        ) {
                            MontraCard(
                                modifier = Modifier.clickable(onClick = onOpenStats)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(MontraSpacing.md)
                                ) {
                                    MontraProgressRing(
                                        progress = state.completionFraction,
                                        percentageText = "$pct%",
                                        accessibilityLabel = "${state.completedCount} / ${state.scheduledCount} ($pct%)"
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${state.completedCount} / ${state.scheduledCount}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (state.scheduledCount == 0) s.noScheduledHabitsToday
                                            else if (state.completedCount == state.scheduledCount) s.completedKeepGoing
                                            else s.completedRemainingFormat.format(state.scheduledCount - state.completedCount),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = s.openStatistics,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Expandable Week Date Strip (also visible whenever viewing past days)
                if (showDateStrip || state.selectedDate != state.today) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = MontraSpacing.md)) {
                            MontraCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)) {
                                WeekDateStrip(
                                    weekDates = state.weekDates,
                                    selectedDate = state.selectedDate,
                                    today = state.today,
                                    onSelectDate = viewModel::selectDate,
                                    onPrevWeek = { viewModel.shiftWeek(-1) },
                                    onNextWeek = { viewModel.shiftWeek(1) }
                                )
                            }
                        }
                    }
                }

                // Today's Habits Section Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MontraSpacing.md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.EventAvailable,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = DateFormatters.formatHeaderDate(state.selectedDate, state.today, s),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { showDateStrip = !showDateStrip }) {
                                Text(if (showDateStrip) s.hideWeek else s.seeAll)
                            }
                        }
                    }
                }

                // Habits grouped by time of day (or botanical empty state)
                val allItems = state.groupedHabits.values.flatten()
                val filteredItems = if (searchQuery.isBlank()) allItems else {
                    allItems.filter { it.habit.name.contains(searchQuery, ignoreCase = true) }
                }

                if (filteredItems.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = MontraSpacing.md)) {
                            MontraCard {
                                BotanicalEmptyState(
                                    title = s.calmStartTitle,
                                    subtitle = s.calmStartSubtitle,
                                    actionLabel = s.addHabitBtn,
                                    compact = true,
                                    onAction = onAddHabit
                                )
                            }
                        }
                    }
                } else {
                    state.groupedHabits.forEach { (group, groupHabits) ->
                        val visible = if (searchQuery.isBlank()) groupHabits else {
                            groupHabits.filter { it.habit.name.contains(searchQuery, ignoreCase = true) }
                        }
                        if (visible.isNotEmpty()) {
                            item(key = "group_${group.name}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = MontraSpacing.md),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.timeOfDayLabel(group.name),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (visible.size > 1) {
                                        TextButton(onClick = { viewModel.toggleReorderMode(group) }) {
                                            Text(if (state.reorderingGroup == group) s.done else s.reorder)
                                        }
                                    }
                                }
                            }

                            itemsIndexed(
                                items = visible,
                                key = { _, item -> "habit_${item.habit.id}" }
                            ) { index, item ->
                                Box(modifier = Modifier.padding(horizontal = MontraSpacing.md)) {
                                    HabitTodayRow(
                                        item = item,
                                        isReordering = state.reorderingGroup == group,
                                        canMoveUp = index > 0,
                                        canMoveDown = index < visible.lastIndex,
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

                // Quick Actions 4-Tile Grid (matches reference mockup)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MontraSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(s.quickActions, style = MaterialTheme.typography.titleMedium)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 10.dp)
                        ) {
                            QuickActionTile(
                                icon = Icons.Rounded.Add,
                                label = s.addTaskAction,
                                onClick = onOpenTasks,
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionTile(
                                icon = Icons.Rounded.PlayArrow,
                                label = s.focusAction,
                                onClick = { onLaunchTimerForHabit(-1L) },
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionTile(
                                icon = Icons.Rounded.BarChart,
                                label = s.viewStatsAction,
                                onClick = onOpenStats,
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionTile(
                                icon = Icons.Rounded.MoreHoriz,
                                label = s.moreAction,
                                onClick = { showMoreSheet = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Upcoming Tasks Preview Card
                if (state.upcomingTasks.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MontraSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.upcomingTasks, style = MaterialTheme.typography.titleMedium)
                                TextButton(onClick = onOpenTasks) { Text(s.allTasksLink) }
                            }
                            MontraCard {
                                state.upcomingTasks.forEachIndexed { idx, task ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 44.dp)
                                            .clickable { viewModel.toggleTaskDone(task.id) },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = task.isCompleted,
                                            onCheckedChange = { viewModel.toggleTaskDone(task.id) }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(task.title, style = MaterialTheme.typography.bodyLarge)
                                            task.dueLocalDate?.let {
                                                Text(
                                                    s.dueDateFormat.format(it.toString()),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    if (idx < state.upcomingTasks.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                                    }
                                }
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
    }

    if (showSearchDialog) {
        AlertDialog(
            onDismissRequest = { showSearchDialog = false },
            title = { Text(s.filterHabits) },
            text = {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text(s.searchTodayHabits) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = { showSearchDialog = false }) { Text(s.done) }
            },
            dismissButton = {
                TextButton(onClick = {
                    searchQuery = ""
                    showSearchDialog = false
                }) { Text(s.clear) }
            }
        )
    }

    if (showMoreSheet) {
        ModalBottomSheet(onDismissRequest = { showMoreSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MontraSpacing.md, vertical = MontraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(s.exploreMontra, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                SheetActionRow(Icons.Rounded.AddCircleOutline, s.addHabitOrPreset) {
                    showMoreSheet = false
                    onAddHabit()
                }
                SheetActionRow(Icons.Rounded.CheckBox, s.tasksAndHorizons) {
                    showMoreSheet = false
                    onOpenTasks()
                }
                SheetActionRow(Icons.Rounded.AutoAwesome, s.dailyMantraLibrary) {
                    showMoreSheet = false
                    onOpenMantraHub()
                }
                SheetActionRow(Icons.Rounded.Explore, s.thirtyDayJourneys) {
                    showMoreSheet = false
                    onOpenJourneys()
                }
                SheetActionRow(Icons.Rounded.Person, s.profileAndSettings) {
                    showMoreSheet = false
                    onOpenProfile()
                }
                Spacer(Modifier.height(16.dp))
            }
        }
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
                SheetActionRow(Icons.Rounded.CheckCircle, s.toggleDone) {
                    viewModel.toggleSimpleHabit(item)
                    contextItem = null
                }
                SheetActionRow(Icons.Rounded.SkipNext, s.skipTodayPreserve) {
                    viewModel.skipHabitForDay(item.habit.id)
                    contextItem = null
                }
                if (item.habit.polarity == HabitPolarity.QUIT) {
                    SheetActionRow(Icons.Rounded.RestartAlt, s.logSlip) {
                        viewModel.logSlip(item.habit.id)
                        contextItem = null
                    }
                }
                SheetActionRow(Icons.Rounded.EditNote, s.addEditDayNote) {
                    noteDialogItem = item
                    contextItem = null
                }
                SheetActionRow(Icons.Rounded.BarChart, s.viewHabitStats) {
                    onOpenHabitDetail(item.habit.id)
                    contextItem = null
                }
                SheetActionRow(Icons.Rounded.Edit, s.editHabit) {
                    onEditHabit(item.habit.id)
                    contextItem = null
                }
                SheetActionRow(Icons.Rounded.Archive, s.archiveHabit) {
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
            title = { Text(s.noteForHabitFormat.format(item.habit.name)) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(s.reflectionOrTriggerNote) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveDayNote(item.habit.id, noteText.trim())
                    noteDialogItem = null
                }) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { noteDialogItem = null }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(MontraSpacing.quickTileCorner)
    Surface(
        modifier = modifier
            .height(90.dp)
            .shadow(6.dp, shape, ambientColor = MontraColors.AmbientShadow, spotColor = MontraColors.AmbientShadow)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
    val s = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevWeek) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = s.previousWeek)
        }
        weekDates.forEach { date ->
            val isSelected = date == selectedDate
            val isFuture = date.isAfter(today)
            Column(
                modifier = Modifier
                    .sizeIn(minWidth = 38.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else Color.Transparent
                    )
                    .clickable(enabled = !isFuture) { onSelectDate(date) }
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .semantics {
                        contentDescription = "${date.dayOfWeek.name} ${date.dayOfMonth}"
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    DateFormatters.shortWeekday(date, s.language.toLocale()),
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        isFuture -> MaterialTheme.colorScheme.outline
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        isFuture -> MaterialTheme.colorScheme.outline
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
        IconButton(onClick = onNextWeek, enabled = selectedDate.isBefore(today)) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = s.nextWeek)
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
    val s = LocalStrings.current
    val habit = item.habit
    val status = item.log?.status
    val tint = MontraAccents.habitTint(habit.colorToken)
    val statusLabel = when (status) {
        CompletionStatus.DONE -> if (habit.polarity == HabitPolarity.QUIT) s.cleanDay else s.completed
        CompletionStatus.SKIPPED -> s.skipped
        CompletionStatus.SLIP -> s.slipped
        CompletionStatus.MISSED, null -> s.pending
    }

    val shape = RoundedCornerShape(MontraSpacing.cardCorner)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, ambientColor = MontraColors.AmbientShadow, spotColor = MontraColors.AmbientShadow)
            .clip(shape)
            .combinedClickable(
                onClick = { if (!isReordering) onPrimaryTap() },
                onLongClick = onLongPress
            )
            .semantics {
                contentDescription = "${habit.name}, $statusLabel"
                if (isReordering) {
                    customActions = buildList {
                        if (canMoveUp) add(CustomAccessibilityAction(s.moveUp) { onMoveUp(); true })
                        if (canMoveDown) add(CustomAccessibilityAction(s.moveDown) { onMoveDown(); true })
                    }
                }
            },
        shape = shape,
        color = MaterialTheme.colorScheme.surface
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
                    if (item.currentStreak > 0) append(" · ${s.streakDaysFormat.format(item.currentStreak)}")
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
                                CompletionStatus.DONE -> MontraColors.ForestPrimary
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
                                tint = if (status == CompletionStatus.DONE) MontraColors.ForestPrimary else tint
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
    icon: ImageVector,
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
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
