# Keep OkHttp/Okio internals that are accessed via reflection.
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Google Tink (pulled in by androidx.security:security-crypto for
# EncryptedSharedPreferences, used by LockPrefs) references several
# optional/compile-time-only classes that aren't in our dependency tree
# and are never reached at runtime by the local (non-remote-key) usage
# this app relies on: error-prone annotations, and Tink's KeysDownloader
# (google-http-client + joda-time), which is only used for fetching keys
# over the network — something this app never does. R8 fails strict-mode
# verification on these unless told they're safe to ignore (standard
# upstream guidance for this exact warning with security-crypto/Tink).
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn com.google.api.client.**
-dontwarn org.joda.time.**
-keep class com.google.crypto.tink.** { *; }
