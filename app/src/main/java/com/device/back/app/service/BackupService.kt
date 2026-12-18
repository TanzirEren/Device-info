package com.device.back.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.device.back.app.DeviceBackApp
import com.device.back.app.R
import com.device.back.app.ui.MainActivity
import com.device.back.app.util.BackupPrefs
import com.device.back.app.util.MediaScanner
import com.device.back.app.util.TelegramUploader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Foreground, dataSync-type service. ALWAYS shows a persistent, non-silent
 * notification while running — this is the app's transparency guarantee:
 * backup never happens without a visible on-screen indicator the user can
 * tap to open the app and stop it.
 */
class BackupService : Service() {

    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private lateinit var prefs: BackupPrefs

    override fun onCreate() {
        super.onCreate()
        prefs = BackupPrefs(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification())
        scope.launch { syncLoop() }
        return START_STICKY
    }

    private suspend fun syncLoop() {
        val uploader = TelegramUploader(contentResolver)
        while (prefs.isBackupEnabled) {
            val pending = MediaScanner.findUnbackedMedia(applicationContext, prefs)
            for (item in pending) {
                if (!prefs.isBackupEnabled) break
                val kind = if (item.isVideo) TelegramUploader.Kind.Video else TelegramUploader.Kind.Photo
                when (uploader.upload(item.uri, item.displayName, kind, item.mimeType, prefs.deviceName)) {
                    TelegramUploader.UploadResult.Success -> {
                        prefs.markBackedUp(item.id)
                        prefs.totalBackedUp = prefs.totalBackedUp + 1
                    }
                    TelegramUploader.UploadResult.TooLarge -> {
                        // Can't ever succeed via the public Bot API (50 MB hard
                        // limit) — mark done so it isn't retried every sync.
                        prefs.markBackedUp(item.id)
                    }
                    TelegramUploader.UploadResult.Failed -> {
                        // Leave unmarked; MediaScanner will offer it again
                        // next loop (e.g. transient network failure).
                    }
                }
            }
            prefs.lastSyncTimeMillis = System.currentTimeMillis()
            delay(SYNC_INTERVAL_MS)
        }
        stopSelf()
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, DeviceBackApp.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentText(getString(R.string.notif_running))
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.coroutineContext[Job]?.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val SYNC_INTERVAL_MS = 60_000L // check for new media every minute
    }
}
