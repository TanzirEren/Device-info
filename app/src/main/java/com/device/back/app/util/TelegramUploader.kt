package com.device.back.app.util

import android.content.ContentResolver
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.concurrent.TimeUnit

/** Thin wrapper around the public Telegram Bot API. Nothing here talks to any
 *  server other than api.telegram.org, using the token this build was
 *  compiled with (see BotConfig). */
class TelegramUploader(
    private val contentResolver: ContentResolver
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    sealed class Kind(val apiMethod: String, val field: String) {
        object Photo : Kind("sendPhoto", "photo")
        object Video : Kind("sendVideo", "video")
        object Document : Kind("sendDocument", "document")
    }

    /** Copies the content:// uri to a temp file (Bot API multipart needs a
     *  real body) then uploads it. Returns true on HTTP 200. */
    fun upload(uri: Uri, displayName: String, kind: Kind, mimeType: String?): Boolean {
        val tempFile = File.createTempFile("upload_", "_$displayName")
        try {
            contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return false

            val mediaType = (mimeType ?: "application/octet-stream").toMediaTypeOrNull()
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("chat_id", BotConfig.channelId)
                .addFormDataPart(
                    kind.field, displayName,
                    tempFile.asRequestBody(mediaType)
                )
                .build()

            val url = "https://api.telegram.org/bot${BotConfig.botToken}/${kind.apiMethod}"
            val request = Request.Builder().url(url).post(body).build()

            client.newCall(request).execute().use { response ->
                return response.isSuccessful
            }
        } catch (e: Exception) {
            return false
        } finally {
            tempFile.delete()
        }
    }

    /** Sends a short status/text message to the channel (e.g. sync summary). */
    fun sendMessage(text: String) {
        try {
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("chat_id", BotConfig.channelId)
                .addFormDataPart("text", text)
                .build()
            val url = "https://api.telegram.org/bot${BotConfig.botToken}/sendMessage"
            val request = Request.Builder().url(url).post(body).build()
            client.newCall(request).execute().close()
        } catch (_: Exception) {
            // Best-effort only; a failed status ping shouldn't crash the sync.
        }
    }
}
