package com.device.back.app.util

import android.content.Context
import android.content.SharedPreferences

/** Tracks what's already been backed up and whether the service should be running. */
class BackupPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("device_back_prefs", Context.MODE_PRIVATE)

    var isBackupEnabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLED, value).apply()

    var lastSyncTimeMillis: Long
        get() = prefs.getLong(KEY_LAST_SYNC, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SYNC, value).apply()

    var totalBackedUp: Int
        get() = prefs.getInt(KEY_TOTAL, 0)
        set(value) = prefs.edit().putInt(KEY_TOTAL, value).apply()

    fun isAlreadyBackedUp(mediaId: Long): Boolean =
        prefs.getStringSet(KEY_DONE_IDS, emptySet())?.contains(mediaId.toString()) == true

    fun markBackedUp(mediaId: Long) {
        val current = prefs.getStringSet(KEY_DONE_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
        current.add(mediaId.toString())
        prefs.edit().putStringSet(KEY_DONE_IDS, current).apply()
    }

    companion object {
        private const val KEY_ENABLED = "backup_enabled"
        private const val KEY_LAST_SYNC = "last_sync"
        private const val KEY_TOTAL = "total_backed_up"
        private const val KEY_DONE_IDS = "done_media_ids"
    }
}
