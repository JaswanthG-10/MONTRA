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
import com.montra.app.core.designsystem.icons.MontraLeafMark
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraEditorialSerif
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.FocusMode
import com.montra.app.core.ui.LocalStrings
import com.montra.app.core.ui.rememberMontraHaptics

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
    val mins = shownSeconds / 60
    val secs = shownSeconds % 60
    val formatted = "%02d:%02d".format(mins, secs)

    var showPreferencesSheet by remember { mutableStateOf(false) }
    var showAllSoundsSheet by remember { mutableStateOf(false) }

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
                                fontFamily = MontraEditorialSerif,
                                fontSize = 20.sp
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
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(10, 15, 25, 45).forEach { minutes ->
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
                                fontFamily = MontraEditorialSerif,
                                fontSize = 19.sp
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
            }

            // 6. Clean Linked Habit Selector Card below Sounds (preserves auto-logging seamlessly)
            if (state.habits.isNotEmpty()) {
                MontraCard(cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = s.linkedHabitLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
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

    // Preferences Bottom Sheet (Switch Countdown <-> Stopwatch + Select Linked Habit)
    if (showPreferencesSheet) {
        ModalBottomSheet(onDismissRequest = { showPreferencesSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                if (state.habits.isNotEmpty()) {
                    Text(s.linkedHabitLabel, style = MaterialTheme.typography.labelLarge)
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
                        fontFamily = com.montra.app.core.designsystem.theme.MontraBodyFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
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
            MontraLeafMark(size = 20.dp)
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
