package com.montra.app.feature.mantras

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.components.MontraPillChip
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.Mantra
import com.montra.app.core.ui.LocalStrings

@Composable
fun MantraHubScreen(
    onBack: () -> Unit,
    viewModel: MantrasViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedFilterKey by remember { mutableStateOf("__ALL__") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var linkTargetMantra by remember { mutableStateOf<Mantra?>(null) }

    val filterKeys = remember(state.mantras) {
        listOf("__ALL__", "__CUSTOM__") + state.mantras.map { it.moodTag }.distinct()
    }
    val filtered = remember(state.mantras, selectedFilterKey) {
        when (selectedFilterKey) {
            "__ALL__" -> state.mantras
            "__CUSTOM__" -> state.mantras.filter { it.isCustom }
            else -> state.mantras.filter { it.moodTag == selectedFilterKey }
        }
    }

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
                    Column {
                        Text(s.mantrasTitle, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            s.mantrasSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { showCreateDialog = true }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = s.writeCustomMantraDesc)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = MontraSpacing.md, end = MontraSpacing.md, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
            ) {
                state.activeMantra?.let { active ->
                    item {
                        MontraCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                            Text(s.activeOnHome, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            Text("“${active.text}”", style = MaterialTheme.typography.titleLarge.copy(fontStyle = FontStyle.Italic))
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filterKeys) { key ->
                            val chipLabel = when (key) {
                                "__ALL__" -> s.all
                                "__CUSTOM__" -> s.myMantras
                                else -> s.moodLabel(key)
                            }
                            MontraPillChip(
                                label = chipLabel,
                                selected = selectedFilterKey == key,
                                onClick = { selectedFilterKey = key }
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
                                append(s.moodLabel(mantra.moodTag))
                                if (mantra.isCustom) append(" · ${s.personalTag}")
                                if (linkedName != null) append(" · ${s.linkedToFormat.format(linkedName)}")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = { viewModel.setActiveOnHome(mantra.id) },
                                shape = RoundedCornerShape(MontraSpacing.pillCorner)
                            ) {
                                Text(if (mantra.isActiveOnHome) s.activeChip else s.setActive, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { linkTargetMantra = mantra },
                                shape = RoundedCornerShape(MontraSpacing.pillCorner)
                            ) {
                                Text(s.linkHabit, maxLines = 1)
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { viewModel.toggleFavorite(mantra) }) {
                                Icon(
                                    if (mantra.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = s.favoriteMantraDesc
                                )
                            }
                            if (mantra.isCustom) {
                                IconButton(onClick = { viewModel.deleteCustom(mantra.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = s.deleteCustomMantraDesc)
                                }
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
            title = { Text(s.writeYourMantra) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.take(160) },
                        label = { Text(s.intentionOrMantraLabel) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mood,
                        onValueChange = { mood = it.take(24) },
                        label = { Text(s.moodTagLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = setActive, onCheckedChange = { setActive = it })
                        Text(s.showOnHomeScreen)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createCustomMantra(text, mood, setActive)
                        showCreateDialog = false
                    },
                    enabled = text.isNotBlank()
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text(s.cancel) }
            }
        )
    }

    linkTargetMantra?.let { mantra ->
        AlertDialog(
            onDismissRequest = { linkTargetMantra = null },
            title = { Text(s.linkHabit) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.habits.forEach { habit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.linkToHabit(mantra, habit.id)
                                    linkTargetMantra = null
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(habit.name, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { linkTargetMantra = null }) { Text(s.close) }
            }
        )
    }
}
