package com.montra.app.feature.journeys

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.ChallengeStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JourneysScreen(
    onOpenJourney: (String) -> Unit,
    onOpenPaywall: (String) -> Unit,
    viewModel: JourneysViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("30-Day Journeys") }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(MontraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
        ) {
            val active = state.challenges.filter {
                state.progressById[it.id]?.status == ChallengeStatus.ACTIVE
            }
            if (active.isNotEmpty()) {
                item {
                    Text("ACTIVE JOURNEY", style = MaterialTheme.typography.labelSmall)
                }
                items(active, key = { "active_${it.id}" }) { ch ->
                    val prog = state.progressById[ch.id]
                    val doneDays = prog?.completedDays?.size ?: 0
                    MontraCard(
                        modifier = Modifier.clickable { onOpenJourney(ch.id) },
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Text(ch.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Day ${prog?.currentDay ?: 1} of ${ch.totalDays} · $doneDays completed",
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
                Text("GUIDED PROGRAMS", style = MaterialTheme.typography.labelSmall)
            }

            items(state.challenges, key = { it.id }) { challenge ->
                val prog = state.progressById[challenge.id]
                val locked = challenge.isPremium && !state.isPremium
                MontraCard(
                    modifier = Modifier.clickable {
                        if (locked) onOpenPaywall("journey_${challenge.id}")
                        else onOpenJourney(challenge.id)
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                    ) {
                        Icon(
                            imageVector = MontraIcons.resolve(challenge.badgeIconKey),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(challenge.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                challenge.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        when {
                            locked -> AssistChip(onClick = { onOpenPaywall("journey_${challenge.id}") }, label = { Text("Premium") })
                            prog?.status == ChallengeStatus.COMPLETED || (prog?.timesCompleted ?: 0) > 0 ->
                                Icon(Icons.Rounded.Verified, contentDescription = "Completed", tint = MontraColors.DoneGreen)
                            prog?.status == ChallengeStatus.ACTIVE ->
                                Text("Continue", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            else ->
                                Text("Start", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JourneyDetailScreen(
    challengeId: String,
    onBack: () -> Unit,
    viewModel: JourneysViewModel = hiltViewModel()
) {
    LaunchedEffect(challengeId) {
        viewModel.startOrContinue(challengeId)
    }

    val stateFlow = remember(challengeId) { viewModel.observeDetail(challengeId) }
    val detail by stateFlow.collectAsStateWithLifecycle(JourneyDetailUiState())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail.challenge?.title ?: "Journey") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.restart(challengeId) }) {
                        Text("Restart")
                    }
                }
            )
        }
    ) { innerPadding ->
        val dayObj = detail.days.firstOrNull { it.dayNumber == detail.selectedDay }
        val completedDays = detail.progress?.completedDays.orEmpty()
        val checkedTasks = detail.progress?.dayTasksState?.get(detail.selectedDay).orEmpty()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(MontraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
        ) {
            Text(
                "30-Day Progress Map (${completedDays.size}/30 days)",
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
                                    isDone -> MontraColors.DoneGreen
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                            .clickable { viewModel.selectDay(d.dayNumber) }
                            .semantics {
                                contentDescription = "Day ${d.dayNumber}${if (isDone) ", completed" else ""}"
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
                        "Stage ${dayObj.stageNumber}: ${dayObj.stageTitle} · Day ${dayObj.dayNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(dayObj.guidanceNote, style = MaterialTheme.typography.bodyMedium)
                }

                MontraCard {
                    Text("Today's Journey Tasks", style = MaterialTheme.typography.titleMedium)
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = MontraSpacing.minTouchTarget),
                    enabled = !isDayDone
                ) {
                    Text(if (isDayDone) "Day ${dayObj.dayNumber} Completed" else "Complete Day ${dayObj.dayNumber}")
                }
            }
        }
    }

    if (detail.showCompletionBadgeDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissBadgeDialog,
            title = { Text("Journey Complete!") },
            text = {
                Text("You completed all 30 days of ${detail.challenge?.title ?: "this journey"} and unlocked the Journey Finisher medal.")
            },
            confirmButton = {
                TextButton(onClick = viewModel::dismissBadgeDialog) { Text("Celebrate") }
            }
        )
    }
}
