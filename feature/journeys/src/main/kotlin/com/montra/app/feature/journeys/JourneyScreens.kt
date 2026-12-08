package com.montra.app.feature.journeys

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.GrowthPathHeroArtwork
import com.montra.app.core.designsystem.components.JourneyDetailHeroArtwork
import com.montra.app.core.designsystem.components.JourneyStageArtwork
import com.montra.app.core.designsystem.components.JourneyTaskMiniArtwork
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraPlusJakartaSans
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.Challenge
import com.montra.app.core.domain.model.ChallengeProgress
import com.montra.app.core.domain.model.ChallengeStatus
import com.montra.app.core.ui.LocalStrings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class JourneyCategoryVisual(
    val iconWellColor: Color,
    val badgeBgColor: Color,
    val accentColor: Color
)

@Composable
fun JourneysScreen(
    onOpenJourney: (String) -> Unit,
    viewModel: JourneysViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val challenges = remember(state.challenges) { state.challenges.distinctBy { it.id } }
    val active = remember(challenges, state.progressById) {
        challenges.filter { state.progressById[it.id]?.status == ChallengeStatus.ACTIVE }
    }
    val featuredTargetId = active.firstOrNull()?.id ?: challenges.firstOrNull()?.id
    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas

    MontraBotanicalBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = MontraSpacing.md,
                end = MontraSpacing.md,
                top = 14.dp,
                bottom = MontraSpacing.listBottomClearance
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1 & 2. Clean Editorial Header with decorative sparkle button
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.journeysTitle,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = MontraPlusJakartaSans,
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = s.journeysSubtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        // Subtle curved organic underline matching reference
                        Canvas(
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .size(width = 56.dp, height = 5.dp)
                        ) {
                            val underline = Path().apply {
                                moveTo(0f, size.height * 0.75f)
                                quadraticTo(size.width * 0.50f, 0f, size.width, size.height * 0.65f)
                            }
                            drawPath(
                                path = underline,
                                color = MontraColors.ForestPrimary.copy(alpha = 0.72f),
                                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (isLight) Color(0xFFE2EFE7)
                                else MaterialTheme.colorScheme.primaryContainer
                            )
                            .clickable(enabled = featuredTargetId != null) {
                                featuredTargetId?.let(onOpenJourney)
                            }
                            .semantics { contentDescription = s.openFeaturedJourneyDesc },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 3. "Your Growth Path" Illustrated Hero Banner
            item {
                GrowthPathHeroBanner(
                    label = s.yourGrowthPathLabel,
                    heading = s.heroGrowthHeading,
                    description = s.heroGrowthDescription,
                    actionDescription = s.openFeaturedJourneyDesc,
                    isLight = isLight,
                    onClick = { featuredTargetId?.let(onOpenJourney) }
                )
            }

            // Preserved Active Journey quick-resume strip when a user is mid-journey
            if (active.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(top = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = s.activeJourneyLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        active.forEach { ch ->
                            val prog = state.progressById[ch.id]
                            val doneDays = prog?.completedDays?.size ?: 0
                            MontraCard(
                                modifier = Modifier.clickable { onOpenJourney(ch.id) },
                                containerColor = if (isLight) Color(0xFFE7F2EB) else MaterialTheme.colorScheme.primaryContainer,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = s.challengeTitle(ch.id, ch.title),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        Text(
                                            text = s.dayOfFormat.format(prog?.currentDay ?: 1, ch.totalDays, doneDays),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (doneDays / ch.totalDays.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }

            // 4. All 11 Redesigned Journey Program Cards
            items(challenges, key = { it.id }) { challenge ->
                JourneyProgramCard(
                    challenge = challenge,
                    progress = state.progressById[challenge.id],
                    title = s.challengeTitle(challenge.id, challenge.title),
                    subtitle = s.challengeSubtitle(challenge.id, challenge.subtitle),
                    durationBadgeText = s.durationDaysFormat.format(challenge.totalDays),
                    completedLabel = s.completed,
                    isLight = isLight,
                    onClick = { onOpenJourney(challenge.id) }
                )
            }
        }
    }
}

@Composable
private fun GrowthPathHeroBanner(
    label: String,
    heading: String,
    description: String,
    actionDescription: String,
    isLight: Boolean,
    onClick: () -> Unit
) {
    val heroShape = RoundedCornerShape(24.dp)
    val gradientColors = if (isLight) {
        listOf(Color(0xFFF3FAF5), Color(0xFFE0F1E7), Color(0xFFC9E6D4))
    } else {
        listOf(Color(0xFF1F2F27), Color(0xFF1A2A22), Color(0xFF233B2E))
    }

    Surface(
        onClick = onClick,
        shape = heroShape,
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (isLight) Color(0xFFD0E4D8) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 168.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 168.dp)
                .clip(heroShape)
                .background(Brush.horizontalGradient(gradientColors))
        ) {
            GrowthPathHeroArtwork(
                darkTheme = !isLight,
                modifier = Modifier.matchParentSize()
            )

            val scrimBase = gradientColors.first()
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                scrimBase.copy(alpha = 0.94f),
                                scrimBase.copy(alpha = 0.80f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.60f)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = if (isLight) Color(0xFFE1F1D3) else MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF91CA58)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (isLight) Color(0xFF244332) else MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isLight) Color(0xFF162820) else MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
                    ),
                    color = if (isLight) Color(0xFF33493F) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .size(38.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(MontraColors.BotanicalDeep)
                    .semantics { contentDescription = actionDescription },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun JourneyProgramCard(
    challenge: Challenge,
    progress: ChallengeProgress?,
    title: String,
    subtitle: String,
    durationBadgeText: String,
    completedLabel: String,
    isLight: Boolean,
    onClick: () -> Unit
) {
    val visual = resolveJourneyVisual(challenge.id, isLight)
    val shape = RoundedCornerShape(22.dp)
    val isCompleted = progress?.status == ChallengeStatus.COMPLETED || (progress?.timesCompleted ?: 0) > 0

    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isLight) MontraColors.WarmSandBorder.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Unique illustrated pastel circle icon
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(visual.iconWellColor),
                contentAlignment = Alignment.Center
            ) {
                JourneyIllustratedArtwork(
                    challengeId = challenge.id,
                    accentColor = visual.accentColor,
                    modifier = Modifier.size(34.dp)
                )
            }

            // Title & description
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Duration "30 days" pastel badge + arrow
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = visual.badgeBgColor,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DateRange,
                            contentDescription = null,
                            tint = visual.accentColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = durationBadgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = visual.accentColor,
                            maxLines = 1
                        )
                    }
                }

                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = completedLabel,
                        tint = MontraColors.ForestPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun resolveJourneyVisual(challengeId: String, isLight: Boolean): JourneyCategoryVisual {
    if (!isLight) {
        val accent = when (challengeId) {
            "restful_nights" -> Color(0xFFB5ACF7)
            "unrushed_mornings" -> Color(0xFFF6C65B)
            "deep_focus_reset", "clear_desk_mind" -> Color(0xFF7CC49E)
            "nourish_gently" -> Color(0xFFA7DC6F)
            "exhale_and_unwind" -> Color(0xFF7EC4F2)
            "quiet_confidence", "mindful_moments" -> Color(0xFFC4A7F2)
            "screen_sunset", "hydration_vitality" -> Color(0xFF6DD1CC)
            "move_every_day" -> Color(0xFF74CF8E)
            else -> Color(0xFF7CC49E)
        }
        return JourneyCategoryVisual(
            iconWellColor = accent.copy(alpha = 0.18f),
            badgeBgColor = accent.copy(alpha = 0.16f),
            accentColor = accent
        )
    }

    return when (challengeId) {
        // Sleep: Lavender
        "restful_nights" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFEDE9FB),
            badgeBgColor = Color(0xFFECE8FA),
            accentColor = Color(0xFF5D53BA)
        )
        // Morning: Warm yellow
        "unrushed_mornings" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFFFF4D6),
            badgeBgColor = Color(0xFFFCEFD2),
            accentColor = Color(0xFFB9750E)
        )
        // Focus: Mint green
        "deep_focus_reset" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFE1F4EC),
            badgeBgColor = Color(0xFFE2F3EC),
            accentColor = Color(0xFF1A7557)
        )
        // Nutrition: Soft lime
        "nourish_gently" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFEDF6DB),
            badgeBgColor = Color(0xFFECF5DA),
            accentColor = Color(0xFF4F8922)
        )
        // Breathing: Light blue
        "exhale_and_unwind" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFE3F2FC),
            badgeBgColor = Color(0xFFE3F1FA),
            accentColor = Color(0xFF2D76AA)
        )
        // Confidence: Pale purple
        "quiet_confidence" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFF2EAF9),
            badgeBgColor = Color(0xFFF1E8F8),
            accentColor = Color(0xFF774FB5)
        )
        // Screen habits: Soft teal
        "screen_sunset" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFE0F2F1),
            badgeBgColor = Color(0xFFE0F1F0),
            accentColor = Color(0xFF217573)
        )
        // Movement: Green
        "move_every_day" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFE3F4E9),
            badgeBgColor = Color(0xFFE2F2E8),
            accentColor = Color(0xFF227947)
        )
        // Workspace clarity / Focus: Mint green
        "clear_desk_mind" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFE4F3EC),
            badgeBgColor = Color(0xFFE3F3EB),
            accentColor = Color(0xFF1E7052)
        )
        // Mindfulness: Soft lavender-purple
        "mindful_moments" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFECEAF9),
            badgeBgColor = Color(0xFFECE9F8),
            accentColor = Color(0xFF5F54B2)
        )
        // Hydration: Soft teal
        "hydration_vitality" -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFDFF1F4),
            badgeBgColor = Color(0xFFDFF1F3),
            accentColor = Color(0xFF217386)
        )
        else -> JourneyCategoryVisual(
            iconWellColor = Color(0xFFE2F2E9),
            badgeBgColor = Color(0xFFE2F2E9),
            accentColor = MontraColors.ForestPrimary
        )
    }
}

@Composable
private fun JourneyIllustratedArtwork(
    challengeId: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (challengeId) {
            "restful_nights" -> {
                // Crescent moon + two twinkling sparkles
                val moon = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(w * 0.22f, h * 0.20f, w * 0.78f, h * 0.78f))
                }
                val cutout = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(w * 0.42f, h * 0.14f, w * 0.92f, h * 0.64f))
                }
                val crescent = Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, moon, cutout)
                drawPath(crescent, color = accentColor)
                drawCircle(accentColor.copy(alpha = 0.7f), radius = w * 0.055f, center = Offset(w * 0.74f, h * 0.30f))
                drawCircle(accentColor.copy(alpha = 0.55f), radius = w * 0.035f, center = Offset(w * 0.80f, h * 0.46f))
            }
            "unrushed_mornings" -> {
                // Warm sun core + 8 soft rays
                val rayColor = Color(0xFFF3B12D)
                drawCircle(rayColor, radius = w * 0.23f, center = Offset(cx, cy))
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0)
                    val sx = cx + (w * 0.31f) * cos(angle).toFloat()
                    val sy = cy + (w * 0.31f) * sin(angle).toFloat()
                    val ex = cx + (w * 0.43f) * cos(angle).toFloat()
                    val ey = cy + (w * 0.43f) * sin(angle).toFloat()
                    drawLine(rayColor, Offset(sx, sy), Offset(ex, ey), strokeWidth = 4.2f, cap = StrokeCap.Round)
                }
            }
            "deep_focus_reset" -> {
                // Target bullseye + diagonal dart
                drawCircle(accentColor, radius = w * 0.36f, center = Offset(cx, cy), style = Stroke(width = 4.5f))
                drawCircle(accentColor, radius = w * 0.19f, center = Offset(cx, cy), style = Stroke(width = 4.2f))
                drawCircle(accentColor, radius = w * 0.075f, center = Offset(cx, cy))
                drawLine(accentColor, Offset(cx, cy), Offset(w * 0.86f, h * 0.16f), strokeWidth = 3.8f, cap = StrokeCap.Round)
            }
            "nourish_gently" -> {
                // Stem + twin lime leaves
                drawLine(accentColor, Offset(cx, h * 0.82f), Offset(cx, h * 0.40f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                val leftLeaf = Path().apply {
                    moveTo(cx, h * 0.54f)
                    cubicTo(w * 0.20f, h * 0.52f, w * 0.18f, h * 0.26f, cx, h * 0.34f)
                    close()
                }
                val rightLeaf = Path().apply {
                    moveTo(cx, h * 0.48f)
                    cubicTo(w * 0.82f, h * 0.45f, w * 0.84f, h * 0.20f, cx, h * 0.28f)
                    close()
                }
                drawPath(leftLeaf, color = Color(0xFF72B638))
                drawPath(rightLeaf, color = Color(0xFF569424))
            }
            "exhale_and_unwind" -> {
                // Three smooth swirling wind waves
                val lines = listOf(0.32f to 0.72f, 0.52f to 0.82f, 0.72f to 0.64f)
                lines.forEach { (yPct, endX) ->
                    val wave = Path().apply {
                        moveTo(w * 0.16f, h * yPct)
                        lineTo(w * endX, h * yPct)
                    }
                    drawPath(wave, color = accentColor, style = Stroke(width = 4.2f, cap = StrokeCap.Round))
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = 220f,
                        useCenter = false,
                        topLeft = Offset(w * (endX - 0.10f), h * (yPct - 0.12f)),
                        size = Size(w * 0.18f, h * 0.14f),
                        style = Stroke(width = 3.8f, cap = StrokeCap.Round)
                    )
                }
            }
            "quiet_confidence" -> {
                // Sparkling 4-point star emblem + subtle halo
                val star = Path().apply {
                    moveTo(cx, h * 0.14f)
                    quadraticTo(cx, cy, w * 0.86f, cy)
                    quadraticTo(cx, cy, cx, h * 0.86f)
                    quadraticTo(cx, cy, w * 0.14f, cy)
                    quadraticTo(cx, cy, cx, h * 0.14f)
                    close()
                }
                drawPath(star, color = accentColor)
                drawCircle(accentColor.copy(alpha = 0.65f), radius = w * 0.055f, center = Offset(w * 0.76f, h * 0.24f))
            }
            "screen_sunset" -> {
                // Calming phone frame with glowing horizon sun setting behind hill
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(w * 0.26f, h * 0.14f),
                    size = Size(w * 0.48f, h * 0.72f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 4f)
                )
                drawCircle(Color(0xFFE79B32), radius = w * 0.12f, center = Offset(cx, h * 0.50f))
                drawLine(accentColor, Offset(w * 0.30f, h * 0.60f), Offset(w * 0.70f, h * 0.60f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            }
            "move_every_day" -> {
                // Energetic green bolt + motion sparkles
                val bolt = Path().apply {
                    moveTo(w * 0.56f, h * 0.14f)
                    lineTo(w * 0.28f, h * 0.54f)
                    lineTo(w * 0.50f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.86f)
                    lineTo(w * 0.74f, h * 0.44f)
                    lineTo(w * 0.52f, h * 0.44f)
                    close()
                }
                drawPath(bolt, color = accentColor)
                drawCircle(accentColor.copy(alpha = 0.6f), radius = w * 0.045f, center = Offset(w * 0.76f, h * 0.24f))
            }
            "clear_desk_mind" -> {
                // Minimal organized sheets + check spark
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(w * 0.22f, h * 0.24f),
                    size = Size(w * 0.56f, h * 0.52f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 4f)
                )
                val check = Path().apply {
                    moveTo(w * 0.36f, h * 0.52f)
                    lineTo(w * 0.47f, h * 0.62f)
                    lineTo(w * 0.66f, h * 0.40f)
                }
                drawPath(check, color = accentColor, style = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            "mindful_moments" -> {
                // Three-petal calm lotus blossom
                val centerPetal = Path().apply {
                    moveTo(cx, h * 0.20f)
                    cubicTo(w * 0.66f, h * 0.40f, w * 0.64f, h * 0.72f, cx, h * 0.78f)
                    cubicTo(w * 0.36f, h * 0.72f, w * 0.34f, h * 0.40f, cx, h * 0.20f)
                    close()
                }
                val leftPetal = Path().apply {
                    moveTo(w * 0.22f, h * 0.40f)
                    cubicTo(w * 0.36f, h * 0.48f, w * 0.44f, h * 0.70f, cx, h * 0.78f)
                    cubicTo(w * 0.26f, h * 0.76f, w * 0.16f, h * 0.58f, w * 0.22f, h * 0.40f)
                    close()
                }
                val rightPetal = Path().apply {
                    moveTo(w * 0.78f, h * 0.40f)
                    cubicTo(w * 0.64f, h * 0.48f, w * 0.56f, h * 0.70f, cx, h * 0.78f)
                    cubicTo(w * 0.74f, h * 0.76f, w * 0.84f, h * 0.58f, w * 0.78f, h * 0.40f)
                    close()
                }
                drawPath(leftPetal, color = accentColor.copy(alpha = 0.65f))
                drawPath(rightPetal, color = accentColor.copy(alpha = 0.65f))
                drawPath(centerPetal, color = accentColor)
            }
            "hydration_vitality" -> {
                // Pure water drop with highlight gleam
                val drop = Path().apply {
                    moveTo(cx, h * 0.16f)
                    cubicTo(w * 0.78f, h * 0.46f, w * 0.78f, h * 0.82f, cx, h * 0.84f)
                    cubicTo(w * 0.22f, h * 0.82f, w * 0.22f, h * 0.46f, cx, h * 0.16f)
                    close()
                }
                drawPath(drop, color = accentColor)
                drawArc(
                    color = Color.White.copy(alpha = 0.85f),
                    startAngle = 120f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(w * 0.34f, h * 0.46f),
                    size = Size(w * 0.22f, h * 0.26f),
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                )
            }
            else -> {
                drawCircle(accentColor, radius = w * 0.30f, center = Offset(cx, cy))
            }
        }
    }
}

private object JourneyDetailPalette {
    val Emerald = Color(0xFF087F5B)
    val SoftMint = Color(0xFFDDF5E9)
    val OffWhiteBg = Color(0xFFFAFAF6)
    val DeepCharcoal = Color(0xFF17221F)
    val UpcomingGrey = Color(0xFFEEEEEC)
    val MutedDisabledBg = Color(0xFFD9E3DD)
    val MutedDisabledText = Color(0xFF53665E)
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
    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas

    val bgCanvas = if (isLight) JourneyDetailPalette.OffWhiteBg else MaterialTheme.colorScheme.background
    val primaryEmerald = if (isLight) JourneyDetailPalette.Emerald else MaterialTheme.colorScheme.primary
    val softMint = if (isLight) JourneyDetailPalette.SoftMint else MaterialTheme.colorScheme.primaryContainer
    val inkPrimary = if (isLight) JourneyDetailPalette.DeepCharcoal else MaterialTheme.colorScheme.onSurface
    val cardSurface = if (isLight) Color.White else MaterialTheme.colorScheme.surface

    val resolvedTitle = detail.challenge?.let { s.challengeTitle(it.id, it.title) } ?: s.navJourneys
    val resolvedSubtitle = detail.challenge?.let { s.challengeSubtitle(it.id, it.subtitle) }.orEmpty()
    val dayObj = detail.days.firstOrNull { it.dayNumber == detail.selectedDay }
    val completedDays = detail.progress?.completedDays.orEmpty()
    val checkedTasks = detail.progress?.dayTasksState?.get(detail.selectedDay).orEmpty()
    val totalDays = detail.challenge?.totalDays ?: 30
    val currentActiveDay = detail.progress?.currentDay ?: 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgCanvas)
    ) {
        // Subtle ambient corner botanical glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = softMint.copy(alpha = if (isLight) 0.45f else 0.16f),
                radius = size.width * 0.48f,
                center = Offset(size.width * 0.96f, size.height * 0.24f)
            )
            drawCircle(
                color = softMint.copy(alpha = if (isLight) 0.35f else 0.12f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.04f, size.height * 0.72f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // 1. Clean Top Action Bar (Circular Back + Soft Mint Restart Pill)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isLight) Color(0xFFEEF1ED) else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.back,
                            tint = inkPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    onClick = { viewModel.restart(challengeId) },
                    shape = RoundedCornerShape(22.dp),
                    color = softMint
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = inkPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = s.restart,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = inkPrimary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 2. Hero Header (Relevant Illustration + Prominent Title + Subtitle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    JourneyDetailHeroArtwork(
                        challengeId = challengeId,
                        darkTheme = !isLight,
                        modifier = Modifier.size(92.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = resolvedTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 24.sp,
                                lineHeight = 29.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = inkPrimary
                        )
                        if (resolvedSubtitle.isNotBlank()) {
                            Text(
                                text = resolvedSubtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 3. 30-Day Progress Tracker Card (7-Column Grid)
                val dayNumbers = remember(detail.days, totalDays) {
                    if (detail.days.isNotEmpty()) detail.days.map { it.dayNumber }
                    else (1..totalDays).toList()
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardSurface,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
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
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(softMint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DateRange,
                                        contentDescription = null,
                                        tint = primaryEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = s.progressMapTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = s.progressDaysCountFormat.format(completedDays.size, totalDays),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = primaryEmerald
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            dayNumbers.chunked(7).forEach { weekRow ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    weekRow.forEach { dayNum ->
                                        val isDone = dayNum in completedDays
                                        val isSelected = dayNum == detail.selectedDay
                                        val isCurrent = dayNum == currentActiveDay && !isDone
                                        DayGridCell(
                                            dayNumber = dayNum,
                                            isCompleted = isDone,
                                            isHighlighted = isSelected || isCurrent,
                                            isSelected = isSelected,
                                            primaryEmerald = primaryEmerald,
                                            softMint = softMint,
                                            upcomingBg = if (isLight) JourneyDetailPalette.UpcomingGrey else MaterialTheme.colorScheme.surfaceVariant,
                                            inkPrimary = inkPrimary,
                                            completedDesc = s.completed,
                                            onClick = { viewModel.selectDay(dayNum) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(7 - weekRow.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // 4 & 5 & 6. Stage Card + Today's Journey Tasks + Complete Day X Button
                if (dayObj != null) {
                    val isDayDone = dayObj.dayNumber in completedDays
                    val allTasksChecked = dayObj.tasks.isEmpty() || dayObj.tasks.indices.all { it in checkedTasks }

                    // 4. Stage Information Card (Soft mint + vertical emerald accent bar + botanical artwork)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = if (isLight) {
                                            listOf(Color(0xFFE7F7EF), Color(0xFFF3FBF7))
                                        } else {
                                            listOf(softMint.copy(alpha = 0.72f), cardSurface)
                                        }
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(primaryEmerald)
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = s.stageBannerTitleFormat.format(dayObj.stageNumber, dayObj.stageTitle),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = inkPrimary,
                                        modifier = Modifier.weight(1f, fill = false),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        color = primaryEmerald,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = s.dayPillFormat.format(dayObj.dayNumber),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = dayObj.guidanceNote,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            JourneyStageArtwork(
                                stageNumber = dayObj.stageNumber,
                                darkTheme = !isLight,
                                modifier = Modifier.size(width = 62.dp, height = 56.dp)
                            )
                        }
                    }

                    // 5. Today's Journey Tasks
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(primaryEmerald),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = s.todaysJourneyTasks,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = inkPrimary
                                )
                            }
                            if (dayObj.tasks.size > 1) {
                                Text(
                                    text = "${checkedTasks.size}/${dayObj.tasks.size}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = primaryEmerald
                                )
                            }
                        }

                        dayObj.tasks.forEachIndexed { idx, taskText ->
                            val checked = idx in checkedTasks
                            Surface(
                                onClick = { viewModel.toggleTask(challengeId, dayObj.dayNumber, idx) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (checked && isLight) Color(0xFFF6FBF8) else cardSurface,
                                shadowElevation = 2.dp,
                                border = BorderStroke(
                                    width = if (checked) 1.dp else 0.5.dp,
                                    color = if (checked) primaryEmerald.copy(alpha = 0.35f)
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 60.dp)
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(
                                                if (checked) primaryEmerald else Color.Transparent
                                            )
                                            .border(
                                                width = 2.dp,
                                                color = if (checked) primaryEmerald else inkPrimary.copy(alpha = 0.65f),
                                                shape = RoundedCornerShape(7.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (checked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = s.completed,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = taskText,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 14.5.sp,
                                            lineHeight = 20.sp,
                                            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else inkPrimary,
                                        modifier = Modifier
                                            .weight(1f)
                                            .alpha(if (checked) 0.72f else 1f)
                                    )

                                    JourneyTaskMiniArtwork(
                                        challengeId = challengeId,
                                        accentColor = primaryEmerald,
                                        modifier = Modifier.size(width = 48.dp, height = 40.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(2.dp))

                    // 6. Prominent Full-Width Complete Day X Button (Disabled / Enabled / Completed states)
                    val buttonBg = when {
                        isDayDone -> softMint
                        allTasksChecked -> primaryEmerald
                        isLight -> JourneyDetailPalette.MutedDisabledBg
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val buttonFg = when {
                        isDayDone -> primaryEmerald
                        allTasksChecked -> Color.White
                        isLight -> JourneyDetailPalette.MutedDisabledText
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val buttonBorder = if (isDayDone) BorderStroke(1.2.dp, primaryEmerald.copy(alpha = 0.55f)) else null

                    Surface(
                        onClick = { viewModel.completeDay(challengeId, dayObj.dayNumber) },
                        enabled = !isDayDone && allTasksChecked,
                        shape = RoundedCornerShape(28.dp),
                        color = buttonBg,
                        border = buttonBorder,
                        shadowElevation = if (!isDayDone && allTasksChecked) 4.dp else 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = if (isDayDone) s.dayCompletedBtnFormat.format(dayObj.dayNumber)
                                else s.completeDayBtnFormat.format(dayObj.dayNumber),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = buttonFg,
                                modifier = Modifier.align(Alignment.Center)
                            )
                            Icon(
                                imageVector = if (isDayDone) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = buttonFg,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(22.dp)
                            )
                        }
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

@Composable
private fun DayGridCell(
    dayNumber: Int,
    isCompleted: Boolean,
    isHighlighted: Boolean,
    isSelected: Boolean,
    primaryEmerald: Color,
    softMint: Color,
    upcomingBg: Color,
    inkPrimary: Color,
    completedDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .sizeIn(maxWidth = 42.dp, maxHeight = 42.dp)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "$dayNumber${if (isCompleted) " $completedDesc" else ""}"
            },
        contentAlignment = Alignment.Center
    ) {
        val circleBg = when {
            isCompleted -> primaryEmerald
            isHighlighted -> softMint
            else -> upcomingBg
        }
        val textColor = when {
            isCompleted -> Color.White
            isHighlighted -> primaryEmerald
            else -> inkPrimary
        }
        val borderModifier = when {
            isSelected && !isCompleted -> Modifier.border(2.dp, primaryEmerald, CircleShape)
            isHighlighted && !isCompleted -> Modifier.border(1.2.dp, primaryEmerald.copy(alpha = 0.5f), CircleShape)
            else -> Modifier
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .clip(CircleShape)
                .background(circleBg)
                .then(borderModifier),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.5.sp,
                    fontWeight = if (isCompleted || isHighlighted) FontWeight.Bold else FontWeight.Medium
                ),
                color = textColor,
                maxLines = 1
            )
        }

        if (isCompleted) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(primaryEmerald),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}
