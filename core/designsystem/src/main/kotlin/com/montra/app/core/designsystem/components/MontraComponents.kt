package com.montra.app.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
import com.montra.app.core.designsystem.theme.MontraTextStyles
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
                elevation = 2.dp,
                shape = shape,
                ambientColor = MontraColors.AmbientShadow,
                spotColor = MontraColors.AmbientShadow
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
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
            style = MontraTextStyles.progressRingPercent,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
    barHeight: Dp = 128.dp
) {
    if (points.isEmpty()) return
    val defaultSelected = points.indices.maxByOrNull { points[it].fraction } ?: points.lastIndex
    var selectedIdx by remember(points) { mutableIntStateOf(defaultSelected) }
    val dashedLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)

    Box(modifier = modifier.fillMaxWidth()) {
        // Horizontal dashed reference line behind the upper quarter of the bars
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 34.dp)
                .height(barHeight)
        ) {
            val guideY = size.height * 0.25f
            drawLine(
                color = dashedLineColor,
                start = Offset(0f, guideY),
                end = Offset(size.width, guideY),
                strokeWidth = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight + 66.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEachIndexed { idx, point ->
                val isSelected = idx == selectedIdx
                val animatedFraction by animateFloatAsState(
                    targetValue = if (point.fraction <= 0.01f) 0.08f else point.fraction.coerceIn(0.14f, 1f),
                    animationSpec = tween(durationMillis = 420),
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
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                color = MontraColors.BotanicalDeep,
                                shape = RoundedCornerShape(10.dp),
                                shadowElevation = 2.dp
                            ) {
                                Text(
                                    text = "${point.percentage}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Canvas(modifier = Modifier.size(width = 8.dp, height = 4.dp)) {
                                val caret = Path().apply {
                                    moveTo(0f, 0f)
                                    lineTo(size.width, 0f)
                                    lineTo(size.width / 2f, size.height)
                                    close()
                                }
                                drawPath(caret, color = MontraColors.BotanicalDeep)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    } else {
                        Spacer(Modifier.height(30.dp))
                    }

                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(barHeight),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(trackColor)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(barHeight * animatedFraction)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = when {
                                            point.fraction <= 0.01f -> listOf(
                                                MontraColors.MintGradientStart.copy(alpha = 0.35f),
                                                MontraColors.MintGradientStart.copy(alpha = 0.20f)
                                            )
                                            isSelected -> listOf(
                                                MontraColors.ForestPrimary,
                                                MontraColors.MintGradientStart
                                            )
                                            else -> listOf(
                                                MontraColors.ForestPrimary.copy(alpha = 0.85f),
                                                MontraColors.MintGradientStart.copy(alpha = 0.50f)
                                            )
                                        }
                                    )
                                )
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = point.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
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
