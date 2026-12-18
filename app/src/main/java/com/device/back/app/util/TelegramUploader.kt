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

    /** Result of an upload attempt, so the caller can tell "too big, skip
     *  and don't retry" apart from "failed, retry next sync". */
    sealed class UploadResult {
        object Success : UploadResult()
        object Failed : UploadResult()
        /** File exceeds Telegram's bot API hard limit (50 MB) even for
         *  sendDocument — this will never succeed, so the caller should
         *  mark it done/skipped rather than retrying forever. */
        object TooLarge : UploadResult()
    }

    /** Copies the content:// uri to a temp file (Bot API multipart needs a
     *  real body) then uploads it, choosing the right method/fallback for
     *  size:
     *  - Photos over ~10 MB: sendPhoto would reject or silently downscale
     *    them, so send as sendDocument instead (keeps original quality).
     *  - Anything over 50 MB: the Bot API can't accept it via any method
     *    (that's a platform limit, not something this app can work around
     *    without running a self-hosted Local Bot API server) — reported as
     *    TooLarge so it isn't retried every sync forever.
     *  deviceName, if non-blank, is added as a caption so a shared
     *  channel fed by multiple phones still shows which device a file
     *  came from. */
    fun upload(
        uri: Uri,
        displayName: String,
        kind: Kind,
        mimeType: String?,
        deviceName: String = ""
    ): UploadResult {
        val tempFile = File.createTempFile("upload_", "_$displayName")
        try {
            contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return UploadResult.Failed

            val sizeBytes = tempFile.length()
            if (sizeBytes > BOT_API_HARD_LIMIT_BYTES) {
                return UploadResult.TooLarge
            }

            val effectiveKind = if (kind == Kind.Photo && sizeBytes > PHOTO_INLINE_LIMIT_BYTES) {
                Kind.Document
            } else {
                kind
            }

            val mediaType = (mimeType ?: "application/octet-stream").toMediaTypeOrNull()
            val bodyBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("chat_id", BotConfig.channelId)
                .addFormDataPart(
                    effectiveKind.field, displayName,
                    tempFile.asRequestBody(mediaType)
                )
            if (deviceName.isNotBlank()) {
                bodyBuilder.addFormDataPart("caption", "📱 $deviceName")
            }
            val body = bodyBuilder.build()

            val url = "https://api.telegram.org/bot${BotConfig.botToken}/${effectiveKind.apiMethod}"
            val request = Request.Builder().url(url).post(body).build()

            client.newCall(request).execute().use { response ->
                return if (response.isSuccessful) UploadResult.Success else UploadResult.Failed
            }
        } catch (e: Exception) {
            return UploadResult.Failed
        } finally {
            tempFile.delete()
        }
    }

    companion object {
        private const val PHOTO_INLINE_LIMIT_BYTES = 10L * 1024 * 1024
        private const val BOT_API_HARD_LIMIT_BYTES = 50L * 1024 * 1024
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
