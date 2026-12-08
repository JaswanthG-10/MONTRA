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
import com.montra.app.core.designsystem.components.BotanicalEmptyState
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.components.MontraPillChip
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.*
import com.montra.app.core.ui.DateFormatters
import com.montra.app.core.ui.LocalStrings
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle

@Composable
fun PresetLibraryScreen(
    onBack: () -> Unit,
    onCreateCustom: () -> Unit,
    onCustomizePreset: (String) -> Unit,
    onPresetQuickAdded: () -> Unit,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    val activeHabitKeys by viewModel.activeHabitKeys.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(presets, selectedCategory, search) {
        presets.filter { p ->
            (selectedCategory == null || p.categorySlug == selectedCategory) &&
                (search.isBlank() || p.name.contains(search, ignoreCase = true))
        }
    }

    MontraBotanicalBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.addAHabitTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        s.addAHabitSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onBack) {
                    Text(s.done, style = MaterialTheme.typography.labelLarge)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = MontraSpacing.md, end = MontraSpacing.md, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
            ) {
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(s.searchPresetsPlaceholder) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )
                }
                item {
                    Button(
                        onClick = onCreateCustom,
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(s.createCustomHabit)
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            MontraPillChip(
                                label = s.all,
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null }
                            )
                        }
                        items(categories, key = { it.slug }) { cat ->
                            MontraPillChip(
                                label = s.categoryName(cat.slug, cat.name),
                                selected = selectedCategory == cat.slug,
                                onClick = { selectedCategory = cat.slug }
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        BotanicalEmptyState(
                            title = s.noMatchingPresetsTitle,
                            subtitle = s.noMatchingPresetsSubtitle,
                            actionLabel = s.createCustomShort,
                            onAction = onCreateCustom
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { preset ->
                        val tint = MontraAccents.habitTint(preset.colorToken)
                        MontraCard(modifier = Modifier.clickable { onCustomizePreset(preset.id) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(tint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = MontraIcons.resolve(preset.iconKey),
                                        contentDescription = null,
                                        tint = tint
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(preset.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${s.timeOfDayLabel(preset.timeOfDay.name)} · ${preset.notes}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                val isAlreadyAdded = (preset.name.trim().lowercase() to preset.timeOfDay) in activeHabitKeys
                                FilledTonalButton(
                                    onClick = { viewModel.quickAddPreset(preset, onPresetQuickAdded) },
                                    enabled = !isAlreadyAdded && !isSaving,
                                    shape = RoundedCornerShape(MontraSpacing.pillCorner)
                                ) {
                                    if (isAlreadyAdded) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(s.addedLabel)
                                    } else {
                                        Text("+ ${s.add}")
                                    }
                                }
                            }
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

    val s = LocalStrings.current
    val form by viewModel.editorForm.collectAsStateWithLifecycle()
    val mantras by viewModel.mantras.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }

    MontraBotanicalBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                    }
                    Text(
                        if (habitId == null || habitId <= 0L) s.newHabit else s.editHabit,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                Button(
                    onClick = { viewModel.saveEditorHabit(onSaved) },
                    enabled = form.name.isNotBlank() && !isSaving,
                    shape = RoundedCornerShape(MontraSpacing.pillCorner),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(s.save)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(MontraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
            ) {
                MontraCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MontraPillChip(
                            label = s.buildHabit,
                            selected = form.polarity == HabitPolarity.BUILD,
                            onClick = { viewModel.updateForm { it.copy(polarity = HabitPolarity.BUILD) } }
                        )
                        MontraPillChip(
                            label = s.quitHabit,
                            selected = form.polarity == HabitPolarity.QUIT,
                            onClick = { viewModel.updateForm { it.copy(polarity = HabitPolarity.QUIT) } }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = form.name,
                        onValueChange = { v -> viewModel.updateForm { it.copy(name = v.take(60)) } },
                        label = { Text(s.habitName) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )
                }

                MontraCard {
                    Text(s.iconAndColor, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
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
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                            ) {
                                Icon(
                                    opt.vector,
                                    contentDescription = opt.label,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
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
                }

                MontraCard {
                    Text(s.scheduleAndGoal, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimeOfDayGroup.entries.forEach { group ->
                            MontraPillChip(
                                label = s.timeOfDayLabel(group.name),
                                selected = form.timeOfDay == group,
                                onClick = { viewModel.updateForm { it.copy(timeOfDay = group) } }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            FrequencyType.EVERY_DAY to s.everyDay,
                            FrequencyType.SPECIFIC_WEEKDAYS to s.weekdays,
                            FrequencyType.X_TIMES_PER_WEEK to s.xPerWeek,
                            FrequencyType.MONTHLY to s.monthly,
                            FrequencyType.YEARLY to s.yearly
                        ).forEach { (freq, label) ->
                            MontraPillChip(
                                label = label,
                                selected = form.frequencyType == freq,
                                onClick = { viewModel.updateForm { it.copy(frequencyType = freq) } }
                            )
                        }
                    }

                    if (form.frequencyType == FrequencyType.SPECIFIC_WEEKDAYS) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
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
                                    label = { Text(day.getDisplayName(TextStyle.NARROW, s.language.toLocale())) }
                                )
                            }
                        }
                    } else if (form.frequencyType == FrequencyType.X_TIMES_PER_WEEK) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedIconButton(
                                onClick = { viewModel.updateForm { it.copy(timesPerWeek = (it.timesPerWeek - 1).coerceAtLeast(1)) } }
                            ) { Icon(Icons.Rounded.Remove, contentDescription = null) }
                            Text(s.timesPerWeekFormat.format(form.timesPerWeek), style = MaterialTheme.typography.titleMedium)
                            OutlinedIconButton(
                                onClick = { viewModel.updateForm { it.copy(timesPerWeek = (it.timesPerWeek + 1).coerceAtMost(7)) } }
                            ) { Icon(Icons.Rounded.Add, contentDescription = null) }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoalType.entries.forEach { gt ->
                            MontraPillChip(
                                label = when (gt) {
                                    GoalType.CHECK -> s.checkOff
                                    GoalType.DURATION -> s.duration
                                    GoalType.COUNT -> s.count
                                },
                                selected = form.goalType == gt,
                                onClick = { viewModel.updateForm { it.copy(goalType = gt) } }
                            )
                        }
                    }

                    if (form.goalType != GoalType.CHECK) {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = form.targetValue.toString(),
                                onValueChange = { raw ->
                                    val parsed = raw.filter { it.isDigit() }.toIntOrNull() ?: 1
                                    viewModel.updateForm { it.copy(targetValue = parsed.coerceIn(1, 600)) }
                                },
                                label = { Text(if (form.goalType == GoalType.DURATION) s.targetMinutes else s.targetCount) },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            if (form.goalType == GoalType.COUNT) {
                                OutlinedTextField(
                                    value = form.unitLabel,
                                    onValueChange = { u -> viewModel.updateForm { it.copy(unitLabel = u.take(20)) } },
                                    label = { Text(s.unit) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                        }
                    }
                }

                MontraCard {
                    Text(s.remindersMantraNotes, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        form.reminderMinutes.forEach { mins ->
                            InputChip(
                                selected = true,
                                onClick = { viewModel.updateForm { it.copy(reminderMinutes = it.reminderMinutes - mins) } },
                                label = { Text(DateFormatters.formatMinutesOfDay(mins, s)) },
                                trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = s.removeReminderDesc) }
                            )
                        }
                        AssistChip(
                            onClick = { showTimePicker = true },
                            label = { Text(s.addReminderChip) }
                        )
                    }
                    if (mantras.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(s.linkedMantra, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MontraPillChip(
                                label = s.none,
                                selected = form.linkedMantraId == null,
                                onClick = { viewModel.updateForm { it.copy(linkedMantraId = null) } }
                            )
                            mantras.take(8).forEach { m ->
                                MontraPillChip(
                                    label = s.moodLabel(m.moodTag),
                                    selected = form.linkedMantraId == m.id,
                                    onClick = { viewModel.updateForm { it.copy(linkedMantraId = m.id) } }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = form.notes,
                        onValueChange = { n -> viewModel.updateForm { it.copy(notes = n) } },
                        label = { Text(s.cueOrNotes) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        minLines = 2
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showTimePicker) {
        val state = rememberTimePickerState(initialHour = 8, initialMinute = 0)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(s.reminderTime) },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    val mins = state.hour * 60 + state.minute
                    viewModel.updateForm { it.copy(reminderMinutes = (it.reminderMinutes + mins).distinct()) }
                    showTimePicker = false
                }) { Text(s.add) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
fun HabitDetailScreen(
    habitId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val detailFlow = remember(habitId) { viewModel.observeHabitDetail(habitId) }
    val detail by detailFlow.collectAsStateWithLifecycle(HabitDetailUiState())

    MontraBotanicalBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                    }
                    Text(detail.habit?.name ?: s.habitLabel, style = MaterialTheme.typography.headlineSmall)
                }
                detail.habit?.let { h ->
                    Row {
                        IconButton(onClick = { onEdit(h.id) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = s.editHabit)
                        }
                        IconButton(onClick = { viewModel.deleteHabit(h.id, onBack) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = s.deleteHabitDesc)
                        }
                    }
                }
            }

            val habit = detail.habit
            val streak = detail.streakResult
            if (habit == null || streak == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@MontraBotanicalBackdrop
            }

            val logsByDate = remember(detail.logs) { detail.logs.associateBy { it.localDate } }
            val today = LocalDate.now()
            val last28Days = remember(today) { (27L downTo 0L).map { today.minusDays(it) } }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(MontraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
            ) {
                if (streak.hasFutureDatedLogs) {
                    MontraCard(containerColor = MontraColors.SkippedAmber.copy(alpha = 0.14f)) {
                        Text(s.futureDatedNotice, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                    StatTile(s.currentStreak, "${streak.currentStreak}d", Modifier.weight(1f))
                    StatTile(s.bestStreak, "${streak.bestStreak}d", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                    StatTile(s.completionRate, "${(streak.completionRate * 100).toInt()}%", Modifier.weight(1f))
                    StatTile(s.totalDone, "${streak.totalCompletions}", Modifier.weight(1f))
                }

                MontraCard {
                    Text(s.heatmapTitle, style = MaterialTheme.typography.titleMedium)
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
                                        CompletionStatus.DONE -> MontraColors.ForestPrimary
                                        CompletionStatus.SKIPPED -> MontraColors.SkippedAmber
                                        CompletionStatus.SLIP -> MontraColors.SlipRose
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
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
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    MontraCard(modifier = modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
