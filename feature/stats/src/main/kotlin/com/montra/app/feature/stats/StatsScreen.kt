package com.montra.app.feature.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.*
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.ui.LocalStrings
import java.time.format.TextStyle

private enum class StatsPeriod {
    WEEKLY, MONTHLY, YEARLY
}

@Composable
fun StatsScreen(
    onOpenHabitDetail: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var period by remember { mutableStateOf(StatsPeriod.WEEKLY) }

    val bars = remember(state.overall, period) {
        val raw = when (period) {
            StatsPeriod.WEEKLY -> state.overall.weeklyBars
            StatsPeriod.MONTHLY -> state.overall.monthlyBars
            StatsPeriod.YEARLY -> state.overall.yearlyBars
        }
        raw.map { ChartBarPoint(it.label, it.rate, (it.rate * 100).toInt()) }
    }

    MontraBotanicalBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = MontraSpacing.md,
                end = MontraSpacing.md,
                top = 14.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.statsTitle, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            s.statsSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Settings, contentDescription = s.settingsTitle)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatsPeriod.entries.forEach { p ->
                        val label = when (p) {
                            StatsPeriod.WEEKLY -> s.periodWeekly
                            StatsPeriod.MONTHLY -> s.periodMonthly
                            StatsPeriod.YEARLY -> s.periodYearly
                        }
                        MontraPillChip(
                            label = label,
                            selected = period == p,
                            onClick = { period = p }
                        )
                    }
                }
            }

            item {
                MontraCard {
                    if (bars.isEmpty()) {
                        BotanicalEmptyState(
                            title = s.noStatsTitle,
                            subtitle = s.noStatsSubtitle
                        )
                    } else {
                        MontraGradientBarChart(points = bars)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                    SummaryMetricCard(
                        value = "${(state.overall.weeklyRate * 100).toInt()}%",
                        label = s.sevenDayRate,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        value = state.overall.bestDayOfWeek
                            ?.getDisplayName(TextStyle.SHORT, s.language.toLocale()) ?: "—",
                        label = s.bestDay,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        value = "${state.overall.totalCheckIns}",
                        label = s.checkIns,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                    SummaryMetricCard(
                        value = "${(state.overall.monthlyRate * 100).toInt()}%",
                        label = s.totalRate,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        value = "${(state.totalFocusMinutes / 60)}h ${state.totalFocusMinutes % 60}m",
                        label = s.focusHours,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(s.achievementsTitle, style = MaterialTheme.typography.titleMedium)
            }

            items(state.achievements, key = { it.id }) { ach ->
                val badgeBg = when {
                    !ach.isUnlocked -> MaterialTheme.colorScheme.surfaceVariant
                    ach.metricType == "mantra" -> Color(0xFFFFF1D6)
                    ach.metricType == "streak" -> Color(0xFFE7F0FC)
                    else -> Color(0xFFE4F2EB)
                }
                val medalColor = when {
                    !ach.isUnlocked -> MaterialTheme.colorScheme.outline
                    ach.metricType == "mantra" -> MontraColors.HoneyGold
                    ach.metricType == "streak" -> MontraColors.SkyStreakBlue
                    else -> MontraColors.ForestPrimary
                }
                val icon = when {
                    !ach.isUnlocked -> Icons.Rounded.Lock
                    ach.metricType == "mantra" -> Icons.Rounded.EmojiEvents
                    ach.metricType == "streak" -> Icons.Rounded.Bolt
                    else -> Icons.Rounded.Star
                }
                MontraCard(contentPadding = PaddingValues(horizontal = MontraSpacing.md, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = medalColor)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.achievementTitle(ach.id, ach.title), style = MaterialTheme.typography.titleMedium)
                            Text(
                                s.achievementDescription(ach.id, ach.description),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (ach.isUnlocked) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MontraColors.ForestPrimary)
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }

            if (state.habitRows.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(s.habitBreakdownTitle, style = MaterialTheme.typography.titleMedium)
                }
                items(state.habitRows, key = { it.habit.id }) { row ->
                    val tint = MontraAccents.habitTint(row.habit.colorToken)
                    MontraCard(
                        modifier = Modifier.clickable { onOpenHabitDetail(row.habit.id) },
                        contentPadding = PaddingValues(horizontal = MontraSpacing.md, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(tint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(MontraIcons.resolve(row.habit.iconKey), contentDescription = null, tint = tint)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.habit.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    s.habitBreakdownSubtitleFormat.format(
                                        row.currentStreak,
                                        row.bestStreak,
                                        (row.completionRate * 100).toInt()
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = s.viewHabitStats,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    MontraCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
