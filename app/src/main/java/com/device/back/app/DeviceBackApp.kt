package com.device.back.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class DeviceBackApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // IMPORTANCE_MIN: no sound, no heads-up, collapses into the status
            // bar as a small icon only. This is as unobtrusive as Android
            // allows for a foreground service notification — it cannot be
            // removed entirely (Android requires one for a running
            // foreground service), only made as quiet as possible.
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "backup_service_channel"
    }
}
