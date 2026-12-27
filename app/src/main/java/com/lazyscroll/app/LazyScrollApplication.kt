package com.lazyscroll.app

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lazyscroll.app.core.constants.LazyScrollConstants
import com.lazyscroll.app.data.apps.InstalledAppsScanner
import com.lazyscroll.app.data.database.LazyScrollDatabase
import com.lazyscroll.app.data.preferences.SettingsDataStore
import com.lazyscroll.app.data.repository.AnalyticsRepository
import com.lazyscroll.app.engine.TimerManager
import com.lazyscroll.app.service.LazyScrollTileService
import com.lazyscroll.app.service.ServiceStateBus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Simple manual dependency container — avoids heavy DI frameworks like Hilt
 * so the codebase stays approachable and fast to build.
 */
class AppContainer(context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val settingsDataStore = SettingsDataStore(context)
    val database = LazyScrollDatabase.getInstance(context)
    val analyticsRepository = AnalyticsRepository(database.analyticsDao())
    val appsScanner = InstalledAppsScanner(context)

    val timerManager = TimerManager(
        scope = appScope,
        onExpired = {
            appScope.launch {
                val notify = ServiceStateBus.settingsSnapshot.sleepTimerNotifyEnabled
                settingsDataStore.update { it.copy(masterEnabled = false) }
                LazyScrollTileService.requestRefresh(context)
                if (notify) {
                    showSleepTimerExpiredNotification(context)
                }
            }
        }
    )

    init {
        // Enforce 30-day local analytics retention on startup.
        appScope.launch {
            runCatching { analyticsRepository.purgeExpiredRecords() }
        }
        // Keep the zero-IO in-memory snapshot in sync with DataStore for ScrollAccessibilityService
        appScope.launch {
            settingsDataStore.settingsFlow.collect { settings ->
                ServiceStateBus.updateSettingsSnapshot(settings)
                LazyScrollTileService.requestRefresh(context)
            }
        }
    }

    private fun showSleepTimerExpiredNotification(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val notification = NotificationCompat.Builder(context, LazyScrollConstants.SLEEP_TIMER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_lazyscroll_monochrome)
            .setContentTitle(context.getString(R.string.sleep_timer_expired_title))
            .setContentText(context.getString(R.string.sleep_timer_expired_body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify(LazyScrollConstants.SLEEP_TIMER_NOTIFICATION_ID, notification)
        }
    }
}

class LazyScrollApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        container = AppContainer(this)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                LazyScrollConstants.SLEEP_TIMER_CHANNEL_ID,
                getString(R.string.sleep_timer_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.sleep_timer_channel_desc)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }
}
