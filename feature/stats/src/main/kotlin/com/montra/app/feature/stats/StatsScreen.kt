package com.montra.app.feature.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.montra.app.core.domain.i18n.MontraStrings
import com.montra.app.core.ui.LocalStrings
import java.time.format.TextStyle

private enum class StatsPeriod {
    WEEKLY, MONTHLY, YEARLY
}

private data class ComputedInsight(
    val title: String,
    val message: String,
    val icon: ImageVector,
    val accentBg: Color,
    val accentTint: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onOpenHabitDetail: (Long) -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var period by remember { mutableStateOf(StatsPeriod.WEEKLY) }
    var showInsightsSheet by remember { mutableStateOf(false) }

    val bars = remember(state.overall, period) {
        val raw = when (period) {
            StatsPeriod.WEEKLY -> state.overall.weeklyBars
            StatsPeriod.MONTHLY -> state.overall.monthlyBars
            StatsPeriod.YEARLY -> state.overall.yearlyBars
        }
        raw.map { ChartBarPoint(it.label, it.rate, (it.rate * 100).toInt()) }
    }

    val activePeriodRate = when (period) {
        StatsPeriod.WEEKLY -> state.overall.weeklyRate
        StatsPeriod.MONTHLY -> state.overall.monthlyRate
        StatsPeriod.YEARLY -> state.overall.yearlyRate
    }
    val activeDelta = when (period) {
        StatsPeriod.WEEKLY -> state.overall.weeklyDeltaPercent
        StatsPeriod.MONTHLY -> state.overall.monthlyDeltaPercent
        StatsPeriod.YEARLY -> state.overall.yearlyDeltaPercent
    }

    val insights = remember(state, period, s) {
        buildRealInsights(state = state, activePeriodRate = activePeriodRate, s = s)
    }

    val featuredAchievements = remember(state.achievements) {
        val preferredOrder = listOf("first_step", "first_journey", "streak_30", "checkins_100")
        val preferred = preferredOrder.mapNotNull { id ->
            state.achievements.firstOrNull { it.achievement.id == id }
        }
        if (preferred.size == 4) preferred else state.achievements.take(4)
    }

    MontraBotanicalBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = MontraSpacing.md,
                end = MontraSpacing.md,
                top = 14.dp,
                bottom = MontraSpacing.listBottomClearance
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // A. Header + Weekly / Monthly / Yearly Segmented Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.statsTitle,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = MontraPlusJakartaSans,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = s.statsSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Settings, contentDescription = s.settingsTitle)
                        }
                    }

                    PeriodSegmentedControl(
                        selected = period,
                        onSelect = { period = it },
                        weeklyLabel = s.periodWeekly,
                        monthlyLabel = s.periodMonthly,
                        yearlyLabel = s.periodYearly
                    )
                }
            }

            // B. Habit Completion Chart Card
            item {
                MontraCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = s.habitCompletionLabel,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (state.activeHabitCount > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${(activePeriodRate * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                activeDelta?.let { delta ->
                                    if (delta != 0) {
                                        val positive = delta > 0
                                        Text(
                                            text = if (positive) "↑ +$delta%" else "↓ $delta%",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (positive) MontraColors.ForestPrimary else MontraColors.SlipRose
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    when {
                        state.isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            }
                        }
                        state.activeHabitCount == 0 || bars.isEmpty() -> {
                            BotanicalEmptyState(
                                title = s.noStatsTitle,
                                subtitle = s.noStatsSubtitle
                            )
                        }
                        else -> {
                            MontraGradientBarChart(points = bars)
                        }
                    }
                }
            }

            // C. Performance Summary Cards (All 5 real metrics cleanly arranged)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                        StatsMetricCard(
                            icon = Icons.Rounded.CheckCircle,
                            iconTint = MontraColors.ForestPrimary,
                            value = "${(state.overall.weeklyRate * 100).toInt()}%",
                            label = s.totalRate,
                            modifier = Modifier.weight(1f)
                        )
                        StatsMetricCard(
                            icon = Icons.Rounded.CalendarMonth,
                            iconTint = MontraColors.SageMuted,
                            value = state.overall.bestDayOfWeek
                                ?.getDisplayName(TextStyle.SHORT, s.language.toLocale()) ?: "—",
                            label = s.bestDay,
                            modifier = Modifier.weight(1f)
                        )
                        StatsMetricCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            iconTint = MontraColors.StreakFlame,
                            value = "${state.overall.totalCheckIns}",
                            label = s.checkIns,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                        StatsMetricCard(
                            icon = Icons.Rounded.Bolt,
                            iconTint = MontraColors.HoneyGold,
                            value = s.formatStreakFriendly(state.overall.currentBestStreak),
                            label = s.currentStreakLabel,
                            modifier = Modifier.weight(1f)
                        )
                        StatsMetricCard(
                            icon = Icons.Rounded.Timer,
                            iconTint = MontraColors.ForestPrimary,
                            value = "${state.totalFocusMinutes / 60}h ${state.totalFocusMinutes % 60}m",
                            label = s.focusHours,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // D. Insights Section (100% Real User Activity)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLinkHeader(
                        icon = Icons.Rounded.Lightbulb,
                        iconTint = MontraColors.HoneyGold,
                        title = s.insightsTitle,
                        actionLabel = if (insights.size > 1) s.seeAll else null,
                        onAction = if (insights.size > 1) ({ showInsightsSheet = true }) else null
                    )

                    val primaryInsight = insights.first()
                    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas
                    MontraCard(
                        containerColor = if (isLight) primaryInsight.accentBg else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = if (insights.size > 1) Modifier.clickable { showInsightsSheet = true } else Modifier,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isLight) Color.White.copy(alpha = 0.85f)
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = primaryInsight.icon,
                                    contentDescription = null,
                                    tint = primaryInsight.accentTint,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = primaryInsight.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = primaryInsight.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (insights.size > 1) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = s.seeAll,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // E. Achievements Showcase Card (Tappable "See all >" -> Dedicated Achievements Screen)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLinkHeader(
                        icon = Icons.Rounded.EmojiEvents,
                        iconTint = MontraColors.HoneyGold,
                        title = s.achievementsTitle,
                        actionLabel = s.seeAll,
                        onAction = onOpenAchievements
                    )

                    MontraCard(
                        modifier = Modifier.clickable(onClick = onOpenAchievements),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            featuredAchievements.forEach { item ->
                                CompactAchievementBadge(
                                    item = item,
                                    s = s,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // F. Habit Breakdown Section
            if (state.habitRows.isNotEmpty()) {
                item {
                    Text(
                        text = s.habitBreakdownTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                items(state.habitRows, key = { it.habit.id }) { row ->
                    HabitBreakdownCard(
                        row = row,
                        s = s,
                        onClick = { onOpenHabitDetail(row.habit.id) }
                    )
                }
            }
        }
    }

    if (showInsightsSheet) {
        ModalBottomSheet(onDismissRequest = { showInsightsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MontraSpacing.md, vertical = MontraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.insightsTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MontraPlusJakartaSans)
                )
                insights.forEach { insight ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(insight.accentTint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(insight.icon, contentDescription = null, tint = insight.accentTint)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(insight.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    insight.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PeriodSegmentedControl(
    selected: StatsPeriod,
    onSelect: (StatsPeriod) -> Unit,
    weeklyLabel: String,
    monthlyLabel: String,
    yearlyLabel: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StatsPeriod.entries.forEach { period ->
                val isSelected = selected == period
                val label = when (period) {
                    StatsPeriod.WEEKLY -> weeklyLabel
                    StatsPeriod.MONTHLY -> monthlyLabel
                    StatsPeriod.YEARLY -> yearlyLabel
                }
                Surface(
                    onClick = { onSelect(period) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsMetricCard(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    MontraCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionLinkHeader(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    actionLabel: String?,
    onAction: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CompactAchievementBadge(
    item: AchievementProgressItem,
    s: MontraStrings,
    modifier: Modifier = Modifier
) {
    val visual = resolveAchievementVisual(item.achievement.id)
    val unlocked = item.achievement.isUnlocked

    Column(
        modifier = modifier
            .padding(horizontal = 4.dp)
            .alpha(if (unlocked) 1f else 0.78f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        if (unlocked) visual.bgColor
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = if (unlocked) visual.tintColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
                    modifier = Modifier.size(26.dp)
                )
            }
            if (!unlocked) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Text(
            text = s.achievementTitle(item.achievement.id, item.achievement.title),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (unlocked) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HabitBreakdownCard(
    row: HabitStatRow,
    s: MontraStrings,
    onClick: () -> Unit
) {
    val palette = MontraAccents.habitIconPalette(row.habit.iconKey, row.habit.colorToken)
    val animatedProgress by animateFloatAsState(
        targetValue = row.completionRate.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "habit_progress_${row.habit.id}"
    )

    MontraCard(
        modifier = Modifier.clickable(onClick = onClick),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(palette.containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = MontraIcons.resolve(row.habit.iconKey),
                        contentDescription = null,
                        tint = palette.iconColor
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = row.habit.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = s.habitBreakdownSubtitleFormat.format(
                            row.currentStreak,
                            row.bestStreak,
                            (row.completionRate * 100).toInt()
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = s.viewHabitStats,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(MontraColors.ForestPrimary, MontraColors.MintGradientStart)
                            )
                        )
                )
            }
        }
    }
}

private fun buildRealInsights(
    state: StatsUiState,
    activePeriodRate: Float,
    s: MontraStrings
): List<ComputedInsight> {
    if (state.activeHabitCount == 0 || (state.overall.totalCheckIns == 0 && state.totalFocusMinutes == 0L)) {
        return listOf(
            ComputedInsight(
                title = s.insightEmptyTitle,
                message = s.insightEmptySubtitle,
                icon = Icons.Rounded.Spa,
                accentBg = Color(0xFFE7F2EA),
                accentTint = MontraColors.ForestPrimary
            )
        )
    }

    val list = mutableListOf<ComputedInsight>()
    val pct = (activePeriodRate * 100).toInt()
    if (state.activeHabitCount > 0) {
        list.add(
            ComputedInsight(
                title = if (pct >= 50) s.achievementsEncouragingGreat else s.insightEmptyTitle,
                message = if (pct >= 50) {
                    s.insightGreatConsistencyFormat.format(pct)
                } else {
                    s.insightBuildingMomentumFormat.format(pct)
                },
                icon = Icons.Rounded.EmojiEvents,
                accentBg = Color(0xFFE5F2E8),
                accentTint = MontraColors.HoneyGold
            )
        )
    }

    state.overall.bestDayOfWeek?.let { day ->
        val dayName = day.getDisplayName(TextStyle.FULL, s.language.toLocale())
        val dayPct = (state.overall.bestDayRate * 100).toInt()
        if (dayPct > 0) {
            list.add(
                ComputedInsight(
                    title = s.bestDay,
                    message = s.insightBestDayFormat.format(dayName, dayPct),
                    icon = Icons.Rounded.CalendarMonth,
                    accentBg = Color(0xFFEAF2F4),
                    accentTint = MontraColors.ForestPrimary
                )
            )
        }
    }

    state.overall.bestTimeOfDay?.let { tod ->
        val routineLabel = s.timeOfDayLabel(tod.name)
        val todPct = (state.overall.bestTimeOfDayRate * 100).toInt()
        if (todPct > 0) {
            list.add(
                ComputedInsight(
                    title = routineLabel,
                    message = s.insightRoutineLeadFormat.format(routineLabel, todPct),
                    icon = Icons.Rounded.WbSunny,
                    accentBg = Color(0xFFFFF5E2),
                    accentTint = MontraColors.StreakFlame
                )
            )
        }
    }

    if (state.totalFocusMinutes > 0L) {
        list.add(
            ComputedInsight(
                title = s.focusHours,
                message = s.insightFocusHoursFormat.format(state.totalFocusMinutes / 60, state.totalFocusMinutes % 60),
                icon = Icons.Rounded.Timer,
                accentBg = Color(0xFFE7F0FA),
                accentTint = MontraColors.SkyStreakBlue
            )
        )
    }

    return list
}

internal data class AchievementVisualSpec(
    val icon: ImageVector,
    val bgColor: Color,
    val tintColor: Color
)

internal fun resolveAchievementVisual(id: String): AchievementVisualSpec = when (id) {
    "first_step" -> AchievementVisualSpec(Icons.Rounded.Star, Color(0xFFFFF1D6), Color(0xFFECA12C))
    "first_journey" -> AchievementVisualSpec(Icons.Rounded.Explore, Color(0xFFFFEBD6), Color(0xFFD97236))
    "streak_3" -> AchievementVisualSpec(Icons.Rounded.LocalFireDepartment, Color(0xFFFFEDE2), Color(0xFFD97236))
    "streak_7" -> AchievementVisualSpec(Icons.Rounded.Bolt, Color(0xFFE5F0FB), Color(0xFF4280B5))
    "streak_21" -> AchievementVisualSpec(Icons.Rounded.Spa, Color(0xFFE3F2EA), MontraColors.ForestPrimary)
    "streak_30" -> AchievementVisualSpec(Icons.Rounded.WorkspacePremium, Color(0xFFFFF1D6), Color(0xFFE29D28))
    "streak_100" -> AchievementVisualSpec(Icons.Rounded.EmojiEvents, Color(0xFFFDEFD7), Color(0xFFD1861E))
    "checkins_100" -> AchievementVisualSpec(Icons.Rounded.EventAvailable, Color(0xFFE2F2E8), MontraColors.ForestPrimary)
    "deep_focus_10h" -> AchievementVisualSpec(Icons.Rounded.SelfImprovement, Color(0xFFE6EEFA), Color(0xFF4A7BB7))
    "mantra_keeper" -> AchievementVisualSpec(Icons.Rounded.AutoAwesome, Color(0xFFFFF2DB), Color(0xFFDF9B2F))
    else -> AchievementVisualSpec(Icons.Rounded.Star, Color(0xFFE4F2EB), MontraColors.ForestPrimary)
}
