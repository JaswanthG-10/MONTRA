package com.montra.app.core.notifications

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.montra.app.core.domain.i18n.MontraI18n
import com.montra.app.core.domain.model.Habit
import com.montra.app.core.domain.model.Reminder
import com.montra.app.core.domain.model.ReminderOwnerType
import com.montra.app.core.domain.model.UserSettings
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.usecase.QuietHoursCalculator
import com.montra.app.core.notifications.receiver.NotificationActionReceiver
import com.montra.app.core.notifications.receiver.ReminderAlarmReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val reminderRepository: ReminderRepository,
    private val settingsRepository: SettingsRepository
) {
    private val alarmManager: AlarmManager?
        get() = context.getSystemService(AlarmManager::class.java)

    suspend fun rescheduleAll() {
        val settings = settingsRepository.getSettings()
        if (!settings.notificationsEnabled) return

        val reminders = reminderRepository.getAllEnabledReminders()
        reminders.forEach { reminder ->
            scheduleReminder(reminder, settings)
        }
        if (settings.morningMantraEnabled) {
            scheduleMorningMantra(settings)
        } else {
            cancelMorningMantra()
        }
    }

    fun scheduleReminder(reminder: Reminder, settings: UserSettings) {
        if (!settings.notificationsEnabled || !reminder.isEnabled) {
            cancelReminder(reminder.requestCode)
            return
        }

        val nowMs = System.currentTimeMillis()
        val triggerAtMs = when {
            reminder.snoozeUntilMs != null && reminder.snoozeUntilMs!! > nowMs -> reminder.snoozeUntilMs!!
            else -> computeNextTriggerMillis(reminder.timeMinutes, settings)
        }

        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderAlarmReceiver.EXTRA_OWNER_TYPE, reminder.ownerType.name)
            putExtra(ReminderAlarmReceiver.EXTRA_HABIT_ID, reminder.habitId ?: -1L)
            putExtra(ReminderAlarmReceiver.EXTRA_TASK_ID, reminder.taskId ?: -1L)
            putExtra(ReminderAlarmReceiver.EXTRA_REQUEST_CODE, reminder.requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reminder.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        schedulePlatformAlarm(triggerAtMs, pi)
    }

    fun scheduleSnooze(reminder: Reminder, delayMinutes: Int = 15): Long {
        val snoozeUntil = System.currentTimeMillis() + delayMinutes * 60_000L
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderAlarmReceiver.EXTRA_OWNER_TYPE, reminder.ownerType.name)
            putExtra(ReminderAlarmReceiver.EXTRA_HABIT_ID, reminder.habitId ?: -1L)
            putExtra(ReminderAlarmReceiver.EXTRA_TASK_ID, reminder.taskId ?: -1L)
            putExtra(ReminderAlarmReceiver.EXTRA_REQUEST_CODE, reminder.requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reminder.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        schedulePlatformAlarm(snoozeUntil, pi)
        return snoozeUntil
    }

    fun cancelReminder(requestCode: Int) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager?.cancel(pi)
            pi.cancel()
        }
    }

    fun scheduleMorningMantra(settings: UserSettings) {
        val triggerMs = computeNextTriggerMillis(settings.morningMantraMinutes, settings)
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_IS_MANTRA, true)
            putExtra(ReminderAlarmReceiver.EXTRA_REQUEST_CODE, MORNING_MANTRA_REQUEST_CODE)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            MORNING_MANTRA_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        schedulePlatformAlarm(triggerMs, pi)
    }

    fun cancelMorningMantra() {
        cancelReminder(MORNING_MANTRA_REQUEST_CODE)
    }

    private fun schedulePlatformAlarm(triggerAtMs: Long, pendingIntent: PendingIntent) {
        val manager = alarmManager ?: return
        if (NotificationPermissionHelper.canScheduleExactAlarms(context)) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        } else {
            // Graceful fallback on Android 13/14+ when exact alarm permission is denied.
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        }
    }

    private fun computeNextTriggerMillis(timeMinutes: Int, settings: UserSettings): Long {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        val rawTime = LocalTime.of((timeMinutes / 60).coerceIn(0, 23), (timeMinutes % 60).coerceIn(0, 59))
        val (allowedTime, quietDayOffset) = QuietHoursCalculator.nextAllowedTime(
            candidate = rawTime,
            quietStartMinutes = settings.quietStartMinutes,
            quietEndMinutes = settings.quietEndMinutes
        )

        var candidate = ZonedDateTime.of(now.toLocalDate().plusDays(quietDayOffset), allowedTime, zone)
        if (!candidate.isAfter(now)) {
            candidate = candidate.plusDays(1)
        }
        return candidate.toInstant().toEpochMilli()
    }

    companion object {
        const val MORNING_MANTRA_REQUEST_CODE = 990_001
        const val FOCUS_COMPLETE_REQUEST_CODE = 990_002
    }
}

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun showHabitNotification(
        habit: Habit,
        reminderId: Long,
        requestCode: Int,
        mantraText: String?,
        languageTag: String = "en"
    ) {
        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return
        NotificationChannels.ensureCreated(context, languageTag)
        val strings = MontraI18n.forTag(languageTag)

        val todayStr = LocalDate.now().toString()
        val openAppIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = openAppIntent?.let {
            PendingIntent.getActivity(context, requestCode, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        val donePi = actionIntent(
            action = NotificationActionReceiver.ACTION_DONE,
            habitId = habit.id,
            reminderId = reminderId,
            notifId = requestCode,
            dateStr = todayStr,
            reqOffset = 1
        )
        val skipPi = actionIntent(
            action = NotificationActionReceiver.ACTION_SKIP,
            habitId = habit.id,
            reminderId = reminderId,
            notifId = requestCode,
            dateStr = todayStr,
            reqOffset = 2
        )
        val snoozePi = actionIntent(
            action = NotificationActionReceiver.ACTION_SNOOZE,
            habitId = habit.id,
            reminderId = reminderId,
            notifId = requestCode,
            dateStr = todayStr,
            reqOffset = 3
        )

        val body = buildString {
            if (habit.notes.isNotBlank()) append(habit.notes)
            else append(strings.notifHabitCheckinBody)
            if (!mantraText.isNullOrBlank()) {
                append("\n“").append(mantraText).append("”")
            }
        }

        val notification = NotificationCompat.Builder(context, NotificationChannels.HABIT_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(habit.name)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .apply { contentPi?.let { setContentIntent(it) } }
            .addAction(0, strings.notifActionDone, donePi)
            .addAction(0, strings.notifActionSkip, skipPi)
            .addAction(0, strings.notifActionSnooze, snoozePi)
            .build()

        context.getSystemService(NotificationManager::class.java)?.notify(requestCode, notification)
    }

    fun showMorningMantraNotification(mantraText: String, languageTag: String = "en") {
        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return
        NotificationChannels.ensureCreated(context, languageTag)
        val strings = MontraI18n.forTag(languageTag)

        val openAppIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentPi = openAppIntent?.let {
            PendingIntent.getActivity(
                context,
                ReminderScheduler.MORNING_MANTRA_REQUEST_CODE,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val notification = NotificationCompat.Builder(context, NotificationChannels.MORNING_MANTRA)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(strings.notifMorningMantraTitle)
            .setContentText(mantraText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mantraText))
            .setAutoCancel(true)
            .apply { contentPi?.let { setContentIntent(it) } }
            .build()

        context.getSystemService(NotificationManager::class.java)
            ?.notify(ReminderScheduler.MORNING_MANTRA_REQUEST_CODE, notification)
    }

    fun showFocusCompletedNotification(
        durationMinutes: Int,
        linkedHabitName: String?,
        languageTag: String = "en"
    ) {
        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return
        NotificationChannels.ensureCreated(context, languageTag)
        val strings = MontraI18n.forTag(languageTag)

        val openAppIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = openAppIntent?.let {
            PendingIntent.getActivity(
                context,
                ReminderScheduler.FOCUS_COMPLETE_REQUEST_CODE,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val mins = durationMinutes.coerceAtLeast(1)
        val body = if (!linkedHabitName.isNullOrBlank()) {
            strings.focusCompleteHabitBodyFormat.format(mins, linkedHabitName)
        } else {
            strings.focusCompleteBodyFormat.format(mins)
        }

        val notification = NotificationCompat.Builder(context, NotificationChannels.HABIT_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(strings.focusCompleteTitle)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .apply { contentPi?.let { setContentIntent(it) } }
            .build()

        context.getSystemService(NotificationManager::class.java)
            ?.notify(ReminderScheduler.FOCUS_COMPLETE_REQUEST_CODE, notification)
    }

    private fun actionIntent(
        action: String,
        habitId: Long,
        reminderId: Long,
        notifId: Int,
        dateStr: String,
        reqOffset: Int
    ): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            this.action = action
            putExtra(NotificationActionReceiver.EXTRA_HABIT_ID, habitId)
            putExtra(NotificationActionReceiver.EXTRA_REMINDER_ID, reminderId)
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
            putExtra(NotificationActionReceiver.EXTRA_LOCAL_DATE, dateStr)
        }
        return PendingIntent.getBroadcast(
            context,
            notifId * 10 + reqOffset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
