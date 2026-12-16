package com.montra.app.feature.today

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.*
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.designsystem.theme.MontraTextStyles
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
    val listState = rememberLazyListState()

    val heroParallaxAlpha by remember {
        derivedStateOf {
            when {
                listState.firstVisibleItemIndex > 0 -> 0f
                else -> (1f - listState.firstVisibleItemScrollOffset / 320f).coerceIn(0f, 1f)
            }
        }
    }
    val showPinnedDivider by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 24
        }
    }

    var currentHour by remember { mutableIntStateOf(LocalTime.now().hour) }
    LaunchedEffect(Unit) {
        while (true) {
            currentHour = LocalTime.now().hour
            delay(60_000L)
        }
    }

    var contextItem by remember { mutableStateOf<TodayHabitItem?>(null) }
    var noteDialogItem by remember { mutableStateOf<TodayHabitItem?>(null) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showDateStrip by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    MontraBotanicalBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 640.dp

            Column(modifier = Modifier.fillMaxSize()) {
                // Pinned compact Top Bar with 48dp touch targets & crisp icon spacing
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (showPinnedDivider) MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                            else Color.Transparent
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MontraSpacing.md, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MontraBrandLogo(
                                variant = MontraLogoVariant.CompactLeaf,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = s.appName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { showDateStrip = !showDateStrip },
                                modifier = Modifier.size(MontraSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = s.toggleWeekCalendar,
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            IconButton(
                                onClick = { showSearchDialog = true },
                                modifier = Modifier.size(MontraSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = s.searchHabits,
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.size(MontraSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    Icons.Rounded.Settings,
                                    contentDescription = s.profileAndSettings,
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                    if (showPinnedDivider) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }

                // Scrollable Home Content (Hero collapses smoothly as user scrolls habits)
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = MontraSpacing.listBottomClearance),
                    verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                ) {
                    // Collapsible Sunrise Hero + Progress Card (tight vertical rhythm without dead space)
                    item(key = "hero_progress") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas
                            val scrimColor = MaterialTheme.colorScheme.background
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 152.dp)
                                    .graphicsLayer {
                                        alpha = heroParallaxAlpha
                                        translationY = if (listState.firstVisibleItemIndex == 0) {
                                            listState.firstVisibleItemScrollOffset * 0.25f
                                        } else 0f
                                    }
                            ) {
                                SunriseHeroArtwork(modifier = Modifier.matchParentSize())

                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    scrimColor.copy(alpha = if (isLight) 0.90f else 0.85f),
                                                    scrimColor.copy(alpha = if (isLight) 0.72f else 0.65f),
                                                    scrimColor.copy(alpha = 0.08f)
                                                )
                                            )
                                        )
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth(0.66f)
                                        .padding(
                                            start = MontraSpacing.md,
                                            top = 6.dp,
                                            bottom = 22.dp,
                                            end = 8.dp
                                        )
                                        .clickable(onClick = onOpenMantraHub)
                                ) {
                                    val shownName = state.displayName
                                        .trim()
                                        .takeIf { it.isNotEmpty() && it != "Friend" }
                                        ?: s.defaultDisplayName
                                    Text(
                                        text = "${DateFormatters.greetingForHour(hour = currentHour, strings = s)},\n$shownName!",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = state.activeMantra?.text ?: s.tapSetMantra,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Daily Progress Card directly anchored cleanly without dead gap below
                            val pct = (state.completionFraction * 100).toInt()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MontraSpacing.md)
                            ) {
                                MontraCard(
                                    modifier = Modifier.clickable(onClick = onOpenStats),
                                    contentPadding = PaddingValues(horizontal = MontraSpacing.md, vertical = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(MontraSpacing.md)
                                    ) {
                                        MontraProgressRing(
                                            progress = state.completionFraction,
                                            percentageText = "$pct%",
                                            accessibilityLabel = "${state.completedCount} / ${state.scheduledCount} ($pct%)",
                                            size = 66.dp,
                                            strokeWidth = 7.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${state.completedCount} / ${state.scheduledCount}",
                                                style = MontraTextStyles.progressHeroMetric,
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

                    // Expandable Week Date Strip
                    if (showDateStrip || state.selectedDate != state.today) {
                        item(key = "week_strip") {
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

                    // Today · Dec 7 Primary Editorial Section Heading
                    item(key = "today_heading") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = MontraSpacing.md,
                                    end = MontraSpacing.md,
                                    top = 4.dp
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.EventAvailable,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = DateFormatters.formatHeaderDate(state.selectedDate, state.today, s),
                                    style = MontraTextStyles.todaySectionHeading,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            TextButton(
                                onClick = { showDateStrip = !showDateStrip },
                                modifier = Modifier.defaultMinSize(minHeight = MontraSpacing.minTouchTarget)
                            ) {
                                Text(
                                    text = if (showDateStrip) s.hideWeek else s.seeAll,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Habits grouped by time of day
                    val allItems = state.groupedHabits.values.flatten()
                    val filteredItems = if (searchQuery.isBlank()) allItems else {
                        allItems.filter { it.habit.name.contains(searchQuery, ignoreCase = true) }
                    }

                    if (filteredItems.isEmpty()) {
                        item(key = "empty_habits") {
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
                                            .padding(horizontal = MontraSpacing.md, vertical = 2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = s.timeOfDayLabel(group.name),
                                            style = MontraTextStyles.sectionTimeLabel,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                        )
                                        if (visible.size > 1) {
                                            TextButton(
                                                onClick = { viewModel.toggleReorderMode(group) },
                                                modifier = Modifier.defaultMinSize(minHeight = 36.dp)
                                            ) {
                                                Text(
                                                    text = if (state.reorderingGroup == group) s.done else s.reorder,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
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
                                                    GoalType.DURATION -> {
                                                        haptics.performCheckOff()
                                                        onLaunchTimerForHabit(item.habit.id)
                                                    }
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

                    // Quick Actions 3-Column Icon-Tile Grid (Add Habit · Focus · Add Task)
                    item(key = "quick_actions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MontraSpacing.md, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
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
                                    Text(
                                        text = s.quickActions,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                TextButton(
                                    onClick = { showMoreSheet = true },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.defaultMinSize(minHeight = 36.dp)
                                ) {
                                    Text(
                                        text = s.moreAction,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 12.dp)
                            ) {
                                QuickActionTile(
                                    icon = Icons.Rounded.CheckCircle,
                                    label = s.addHabitShortAction,
                                    iconBackground = MontraColors.SageWash,
                                    iconTint = MontraColors.ForestPrimary,
                                    onClick = {
                                        haptics.performCheckOff()
                                        onAddHabit()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickActionTile(
                                    icon = Icons.Rounded.Timer,
                                    label = s.focusAction,
                                    iconBackground = MontraColors.WashLavender,
                                    iconTint = MontraColors.LavenderAccent,
                                    onClick = {
                                        haptics.performCheckOff()
                                        onLaunchTimerForHabit(-1L)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickActionTile(
                                    icon = Icons.Rounded.Checklist,
                                    label = s.addTaskAction,
                                    iconBackground = MontraColors.SoftMintCompleted,
                                    iconTint = MontraColors.DoneGreen,
                                    onClick = {
                                        haptics.performCheckOff()
                                        onOpenTasks()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Upcoming Tasks Preview Card
                    if (state.upcomingTasks.isNotEmpty()) {
                        item(key = "upcoming_tasks") {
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
                                    TextButton(onClick = onOpenTasks) {
                                        Text(s.allTasksLink, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                MontraCard {
                                    state.upcomingTasks.forEachIndexed { idx, task ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = MontraSpacing.minTouchTarget)
                                                .clickable {
                                                    haptics.performCheckOff()
                                                    viewModel.toggleTaskDone(task.id)
                                                },
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = task.isCompleted,
                                                onCheckedChange = {
                                                    haptics.performCheckOff()
                                                    viewModel.toggleTaskDone(task.id)
                                                }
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
                    haptics.performCheckOff()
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
    iconBackground: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "quick_action_press_scale"
    )
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 96.dp)
            .shadow(
                elevation = if (pressed) 1.dp else 3.dp,
                shape = shape,
                ambientColor = MontraColors.AmbientShadow,
                spotColor = MontraColors.AmbientShadow
            )
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        shape = shape,
        border = BorderStroke(
            width = 1.dp,
            color = if (pressed) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isLight) iconBackground
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isLight) iconTint else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp
                ),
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
        IconButton(
            onClick = onPrevWeek,
            modifier = Modifier.size(MontraSpacing.minTouchTarget)
        ) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = s.previousWeek)
        }
        weekDates.forEach { date ->
            val isSelected = date == selectedDate
            val isFuture = date.isAfter(today)
            Column(
                modifier = Modifier
                    .sizeIn(minWidth = 38.dp, minHeight = MontraSpacing.minTouchTarget)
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    DateFormatters.shortWeekday(date, s.language.toLocale()),
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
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
        IconButton(
            onClick = onNextWeek,
            enabled = selectedDate.isBefore(today),
            modifier = Modifier.size(MontraSpacing.minTouchTarget)
        ) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = s.nextWeek)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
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
    val isDone = status == CompletionStatus.DONE
    val iconPalette = MontraAccents.habitIconPalette(habit.iconKey, habit.colorToken)
    val statusLabel = when (status) {
        CompletionStatus.DONE -> if (habit.polarity == HabitPolarity.QUIT) s.cleanDay else s.completed
        CompletionStatus.SKIPPED -> s.skipped
        CompletionStatus.SLIP -> s.slipped
        CompletionStatus.MISSED, null -> s.pending
    }

    val cardAlpha by animateFloatAsState(
        targetValue = if (isDone) 0.72f else 1f,
        animationSpec = tween(durationMillis = 250),
        label = "habit_card_alpha"
    )
    val checkScale = remember { Animatable(1f) }
    var wasDone by remember(habit.id) { mutableStateOf(isDone) }
    LaunchedEffect(isDone) {
        if (isDone && !wasDone) {
            checkScale.snapTo(0.76f)
            checkScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        wasDone = isDone
    }

    val shape = RoundedCornerShape(MontraSpacing.cardCorner)
    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas
    val cardBg = if (isDone && isLight) {
        MontraColors.SoftMintCompleted.copy(alpha = 0.55f)
    } else if (isDone) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
            .clip(shape)
            .combinedClickable(
                onClick = { if (!isReordering) onPrimaryTap() },
                onLongClick = onLongPress
            )
            .semantics {
                val streakDesc = if (item.currentStreak > 0) ", ${s.formatStreakFriendly(item.currentStreak)}" else ""
                contentDescription = "${habit.name}, $statusLabel$streakDesc"
                if (isReordering) {
                    customActions = buildList {
                        if (canMoveUp) add(CustomAccessibilityAction(s.moveUp) { onMoveUp(); true })
                        if (canMoveDown) add(CustomAccessibilityAction(s.moveDown) { onMoveDown(); true })
                    }
                }
            },
        shape = shape,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        color = cardBg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MontraSpacing.md, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconPalette.containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MontraIcons.resolve(habit.iconKey),
                    contentDescription = null,
                    tint = iconPalette.iconColor
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Separate status + friendly flame streak + optional duration/count progress
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isDone) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isDone) MontraColors.DoneGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    if (item.currentStreak > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = MontraColors.StreakFlame,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = s.formatStreakFriendly(item.currentStreak),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (habit.goalType == GoalType.DURATION) {
                        val loggedMin = (item.log?.value ?: 0) / 60
                        val targetMin = (habit.targetValue / 60).coerceAtLeast(1)
                        Text(
                            text = "$loggedMin/${targetMin}m",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    } else if (habit.goalType == GoalType.COUNT) {
                        Text(
                            text = "${item.log?.value ?: 0}/${habit.targetValue} ${habit.unitLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    val firstReminder = habit.reminders.firstOrNull { it.isEnabled }
                    if (firstReminder != null) {
                        Text(
                            text = DateFormatters.formatMinutesOfDay(firstReminder.timeMinutes, s),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    } else {
                        Text(
                            text = s.timeOfDayLabel(habit.timeOfDay.name),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
                if (!item.linkedMantraText.isNullOrBlank()) {
                    Text(
                        text = "“${item.linkedMantraText}”",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isReordering) {
                Row {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = canMoveUp,
                        modifier = Modifier.size(MontraSpacing.minTouchTarget)
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = s.moveUp)
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = canMoveDown,
                        modifier = Modifier.size(MontraSpacing.minTouchTarget)
                    ) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = s.moveDown)
                    }
                }
            } else {
                when (habit.goalType) {
                    GoalType.CHECK -> {
                        IconButton(
                            onClick = onPrimaryTap,
                            modifier = Modifier
                                .size(MontraSpacing.minTouchTarget)
                                .scale(checkScale.value)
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
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = "$statusLabel ${habit.name}",
                                tint = iconTint,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    GoalType.DURATION -> {
                        IconButton(
                            onClick = onPrimaryTap,
                            modifier = Modifier
                                .size(MontraSpacing.minTouchTarget)
                                .scale(checkScale.value)
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.PlayCircle,
                                contentDescription = "${s.startFocusSession}: ${habit.name}",
                                tint = if (isDone) MontraColors.ForestPrimary else iconPalette.iconColor,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    GoalType.COUNT -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onStep(-1) },
                                modifier = Modifier.size(MontraSpacing.minTouchTarget)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "${s.moveDown}: ${habit.name}")
                            }
                            IconButton(
                                onClick = { onStep(+1) },
                                modifier = Modifier.size(MontraSpacing.minTouchTarget)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "${s.add}: ${habit.name}")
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
            .heightIn(min = MontraSpacing.minTouchTarget)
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
