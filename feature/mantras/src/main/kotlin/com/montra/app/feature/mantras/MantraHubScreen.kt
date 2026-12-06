package com.montra.app.feature.mantras

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.Mantra

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MantraHubScreen(
    onBack: () -> Unit,
    viewModel: MantrasViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedMood by remember { mutableStateOf("All") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var linkTargetMantra by remember { mutableStateOf<Mantra?>(null) }

    val moods = remember(state.mantras) {
        listOf("All", "My Mantras") + state.mantras.map { it.moodTag }.distinct()
    }
    val filtered = remember(state.mantras, selectedMood) {
        when (selectedMood) {
            "All" -> state.mantras
            "My Mantras" -> state.mantras.filter { it.isCustom }
            else -> state.mantras.filter { it.moodTag == selectedMood }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Mantras") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Write custom mantra")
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
            state.activeMantra?.let { active ->
                item {
                    MontraCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                        Text("ACTIVE ON HOME", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text("“${active.text}”", style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic))
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(moods) { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { mantra ->
                val linkedName = state.habits.firstOrNull { it.id == mantra.linkedHabitId }?.name
                MontraCard {
                    Text(
                        "“${mantra.text}”",
                        style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        buildString {
                            append(mantra.moodTag)
                            if (mantra.isCustom) append(" · Personal")
                            if (linkedName != null) append(" · Linked to $linkedName")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(onClick = { viewModel.setActiveOnHome(mantra.id) }) {
                            Text(if (mantra.isActiveOnHome) "Active" else "Set Active")
                        }
                        OutlinedButton(onClick = { linkTargetMantra = mantra }) {
                            Text("Link Habit")
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { viewModel.toggleFavorite(mantra) }) {
                            Icon(
                                if (mantra.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite mantra"
                            )
                        }
                        if (mantra.isCustom) {
                            IconButton(onClick = { viewModel.deleteCustom(mantra.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom mantra")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var text by remember { mutableStateOf("") }
        var mood by remember { mutableStateOf("Calm") }
        var setActive by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Write Your Mantra") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.take(160) },
                        label = { Text("Intention or mantra") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mood,
                        onValueChange = { mood = it.take(24) },
                        label = { Text("Tag (e.g. Calm, Focus)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = setActive, onCheckedChange = { setActive = it })
                        Text("Show on Home screen")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.createCustomMantra(text, mood, setActive)
                        showCreateDialog = false
                    },
                    enabled = text.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }

    linkTargetMantra?.let { mantra ->
        AlertDialog(
            onDismissRequest = { linkTargetMantra = null },
            title = { Text("Link Mantra to Habit") },
            text = {
                Column {
                    TextButton(onClick = {
                        viewModel.linkToHabit(mantra, null)
                        linkTargetMantra = null
                    }) { Text("No linked habit") }
                    state.habits.forEach { habit ->
                        TextButton(onClick = {
                            viewModel.linkToHabit(mantra, habit.id)
                            linkTargetMantra = null
                        }) { Text(habit.name) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { linkTargetMantra = null }) { Text("Close") }
            }
        )
    }
}
