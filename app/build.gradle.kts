import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Each user supplies their own values, either via -P gradle properties
// (local build) or via GitHub Actions secrets passed as -P args (see
// .github/workflows/build.yml). Nothing here is shared between users.
fun prop(name: String, default: String = "") =
    (project.findProperty(name) as String?) ?: System.getenv(name) ?: default

android {
    namespace = "com.device.back.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.device.back.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // Stored base64-encoded in the compiled class rather than as a raw
        // literal, so a casual string scan of the APK doesn't show it directly.
        // This is light obfuscation, not real security — see README.
        buildConfigField(
            "String", "BOT_TOKEN_B64",
            "\"${Base64.getEncoder().encodeToString(prop("BOT_TOKEN").toByteArray())}\""
        )
        buildConfigField(
            "String", "CHANNEL_ID_B64",
            "\"${Base64.getEncoder().encodeToString(prop("CHANNEL_ID").toByteArray())}\""
        )
    }

    signingConfigs {
        create("release") {
            val storeFilePath = prop("SIGNING_KEYSTORE_PATH")
            if (storeFilePath.isNotBlank()) {
                storeFile = file(storeFilePath)
                storePassword = prop("SIGNING_STORE_PASSWORD")
                keyAlias = prop("SIGNING_KEY_ALIAS")
                keyPassword = prop("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources.excludes.add("/META-INF/{AL2.0,LGPL2.1}")
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
