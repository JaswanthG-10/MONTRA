package com.montra.app.core.designsystem.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.montra.app.core.designsystem.theme.MontraColors

data class MontraIconOption(
    val key: String,
    val label: String,
    val vector: ImageVector
)

object MontraIcons {
    val options: List<MontraIconOption> = listOf(
        MontraIconOption("leaf", "Leaf", Icons.Rounded.Eco),
        MontraIconOption("sun", "Morning Sun", Icons.Rounded.WbSunny),
        MontraIconOption("moon", "Sleep", Icons.Rounded.Bedtime),
        MontraIconOption("water", "Hydration", Icons.Rounded.WaterDrop),
        MontraIconOption("book", "Reading", Icons.AutoMirrored.Rounded.MenuBook),
        MontraIconOption("run", "Movement", Icons.AutoMirrored.Rounded.DirectionsRun),
        MontraIconOption("lotus", "Mindfulness", Icons.Rounded.SelfImprovement),
        MontraIconOption("heart_pulse", "Health", Icons.Rounded.Favorite),
        MontraIconOption("compass", "Focus", Icons.Rounded.Explore),
        MontraIconOption("sprout", "Nourish", Icons.Rounded.Spa),
        MontraIconOption("spark", "Confidence", Icons.Rounded.AutoAwesome),
        MontraIconOption("wave", "Calm", Icons.Rounded.Air),
        MontraIconOption("no_phone", "Screen Sunset", Icons.Rounded.PhonelinkErase),
        MontraIconOption("journal", "Journal", Icons.Rounded.EditNote),
        MontraIconOption("timer", "Timer", Icons.Rounded.Timer),
        MontraIconOption("walk", "Walk", Icons.AutoMirrored.Rounded.DirectionsWalk)
    )

    fun resolve(key: String): ImageVector =
        options.firstOrNull { it.key == key }?.vector ?: Icons.Rounded.Eco
}

/**
 * Botanical double-leaf brand mark matching the Montra header emblem.
 */
@Composable
fun MontraLeafMark(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    primaryLeaf: Color = MontraColors.ForestPrimary,
    secondaryLeaf: Color = MontraColors.MintGradientStart
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Left larger botanical leaf
        val leftLeaf = Path().apply {
            moveTo(w * 0.48f, h * 0.86f)
            cubicTo(w * 0.10f, h * 0.72f, w * 0.08f, h * 0.24f, w * 0.42f, h * 0.14f)
            cubicTo(w * 0.56f, h * 0.34f, w * 0.56f, h * 0.64f, w * 0.48f, h * 0.86f)
            close()
        }
        drawPath(leftLeaf, color = primaryLeaf)

        // Right secondary sprouting leaf
        val rightLeaf = Path().apply {
            moveTo(w * 0.52f, h * 0.86f)
            cubicTo(w * 0.48f, h * 0.54f, w * 0.66f, h * 0.30f, w * 0.90f, h * 0.32f)
            cubicTo(w * 0.88f, h * 0.64f, w * 0.70f, h * 0.82f, w * 0.52f, h * 0.86f)
            close()
        }
        drawPath(rightLeaf, color = secondaryLeaf)

        // Subtle leaf midrib vein
        drawLine(
            color = Color.White.copy(alpha = 0.55f),
            start = Offset(w * 0.46f, h * 0.82f),
            end = Offset(w * 0.36f, h * 0.32f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Original Montra "Horizon Pebble" mark preserved for Onboarding & splash emblems.
 */
@Composable
fun MontraHorizonMark(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    primaryColor: Color = MontraColors.ForestPrimary,
    accentColor: Color = MontraColors.HoneyGold
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        drawLine(
            color = primaryColor.copy(alpha = 0.30f),
            start = Offset(w * 0.12f, h * 0.80f),
            end = Offset(w * 0.88f, h * 0.80f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )

        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.72f)
            lineTo(w * 0.18f, h * 0.38f)
            quadraticTo(w * 0.34f, h * 0.18f, w * 0.50f, h * 0.46f)
            quadraticTo(w * 0.66f, h * 0.18f, w * 0.82f, h * 0.38f)
            lineTo(w * 0.82f, h * 0.72f)
        }
        drawPath(path = path, color = primaryColor, style = stroke)

        drawCircle(
            color = accentColor,
            radius = w * 0.085f,
            center = Offset(w * 0.50f, h * 0.24f)
        )
    }
}
