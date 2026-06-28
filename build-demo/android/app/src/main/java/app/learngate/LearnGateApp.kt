package app.learngate

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LearnGateApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        val monitorChannel = NotificationChannel(
            "learngate_monitor",
            "App Monitor",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps LearnGate running to monitor app usage"
            setShowBadge(false)
        }

        val alertChannel = NotificationChannel(
            "learngate_alerts",
            "Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Lockout and tamper alerts"
        }

        manager.createNotificationChannel(monitorChannel)
        manager.createNotificationChannel(alertChannel)
    }
}
