package com.montra.app.core.notifications.receiver

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.montra.app.core.domain.model.CompletionLog
import com.montra.app.core.domain.model.CompletionStatus
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.streak.StreakCalculator
import com.montra.app.core.notifications.NotificationHelper
import com.montra.app.core.notifications.ReminderScheduler
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@AndroidEntryPoint
class ReminderAlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var habitRepository: HabitRepository
    @Inject lateinit var mantraRepository: MantraRepository
    @Inject lateinit var reminderRepository: ReminderRepository
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var reminderScheduler: ReminderScheduler
    @Inject lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = settingsRepository.getSettings()
                if (!settings.notificationsEnabled) return@launch

                if (intent.getBooleanExtra(EXTRA_IS_MANTRA, false)) {
                    if (settings.morningMantraEnabled) {
                        val mantra = mantraRepository.observeActiveHomeMantra().firstOrNull()
                        if (mantra != null) {
                            notificationHelper.showMorningMantraNotification(mantra.text, settings.languageTag)
                        }
                        reminderScheduler.scheduleMorningMantra(settings)
                    }
                    return@launch
                }

                val habitId = intent.getLongExtra(EXTRA_HABIT_ID, -1L)
                val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
                val requestCode = intent.getIntExtra(EXTRA_REQUEST_CODE, 0)
                if (habitId <= 0L) return@launch

                val habit = habitRepository.getHabit(habitId) ?: return@launch
                if (!habit.isArchived && StreakCalculator.isScheduledOn(habit.schedule, LocalDate.now())) {
                    val linkedMantra = mantraRepository.observeMantraForHabit(habitId).firstOrNull()
                    notificationHelper.showHabitNotification(
                        habit = habit,
                        reminderId = reminderId,
                        requestCode = requestCode,
                        mantraText = linkedMantra?.text,
                        languageTag = settings.languageTag
                    )
                }

                // Clear snooze and schedule next recurring trigger.
                if (reminderId > 0L) {
                    reminderRepository.setSnoozeUntil(reminderId, null)
                    reminderRepository.getById(reminderId)?.let {
                        reminderScheduler.scheduleReminder(it.copy(snoozeUntilMs = null), settings)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_OWNER_TYPE = "extra_owner_type"
        const val EXTRA_HABIT_ID = "extra_habit_id"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_REQUEST_CODE = "extra_request_code"
        const val EXTRA_IS_MANTRA = "extra_is_mantra"
    }
}

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    @Inject lateinit var habitRepository: HabitRepository
    @Inject lateinit var completionRepository: CompletionRepository
    @Inject lateinit var reminderRepository: ReminderRepository
    @Inject lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val habitId = intent.getLongExtra(EXTRA_HABIT_ID, -1L)
                val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
                val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
                val date = intent.getStringExtra(EXTRA_LOCAL_DATE)?.let(LocalDate::parse) ?: LocalDate.now()

                when (intent.action) {
                    ACTION_DONE -> {
                        if (habitId > 0L) {
                            val habit = habitRepository.getHabit(habitId)
                            completionRepository.upsertLog(
                                CompletionLog(
                                    habitId = habitId,
                                    localDate = date,
                                    status = CompletionStatus.DONE,
                                    value = habit?.targetValue ?: 1
                                )
                            )
                        }
                    }
                    ACTION_SKIP -> {
                        if (habitId > 0L) {
                            completionRepository.upsertLog(
                                CompletionLog(
                                    habitId = habitId,
                                    localDate = date,
                                    status = CompletionStatus.SKIPPED,
                                    value = 0
                                )
                            )
                        }
                    }
                    ACTION_SNOOZE -> {
                        if (reminderId > 0L) {
                            val reminder = reminderRepository.getById(reminderId)
                            if (reminder != null) {
                                val snoozeUntil = reminderScheduler.scheduleSnooze(reminder, delayMinutes = 15)
                                reminderRepository.setSnoozeUntil(reminderId, snoozeUntil)
                            }
                        }
                    }
                }
                if (notifId != 0) {
                    context.getSystemService(NotificationManager::class.java)?.cancel(notifId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_DONE = "com.montra.app.ACTION_DONE"
        const val ACTION_SKIP = "com.montra.app.ACTION_SKIP"
        const val ACTION_SNOOZE = "com.montra.app.ACTION_SNOOZE"
        const val EXTRA_HABIT_ID = "extra_habit_id"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_LOCAL_DATE = "extra_local_date"
    }
}

class RescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val supported = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        )
        if (action in supported) {
            val request = OneTimeWorkRequestBuilder<RescheduleRemindersWorker>().build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "montra_reschedule_reminders",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}

@HiltWorker
class RescheduleRemindersWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val reminderScheduler: ReminderScheduler
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        return runCatching {
            reminderScheduler.rescheduleAll()
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() }
        )
    }
}
