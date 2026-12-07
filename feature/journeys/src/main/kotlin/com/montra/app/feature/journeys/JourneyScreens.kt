package com.montra.app.feature.journeys

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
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
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.ChallengeStatus
import com.montra.app.core.ui.LocalStrings

@Composable
fun JourneysScreen(
    onOpenJourney: (String) -> Unit,
    viewModel: JourneysViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MontraBotanicalBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = MontraSpacing.md,
                end = MontraSpacing.md,
                top = 14.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
        ) {
            item {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(s.journeysTitle, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        s.journeysSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val active = state.challenges.filter {
                state.progressById[it.id]?.status == ChallengeStatus.ACTIVE
            }
            if (active.isNotEmpty()) {
                item {
                    Text(s.activeJourneyLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                items(active, key = { "active_${it.id}" }) { ch ->
                    val prog = state.progressById[ch.id]
                    val doneDays = prog?.completedDays?.size ?: 0
                    MontraCard(
                        modifier = Modifier.clickable { onOpenJourney(ch.id) },
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(s.challengeTitle(ch.id, ch.title), style = MaterialTheme.typography.titleMedium)
                        Text(
                            s.dayOfFormat.format(prog?.currentDay ?: 1, ch.totalDays, doneDays),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (doneDays / ch.totalDays.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(s.guidedProgramsLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            items(state.challenges, key = { it.id }) { challenge ->
                val prog = state.progressById[challenge.id]
                MontraCard(
                    modifier = Modifier.clickable { onOpenJourney(challenge.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = MontraIcons.resolve(challenge.badgeIconKey),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                s.challengeTitle(challenge.id, challenge.title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                s.challengeSubtitle(challenge.id, challenge.subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (prog?.status == ChallengeStatus.COMPLETED || (prog?.timesCompleted ?: 0) > 0) {
                            Icon(Icons.Rounded.Verified, contentDescription = s.completed, tint = MontraColors.ForestPrimary)
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JourneyDetailScreen(
    challengeId: String,
    onBack: () -> Unit,
    viewModel: JourneysViewModel = hiltViewModel()
) {
    LaunchedEffect(challengeId) {
        viewModel.startOrContinue(challengeId)
    }

    val s = LocalStrings.current
    val stateFlow = remember(challengeId) { viewModel.observeDetail(challengeId) }
    val detail by stateFlow.collectAsStateWithLifecycle(JourneyDetailUiState())
    val resolvedTitle = detail.challenge?.let { s.challengeTitle(it.id, it.title) } ?: s.navJourneys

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
                    Text(resolvedTitle, style = MaterialTheme.typography.headlineSmall)
                }
                TextButton(onClick = { viewModel.restart(challengeId) }) {
                    Text(s.restart)
                }
            }

            val dayObj = detail.days.firstOrNull { it.dayNumber == detail.selectedDay }
            val completedDays = detail.progress?.completedDays.orEmpty()
            val checkedTasks = detail.progress?.dayTasksState?.get(detail.selectedDay).orEmpty()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(MontraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
            ) {
                Text(
                    s.progressMapFormat.format(completedDays.size),
                    style = MaterialTheme.typography.titleMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(detail.days, key = { it.dayNumber }) { d ->
                        val isDone = d.dayNumber in completedDays
                        val isSelected = d.dayNumber == detail.selectedDay
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isDone -> MontraColors.ForestPrimary
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                )
                                .clickable { viewModel.selectDay(d.dayNumber) }
                                .semantics {
                                    contentDescription = "${d.dayNumber}${if (isDone) " ${s.completed}" else ""}"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                d.dayNumber.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isDone) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (dayObj != null) {
                    MontraCard {
                        Text(
                            s.stageDayFormat.format(dayObj.stageNumber, dayObj.stageTitle, dayObj.dayNumber),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(dayObj.guidanceNote, style = MaterialTheme.typography.bodyMedium)
                    }

                    MontraCard {
                        Text(s.todaysJourneyTasks, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        dayObj.tasks.forEachIndexed { idx, taskText ->
                            val checked = idx in checkedTasks
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { viewModel.toggleTask(challengeId, dayObj.dayNumber, idx) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { viewModel.toggleTask(challengeId, dayObj.dayNumber, idx) }
                                )
                                Text(taskText, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }

                    val isDayDone = dayObj.dayNumber in completedDays
                    Button(
                        onClick = { viewModel.completeDay(challengeId, dayObj.dayNumber) },
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        enabled = !isDayDone
                    ) {
                        Text(
                            if (isDayDone) s.dayCompletedBtnFormat.format(dayObj.dayNumber)
                            else s.completeDayBtnFormat.format(dayObj.dayNumber)
                        )
                    }
                }
            }
        }
    }

    if (detail.showCompletionBadgeDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissBadgeDialog,
            title = { Text(s.journeyCompleteTitle) },
            text = { Text(s.journeyCompleteBodyFormat.format(resolvedTitle)) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissBadgeDialog) { Text(s.celebrate) }
            }
        )
    }
}
