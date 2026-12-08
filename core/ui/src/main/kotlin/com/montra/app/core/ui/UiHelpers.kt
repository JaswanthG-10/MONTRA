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
import com.montra.app.core.domain.i18n.EnglishStrings
import com.montra.app.core.domain.i18n.MontraStrings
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
    fun formatHeaderDate(date: LocalDate, today: LocalDate, strings: MontraStrings = EnglishStrings): String {
        val locale = strings.language.toLocale()
        val monthDay = DateTimeFormatter.ofPattern("MMM d", locale)
        val fullDate = DateTimeFormatter.ofPattern("EEE, MMM d", locale)
        return when (date) {
            today -> "${strings.todayLabel} · ${date.format(monthDay)}"
            today.minusDays(1) -> "${strings.yesterdayLabel} · ${date.format(monthDay)}"
            else -> date.format(fullDate)
        }
    }

    fun shortWeekday(date: LocalDate, locale: Locale = Locale.getDefault()): String =
        date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale)

    fun greetingForHour(hour: Int = java.time.LocalTime.now().hour, strings: MontraStrings = EnglishStrings): String = when (hour) {
        in 5..11 -> strings.goodMorning
        in 12..16 -> strings.goodAfternoon
        in 17..20 -> strings.goodEvening
        else -> strings.goodNight
    }

    fun formatMinutesOfDay(minutes: Int, strings: MontraStrings = EnglishStrings): String {
        val h = (minutes / 60).coerceIn(0, 23)
        val m = (minutes % 60).coerceIn(0, 59)
        val amPm = if (h < 12) strings.amLabel else strings.pmLabel
        val displayH = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return "%d:%02d %s".format(displayH, m, amPm)
    }
}
