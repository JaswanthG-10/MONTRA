package com.montra.app.core.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class MontraHaptics(
    private val enabled: Boolean,
    private val triggerCompose: () -> Unit,
    private val context: Context
) {
    fun performCheckOff() {
        if (!enabled) return
        triggerCompose()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        }
    }
}

@Composable
fun rememberMontraHaptics(enabled: Boolean): MontraHaptics {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    return remember(enabled, haptic, context) {
        MontraHaptics(
            enabled = enabled,
            triggerCompose = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
            context = context
        )
    }
}

object DateFormatters {
    private val monthDay = DateTimeFormatter.ofPattern("MMM d")
    private val fullDate = DateTimeFormatter.ofPattern("EEE, MMM d")

    fun formatHeaderDate(date: LocalDate, today: LocalDate): String = when (date) {
        today -> "Today · ${date.format(monthDay)}"
        today.minusDays(1) -> "Yesterday · ${date.format(monthDay)}"
        else -> date.format(fullDate)
    }

    fun shortWeekday(date: LocalDate): String =
        date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())

    fun formatMinutesOfDay(minutes: Int): String {
        val h = (minutes / 60).coerceIn(0, 23)
        val m = (minutes % 60).coerceIn(0, 59)
        val amPm = if (h < 12) "AM" else "PM"
        val displayH = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return "%d:%02d %s".format(displayH, m, amPm)
    }
}
