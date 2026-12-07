package com.montra.app.feature.focus

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.montra.app.core.domain.i18n.MontraI18n
import com.montra.app.core.notifications.NotificationChannels
import java.util.Locale

class FocusTimerService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val strings = MontraI18n.forTag(Locale.getDefault().language)
        NotificationChannels.ensureCreated(this, strings.language.tag)
        val label = intent?.getStringExtra(EXTRA_LABEL) ?: strings.focusSessionInProgress
        val notification: Notification = NotificationCompat.Builder(this, NotificationChannels.FOCUS_TIMER)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(strings.focusForegroundTitle)
            .setContentText(label)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)
        return START_NOT_STICKY
    }

    companion object {
        const val ACTION_START = "com.montra.app.focus.START"
        const val ACTION_STOP = "com.montra.app.focus.STOP"
        const val EXTRA_LABEL = "extra_label"
        private const val NOTIFICATION_ID = 77_001

        fun start(context: Context, label: String) {
            val intent = Intent(context, FocusTimerService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_LABEL, label)
            }
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, FocusTimerService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
