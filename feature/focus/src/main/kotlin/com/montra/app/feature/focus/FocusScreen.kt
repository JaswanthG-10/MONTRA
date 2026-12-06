package com.montra.app.feature.focus

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.designsystem.theme.TabularTimerStyle
import com.montra.app.core.domain.model.FocusMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(
    initialHabitId: Long? = null,
    onOpenPaywall: (String) -> Unit,
    viewModel: FocusViewModel = hiltViewModel()
) {
    LaunchedEffect(initialHabitId) {
        viewModel.selectInitialHabit(initialHabitId)
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mins = state.displaySeconds / 60
    val secs = state.displaySeconds % 60
    val formatted = "%02d:%02d".format(mins, secs)

    Scaffold(
        topBar = { TopAppBar(title = { Text("Focus & Sound") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(MontraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.mode == FocusMode.COUNTDOWN,
                    onClick = { viewModel.setMode(FocusMode.COUNTDOWN) },
                    label = { Text("Countdown") }
                )
                FilterChip(
                    selected = state.mode == FocusMode.STOPWATCH,
                    onClick = { viewModel.setMode(FocusMode.STOPWATCH) },
                    label = { Text("Stopwatch") }
                )
            }

            if (state.habits.isNotEmpty()) {
                Text("Link to habit (auto-logs minutes)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.linkedHabitId == null,
                        onClick = { viewModel.linkHabit(null) },
                        label = { Text("Unlinked") }
                    )
                    state.habits.forEach { h ->
                        FilterChip(
                            selected = state.linkedHabitId == h.id,
                            onClick = { viewModel.linkHabit(h.id) },
                            label = { Text(h.name) }
                        )
                    }
                }
            }

            MontraCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = MontraSpacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatted,
                        style = TabularTimerStyle,
                        modifier = Modifier.semantics { contentDescription = "$mins minutes $secs seconds" }
                    )
                    Spacer(Modifier.height(12.dp))
                    if (state.mode == FocusMode.COUNTDOWN && !state.isRunning) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 15, 25, 45).forEach { m ->
                                AssistChip(
                                    onClick = { viewModel.setPresetMinutes(m) },
                                    label = { Text("${m}m") }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = viewModel::stopAndSave,
                            enabled = state.elapsedSeconds > 0 || state.isRunning,
                            modifier = Modifier.heightIn(min = MontraSpacing.minTouchTarget)
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Finish & Log")
                        }
                        Button(
                            onClick = viewModel::toggleStartPause,
                            modifier = Modifier.heightIn(min = MontraSpacing.minTouchTarget)
                        ) {
                            Icon(
                                if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.isRunning) "Pause" else "Start")
                        }
                    }
                }
            }

            state.lastLoggedBanner?.let { msg ->
                MontraCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                    Text(msg, style = MaterialTheme.typography.bodyMedium)
                }
            }

            MontraCard {
                Text("Ambient Soundscape (offline royalty-free)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AmbientSound.entries.forEach { sound ->
                        val locked = sound.isPremium && !state.isPremium
                        FilterChip(
                            selected = state.selectedSound == sound,
                            onClick = {
                                if (locked) onOpenPaywall("ambient_${sound.name}")
                                else viewModel.selectAmbientSound(sound)
                            },
                            label = { Text(if (locked) "${sound.label} (Pro)" else sound.label) }
                        )
                    }
                }
                if (state.selectedSound != AmbientSound.NONE) {
                    Spacer(Modifier.height(8.dp))
                    Text("Volume ${(state.soundVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = state.soundVolume,
                        onValueChange = viewModel::setSoundVolume
                    )
                }
            }
        }
    }
}
