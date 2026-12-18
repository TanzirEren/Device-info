package com.device.back.app.util

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore

data class MediaItem(
    val id: Long,
    val uri: Uri,
    val displayName: String,
    val mimeType: String?,
    val isVideo: Boolean
)

/** Reads the device's photo/video index via MediaStore. Only reads metadata
 *  the user already granted READ_MEDIA_IMAGES/VIDEO for; nothing here touches
 *  any other content type (no SMS, call log, contacts, location). */
object MediaScanner {

    fun findUnbackedMedia(context: Context, prefs: BackupPrefs): List<MediaItem> {
        val results = mutableListOf<MediaItem>()
        results += queryCollection(
            context,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            isVideo = false,
            prefs = prefs
        )
        results += queryCollection(
            context,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            isVideo = true,
            prefs = prefs
        )
        return results.sortedBy { it.id }
    }

    private fun queryCollection(
        context: Context,
        collection: Uri,
        isVideo: Boolean,
        prefs: BackupPrefs
    ): List<MediaItem> {
        val items = mutableListOf<MediaItem>()
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE
        )
        context.contentResolver.query(
            collection, projection, null, null,
            "${MediaStore.MediaColumns.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                if (prefs.isAlreadyBackedUp(id)) continue
                val uri = ContentUris.withAppendedId(collection, id)
                items += MediaItem(
                    id = id,
                    uri = uri,
                    displayName = cursor.getString(nameCol) ?: "file_$id",
                    mimeType = cursor.getString(mimeCol),
                    isVideo = isVideo
                )
            }
        }
        return items
    }
}
