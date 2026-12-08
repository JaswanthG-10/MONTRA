package com.montra.app.feature.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.*
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraPlusJakartaSans
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.ui.LocalStrings

@Composable
fun AchievementsScreen(
    onBack: () -> Unit,
    onOpenHabitDetail: (Long) -> Unit,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val unlockedCount = state.achievements.count { it.achievement.isUnlocked }
    val totalCount = state.achievements.size
    val journeyAchievement = state.achievements.firstOrNull { it.achievement.id == "first_journey" }
    val milestoneAchievements = state.achievements.filter { it.achievement.id != "first_journey" }

    MontraBotanicalBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = MontraSpacing.md,
                end = MontraSpacing.md,
                top = 10.dp,
                bottom = MontraSpacing.listBottomClearance
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Centered editorial header with back arrow
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 52.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = s.achievementsTitle,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = MontraPlusJakartaSans,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = s.achievementsSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Hero Trophy Illustration Card
            item {
                MontraCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AchievementTrophyArtwork(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(126.dp)
                        )
                        Text(
                            text = if (unlockedCount > 0) s.achievementsEncouragingGreat else s.achievementsEncouragingStart,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MontraPlusJakartaSans,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = s.achievementsUnlockedCountFormat.format(unlockedCount, totalCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Habit Streaks section (matching reference layout)
            if (state.habitRows.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = s.habitStreaksTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                        ) {
                            state.habitRows.take(3).forEach { row ->
                                val palette = MontraAccents.habitIconPalette(row.habit.iconKey, row.habit.colorToken)
                                MontraCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onOpenHabitDetail(row.habit.id) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(palette.containerColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = MontraIcons.resolve(row.habit.iconKey),
                                                contentDescription = null,
                                                tint = palette.iconColor,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Text(
                                            text = row.habit.name,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        val nextGoal = when {
                                            row.currentStreak >= 30 -> 100
                                            row.currentStreak >= 7 -> 30
                                            else -> 7
                                        }
                                        Text(
                                            text = s.streakProgressDaysFormat.format(row.currentStreak, nextGoal),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Milestones 3-column grid
            if (milestoneAchievements.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = s.milestonesTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        val rows = milestoneAchievements.chunked(3)
                        Column(verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                            rows.forEach { chunk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                                ) {
                                    chunk.forEach { item ->
                                        MilestoneGridTile(
                                            item = item,
                                            title = s.achievementTitle(item.achievement.id, item.achievement.title),
                                            description = s.achievementDescription(item.achievement.id, item.achievement.description),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - chunk.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Special Achievements spotlight ("Journey Finisher")
            journeyAchievement?.let { journey ->
                item {
                    val unlocked = journey.achievement.isUnlocked
                    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = s.specialAchievementsTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        MontraCard(
                            containerColor = when {
                                unlocked && isLight -> Color(0xFFE3EFE6)
                                unlocked -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (unlocked) 1f else 0.78f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                JourneyPeakArtwork(
                                    modifier = Modifier
                                        .size(width = 88.dp, height = 66.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = s.achievementTitle(journey.achievement.id, journey.achievement.title),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = s.achievementDescription(journey.achievement.id, journey.achievement.description),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (unlocked) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MontraColors.ForestPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "${journey.currentProgress}/${journey.targetThreshold}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
}

@Composable
private fun MilestoneGridTile(
    item: AchievementProgressItem,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    val unlocked = item.achievement.isUnlocked
    val visual = resolveAchievementVisual(item.achievement.id)

    MontraCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (unlocked) 1f else 0.80f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (unlocked) visual.bgColor
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = description,
                        tint = if (unlocked) visual.tintColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(
                            if (unlocked) MontraColors.ForestPrimary else MaterialTheme.colorScheme.surface
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.Check else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (unlocked) "✓" else "${item.currentProgress}/${item.targetThreshold}",
                style = MaterialTheme.typography.labelSmall,
                color = if (unlocked) MontraColors.ForestPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
