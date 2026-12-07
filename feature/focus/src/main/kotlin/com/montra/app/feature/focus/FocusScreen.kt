package com.montra.app.feature.focus

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.*
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.designsystem.theme.TabularTimerStyle
import com.montra.app.core.domain.model.FocusMode
import com.montra.app.core.ui.LocalStrings

private enum class FocusSectionTab {
    FOCUS, SOUNDS, AMBIENT
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FocusScreen(
    initialHabitId: Long? = null,
    viewModel: FocusViewModel = hiltViewModel()
) {
    LaunchedEffect(initialHabitId) {
        viewModel.selectInitialHabit(initialHabitId)
    }

    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val shownSeconds = state.displaySeconds
    val mins = shownSeconds / 60
    val secs = shownSeconds % 60
    val formatted = "%02d:%02d".format(mins, secs)
    var activeTab by remember { mutableStateOf(FocusSectionTab.FOCUS) }

    MontraBotanicalBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = MontraSpacing.md, end = MontraSpacing.md, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.focusTitle, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        s.focusSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        val nextMode = if (state.mode == FocusMode.COUNTDOWN) FocusMode.STOPWATCH else FocusMode.COUNTDOWN
                        viewModel.setMode(nextMode)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = s.switchTimerModeDesc)
                }
            }

            // Mindful Living Scenic Artwork Banner
            val bannerShape = RoundedCornerShape(MontraSpacing.bannerCorner)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .shadow(8.dp, bannerShape, ambientColor = MontraColors.AmbientShadow, spotColor = MontraColors.AmbientShadow)
                    .clip(bannerShape)
                    .clickable { viewModel.toggleStartPause() }
            ) {
                MindfulLakeArtwork(modifier = Modifier.fillMaxSize())
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MontraSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.Top)
                            .padding(top = 4.dp)
                    ) {
                        Text(
                            s.mindfulLiving,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MontraColors.InkPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (state.mode == FocusMode.COUNTDOWN) s.calmerFocusedYou else s.openStopwatchSession,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF2F453B)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC1E2C26)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (state.isRunning) s.pause else s.start,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Focus / Sounds / Ambient Segmented Pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FocusSectionTab.entries.forEach { tab ->
                    val label = when (tab) {
                        FocusSectionTab.FOCUS -> s.tabFocus
                        FocusSectionTab.SOUNDS -> s.tabSounds
                        FocusSectionTab.AMBIENT -> s.tabAmbient
                    }
                    MontraPillChip(
                        label = label,
                        selected = activeTab == tab,
                        onClick = { activeTab = tab }
                    )
                }
            }

            if (activeTab == FocusSectionTab.FOCUS || activeTab == FocusSectionTab.AMBIENT) {
                MontraCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = viewModel::stopAndSave,
                                    enabled = state.elapsedSeconds > 0 || state.isRunning
                                ) {
                                    Icon(Icons.Rounded.Stop, contentDescription = s.finishAndLogDesc)
                                }
                                Text(
                                    text = formatted,
                                    style = TabularTimerStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.semantics { contentDescription = "$mins:$secs" }
                                )
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .clickable(onClick = viewModel::toggleStartPause),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (state.isRunning) s.pause else s.start,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        if (state.mode == FocusMode.COUNTDOWN && !state.isRunning) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                listOf(10, 15, 25, 45).forEach { m ->
                                    MontraPillChip(
                                        label = "${m}m",
                                        selected = state.targetSeconds == m * 60,
                                        onClick = { viewModel.setPresetMinutes(m) }
                                    )
                                }
                            }
                        }

                        if (state.habits.isNotEmpty()) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    s.linkedHabitLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MontraPillChip(
                                        label = s.unlinked,
                                        selected = state.linkedHabitId == null,
                                        onClick = { viewModel.linkHabit(null) }
                                    )
                                    state.habits.forEach { h ->
                                        MontraPillChip(
                                            label = h.name,
                                            selected = state.linkedHabitId == h.id,
                                            onClick = { viewModel.linkHabit(h.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            state.lastLoggedBanner?.let { msg ->
                MontraCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text(msg, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (activeTab == FocusSectionTab.SOUNDS || activeTab == FocusSectionTab.AMBIENT) {
                MontraCard {
                    Text(s.offlineAmbientTitle, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        s.offlineAmbientSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AmbientSound.entries.forEach { sound ->
                            MontraPillChip(
                                label = s.ambientLabel(sound.name, sound.label),
                                selected = state.selectedSound == sound,
                                onClick = { viewModel.selectAmbientSound(sound) }
                            )
                        }
                    }
                    if (state.selectedSound != AmbientSound.NONE) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            s.volumeFormat.format((state.soundVolume * 100).toInt()),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = state.soundVolume,
                            onValueChange = viewModel::setSoundVolume
                        )
                    }
                }
            }
        }
    }
}
