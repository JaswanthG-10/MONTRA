package com.montra.app.feature.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.*
import com.montra.app.core.ui.DateFormatters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetLibraryScreen(
    onBack: () -> Unit,
    onCreateCustom: () -> Unit,
    onCustomizePreset: (String) -> Unit,
    onPresetQuickAdded: () -> Unit,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(presets, selectedCategory, search) {
        presets.filter { p ->
            (selectedCategory == null || p.categorySlug == selectedCategory) &&
                (search.isBlank() || p.name.contains(search, ignoreCase = true))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add a Habit") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(MontraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search presets...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true
                )
            }
            item {
                Button(
                    onClick = onCreateCustom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = MontraSpacing.minTouchTarget)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Create Custom Habit")
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All") }
                        )
                    }
                    items(categories, key = { it.slug }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.slug,
                            onClick = { selectedCategory = cat.slug },
                            label = { Text(cat.name) }
                        )
                    }
                }
            }
            items(filtered, key = { it.id }) { preset ->
                MontraCard(modifier = Modifier.clickable { onCustomizePreset(preset.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                    ) {
                        Icon(
                            imageVector = MontraIcons.resolve(preset.iconKey),
                            contentDescription = null,
                            tint = MontraAccents.habitTint(preset.colorToken)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(preset.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${preset.timeOfDay.name.lowercase().replaceFirstChar { it.uppercase() }} · ${preset.notes}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        FilledTonalButton(
                            onClick = { viewModel.quickAddPreset(preset, onPresetQuickAdded) }
                        ) {
                            Text("+ Add")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditorScreen(
    habitId: Long?,
    presetId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    LaunchedEffect(habitId, presetId) {
        viewModel.initEditor(habitId, presetId)
    }

    val form by viewModel.editorForm.collectAsStateWithLifecycle()
    val mantras by viewModel.mantras.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (habitId == null || habitId <= 0L) "New Habit" else "Edit Habit") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.saveEditorHabit(onSaved) },
                        enabled = form.name.isNotBlank()
                    ) {
                        Text("Save")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(MontraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = form.polarity == HabitPolarity.BUILD,
                    onClick = { viewModel.updateForm { it.copy(polarity = HabitPolarity.BUILD) } },
                    label = { Text("Build good habit") }
                )
                FilterChip(
                    selected = form.polarity == HabitPolarity.QUIT,
                    onClick = { viewModel.updateForm { it.copy(polarity = HabitPolarity.QUIT) } },
                    label = { Text("Quit bad habit") }
                )
            }

            OutlinedTextField(
                value = form.name,
                onValueChange = { v -> viewModel.updateForm { it.copy(name = v.take(60)) } },
                label = { Text("Habit name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Icon", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MontraIcons.options.forEach { opt ->
                    val selected = opt.key == form.iconKey
                    IconButton(
                        onClick = { viewModel.updateForm { it.copy(iconKey = opt.key) } },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        Icon(opt.vector, contentDescription = opt.label)
                    }
                }
            }

            Text("Color", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("eucalyptus", "terracotta", "amber_sand", "indigo_mist", "sage_teal", "slate_blue").forEach { token ->
                    val selected = form.colorToken == token
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MontraAccents.habitTint(token))
                            .clickable { viewModel.updateForm { it.copy(colorToken = token) } }
                            .semantics { contentDescription = "$token color${if (selected) " selected" else ""}" },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }

            Text("Time of day", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TimeOfDayGroup.entries.forEach { group ->
                    FilterChip(
                        selected = form.timeOfDay == group,
                        onClick = { viewModel.updateForm { it.copy(timeOfDay = group) } },
                        label = { Text(group.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            Text("Repeat schedule", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    FrequencyType.EVERY_DAY to "Every day",
                    FrequencyType.SPECIFIC_WEEKDAYS to "Weekdays",
                    FrequencyType.X_TIMES_PER_WEEK to "X / week",
                    FrequencyType.MONTHLY to "Monthly",
                    FrequencyType.YEARLY to "Yearly"
                ).forEach { (freq, label) ->
                    FilterChip(
                        selected = form.frequencyType == freq,
                        onClick = { viewModel.updateForm { it.copy(frequencyType = freq) } },
                        label = { Text(label) }
                    )
                }
            }

            if (form.frequencyType == FrequencyType.SPECIFIC_WEEKDAYS) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DayOfWeek.entries.forEach { day ->
                        val active = day in form.weekdays
                        FilterChip(
                            selected = active,
                            onClick = {
                                viewModel.updateForm {
                                    val next = if (active && it.weekdays.size > 1) it.weekdays - day else it.weekdays + day
                                    it.copy(weekdays = next)
                                }
                            },
                            label = { Text(day.getDisplayName(TextStyle.NARROW, Locale.getDefault())) }
                        )
                    }
                }
            } else if (form.frequencyType == FrequencyType.X_TIMES_PER_WEEK) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedIconButton(
                        onClick = { viewModel.updateForm { it.copy(timesPerWeek = (it.timesPerWeek - 1).coerceAtLeast(1)) } }
                    ) { Icon(Icons.Rounded.Remove, contentDescription = "Decrease weekly target") }
                    Text("${form.timesPerWeek} times per week", style = MaterialTheme.typography.titleMedium)
                    OutlinedIconButton(
                        onClick = { viewModel.updateForm { it.copy(timesPerWeek = (it.timesPerWeek + 1).coerceAtMost(7)) } }
                    ) { Icon(Icons.Rounded.Add, contentDescription = "Increase weekly target") }
                }
            }

            Text("Goal type", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoalType.entries.forEach { gt ->
                    FilterChip(
                        selected = form.goalType == gt,
                        onClick = { viewModel.updateForm { it.copy(goalType = gt) } },
                        label = {
                            Text(
                                when (gt) {
                                    GoalType.CHECK -> "Check-off"
                                    GoalType.DURATION -> "Duration"
                                    GoalType.COUNT -> "Count"
                                }
                            )
                        }
                    )
                }
            }

            if (form.goalType != GoalType.CHECK) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = form.targetValue.toString(),
                        onValueChange = { raw ->
                            val parsed = raw.filter { it.isDigit() }.toIntOrNull() ?: 1
                            viewModel.updateForm { it.copy(targetValue = parsed.coerceIn(1, 600)) }
                        },
                        label = { Text(if (form.goalType == GoalType.DURATION) "Target minutes" else "Target count") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    if (form.goalType == GoalType.COUNT) {
                        OutlinedTextField(
                            value = form.unitLabel,
                            onValueChange = { u -> viewModel.updateForm { it.copy(unitLabel = u.take(20)) } },
                            label = { Text("Unit") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
            }

            Text("Reminders", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                form.reminderMinutes.forEach { mins ->
                    InputChip(
                        selected = true,
                        onClick = { viewModel.updateForm { it.copy(reminderMinutes = it.reminderMinutes - mins) } },
                        label = { Text(DateFormatters.formatMinutesOfDay(mins)) },
                        trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = "Remove reminder") }
                    )
                }
                AssistChip(
                    onClick = { showTimePicker = true },
                    label = { Text("+ Add reminder") }
                )
            }

            if (mantras.isNotEmpty()) {
                Text("Linked Mantra (optional)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = form.linkedMantraId == null,
                        onClick = { viewModel.updateForm { it.copy(linkedMantraId = null) } },
                        label = { Text("None") }
                    )
                    mantras.take(8).forEach { m ->
                        FilterChip(
                            selected = form.linkedMantraId == m.id,
                            onClick = { viewModel.updateForm { it.copy(linkedMantraId = m.id) } },
                            label = { Text(m.moodTag) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = form.notes,
                onValueChange = { n -> viewModel.updateForm { it.copy(notes = n) } },
                label = { Text("Cue or notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showTimePicker) {
        val state = rememberTimePickerState(initialHour = 8, initialMinute = 0)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Reminder Time") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    val mins = state.hour * 60 + state.minute
                    viewModel.updateForm { it.copy(reminderMinutes = (it.reminderMinutes + mins).distinct()) }
                    showTimePicker = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    habitId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val detailFlow = remember(habitId) { viewModel.observeHabitDetail(habitId) }
    val detail by detailFlow.collectAsStateWithLifecycle(HabitDetailUiState())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail.habit?.name ?: "Habit") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    detail.habit?.let { h ->
                        IconButton(onClick = { onEdit(h.id) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit habit")
                        }
                        IconButton(onClick = { viewModel.deleteHabit(h.id, onBack) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete habit")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        val habit = detail.habit
        val streak = detail.streakResult
        if (habit == null || streak == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val logsByDate = remember(detail.logs) { detail.logs.associateBy { it.localDate } }
        val today = LocalDate.now()
        val last28Days = remember(today) { (27L downTo 0L).map { today.minusDays(it) } }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(MontraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
        ) {
            if (streak.hasFutureDatedLogs) {
                MontraCard(containerColor = MontraColors.SkippedAmber.copy(alpha = 0.14f)) {
                    Text(
                        "Device clock notice: future-dated check-ins are paused until your device date catches up.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                StatTile("Current Streak", "${streak.currentStreak}d", Modifier.weight(1f))
                StatTile("Best Streak", "${streak.bestStreak}d", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                StatTile("Completion Rate", "${(streak.completionRate * 100).toInt()}%", Modifier.weight(1f))
                StatTile("Total Done", "${streak.totalCompletions}", Modifier.weight(1f))
            }

            MontraCard {
                Text("28-Day Calendar Heatmap (tap day to back-fill)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    last28Days.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            week.forEach { d ->
                                val status = logsByDate[d]?.status
                                val bg = when (status) {
                                    CompletionStatus.DONE -> MontraColors.DoneGreen
                                    CompletionStatus.SKIPPED -> MontraColors.SkippedAmber
                                    CompletionStatus.SLIP -> MontraColors.SlipRose
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .clickable { viewModel.togglePastDayLog(habit, d, status) }
                                        .semantics {
                                            contentDescription = "$d: ${status?.name ?: "not logged"}"
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        d.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (status == CompletionStatus.DONE) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    MontraCard(modifier = modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
