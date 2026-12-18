# Keep OkHttp/Okio internals that are accessed via reflection.
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Google Tink (pulled in by androidx.security:security-crypto for
# EncryptedSharedPreferences, used by LockPrefs) references error-prone
# annotations that are compile-time-only and not shipped at runtime.
# R8 fails strict-mode verification on these unless told they're safe
# to ignore (standard upstream guidance for this exact warning).
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-keep class com.google.crypto.tink.** { *; }
