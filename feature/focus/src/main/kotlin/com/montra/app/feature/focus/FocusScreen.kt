package com.montra.app.feature.focus

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.*
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraPlusJakartaSans
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.FocusMode
import com.montra.app.core.ui.LocalStrings
import com.montra.app.core.ui.rememberMontraHaptics
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FocusScreen(
    initialHabitId: Long? = null,
    viewModel: FocusViewModel = hiltViewModel()
) {
    LaunchedEffect(initialHabitId) {
        viewModel.selectInitialHabit(initialHabitId)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.syncWithClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberMontraHaptics(true)
    val shownSeconds = state.displaySeconds
    val hours = shownSeconds / 3600
    val mins = (shownSeconds % 3600) / 60
    val secs = shownSeconds % 60
    val formatted = if (hours > 0) {
        "%d:%02d:%02d".format(hours, mins, secs)
    } else {
        "%02d:%02d".format(mins, secs)
    }

    var showPreferencesSheet by remember { mutableStateOf(false) }
    var showAllSoundsSheet by remember { mutableStateOf(false) }
    var showCustomDurationSheet by remember { mutableStateOf(false) }

    MontraBotanicalBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = MontraSpacing.md,
                    end = MontraSpacing.md,
                    top = 12.dp,
                    bottom = MontraSpacing.listBottomClearance
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Header: Focus & Sound + subtitle + soft circle Tune button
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
                Box(
                    modifier = Modifier
                        .size(MontraSpacing.minTouchTarget)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { showPreferencesSheet = true }
                        .semantics { contentDescription = s.switchTimerModeDesc },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // 2. Mindful Living Scenic Banner with Leaf Sprig & Play Button
            val bannerShape = RoundedCornerShape(MontraSpacing.bannerCorner)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp)
                    .shadow(8.dp, bannerShape, ambientColor = MontraColors.AmbientShadow, spotColor = MontraColors.AmbientShadow)
                    .clip(bannerShape)
                    .clickable {
                        haptics.performCheckOff()
                        viewModel.toggleStartPause()
                    }
            ) {
                MindfulLakeArtwork(modifier = Modifier.matchParentSize())
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BranchLeafArtwork(modifier = Modifier.size(36.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.mindfulLiving,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MontraPlusJakartaSans,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MontraColors.InkPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (state.mode == FocusMode.COUNTDOWN) s.calmerFocusedYou else s.openStopwatchSession,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MontraColors.TaglineInk
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(MontraColors.ForestPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (state.isRunning) s.pause else s.start,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // 3. Large Botanical Focus Timer Card with Circular Ring, Flank Badges & Start Focus Pill
            val timerCardShape = RoundedCornerShape(MontraSpacing.cardCorner)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, timerCardShape, ambientColor = MontraColors.AmbientShadow, spotColor = MontraColors.AmbientShadow),
                shape = timerCardShape,
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    TimerBotanicalCornerLeaves(modifier = Modifier.matchParentSize())

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TimerFlankBadge(
                                icon = Icons.Rounded.Psychology,
                                label = s.stayFocusedLine,
                                modifier = Modifier.weight(0.27f)
                            )

                            FocusTimerRingDisplay(
                                formattedTime = formatted,
                                subtitle = s.focusTimeLabel,
                                progress = state.progressFraction,
                                modifier = Modifier.weight(0.46f)
                            )

                            TimerFlankBadge(
                                icon = Icons.Rounded.Spa,
                                label = s.aCalmerYouLine,
                                modifier = Modifier.weight(0.27f)
                            )
                        }

                        // Prominent Start Focus / Pause + Resume / Reset / Log Controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.elapsedSeconds > 0 || state.isRunning) {
                                OutlinedIconButton(
                                    onClick = {
                                        haptics.performCheckOff()
                                        viewModel.resetTimer()
                                    },
                                    modifier = Modifier.size(MontraSpacing.minTouchTarget),
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = s.resetTimerDesc)
                                }
                            }

                            Button(
                                onClick = {
                                    haptics.performCheckOff()
                                    viewModel.toggleStartPause()
                                },
                                shape = RoundedCornerShape(MontraSpacing.pillCorner),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MontraColors.ForestPrimary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 26.dp, vertical = 12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        state.isRunning -> s.pause
                                        state.elapsedSeconds > 0 -> s.resumeFocusBtn
                                        else -> s.startFocusBtn
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            if (state.elapsedSeconds >= 10) {
                                FilledTonalIconButton(
                                    onClick = {
                                        haptics.performCheckOff()
                                        viewModel.stopAndSave()
                                    },
                                    modifier = Modifier.size(MontraSpacing.minTouchTarget),
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = s.finishAndLogDesc)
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

            // 4. Select Duration Section + Rounded 10m / 15m / 25m / 45m Pill Card
            if (state.mode == FocusMode.COUNTDOWN) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = s.selectDurationTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    MontraCard(
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        val presetMinutes = listOf(10, 15, 25, 45)
                        val isCustomActive = presetMinutes.none { it * 60 == state.targetSeconds }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presetMinutes.forEach { minutes ->
                                val selected = state.targetSeconds == minutes * 60
                                val bg = if (selected) MontraColors.ForestPrimary else MaterialTheme.colorScheme.surfaceVariant
                                val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clip(RoundedCornerShape(MontraSpacing.pillCorner))
                                        .clickable(enabled = !state.isRunning) {
                                            haptics.performCheckOff()
                                            viewModel.setPresetMinutes(minutes)
                                        },
                                    shape = RoundedCornerShape(MontraSpacing.pillCorner),
                                    color = bg
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${minutes}m",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = fg,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        val customBg = if (isCustomActive) {
                            MontraColors.ForestPrimary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                        }
                        val customFg = if (isCustomActive) Color.White else MaterialTheme.colorScheme.onSurface
                        val customLabel = if (isCustomActive) {
                            "${s.customDurationBtn} · ${state.targetSeconds / 60}m"
                        } else {
                            s.customDurationBtn
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(MontraSpacing.pillCorner))
                                .clickable(enabled = !state.isRunning) {
                                    haptics.performCheckOff()
                                    showCustomDurationSheet = true
                                },
                            shape = RoundedCornerShape(MontraSpacing.pillCorner),
                            color = customBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = customFg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = customLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = customFg,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 5. Sounds & Ambient Card: Rain, Ocean, Forest, Fireplace
            MontraCard(cornerRadius = 24.dp, contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = s.soundsAndAmbientTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MontraPlusJakartaSans,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TextButton(
                        onClick = { showAllSoundsSheet = true },
                        modifier = Modifier.defaultMinSize(minHeight = MontraSpacing.minTouchTarget)
                    ) {
                        Text(
                            text = s.seeAll,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                val featuredSounds = listOf(
                    AmbientSound.RAIN,
                    AmbientSound.OCEAN,
                    AmbientSound.FOREST,
                    AmbientSound.FIREPLACE
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    featuredSounds.forEach { sound ->
                        val active = state.selectedSound == sound && state.isSoundPlaying
                        AmbientSoundTile(
                            sound = sound,
                            label = s.ambientShortLabel(sound.name, sound.label),
                            isSelectedAndPlaying = active,
                            isSelectedPaused = state.selectedSound == sound && !state.isSoundPlaying,
                            onClick = {
                                haptics.performCheckOff()
                                viewModel.toggleAmbientSound(sound)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (state.selectedSound != AmbientSound.NONE) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                haptics.performCheckOff()
                                viewModel.toggleCurrentSoundPlayback()
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isSoundPlaying) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle,
                                contentDescription = if (state.isSoundPlaying) s.pause else s.start,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Slider(
                            value = state.soundVolume,
                            onValueChange = viewModel::setSoundVolume,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Recent Sound Sessions (strictly capped at latest 3 completed sessions)
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MontraColors.LavenderAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = s.recentSoundSessionsTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (state.recentSoundSessions.isEmpty()) {
                    Text(
                        text = s.soundHistoryEmptyHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MontraColors.MutedInk
                    )
                } else {
                    val soundTimeFmt = remember { DateTimeFormatter.ofPattern("hh:mm a") }
                    state.recentSoundSessions.take(3).forEachIndexed { idx, session ->
                        val soundKey = session.ambientSound ?: AmbientSound.RAIN.name
                        val soundEnum = AmbientSound.entries.firstOrNull { it.name == soundKey } ?: AmbientSound.RAIN
                        val soundTitle = s.ambientLabel(soundEnum.name, soundEnum.label)
                        val durationText = if (session.actualSeconds >= 60) {
                            s.focusMinutesFormat.format(session.actualSeconds / 60)
                        } else {
                            "${session.actualSeconds}s"
                        }
                        val endedTime = remember(session.endedAtMs) {
                            Instant.ofEpochMilli(session.endedAtMs)
                                .atZone(ZoneId.systemDefault())
                                .toLocalTime()
                                .format(soundTimeFmt)
                        }
                        if (idx > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 6.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MontraColors.WashLavender),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = MontraColors.LavenderAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$soundTitle · $durationText",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${session.localDate} · $endedTime",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MontraColors.MutedInk
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = s.completed,
                                tint = MontraColors.DoneGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 6. Focus History & Today's Summary Card (replaces Linked Habit UI while preserving DB)
            MontraCard(cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = s.todaysFocusTitle,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = s.focusSessionsCountFormat.format(state.todaySessionCount, state.todayFocusMinutes),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (state.recentSessions.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.focusEmptyHistoryTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = s.focusEmptyHistorySubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    val timeFmt = remember { DateTimeFormatter.ofPattern("hh:mm a") }
                    state.recentSessions.forEachIndexed { index, session ->
                        val durationText = if (session.actualSeconds >= 60) {
                            s.focusMinutesFormat.format(session.actualSeconds / 60)
                        } else {
                            "${session.actualSeconds}s"
                        }
                        val sessionTitle = if (session.mode == FocusMode.COUNTDOWN) {
                            s.countdownModeLabel
                        } else {
                            s.stopwatchModeLabel
                        }
                        val endedTime = remember(session.endedAtMs) {
                            Instant.ofEpochMilli(session.endedAtMs)
                                .atZone(ZoneId.systemDefault())
                                .toLocalTime()
                                .format(timeFmt)
                        }
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MontraColors.SoftMintCompleted),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (session.mode == FocusMode.COUNTDOWN) Icons.Rounded.Timer else Icons.Rounded.AvTimer,
                                    contentDescription = null,
                                    tint = MontraColors.DoneGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$sessionTitle · $durationText",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${session.localDate} · $endedTime",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = s.completed,
                                tint = MontraColors.DoneGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Custom Duration Bottom Sheet (Hours + Minutes with validation: 1..240 minutes)
    if (showCustomDurationSheet) {
        val currentMins = (state.targetSeconds / 60).coerceIn(1, 240)
        var pickedHours by remember(showCustomDurationSheet) { mutableIntStateOf(currentMins / 60) }
        var pickedMinutes by remember(showCustomDurationSheet) { mutableIntStateOf(currentMins % 60) }
        val totalMinutes = pickedHours * 60 + pickedMinutes
        val isValid = totalMinutes in 1..240

        ModalBottomSheet(onDismissRequest = { showCustomDurationSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = MontraSpacing.md, vertical = MontraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(s.customDurationTitle, style = MaterialTheme.typography.headlineSmall)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DurationStepperBox(
                        label = s.hoursLabel,
                        value = pickedHours,
                        onDecrement = { if (pickedHours > 0) pickedHours-- },
                        onIncrement = { if (pickedHours < 4) pickedHours++ },
                        canDecrement = pickedHours > 0,
                        canIncrement = pickedHours < 4,
                        modifier = Modifier.weight(1f)
                    )
                    DurationStepperBox(
                        label = s.minutesLabel,
                        value = pickedMinutes,
                        onDecrement = {
                            if (pickedMinutes >= 5) pickedMinutes -= 5
                            else if (pickedMinutes > 0) pickedMinutes--
                        },
                        onIncrement = {
                            pickedMinutes = (pickedMinutes + 5).coerceAtMost(59)
                        },
                        canDecrement = pickedMinutes > 0,
                        canIncrement = pickedMinutes < 59,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Quick 1-minute fine steppers & quick presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 20, 60, 90, 120).forEach { quickMin ->
                        val active = totalMinutes == quickMin
                        MontraPillChip(
                            label = if (quickMin >= 60) "${quickMin / 60}h${if (quickMin % 60 > 0) "${quickMin % 60}" else ""}" else "${quickMin}m",
                            selected = active,
                            onClick = {
                                pickedHours = quickMin / 60
                                pickedMinutes = quickMin % 60
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isValid) MontraColors.SoftMintCompleted.copy(alpha = 0.7f)
                    else MontraColors.WashCoral,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isValid) s.selectedDurationFormat.format(totalMinutes)
                        else s.customDurationInvalidError,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = if (isValid) MontraColors.DoneGreen else MontraColors.SlipRose,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCustomDurationSheet = false },
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(s.cancel)
                    }
                    Button(
                        onClick = {
                            if (viewModel.setCustomDuration(pickedHours, pickedMinutes)) {
                                haptics.performCheckOff()
                                showCustomDurationSheet = false
                            }
                        },
                        enabled = isValid,
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(s.applyDurationBtn)
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // Preferences Bottom Sheet (Switch Countdown <-> Stopwatch)
    if (showPreferencesSheet) {
        ModalBottomSheet(onDismissRequest = { showPreferencesSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = MontraSpacing.md, vertical = MontraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(s.focusPreferencesTitle, style = MaterialTheme.typography.headlineSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MontraPillChip(
                        label = s.countdownModeLabel,
                        selected = state.mode == FocusMode.COUNTDOWN,
                        onClick = { viewModel.setMode(FocusMode.COUNTDOWN) }
                    )
                    MontraPillChip(
                        label = s.stopwatchModeLabel,
                        selected = state.mode == FocusMode.STOPWATCH,
                        onClick = { viewModel.setMode(FocusMode.STOPWATCH) }
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // "See all >" Ambient Sound Mixer Sheet (all synthesized sounds + volume)
    if (showAllSoundsSheet) {
        ModalBottomSheet(onDismissRequest = { showAllSoundsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MontraSpacing.md, vertical = MontraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(s.soundsAndAmbientTitle, style = MaterialTheme.typography.headlineSmall)
                Text(
                    s.offlineAmbientSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AmbientSound.entries.forEach { sound ->
                        val active = state.selectedSound == sound && (sound == AmbientSound.NONE || state.isSoundPlaying)
                        MontraPillChip(
                            label = s.ambientLabel(sound.name, sound.label),
                            selected = active,
                            onClick = {
                                haptics.performCheckOff()
                                viewModel.toggleAmbientSound(sound)
                            }
                        )
                    }
                }
                if (state.selectedSound != AmbientSound.NONE) {
                    Text(
                        s.volumeFormat.format((state.soundVolume * 100).toInt()),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = state.soundVolume,
                        onValueChange = viewModel::setSoundVolume
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FocusTimerRingDisplay(
    formattedTime: String,
    subtitle: String,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320),
        label = "focus_timer_ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val gradient = Brush.sweepGradient(
        colors = listOf(
            MontraColors.MintGradientStart,
            MontraColors.ForestPrimary,
            MontraColors.MintGradientEnd,
            MontraColors.MintGradientStart
        )
    )

    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = 9.dp.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                if (animatedProgress > 0.005f) {
                    rotate(degrees = -90f) {
                        drawArc(
                            brush = gradient,
                            startAngle = 0f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = MontraPlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (formattedTime.length > 5) 28.sp else 36.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }

        // Botanical leaf crown perched cleanly at 12 o'clock on top of the ring
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            MontraBrandLogo(
                variant = MontraLogoVariant.CompactLeaf,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TimerFlankBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(MontraColors.WashEucalyptus),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MontraColors.ForestPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp, lineHeight = 15.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AmbientSoundTile(
    sound: AmbientSound,
    label: String,
    isSelectedAndPlaying: Boolean,
    isSelectedPaused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(16.dp)
    val bgColor = when {
        isSelectedAndPlaying -> MontraColors.WashEucalyptus
        isSelectedPaused -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else -> Color(0xFFF3F0E6)
    }
    val border = if (isSelectedAndPlaying) {
        BorderStroke(2.dp, MontraColors.ForestPrimary)
    } else if (isSelectedPaused) {
        BorderStroke(1.dp, MontraColors.SageMuted)
    } else null

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = label
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.06f),
            shape = tileShape,
            color = bgColor,
            border = border
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                when (sound) {
                    AmbientSound.RAIN -> AmbientRainIllustration(modifier = Modifier.fillMaxSize())
                    AmbientSound.OCEAN -> AmbientOceanIllustration(modifier = Modifier.fillMaxSize())
                    AmbientSound.FOREST -> AmbientForestIllustration(modifier = Modifier.fillMaxSize())
                    AmbientSound.FIREPLACE -> AmbientFireplaceIllustration(modifier = Modifier.fillMaxSize())
                    else -> Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MontraColors.ForestPrimary)
                }
                if (isSelectedAndPlaying) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(MontraColors.ForestPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 12.5.sp,
                fontWeight = if (isSelectedAndPlaying) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelectedAndPlaying) MontraColors.ForestPrimary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DurationStepperBox(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    canDecrement: Boolean,
    canIncrement: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    enabled = canDecrement,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = null)
                }
                Text(
                    text = "%02d".format(value),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onIncrement,
                    enabled = canIncrement,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                }
            }
        }
    }
}
