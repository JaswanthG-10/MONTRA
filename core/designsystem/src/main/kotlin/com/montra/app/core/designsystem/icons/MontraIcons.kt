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
 * Original Montra "Horizon Pebble" brand mark rendered natively via Compose Canvas.
 */
@Composable
fun MontraHorizonMark(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    primaryColor: Color = Color(0xFF3E7B67),
    accentColor: Color = Color(0xFFC86D51)
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Subtle horizon line
        drawLine(
            color = primaryColor.copy(alpha = 0.35f),
            start = Offset(w * 0.12f, h * 0.80f),
            end = Offset(w * 0.88f, h * 0.80f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )

        // Continuous calm "M" arch
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.72f)
            lineTo(w * 0.18f, h * 0.38f)
            quadraticTo(w * 0.34f, h * 0.18f, w * 0.50f, h * 0.46f)
            quadraticTo(w * 0.66f, h * 0.18f, w * 0.82f, h * 0.38f)
            lineTo(w * 0.82f, h * 0.72f)
        }
        drawPath(path = path, color = primaryColor, style = stroke)

        // Rising sun / intention dot cradled in the center
        drawCircle(
            color = accentColor,
            radius = w * 0.085f,
            center = Offset(w * 0.50f, h * 0.24f)
        )
    }
}
