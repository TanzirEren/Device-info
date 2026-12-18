package com.device.back.app.util

import android.util.Base64
import com.device.back.app.BuildConfig

/**
 * Bot token and channel id are supplied per-build by whoever compiles this
 * app (via Gradle properties / GitHub Actions secrets — see README and
 * .github/workflows/build.yml). They are baked into BuildConfig at build
 * time, base64-encoded so they don't show up as a raw string in a quick
 * `strings`/grep pass of the APK. This is light obfuscation only: anyone
 * willing to decompile the APK can still recover them. Treat your bot
 * token like a password — if this APK ever leaves your own device, rotate
 * the token with @BotFather.
 */
object BotConfig {
    val botToken: String by lazy {
        String(Base64.decode(BuildConfig.BOT_TOKEN_B64, Base64.DEFAULT))
    }
    val channelId: String by lazy {
        String(Base64.decode(BuildConfig.CHANNEL_ID_B64, Base64.DEFAULT))
    }

    val isConfigured: Boolean
        get() = botToken.isNotBlank() && channelId.isNotBlank()
}
