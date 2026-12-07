package com.montra.app.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing

/**
 * Full-bleed botanical ivory canvas with delicate sage leaf curves in the corners.
 */
@Composable
fun MontraBotanicalBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bg = MaterialTheme.colorScheme.background
    val washColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    val leafColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft organic hill wash behind top header
            drawCircle(
                color = washColor,
                radius = w * 0.62f,
                center = Offset(w * 0.85f, h * 0.03f)
            )
            drawCircle(
                color = washColor.copy(alpha = 0.25f),
                radius = w * 0.50f,
                center = Offset(w * 0.12f, h * 0.72f)
            )

            // Subtle botanical leaf accents at bottom edges
            val bottomLeftLeaf = Path().apply {
                moveTo(0f, h * 0.82f)
                cubicTo(w * 0.14f, h * 0.79f, w * 0.20f, h * 0.89f, w * 0.08f, h * 0.96f)
                lineTo(0f, h * 0.96f)
                close()
            }
            drawPath(bottomLeftLeaf, color = leafColor)

            val bottomRightLeaf = Path().apply {
                moveTo(w, h * 0.76f)
                cubicTo(w * 0.84f, h * 0.78f, w * 0.81f, h * 0.89f, w * 0.95f, h * 0.94f)
                lineTo(w, h * 0.94f)
                close()
            }
            drawPath(bottomRightLeaf, color = leafColor)
        }
        content()
    }
}

/**
 * Layered calm mountain sunrise artwork with seated contemplative silhouette for the Home hero banner.
 */
@Composable
fun SunriseHeroArtwork(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Warm morning sun halo (shifted right so greeting text sits cleanly on ivory)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFF6D693).copy(alpha = 0.72f),
                    Color(0xFFF6D693).copy(alpha = 0.0f)
                ),
                center = Offset(w * 0.80f, h * 0.34f),
                radius = h * 0.45f
            ),
            radius = h * 0.45f,
            center = Offset(w * 0.80f, h * 0.34f)
        )
        drawCircle(
            color = Color(0xFFF3CA7A).copy(alpha = 0.82f),
            radius = h * 0.15f,
            center = Offset(w * 0.80f, h * 0.34f)
        )

        // Distant mist ridge (kept lower on left so multi-line greetings stay on bright sky)
        val farRidge = Path().apply {
            moveTo(0f, h * 0.78f)
            lineTo(w * 0.30f, h * 0.72f)
            lineTo(w * 0.52f, h * 0.74f)
            lineTo(w * 0.74f, h * 0.48f)
            lineTo(w, h * 0.64f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farRidge, color = Color(0xFFB5C7BD).copy(alpha = 0.55f))

        // Mid sage ridge
        val midRidge = Path().apply {
            moveTo(0f, h * 0.84f)
            lineTo(w * 0.28f, h * 0.74f)
            lineTo(w * 0.62f, h * 0.62f)
            lineTo(w, h * 0.76f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(midRidge, color = Color(0xFF7D9A89).copy(alpha = 0.75f))

        // Foreground cliff boulder on right
        val cliff = Path().apply {
            moveTo(w * 0.46f, h)
            cubicTo(w * 0.54f, h * 0.78f, w * 0.72f, h * 0.72f, w, h * 0.78f)
            lineTo(w, h)
            close()
        }
        drawPath(cliff, color = MontraColors.ForestPrimary)

        // Tranquil seated figure on the overlook
        val personX = w * 0.70f
        val personY = h * 0.64f
        // Torso
        drawRoundRect(
            color = Color(0xFF28434F),
            topLeft = Offset(personX - 11f, personY),
            size = Size(24f, 34f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        // Head
        drawCircle(
            color = Color(0xFF1F2B26),
            radius = 9.5f,
            center = Offset(personX + 1f, personY - 10f)
        )
    }
}

/**
 * Scenic nature lake & pine forest banner background for Focus & Sound.
 */
@Composable
fun MindfulLakeArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFDDE7E3), Color(0xFFF3E4BE))
            )
        )
        // Soft sun glow
        drawCircle(
            color = Color(0xFFF6D99A).copy(alpha = 0.65f),
            radius = h * 0.34f,
            center = Offset(w * 0.52f, h * 0.42f)
        )
        // Distant mountains (lower on left so title & subtitle sit on bright calm mist)
        val mtn = Path().apply {
            moveTo(0f, h * 0.72f)
            lineTo(w * 0.30f, h * 0.56f)
            lineTo(w * 0.56f, h * 0.68f)
            lineTo(w * 0.80f, h * 0.42f)
            lineTo(w, h * 0.58f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(mtn, color = Color(0xFF9BB3AA))
        // Calm lake reflection
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF698B80), Color(0xFF2E5B4B))
            ),
            topLeft = Offset(0f, h * 0.74f),
            size = Size(w, h * 0.26f)
        )
        // Foreground pine silhouettes on right
        val pine = Path().apply {
            moveTo(w * 0.82f, h * 0.16f)
            lineTo(w * 0.72f, h * 0.82f)
            lineTo(w * 0.92f, h * 0.82f)
            close()
        }
        drawPath(pine, color = MontraColors.ForestPrimary)
    }
}

/**
 * Botanical clipboard illustration + empty state layout matching the Tasks reference screen.
 */
@Composable
fun BotanicalEmptyState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (compact) MontraSpacing.md else MontraSpacing.lg,
                vertical = if (compact) 8.dp else MontraSpacing.lg
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
    ) {
        Canvas(modifier = Modifier.size(if (compact) 112.dp else 164.dp)) {
            val w = size.width
            val h = size.height

            // Soft sage halo behind clipboard
            drawCircle(
                color = MontraColors.SageWash.copy(alpha = 0.7f),
                radius = w * 0.38f,
                center = Offset(w * 0.50f, h * 0.52f)
            )

            // Left & right botanical leaves
            val leftLeaf = Path().apply {
                moveTo(w * 0.28f, h * 0.78f)
                cubicTo(w * 0.08f, h * 0.64f, w * 0.10f, h * 0.42f, w * 0.25f, h * 0.38f)
                cubicTo(w * 0.34f, h * 0.52f, w * 0.34f, h * 0.68f, w * 0.28f, h * 0.78f)
                close()
            }
            drawPath(leftLeaf, color = MontraColors.SageMuted.copy(alpha = 0.75f))

            val rightLeaf = Path().apply {
                moveTo(w * 0.72f, h * 0.78f)
                cubicTo(w * 0.92f, h * 0.64f, w * 0.90f, h * 0.42f, w * 0.75f, h * 0.38f)
                cubicTo(w * 0.66f, h * 0.52f, w * 0.66f, h * 0.68f, w * 0.72f, h * 0.78f)
                close()
            }
            drawPath(rightLeaf, color = MontraColors.MintGradientStart.copy(alpha = 0.75f))

            // Clipboard backing
            drawRoundRect(
                color = MontraColors.ForestPrimary,
                topLeft = Offset(w * 0.27f, h * 0.20f),
                size = Size(w * 0.46f, h * 0.62f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            // White sheet
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.31f, h * 0.25f),
                size = Size(w * 0.38f, h * 0.52f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // Top clip
            drawRoundRect(
                color = Color(0xFF9EB5A8),
                topLeft = Offset(w * 0.41f, h * 0.15f),
                size = Size(w * 0.18f, h * 0.09f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // Check lines
            listOf(0.36f, 0.48f, 0.60f).forEach { yPct ->
                drawCircle(
                    color = MontraColors.MintGradientStart,
                    radius = w * 0.032f,
                    center = Offset(w * 0.39f, h * yPct)
                )
                drawLine(
                    color = Color(0xFFD1DDD6),
                    start = Offset(w * 0.46f, h * yPct),
                    end = Offset(w * 0.63f, h * yPct),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(MontraSpacing.pillCorner),
                modifier = Modifier.heightIn(min = 50.dp),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
