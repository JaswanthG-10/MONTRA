package com.montra.app.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(MontraSpacing.cardCorner),
        color = containerColor,
        tonalElevation = 1.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(MontraSpacing.md), content = content)
    }
}

@Composable
fun MontraProgressRing(
    progress: Float,
    percentageText: String,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    strokeWidth: Dp = 7.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 350),
        label = "progress_ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = MaterialTheme.colorScheme.primary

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
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = percentageText,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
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
        MontraColors.Eucalyptus,
        MontraColors.Terracotta,
        MontraColors.AmberSand,
        MontraColors.SageTeal,
        MontraColors.IndigoMist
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
