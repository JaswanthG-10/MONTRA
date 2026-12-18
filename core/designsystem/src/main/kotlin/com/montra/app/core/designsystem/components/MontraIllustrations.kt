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
import androidx.compose.ui.graphics.StrokeJoin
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            content()
        }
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
                center = Offset(w * 0.84f, h * 0.30f),
                radius = h * 0.44f
            ),
            radius = h * 0.44f,
            center = Offset(w * 0.84f, h * 0.30f)
        )
        drawCircle(
            color = Color(0xFFF3CA7A).copy(alpha = 0.84f),
            radius = h * 0.14f,
            center = Offset(w * 0.84f, h * 0.30f)
        )

        // Distant mist ridge (pushed low and right so left greeting sits cleanly above skyline)
        val farRidge = Path().apply {
            moveTo(0f, h * 0.88f)
            lineTo(w * 0.38f, h * 0.82f)
            lineTo(w * 0.58f, h * 0.78f)
            lineTo(w * 0.78f, h * 0.46f)
            lineTo(w, h * 0.60f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farRidge, color = Color(0xFFB5C7BD).copy(alpha = 0.48f))

        // Mid sage ridge
        val midRidge = Path().apply {
            moveTo(w * 0.18f, h)
            lineTo(w * 0.44f, h * 0.82f)
            lineTo(w * 0.70f, h * 0.62f)
            lineTo(w, h * 0.74f)
            lineTo(w, h)
            close()
        }
        drawPath(midRidge, color = Color(0xFF7D9A89).copy(alpha = 0.68f))

        // Foreground cliff boulder on right
        val cliff = Path().apply {
            moveTo(w * 0.56f, h)
            cubicTo(w * 0.62f, h * 0.78f, w * 0.76f, h * 0.70f, w, h * 0.76f)
            lineTo(w, h)
            close()
        }
        drawPath(cliff, color = MontraColors.ForestPrimary)

        // Tranquil seated figure on the overlook
        val personX = w * 0.77f
        val personY = h * 0.62f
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
 * Scenic misty mountain lake, layered pines & warm rising sun matching the Mindful Living banner.
 */
@Composable
fun MindfulLakeArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFF3EFE4), Color(0xFFE7EDE6), Color(0xFFD7E3D8))
            )
        )
        // Soft rising sun glow on upper center-right
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF6DCA0).copy(alpha = 0.85f), Color(0xFFF6DCA0).copy(alpha = 0f)),
                center = Offset(w * 0.68f, h * 0.34f),
                radius = h * 0.62f
            ),
            radius = h * 0.62f,
            center = Offset(w * 0.68f, h * 0.34f)
        )
        drawCircle(
            color = Color(0xFFF4D58D).copy(alpha = 0.78f),
            radius = h * 0.30f,
            center = Offset(w * 0.68f, h * 0.34f)
        )
        // Misty pale valley wash across left text region
        val mistHill = Path().apply {
            moveTo(0f, h * 0.62f)
            cubicTo(w * 0.20f, h * 0.56f, w * 0.42f, h * 0.68f, w * 0.60f, h * 0.54f)
            lineTo(w * 0.78f, h * 0.24f)
            lineTo(w, h * 0.48f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(mistHill, color = Color(0xFFBACAC0).copy(alpha = 0.68f))
        // Secondary mountain slope
        val midSlope = Path().apply {
            moveTo(w * 0.28f, h * 0.88f)
            lineTo(w * 0.76f, h * 0.34f)
            lineTo(w, h * 0.56f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(midSlope, color = Color(0xFF98B0A3).copy(alpha = 0.72f))
        // Calm misty lake mirror at bottom
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFBCCBC1), Color(0xFF91AEA1), Color(0xFF567D6B))
            ),
            topLeft = Offset(0f, h * 0.76f),
            size = Size(w, h * 0.24f)
        )
        // Evergreen pine cluster silhouettes on the right bank matching reference
        listOf(
            Triple(0.84f, 0.24f, 0.56f),
            Triple(0.75f, 0.44f, 0.44f),
            Triple(0.92f, 0.36f, 0.50f),
            Triple(0.66f, 0.58f, 0.34f)
        ).forEach { (cx, topY, heightFrac) ->
            val halfW = h * heightFrac * 0.34f
            val baseY = (h * (topY + heightFrac)).coerceAtMost(h * 0.88f)
            val pine = Path().apply {
                moveTo(w * cx, h * topY)
                lineTo(w * cx - halfW, baseY)
                lineTo(w * cx + halfW, baseY)
                close()
            }
            drawPath(pine, color = Color(0xFF3E6B53).copy(alpha = 0.90f))
        }
        // Subtle green shore edge on right
        val shore = Path().apply {
            moveTo(w * 0.48f, h)
            cubicTo(w * 0.66f, h * 0.76f, w * 0.84f, h * 0.74f, w, h * 0.78f)
            lineTo(w, h)
            close()
        }
        drawPath(shore, color = Color(0xFF34624B))
    }
}

/**
 * Delicate sage botanical sprig on the left side of Mindful Living banner.
 */
@Composable
fun BranchLeafArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Stem
        drawLine(
            color = Color(0xFF5D806E),
            start = Offset(w * 0.48f, h * 0.90f),
            end = Offset(w * 0.54f, h * 0.22f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        // Top leaf
        val topLeaf = Path().apply {
            moveTo(w * 0.54f, h * 0.28f)
            cubicTo(w * 0.36f, h * 0.16f, w * 0.42f, h * 0.04f, w * 0.56f, h * 0.06f)
            cubicTo(w * 0.68f, h * 0.12f, w * 0.64f, h * 0.22f, w * 0.54f, h * 0.28f)
            close()
        }
        drawPath(topLeaf, color = Color(0xFF7CA08C))
        // Left leaf
        val leftLeaf = Path().apply {
            moveTo(w * 0.50f, h * 0.62f)
            cubicTo(w * 0.18f, h * 0.52f, w * 0.18f, h * 0.34f, w * 0.32f, h * 0.32f)
            cubicTo(w * 0.48f, h * 0.36f, w * 0.52f, h * 0.52f, w * 0.50f, h * 0.62f)
            close()
        }
        drawPath(leftLeaf, color = Color(0xFF698D79))
        // Right leaf
        val rightLeaf = Path().apply {
            moveTo(w * 0.52f, h * 0.52f)
            cubicTo(w * 0.84f, h * 0.48f, w * 0.86f, h * 0.30f, w * 0.74f, h * 0.26f)
            cubicTo(w * 0.60f, h * 0.28f, w * 0.54f, h * 0.42f, w * 0.52f, h * 0.52f)
            close()
        }
        drawPath(rightLeaf, color = Color(0xFF8AB09B))
    }
}

/**
 * Translucent botanical corner leaves rising gently inside the Focus Timer card.
 */
@Composable
fun TimerBotanicalCornerLeaves(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val leafLight = MontraColors.MintGradientStart.copy(alpha = 0.26f)
        val leafMid = MontraColors.SageMuted.copy(alpha = 0.24f)

        // Bottom-left leaf cluster
        val bl1 = Path().apply {
            moveTo(w * 0.04f, h)
            cubicTo(-w * 0.02f, h * 0.74f, w * 0.06f, h * 0.58f, w * 0.14f, h * 0.56f)
            cubicTo(w * 0.18f, h * 0.72f, w * 0.12f, h * 0.88f, w * 0.04f, h)
            close()
        }
        drawPath(bl1, color = leafLight)

        val bl2 = Path().apply {
            moveTo(w * 0.06f, h)
            cubicTo(w * 0.04f, h * 0.82f, w * 0.14f, h * 0.72f, w * 0.22f, h * 0.72f)
            cubicTo(w * 0.20f, h * 0.86f, w * 0.14f, h * 0.96f, w * 0.06f, h)
            close()
        }
        drawPath(bl2, color = leafMid)

        // Bottom-right leaf cluster
        val br1 = Path().apply {
            moveTo(w * 0.96f, h)
            cubicTo(w * 1.02f, h * 0.74f, w * 0.94f, h * 0.58f, w * 0.86f, h * 0.56f)
            cubicTo(w * 0.82f, h * 0.72f, w * 0.88f, h * 0.88f, w * 0.96f, h)
            close()
        }
        drawPath(br1, color = leafLight)

        val br2 = Path().apply {
            moveTo(w * 0.94f, h)
            cubicTo(w * 0.96f, h * 0.82f, w * 0.86f, h * 0.72f, w * 0.78f, h * 0.72f)
            cubicTo(w * 0.80f, h * 0.86f, w * 0.86f, h * 0.96f, w * 0.94f, h)
            close()
        }
        drawPath(br2, color = leafMid)
    }
}

@Composable
fun AmbientRainIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cloudColor = Color(0xFF7FA4BE)
        val cloudHighlight = Color(0xFF9CBCD2)
        drawCircle(cloudHighlight, radius = w * 0.20f, center = Offset(w * 0.46f, h * 0.34f))
        drawCircle(cloudColor, radius = w * 0.16f, center = Offset(w * 0.28f, h * 0.42f))
        drawCircle(cloudColor, radius = w * 0.17f, center = Offset(w * 0.66f, h * 0.42f))
        drawRoundRect(
            color = cloudColor,
            topLeft = Offset(w * 0.18f, h * 0.36f),
            size = Size(w * 0.60f, h * 0.22f),
            cornerRadius = CornerRadius(24f, 24f)
        )
        listOf(0.28f, 0.42f, 0.56f, 0.70f).forEachIndexed { i, xPct ->
            val yTop = if (i % 2 == 0) h * 0.64f else h * 0.68f
            drawLine(
                color = Color(0xFF5D8AA8),
                start = Offset(w * xPct, yTop),
                end = Offset(w * (xPct - 0.04f), yTop + h * 0.13f),
                strokeWidth = 4.2f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun AmbientOceanIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val waveColors = listOf(Color(0xFF6B93AD), Color(0xFF4F7B99), Color(0xFF396582))
        listOf(0.32f, 0.49f, 0.66f).forEachIndexed { idx, yPct ->
            val p = Path().apply {
                moveTo(w * 0.14f, h * yPct)
                cubicTo(w * 0.32f, h * (yPct - 0.10f), w * 0.48f, h * (yPct + 0.10f), w * 0.66f, h * (yPct - 0.06f))
                cubicTo(w * 0.76f, h * (yPct - 0.12f), w * 0.82f, h * (yPct + 0.04f), w * 0.88f, h * yPct)
            }
            drawPath(
                path = p,
                color = waveColors[idx],
                style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun AmbientForestIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Grassy base mound
        drawOval(
            color = Color(0xFFA9C398),
            topLeft = Offset(w * 0.12f, h * 0.72f),
            size = Size(w * 0.76f, h * 0.16f)
        )
        val trees = listOf(
            Triple(0.28f, 0.30f, Color(0xFF4D7B52)),
            Triple(0.72f, 0.30f, Color(0xFF4D7B52)),
            Triple(0.50f, 0.16f, Color(0xFF34623E))
        )
        trees.forEach { (xPct, topPct, col) ->
            // Trunk
            drawRect(
                color = Color(0xFF6A503E),
                topLeft = Offset(w * xPct - w * 0.03f, h * 0.66f),
                size = Size(w * 0.06f, h * 0.14f)
            )
            // Layered triangle canopy
            val p = Path().apply {
                moveTo(w * xPct, h * topPct)
                lineTo(w * xPct - w * 0.16f, h * 0.68f)
                lineTo(w * xPct + w * 0.16f, h * 0.68f)
                close()
            }
            drawPath(p, color = col)
        }
    }
}

@Composable
fun AmbientFireplaceIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Outer amber flame
        val outerFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.16f)
            cubicTo(w * 0.72f, h * 0.38f, w * 0.74f, h * 0.62f, w * 0.50f, h * 0.68f)
            cubicTo(w * 0.26f, h * 0.62f, w * 0.28f, h * 0.38f, w * 0.50f, h * 0.16f)
            close()
        }
        drawPath(outerFlame, color = Color(0xFFE58238))
        // Inner warm golden flame
        val innerFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.34f)
            cubicTo(w * 0.62f, h * 0.46f, w * 0.62f, h * 0.62f, w * 0.50f, h * 0.66f)
            cubicTo(w * 0.38f, h * 0.62f, w * 0.38f, h * 0.46f, w * 0.50f, h * 0.34f)
            close()
        }
        drawPath(innerFlame, color = Color(0xFFF6C65B))
        // Crossed firewood logs
        drawLine(
            color = Color(0xFF7A4E33),
            start = Offset(w * 0.26f, h * 0.68f),
            end = Offset(w * 0.74f, h * 0.82f),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF936040),
            start = Offset(w * 0.74f, h * 0.68f),
            end = Offset(w * 0.26f, h * 0.82f),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )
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

/**
 * Hero botanical trophy illustration for the Achievements screen.
 */
@Composable
fun AchievementTrophyArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft sage hill & glow behind trophy
        val backHill = Path().apply {
            moveTo(0f, h * 0.88f)
            cubicTo(w * 0.25f, h * 0.68f, w * 0.72f, h * 0.68f, w, h * 0.88f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backHill, color = Color(0xFFD5E7DA).copy(alpha = 0.70f))

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFEAB5).copy(alpha = 0.55f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.42f),
                radius = w * 0.42f
            ),
            radius = w * 0.42f,
            center = Offset(w * 0.5f, h * 0.42f)
        )

        // Flanking botanical leaves
        val leftLeaf = Path().apply {
            moveTo(w * 0.25f, h * 0.80f)
            cubicTo(w * 0.14f, h * 0.64f, w * 0.14f, h * 0.46f, w * 0.22f, h * 0.36f)
            cubicTo(w * 0.30f, h * 0.48f, w * 0.30f, h * 0.66f, w * 0.25f, h * 0.80f)
            close()
        }
        drawPath(leftLeaf, color = Color(0xFF4F8760).copy(alpha = 0.78f))

        val rightLeaf = Path().apply {
            moveTo(w * 0.75f, h * 0.80f)
            cubicTo(w * 0.86f, h * 0.64f, w * 0.86f, h * 0.46f, w * 0.78f, h * 0.36f)
            cubicTo(w * 0.70f, h * 0.48f, w * 0.70f, h * 0.66f, w * 0.75f, h * 0.80f)
            close()
        }
        drawPath(rightLeaf, color = Color(0xFF5A946C).copy(alpha = 0.78f))

        // Trophy handles
        drawArc(
            color = Color(0xFFE5A435),
            startAngle = 95f,
            sweepAngle = 195f,
            useCenter = false,
            topLeft = Offset(w * 0.28f, h * 0.26f),
            size = Size(w * 0.14f, h * 0.22f),
            style = Stroke(width = 7f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFE5A435),
            startAngle = -110f,
            sweepAngle = 195f,
            useCenter = false,
            topLeft = Offset(w * 0.58f, h * 0.26f),
            size = Size(w * 0.14f, h * 0.22f),
            style = Stroke(width = 7f, cap = StrokeCap.Round)
        )

        // Trophy bowl
        val cup = Path().apply {
            moveTo(w * 0.35f, h * 0.21f)
            lineTo(w * 0.65f, h * 0.21f)
            cubicTo(w * 0.65f, h * 0.46f, w * 0.58f, h * 0.56f, w * 0.50f, h * 0.58f)
            cubicTo(w * 0.42f, h * 0.56f, w * 0.35f, h * 0.46f, w * 0.35f, h * 0.21f)
            close()
        }
        drawPath(
            cup,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFD972), Color(0xFFE8A42A))
            )
        )

        // Stem & pedestal base
        drawRoundRect(
            color = Color(0xFFE39C25),
            topLeft = Offset(w * 0.46f, h * 0.57f),
            size = Size(w * 0.08f, h * 0.14f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = Color(0xFFD88B1D),
            topLeft = Offset(w * 0.37f, h * 0.70f),
            size = Size(w * 0.26f, h * 0.09f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Center star on cup
        drawCircle(
            color = Color(0xFFFFEEAC).copy(alpha = 0.85f),
            radius = w * 0.045f,
            center = Offset(w * 0.50f, h * 0.37f)
        )
    }
}

/**
 * Mountain summit illustration with golden flag for Journey Finisher achievement.
 */
@Composable
fun JourneyPeakArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = Color(0xFFE3EFE6),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(24f, 24f)
        )

        val backMountain = Path().apply {
            moveTo(w * 0.05f, h * 0.90f)
            lineTo(w * 0.34f, h * 0.38f)
            lineTo(w * 0.60f, h * 0.90f)
            close()
        }
        drawPath(backMountain, color = Color(0xFF7CA78B))

        val frontMountain = Path().apply {
            moveTo(w * 0.22f, h * 0.92f)
            lineTo(w * 0.58f, h * 0.24f)
            lineTo(w * 0.95f, h * 0.92f)
            close()
        }
        drawPath(
            frontMountain,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF2B6244), Color(0xFF538967))
            )
        )

        // Snow/sunlight crest & golden summit flag
        val cap = Path().apply {
            moveTo(w * 0.58f, h * 0.24f)
            lineTo(w * 0.50f, h * 0.40f)
            lineTo(w * 0.58f, h * 0.37f)
            lineTo(w * 0.66f, h * 0.41f)
            close()
        }
        drawPath(cap, color = Color(0xFFD9ECDE))

        drawLine(
            color = Color(0xFF204833),
            start = Offset(w * 0.58f, h * 0.24f),
            end = Offset(w * 0.58f, h * 0.11f),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
        val flag = Path().apply {
            moveTo(w * 0.58f, h * 0.11f)
            lineTo(w * 0.73f, h * 0.155f)
            lineTo(w * 0.58f, h * 0.20f)
            close()
        }
        drawPath(flag, color = Color(0xFFE79B32))
    }
}

/**
 * Illustrated botanical pathway with warm sun, clouds, rolling hills, trees,
 * winding cream trail, and summit flag for the Journeys "Your Growth Path" hero card.
 */
@Composable
fun GrowthPathHeroArtwork(
    darkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft glowing sun positioned behind right hill
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (darkTheme) Color(0x44F7D87C) else Color(0xCCFCE79C),
                    Color.Transparent
                ),
                center = Offset(w * 0.72f, h * 0.28f),
                radius = w * 0.22f
            ),
            radius = w * 0.22f,
            center = Offset(w * 0.72f, h * 0.28f)
        )
        drawCircle(
            color = if (darkTheme) Color(0x66F5D87B) else Color(0xFFF6E199),
            radius = w * 0.105f,
            center = Offset(w * 0.72f, h * 0.28f)
        )

        // Subtle puffy clouds kept on right side
        val cloudColor = if (darkTheme) Color(0x22FFFFFF) else Color(0xAAFFFFFF)
        drawOval(cloudColor, topLeft = Offset(w * 0.56f, h * 0.15f), size = Size(w * 0.15f, h * 0.08f))
        drawOval(cloudColor, topLeft = Offset(w * 0.61f, h * 0.12f), size = Size(w * 0.11f, h * 0.08f))
        drawOval(cloudColor, topLeft = Offset(w * 0.84f, h * 0.15f), size = Size(w * 0.14f, h * 0.07f))

        // Far pale-mint horizon hill pushed right so left text stays clear
        val farHill = Path().apply {
            moveTo(w * 0.44f, h)
            cubicTo(w * 0.54f, h * 0.58f, w * 0.68f, h * 0.42f, w * 0.80f, h * 0.52f)
            cubicTo(w * 0.89f, h * 0.58f, w * 0.95f, h * 0.46f, w, h * 0.49f)
            lineTo(w, h)
            close()
        }
        drawPath(
            farHill,
            color = if (darkTheme) Color(0xFF284638) else Color(0xFFBBDCCB)
        )

        // Foreground rolling summit hill on the right
        val mainHill = Path().apply {
            moveTo(w * 0.56f, h)
            cubicTo(w * 0.62f, h * 0.62f, w * 0.74f, h * 0.24f, w * 0.84f, h * 0.22f)
            cubicTo(w * 0.92f, h * 0.21f, w * 0.97f, h * 0.30f, w, h * 0.36f)
            lineTo(w, h)
            close()
        }
        drawPath(
            mainHill,
            brush = Brush.verticalGradient(
                colors = if (darkTheme) {
                    listOf(Color(0xFF396B52), Color(0xFF244937))
                } else {
                    listOf(Color(0xFF9AC9AF), Color(0xFF6FA888))
                }
            )
        )

        // Soft front-right meadow ridge
        val frontRidge = Path().apply {
            moveTo(w * 0.48f, h)
            cubicTo(w * 0.56f, h * 0.80f, w * 0.68f, h * 0.82f, w * 0.78f, h)
            close()
        }
        drawPath(
            frontRidge,
            color = if (darkTheme) Color(0xFF315C46) else Color(0xFF8EC2A5)
        )

        // Winding S-curved pathway up to summit on right third
        val roadPath = Path().apply {
            moveTo(w * 0.67f, h)
            cubicTo(w * 0.65f, h * 0.78f, w * 0.84f, h * 0.72f, w * 0.81f, h * 0.53f)
            cubicTo(w * 0.79f, h * 0.40f, w * 0.86f, h * 0.32f, w * 0.84f, h * 0.23f)
            lineTo(w * 0.86f, h * 0.23f)
            cubicTo(w * 0.89f, h * 0.33f, w * 0.83f, h * 0.41f, w * 0.86f, h * 0.54f)
            cubicTo(w * 0.91f, h * 0.74f, w * 0.75f, h * 0.81f, w * 0.79f, h)
            close()
        }
        drawPath(
            roadPath,
            brush = Brush.verticalGradient(
                colors = if (darkTheme) {
                    listOf(Color(0xFFD5E4DA), Color(0xFFAEC5B6))
                } else {
                    listOf(Color(0xFFFDFBF6), Color(0xFFE7F2EA))
                }
            )
        )

        // Botanical trees positioned cleanly on right hillslopes (>= 0.64f) away from text column
        val treeTrunks = Color(0xFF476953)
        val trees = listOf(
            Triple(0.64f, 0.58f, 0.068f),
            Triple(0.71f, 0.42f, 0.050f),
            Triple(0.77f, 0.30f, 0.042f),
            Triple(0.93f, 0.46f, 0.072f)
        )
        trees.forEach { (tx, ty, r) ->
            val cx = w * tx
            val cy = h * ty
            val radius = w * r
            drawLine(
                color = treeTrunks,
                start = Offset(cx, cy),
                end = Offset(cx, cy + radius * 1.35f),
                strokeWidth = (radius * 0.26f).coerceAtLeast(2.5f),
                cap = StrokeCap.Round
            )
            drawOval(
                color = if (darkTheme) Color(0xFF4C8664) else Color(0xFF66A57B),
                topLeft = Offset(cx - radius * 0.65f, cy - radius * 1.15f),
                size = Size(radius * 1.3f, radius * 1.55f)
            )
        }

        // Summit flagpole + fluttering green flag
        val poleX = w * 0.85f
        val baseY = h * 0.23f
        val topY = h * 0.08f
        drawLine(
            color = if (darkTheme) Color(0xFF9AC9AF) else Color(0xFF1D4A39),
            start = Offset(poleX, baseY),
            end = Offset(poleX, topY),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
        val summitFlag = Path().apply {
            moveTo(poleX, topY)
            cubicTo(poleX + w * 0.03f, topY - h * 0.01f, poleX + w * 0.06f, topY + h * 0.02f, poleX + w * 0.085f, topY + h * 0.025f)
            lineTo(poleX + w * 0.072f, topY + h * 0.085f)
            cubicTo(poleX + w * 0.045f, topY + h * 0.09f, poleX + w * 0.02f, topY + h * 0.065f, poleX, topY + h * 0.075f)
            close()
        }
        drawPath(
            summitFlag,
            color = if (darkTheme) Color(0xFF7CC49E) else Color(0xFF287250)
        )
    }
}

/**
 * Journey-specific hero illustration with soft mint halo and curated wellness visuals.
 */
@Composable
fun JourneyDetailHeroArtwork(
    challengeId: String,
    darkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val halo = if (darkTheme) Color(0xFF234034) else Color(0xFFD9F3E6)
        val emerald = if (darkTheme) Color(0xFF7CC49E) else Color(0xFF087F5B)
        val deepPine = if (darkTheme) Color(0xFF4CA47B) else Color(0xFF1A3A30)
        val sparkle = Color(0xFFE7B64D)

        // Soft organic background wash
        drawCircle(halo.copy(alpha = 0.85f), radius = w * 0.40f, center = Offset(w * 0.48f, h * 0.46f))
        drawCircle(halo.copy(alpha = 0.55f), radius = w * 0.28f, center = Offset(w * 0.68f, h * 0.60f))

        // Tiny ambient sparkles
        drawCircle(sparkle, radius = w * 0.025f, center = Offset(w * 0.80f, h * 0.22f))
        drawCircle(sparkle.copy(alpha = 0.75f), radius = w * 0.018f, center = Offset(w * 0.88f, h * 0.34f))

        when (challengeId) {
            "clear_desk_mind" -> {
                // Wooden desk, cream cabinet drawer, mint plant pot & dark laptop
                drawRoundRect(
                    color = if (darkTheme) Color(0xFF2F4038) else Color(0xFFEDE6D9),
                    topLeft = Offset(w * 0.16f, h * 0.68f),
                    size = Size(w * 0.28f, h * 0.18f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = emerald.copy(alpha = 0.42f),
                    topLeft = Offset(w * 0.52f, h * 0.68f),
                    size = Size(w * 0.32f, h * 0.18f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF9C6944),
                    topLeft = Offset(w * 0.08f, h * 0.61f),
                    size = Size(w * 0.84f, h * 0.085f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Planter pot + three vibrant green leaves
                drawRoundRect(
                    color = if (darkTheme) Color(0xFF47574E) else Color(0xFFFFFFFF),
                    topLeft = Offset(w * 0.21f, h * 0.46f),
                    size = Size(w * 0.16f, h * 0.15f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                drawLine(emerald, Offset(w * 0.29f, h * 0.46f), Offset(w * 0.29f, h * 0.24f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawOval(emerald, topLeft = Offset(w * 0.17f, h * 0.24f), size = Size(w * 0.13f, h * 0.10f))
                drawOval(Color(0xFF4CA855), topLeft = Offset(w * 0.28f, h * 0.20f), size = Size(w * 0.14f, h * 0.11f))
                // Open laptop
                val screen = Path().apply {
                    moveTo(w * 0.52f, h * 0.38f)
                    lineTo(w * 0.80f, h * 0.38f)
                    lineTo(w * 0.76f, h * 0.59f)
                    lineTo(w * 0.48f, h * 0.59f)
                    close()
                }
                drawPath(screen, color = deepPine)
                drawRoundRect(
                    color = if (darkTheme) Color(0xFF7B9489) else Color(0xFFB3C3BC),
                    topLeft = Offset(w * 0.46f, h * 0.58f),
                    size = Size(w * 0.34f, h * 0.035f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
            "restful_nights" -> {
                val lavender = if (darkTheme) Color(0xFFB5ACF7) else Color(0xFF5D53BA)
                val moon = Path().apply { addOval(androidx.compose.ui.geometry.Rect(w * 0.24f, h * 0.20f, w * 0.72f, h * 0.68f)) }
                val cut = Path().apply { addOval(androidx.compose.ui.geometry.Rect(w * 0.40f, h * 0.14f, w * 0.84f, h * 0.58f)) }
                drawPath(Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, moon, cut), color = lavender)
                val cloudColor = if (darkTheme) Color(0xFF314D40) else Color(0xFFFFFFFF)
                drawOval(cloudColor, topLeft = Offset(w * 0.18f, h * 0.58f), size = Size(w * 0.64f, h * 0.20f))
                drawOval(cloudColor, topLeft = Offset(w * 0.30f, h * 0.48f), size = Size(w * 0.38f, h * 0.22f))
            }
            "unrushed_mornings" -> {
                drawCircle(Color(0xFFF3B12D), radius = w * 0.16f, center = Offset(w * 0.34f, h * 0.34f))
                // Ceramic morning mug
                drawRoundRect(
                    color = emerald,
                    topLeft = Offset(w * 0.30f, h * 0.48f),
                    size = Size(w * 0.40f, h * 0.32f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawArc(
                    color = emerald,
                    startAngle = -85f,
                    sweepAngle = 170f,
                    useCenter = false,
                    topLeft = Offset(w * 0.64f, h * 0.53f),
                    size = Size(w * 0.16f, h * 0.18f),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                )
                drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.42f, h * 0.40f), Offset(w * 0.42f, h * 0.29f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.54f, h * 0.38f), Offset(w * 0.54f, h * 0.26f), strokeWidth = 3f, cap = StrokeCap.Round)
            }
            "deep_focus_reset" -> {
                drawCircle(emerald, radius = w * 0.28f, center = Offset(w * 0.48f, h * 0.50f), style = Stroke(width = 6f))
                drawCircle(emerald.copy(alpha = 0.65f), radius = w * 0.17f, center = Offset(w * 0.48f, h * 0.50f), style = Stroke(width = 5f))
                drawCircle(emerald, radius = w * 0.07f, center = Offset(w * 0.48f, h * 0.50f))
                drawLine(sparkle, Offset(w * 0.48f, h * 0.50f), Offset(w * 0.78f, h * 0.22f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            }
            "nourish_gently" -> {
                // Wholesome green bowl + fresh botanical leaves
                drawArc(
                    color = Color(0xFF569424),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.18f, h * 0.34f),
                    size = Size(w * 0.64f, h * 0.50f)
                )
                drawOval(Color(0xFF72B638), topLeft = Offset(w * 0.28f, h * 0.32f), size = Size(w * 0.20f, h * 0.18f))
                drawOval(Color(0xFF087F5B), topLeft = Offset(w * 0.46f, h * 0.26f), size = Size(w * 0.22f, h * 0.22f))
            }
            "exhale_and_unwind" -> {
                val sky = if (darkTheme) Color(0xFF7EC4F2) else Color(0xFF2D76AA)
                listOf(0.36f, 0.52f, 0.68f).forEachIndexed { idx, yPct ->
                    drawLine(
                        color = if (idx == 1) emerald else sky,
                        start = Offset(w * 0.16f, h * yPct),
                        end = Offset(w * (0.72f + idx * 0.04f), h * yPct),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                    drawArc(
                        color = if (idx == 1) emerald else sky,
                        startAngle = -90f,
                        sweepAngle = 210f,
                        useCenter = false,
                        topLeft = Offset(w * 0.62f, h * (yPct - 0.12f)),
                        size = Size(w * 0.18f, h * 0.14f),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                    )
                }
            }
            "quiet_confidence" -> {
                val plum = if (darkTheme) Color(0xFFC4A7F2) else Color(0xFF774FB5)
                val star = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    quadraticTo(w * 0.50f, h * 0.50f, w * 0.84f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.50f, w * 0.50f, h * 0.84f)
                    quadraticTo(w * 0.50f, h * 0.50f, w * 0.16f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.50f, w * 0.50f, h * 0.16f)
                    close()
                }
                drawPath(star, color = plum)
            }
            "screen_sunset" -> {
                drawRoundRect(
                    color = deepPine,
                    topLeft = Offset(w * 0.28f, h * 0.18f),
                    size = Size(w * 0.44f, h * 0.64f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 5f)
                )
                drawCircle(Color(0xFFE79B32), radius = w * 0.13f, center = Offset(w * 0.50f, h * 0.48f))
                drawLine(emerald, Offset(w * 0.32f, h * 0.58f), Offset(w * 0.68f, h * 0.58f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            }
            "move_every_day" -> {
                val hill = Path().apply {
                    moveTo(w * 0.10f, h * 0.82f)
                    cubicTo(w * 0.32f, h * 0.54f, w * 0.66f, h * 0.44f, w * 0.90f, h * 0.68f)
                    lineTo(w * 0.90f, h * 0.84f)
                    close()
                }
                drawPath(hill, color = emerald.copy(alpha = 0.75f))
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.18f)
                    lineTo(w * 0.36f, h * 0.48f)
                    lineTo(w * 0.50f, h * 0.48f)
                    lineTo(w * 0.44f, h * 0.70f)
                    lineTo(w * 0.66f, h * 0.40f)
                    lineTo(w * 0.52f, h * 0.40f)
                    close()
                }
                drawPath(bolt, color = sparkle)
            }
            "mindful_moments" -> {
                // Lotus petals over serene oval base
                drawOval(emerald.copy(alpha = 0.30f), topLeft = Offset(w * 0.20f, h * 0.68f), size = Size(w * 0.60f, h * 0.14f))
                val center = Path().apply {
                    moveTo(w * 0.50f, h * 0.22f)
                    cubicTo(w * 0.66f, h * 0.42f, w * 0.64f, h * 0.70f, w * 0.50f, h * 0.74f)
                    cubicTo(w * 0.36f, h * 0.70f, w * 0.34f, h * 0.42f, w * 0.50f, h * 0.22f)
                    close()
                }
                drawOval(emerald.copy(alpha = 0.62f), topLeft = Offset(w * 0.20f, h * 0.42f), size = Size(w * 0.24f, h * 0.28f))
                drawOval(emerald.copy(alpha = 0.62f), topLeft = Offset(w * 0.56f, h * 0.42f), size = Size(w * 0.24f, h * 0.28f))
                drawPath(center, color = emerald)
            }
            else -> {
                // Hydration & fallback sparkling droplet
                val aqua = if (darkTheme) Color(0xFF6DD1CC) else Color(0xFF217386)
                val drop = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    cubicTo(w * 0.78f, h * 0.46f, w * 0.78f, h * 0.80f, w * 0.50f, h * 0.82f)
                    cubicTo(w * 0.22f, h * 0.80f, w * 0.22f, h * 0.46f, w * 0.50f, h * 0.16f)
                    close()
                }
                drawPath(drop, color = aqua)
                drawArc(
                    color = Color.White.copy(alpha = 0.85f),
                    startAngle = 120f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(w * 0.34f, h * 0.44f),
                    size = Size(w * 0.20f, h * 0.24f),
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                )
            }
        }
    }
}

/**
 * Progressive botanical growth illustration for the Stage Information Card.
 */
@Composable
fun JourneyStageArtwork(
    stageNumber: Int,
    darkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val emerald = if (darkTheme) Color(0xFF7CC49E) else Color(0xFF087F5B)
        val limeLeaf = Color(0xFF5EAA3A)
        val soil = if (darkTheme) Color(0xFF6A4834) else Color(0xFF7D4B2C)

        // Soil mound base
        drawOval(
            color = soil,
            topLeft = Offset(w * 0.16f, h * 0.72f),
            size = Size(w * 0.68f, h * 0.22f)
        )

        // Stem height grows cleanly across Stage 1 -> Stage 2 -> Stage 3
        val stemTopY = when (stageNumber) {
            1 -> h * 0.42f
            2 -> h * 0.28f
            else -> h * 0.18f
        }
        drawLine(
            color = emerald,
            start = Offset(w * 0.50f, h * 0.76f),
            end = Offset(w * 0.50f, stemTopY),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )

        // Base twin sprout leaves
        val leftLeaf = Path().apply {
            moveTo(w * 0.50f, h * 0.54f)
            cubicTo(w * 0.24f, h * 0.52f, w * 0.20f, h * 0.24f, w * 0.44f, h * 0.36f)
            close()
        }
        val rightLeaf = Path().apply {
            moveTo(w * 0.50f, h * 0.50f)
            cubicTo(w * 0.76f, h * 0.48f, w * 0.80f, h * 0.20f, w * 0.56f, h * 0.32f)
            close()
        }
        drawPath(leftLeaf, color = limeLeaf)
        drawPath(rightLeaf, color = emerald)

        if (stageNumber >= 2) {
            val midLeft = Path().apply {
                moveTo(w * 0.50f, h * 0.36f)
                cubicTo(w * 0.28f, h * 0.34f, w * 0.28f, h * 0.14f, w * 0.46f, h * 0.22f)
                close()
            }
            drawPath(midLeft, color = emerald)
        }
        if (stageNumber >= 3) {
            drawCircle(Color(0xFFF0B43E), radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.15f))
        }

        // Gentle celebratory accent sparks
        drawCircle(Color(0xFFF0B43E), radius = w * 0.032f, center = Offset(w * 0.84f, h * 0.24f))
        drawLine(
            color = Color(0xFFF0B43E),
            start = Offset(w * 0.80f, h * 0.36f),
            end = Offset(w * 0.88f, h * 0.34f),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Small right-side task illustration inside Today's Journey Tasks cards.
 */
@Composable
fun JourneyTaskMiniArtwork(
    challengeId: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val mintBg = accentColor.copy(alpha = 0.12f)
        drawRoundRect(
            color = mintBg,
            topLeft = Offset(w * 0.06f, h * 0.08f),
            size = Size(w * 0.88f, h * 0.84f),
            cornerRadius = CornerRadius(14f, 14f)
        )

        when (challengeId) {
            "clear_desk_mind" -> {
                drawLine(Color(0xFF916241), Offset(w * 0.18f, h * 0.64f), Offset(w * 0.82f, h * 0.64f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(w * 0.26f, h * 0.66f), Offset(w * 0.26f, h * 0.82f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(w * 0.74f, h * 0.66f), Offset(w * 0.74f, h * 0.82f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawRoundRect(Color(0xFF1F3830), topLeft = Offset(w * 0.38f, h * 0.34f), size = Size(w * 0.30f, h * 0.26f), cornerRadius = CornerRadius(4f, 4f))
                drawCircle(Color(0xFF5EAA3A), radius = w * 0.08f, center = Offset(w * 0.26f, h * 0.44f))
            }
            "hydration_vitality" -> {
                val drop = Path().apply {
                    moveTo(w * 0.50f, h * 0.22f)
                    cubicTo(w * 0.70f, h * 0.48f, w * 0.70f, h * 0.78f, w * 0.50f, h * 0.80f)
                    cubicTo(w * 0.30f, h * 0.78f, w * 0.30f, h * 0.48f, w * 0.50f, h * 0.22f)
                    close()
                }
                drawPath(drop, color = accentColor)
            }
            "restful_nights" -> {
                drawCircle(accentColor, radius = w * 0.20f, center = Offset(w * 0.50f, h * 0.50f))
                drawCircle(Color(0xFFEAF7F0), radius = w * 0.16f, center = Offset(w * 0.58f, h * 0.44f))
            }
            else -> {
                val leaf = Path().apply {
                    moveTo(w * 0.50f, h * 0.26f)
                    cubicTo(w * 0.74f, h * 0.34f, w * 0.72f, h * 0.68f, w * 0.50f, h * 0.76f)
                    cubicTo(w * 0.28f, h * 0.68f, w * 0.26f, h * 0.34f, w * 0.50f, h * 0.26f)
                    close()
                }
                drawPath(leaf, color = accentColor)
                drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.40f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            }
        }
    }
}

/**
 * Nature-inspired mountain, lake, pine forest, and sunrise scenery for the Welcome splash screen.
 * Contains no characters, paired with botanical corner foliage.
 */
@Composable
fun WelcomeSceneryArtwork(
    darkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Warm glowing morning sun
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (darkTheme) Color(0x66F8D87B) else Color(0xFFF6DF96),
                    Color.Transparent
                ),
                center = Offset(w * 0.42f, h * 0.24f),
                radius = w * 0.36f
            ),
            radius = w * 0.36f,
            center = Offset(w * 0.42f, h * 0.24f)
        )
        drawCircle(
            color = if (darkTheme) Color(0x88F8D87B) else Color(0xFFF3D47E),
            radius = w * 0.14f,
            center = Offset(w * 0.42f, h * 0.24f)
        )

        // Far layered sage mountain silhouettes
        val farMt = Path().apply {
            moveTo(0f, h * 0.48f)
            lineTo(w * 0.24f, h * 0.26f)
            lineTo(w * 0.48f, h * 0.37f)
            lineTo(w * 0.68f, h * 0.17f)
            lineTo(w * 0.90f, h * 0.35f)
            lineTo(w, h * 0.30f)
            lineTo(w, h * 0.56f)
            lineTo(0f, h * 0.56f)
            close()
        }
        drawPath(farMt, color = if (darkTheme) Color(0xFF284638) else Color(0xFFC5DDD0))

        val midMt = Path().apply {
            moveTo(0f, h * 0.50f)
            lineTo(w * 0.18f, h * 0.34f)
            lineTo(w * 0.42f, h * 0.44f)
            lineTo(w * 0.67f, h * 0.22f)
            lineTo(w * 0.88f, h * 0.42f)
            lineTo(w, h * 0.39f)
            lineTo(w, h * 0.56f)
            lineTo(0f, h * 0.56f)
            close()
        }
        drawPath(
            midMt,
            brush = Brush.verticalGradient(
                colors = if (darkTheme) listOf(Color(0xFF315644), Color(0xFF223D30))
                else listOf(Color(0xFF9EBFA9), Color(0xFF83AA91))
            )
        )

        // Subtle birds in sky
        val birdColor = if (darkTheme) Color(0xFF9EC4B0) else Color(0xFF537263)
        listOf(
            Offset(w * 0.72f, h * 0.14f) to w * 0.045f,
            Offset(w * 0.79f, h * 0.18f) to w * 0.035f,
            Offset(w * 0.85f, h * 0.13f) to w * 0.030f
        ).forEach { (pt, span) ->
            val bird = Path().apply {
                moveTo(pt.x - span, pt.y + span * 0.2f)
                quadraticTo(pt.x - span * 0.45f, pt.y - span * 0.35f, pt.x, pt.y)
                quadraticTo(pt.x + span * 0.45f, pt.y - span * 0.35f, pt.x + span, pt.y + span * 0.2f)
            }
            drawPath(bird, color = birdColor, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
        }

        // Tranquil lake reflection surface
        drawRect(
            brush = Brush.verticalGradient(
                colors = if (darkTheme) listOf(Color(0xFF1F382E), Color(0xFF29493C), Color(0xFF172B23))
                else listOf(Color(0xFFCDE2D6), Color(0xFFDFEFE4), Color(0xFFB5D2BE))
            ),
            topLeft = Offset(0f, h * 0.52f),
            size = Size(w, h * 0.36f)
        )

        // Soft sunlit water shimmer reflection bands
        val shimmerColor = if (darkTheme) Color(0x44F6DF96) else Color(0xBBFAF2D4)
        listOf(0.56f to 0.24f, 0.62f to 0.32f, 0.68f to 0.22f, 0.74f to 0.16f).forEach { (yPct, halfW) ->
            drawLine(
                color = shimmerColor,
                start = Offset(w * (0.44f - halfW * 0.5f), h * yPct),
                end = Offset(w * (0.44f + halfW * 0.5f), h * yPct),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }

        // Pine forest flanks on left & right shoreline
        val leftTrees = listOf(0.06f to 0.33f, 0.14f to 0.37f, 0.22f to 0.42f, 0.30f to 0.46f)
        val rightTrees = listOf(0.94f to 0.32f, 0.85f to 0.37f, 0.76f to 0.41f, 0.68f to 0.46f)
        (leftTrees + rightTrees).forEachIndexed { idx, (tx, topY) ->
            val col = if (darkTheme) Color(0xFF244D3A) else if (idx % 2 == 0) Color(0xFF2E6347) else Color(0xFF427B5A)
            val trunkH = h * 0.56f - h * topY
            val tri = Path().apply {
                moveTo(w * tx, h * topY)
                lineTo(w * tx - trunkH * 0.26f, h * 0.56f)
                lineTo(w * tx + trunkH * 0.26f, h * 0.56f)
                close()
            }
            drawPath(tri, color = col)
        }

        // Foreground grassy hill banks & bottom ivory fade
        val leftBank = Path().apply {
            moveTo(0f, h * 0.68f)
            cubicTo(w * 0.22f, h * 0.72f, w * 0.38f, h * 0.84f, w * 0.56f, h)
            lineTo(0f, h)
            close()
        }
        val rightBank = Path().apply {
            moveTo(w, h * 0.64f)
            cubicTo(w * 0.74f, h * 0.72f, w * 0.58f, h * 0.85f, w * 0.40f, h)
            lineTo(w, h)
            close()
        }
        drawPath(leftBank, color = if (darkTheme) Color(0xFF1F382D) else Color(0xFFE7F0E7))
        drawPath(rightBank, color = if (darkTheme) Color(0xFF1B3027) else Color(0xFFDCF0E2))

        // Foreground botanical leaf fronds framing bottom corners
        val leafDark = if (darkTheme) Color(0xFF3E7B59) else Color(0xFF43815B)
        val leafLight = if (darkTheme) Color(0xFF5FA37B) else Color(0xFF70AC7D)
        val frontLeft = Path().apply {
            moveTo(0f, h)
            cubicTo(w * 0.04f, h * 0.76f, w * 0.14f, h * 0.64f, w * 0.22f, h * 0.60f)
            cubicTo(w * 0.19f, h * 0.74f, w * 0.14f, h * 0.88f, w * 0.09f, h)
            close()
        }
        val frontRight = Path().apply {
            moveTo(w, h)
            cubicTo(w * 0.94f, h * 0.76f, w * 0.84f, h * 0.64f, w * 0.75f, h * 0.58f)
            cubicTo(w * 0.80f, h * 0.75f, w * 0.85f, h * 0.90f, w * 0.90f, h)
            close()
        }
        drawPath(frontLeft, color = leafDark)
        drawPath(frontRight, color = leafLight)
    }
}

/**
 * Subtle layered botanical corner leaves backdrop matching the onboarding pages.
 */
@Composable
fun OnboardingBotanicalFrame(
    darkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val leafWash = if (darkTheme) Color(0x1E6BB68B) else Color(0x2856966F)
        val leafCrisp = if (darkTheme) Color(0x2E7CC49E) else Color(0x3D498863)

        // Bottom rolling hill fade
        val hill = Path().apply {
            moveTo(0f, h * 0.82f)
            cubicTo(w * 0.30f, h * 0.72f, w * 0.68f, h * 0.88f, w, h * 0.78f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(hill, color = leafWash)

        // Top-right corner leaves
        val tr1 = Path().apply {
            moveTo(w, h * 0.08f)
            cubicTo(w * 0.84f, h * 0.09f, w * 0.78f, h * 0.16f, w * 0.86f, h * 0.21f)
            cubicTo(w * 0.94f, h * 0.19f, w * 0.98f, h * 0.14f, w, h * 0.08f)
            close()
        }
        drawPath(tr1, color = leafWash)

        // Bottom-left foliage leaves
        val bl1 = Path().apply {
            moveTo(0f, h * 0.86f)
            cubicTo(w * 0.08f, h * 0.70f, w * 0.20f, h * 0.66f, w * 0.22f, h * 0.74f)
            cubicTo(w * 0.18f, h * 0.84f, w * 0.10f, h * 0.92f, 0f, h * 0.94f)
            close()
        }
        // Bottom-right foliage leaves
        val br1 = Path().apply {
            moveTo(w, h * 0.84f)
            cubicTo(w * 0.88f, h * 0.68f, w * 0.76f, h * 0.65f, w * 0.76f, h * 0.74f)
            cubicTo(w * 0.80f, h * 0.84f, w * 0.90f, h * 0.92f, w, h * 0.94f)
            close()
        }
        drawPath(bl1, color = leafCrisp)
        drawPath(br1, color = leafCrisp)
    }
}

/**
 * Curated illustration for each of the 6 onboarding target cards.
 */
@Composable
fun OnboardingTargetArtwork(
    targetKey: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (targetKey) {
            "productive" -> {
                // Concentric green bullseye target + diagonal dart
                drawCircle(Color(0xFF4CA982), radius = w * 0.36f, center = Offset(cx, cy))
                drawCircle(Color.White, radius = w * 0.24f, center = Offset(cx, cy))
                drawCircle(Color(0xFF1E4D3B), radius = w * 0.13f, center = Offset(cx, cy))
                drawLine(Color(0xFF1A4032), Offset(cx, cy), Offset(w * 0.86f, h * 0.16f), strokeWidth = 5.5f, cap = StrokeCap.Round)
            }
            "healthy" -> {
                // Coral heart + white ECG heartbeat line + twin green accent leaves
                val heart = Path().apply {
                    moveTo(cx, h * 0.78f)
                    cubicTo(w * 0.14f, h * 0.58f, w * 0.16f, h * 0.24f, cx, h * 0.36f)
                    cubicTo(w * 0.84f, h * 0.24f, w * 0.86f, h * 0.58f, cx, h * 0.78f)
                    close()
                }
                drawPath(heart, color = Color(0xFFF08A81))
                val pulse = Path().apply {
                    moveTo(w * 0.24f, h * 0.52f)
                    lineTo(w * 0.38f, h * 0.52f)
                    lineTo(w * 0.45f, h * 0.39f)
                    lineTo(w * 0.53f, h * 0.62f)
                    lineTo(w * 0.60f, h * 0.52f)
                    lineTo(w * 0.76f, h * 0.52f)
                }
                drawPath(pulse, color = Color.White, style = Stroke(width = 3.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawOval(Color(0xFF72B67B), topLeft = Offset(w * 0.14f, h * 0.60f), size = Size(w * 0.14f, h * 0.10f))
                drawOval(Color(0xFF72B67B), topLeft = Offset(w * 0.72f, h * 0.60f), size = Size(w * 0.14f, h * 0.10f))
            }
            "money" -> {
                // Warm golden stacked coins
                listOf(0.68f, 0.54f, 0.40f).forEachIndexed { idx, yPct ->
                    drawOval(
                        color = if (idx % 2 == 0) Color(0xFFE6AC3E) else Color(0xFFF5C962),
                        topLeft = Offset(w * 0.22f, h * yPct),
                        size = Size(w * 0.38f, h * 0.18f)
                    )
                }
                listOf(0.68f, 0.56f).forEachIndexed { idx, yPct ->
                    drawOval(
                        color = if (idx == 0) Color(0xFFDF9F2D) else Color(0xFFF8D678),
                        topLeft = Offset(w * 0.46f, h * yPct),
                        size = Size(w * 0.34f, h * 0.16f)
                    )
                }
            }
            "stress" -> {
                // Pastel lavender-purple calming lotus blossom
                val petals = listOf(-0.22f, 0.22f)
                petals.forEach { dx ->
                    drawOval(
                        color = Color(0xFFCBB1E6),
                        topLeft = Offset(cx + w * dx - w * 0.16f, h * 0.36f),
                        size = Size(w * 0.32f, h * 0.36f)
                    )
                }
                val centerPetal = Path().apply {
                    moveTo(cx, h * 0.20f)
                    cubicTo(w * 0.68f, h * 0.42f, w * 0.64f, h * 0.74f, cx, h * 0.78f)
                    cubicTo(w * 0.36f, h * 0.74f, w * 0.32f, h * 0.42f, cx, h * 0.20f)
                    close()
                }
                drawPath(centerPetal, color = Color(0xFFAF89D6))
                drawOval(Color(0xFF88BA94), topLeft = Offset(w * 0.22f, h * 0.68f), size = Size(w * 0.56f, h * 0.14f))
            }
            "fit" -> {
                // Teal botanical dumbbell
                val bar = Path().apply {
                    moveTo(w * 0.32f, h * 0.42f)
                    lineTo(w * 0.68f, h * 0.58f)
                }
                drawPath(bar, color = Color(0xFF4F877D), style = Stroke(width = 9f, cap = StrokeCap.Round))
                drawCircle(Color(0xFF609C91), radius = w * 0.14f, center = Offset(w * 0.28f, h * 0.38f))
                drawCircle(Color(0xFF3E7067), radius = w * 0.08f, center = Offset(w * 0.28f, h * 0.38f))
                drawCircle(Color(0xFF609C91), radius = w * 0.14f, center = Offset(w * 0.72f, h * 0.62f))
                drawCircle(Color(0xFF3E7067), radius = w * 0.08f, center = Offset(w * 0.72f, h * 0.62f))
            }
            else -> {
                // Fresh botanical sprout in dark soil mound
                drawOval(Color(0xFF6E503E), topLeft = Offset(w * 0.22f, h * 0.66f), size = Size(w * 0.56f, h * 0.18f))
                drawLine(Color(0xFF28744B), Offset(cx, h * 0.70f), Offset(cx, h * 0.36f), strokeWidth = 5f, cap = StrokeCap.Round)
                val lLeaf = Path().apply {
                    moveTo(cx, h * 0.48f)
                    cubicTo(w * 0.22f, h * 0.44f, w * 0.20f, h * 0.20f, w * 0.44f, h * 0.30f)
                    close()
                }
                val rLeaf = Path().apply {
                    moveTo(cx, h * 0.44f)
                    cubicTo(w * 0.78f, h * 0.40f, w * 0.80f, h * 0.16f, w * 0.56f, h * 0.26f)
                    close()
                }
                drawPath(lLeaf, color = Color(0xFF64AD52))
                drawPath(rLeaf, color = Color(0xFF2B7A4E))
            }
        }
    }
}
