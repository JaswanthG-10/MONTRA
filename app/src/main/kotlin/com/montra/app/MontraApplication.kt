package com.montra.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.montra.app.core.billing.BillingManager
import com.montra.app.core.data.seed.AssetDataSeeder
import com.montra.app.core.notifications.NotificationChannels
import com.montra.app.core.notifications.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MontraApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var assetDataSeeder: AssetDataSeeder
    @Inject lateinit var billingManager: BillingManager
    @Inject lateinit var reminderScheduler: ReminderScheduler

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureCreated(this)

        // Defer seeding, billing connect, and alarm reconciliation off the main thread for <2s cold start.
        appScope.launch {
            assetDataSeeder.ensureSeeded()
            reminderScheduler.rescheduleAll()
            billingManager.connectAndQuery()
        }
    }
}
