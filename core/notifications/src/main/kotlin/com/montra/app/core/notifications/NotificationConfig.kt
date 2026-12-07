package com.montra.app.core.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.montra.app.core.domain.i18n.EnglishStrings
import com.montra.app.core.domain.i18n.MontraI18n
import com.montra.app.core.domain.i18n.MontraStrings

object NotificationChannels {
    const val HABIT_REMINDERS = "montra_habit_reminders"
    const val TASK_REMINDERS = "montra_task_reminders"
    const val MORNING_MANTRA = "montra_morning_mantra"
    const val FOCUS_TIMER = "montra_focus_timer"

    fun ensureCreated(context: Context, languageTag: String = "en") {
        val strings: MontraStrings = MontraI18n.forTag(languageTag)
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channels = listOf(
            NotificationChannel(
                HABIT_REMINDERS,
                strings.channelHabitName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = strings.channelHabitDesc
            },
            NotificationChannel(
                TASK_REMINDERS,
                strings.channelTaskName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = strings.channelTaskDesc
            },
            NotificationChannel(
                MORNING_MANTRA,
                strings.channelMantraName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = strings.channelMantraDesc
            },
            NotificationChannel(
                FOCUS_TIMER,
                strings.channelFocusName,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = strings.channelFocusDesc
                setShowBadge(false)
            }
        )
        manager.createNotificationChannels(channels)
    }
}

object NotificationPermissionHelper {
    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun exactAlarmSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        }
    }

    fun appNotificationSettingsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
}
