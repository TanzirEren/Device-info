package com.device.back.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.device.back.app.util.LockPrefs

private enum class Screen { LOCK, SETUP_PIN, SPLASH, SETTINGS, DASHBOARD }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppFlow()
        }
    }
}

@Composable
private fun AppFlow() {
    val context = LocalContext.current
    val lockPrefs = remember { LockPrefs(context) }

    // The PIN gate comes before anything else — splash included — on
    // every cold start. If no PIN has ever been set, the user is asked to
    // set one once; after that it's required every time the app opens.
    var screen by remember {
        mutableStateOf(if (lockPrefs.hasPin) Screen.LOCK else Screen.SETUP_PIN)
    }

    when (screen) {
        Screen.LOCK -> LockScreen(lockPrefs, onUnlocked = { screen = Screen.SPLASH })
        Screen.SETUP_PIN -> SetupPinScreen(lockPrefs, onDone = { screen = Screen.SPLASH })
        Screen.SPLASH -> SplashScreen(onFinished = { screen = Screen.SETTINGS })
        Screen.SETTINGS -> SettingsScreen(onContinue = { screen = Screen.DASHBOARD })
        Screen.DASHBOARD -> DashboardScreen()
    }
}
