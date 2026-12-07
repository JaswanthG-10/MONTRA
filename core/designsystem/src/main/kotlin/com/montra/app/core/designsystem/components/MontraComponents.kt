package com.montra.app.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MontraCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    cornerRadius: Dp = MontraSpacing.cardCorner,
    contentPadding: PaddingValues = PaddingValues(MontraSpacing.md),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = MontraColors.AmbientShadow,
                spotColor = MontraColors.AmbientShadow
            ),
        shape = shape,
        color = containerColor,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun MontraPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(MontraSpacing.pillCorner))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(MontraSpacing.pillCorner),
        color = bg
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg
            )
        }
    }
}

@Composable
fun MontraProgressRing(
    progress: Float,
    percentageText: String,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    strokeWidth: Dp = 8.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420),
        label = "progress_ring"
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
        modifier = modifier
            .size(size)
            .semantics { contentDescription = accessibilityLabel },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animated > 0.005f) {
                rotate(degrees = -90f) {
                    drawArc(
                        brush = gradient,
                        startAngle = 0f,
                        sweepAngle = 360f * animated,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }
        }
        Text(
            text = percentageText,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

data class ChartBarPoint(
    val label: String,
    val fraction: Float, // 0f..1f
    val percentage: Int
)

@Composable
fun MontraGradientBarChart(
    points: List<ChartBarPoint>,
    modifier: Modifier = Modifier,
    barHeight: Dp = 132.dp
) {
    if (points.isEmpty()) return
    val defaultSelected = points.indices.maxByOrNull { points[it].fraction } ?: points.lastIndex
    var selectedIdx by remember(points) { mutableIntStateOf(defaultSelected) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight + 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEachIndexed { idx, point ->
                val isSelected = idx == selectedIdx
                val animatedFraction by animateFloatAsState(
                    targetValue = point.fraction.coerceIn(0.08f, 1f),
                    animationSpec = tween(durationMillis = 380),
                    label = "bar_$idx"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedIdx = idx }
                        .semantics {
                            contentDescription = "${point.label}: ${point.percentage} percent"
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (isSelected) {
                        Surface(
                            color = MontraColors.BotanicalDeep,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${point.percentage}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    } else {
                        Spacer(Modifier.height(26.dp))
                    }

                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(barHeight * animatedFraction)
                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = if (isSelected) {
                                        listOf(MontraColors.ForestPrimary, MontraColors.MintGradientStart)
                                    } else {
                                        listOf(
                                            MontraColors.MintGradientStart.copy(alpha = 0.85f),
                                            MontraColors.MintGradientStart.copy(alpha = 0.35f)
                                        )
                                    }
                                )
                            )
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = point.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CelebrationBurstOverlay(
    triggerKey: Int,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled || triggerKey == 0) return

    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 750))
    }

    val palette = listOf(
        MontraColors.ForestPrimary,
        MontraColors.MintGradientStart,
        MontraColors.HoneyGold,
        MontraColors.Terracotta,
        MontraColors.SageMuted
    )

    if (progress.value < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val cx = size.width / 2f
            val cy = size.height * 0.28f
            val maxRadius = size.minDimension * 0.42f
            val count = 18
            for (i in 0 until count) {
                val angle = (2.0 * Math.PI * i) / count
                val dist = maxRadius * t * (0.65f + (i % 3) * 0.18f)
                val x = cx + (cos(angle) * dist).toFloat()
                val y = cy + (sin(angle) * dist).toFloat() + (t * t * 40f)
                drawCircle(
                    color = palette[i % palette.size].copy(alpha = (1f - t).coerceIn(0f, 1f)),
                    radius = (6f - 3f * t).coerceAtLeast(1.5f),
                    center = Offset(x, y)
                )
            }
        }
    }
}
