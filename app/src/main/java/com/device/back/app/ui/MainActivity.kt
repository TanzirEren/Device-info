package com.device.back.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

private enum class Screen { SPLASH, SETTINGS, DASHBOARD }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var screen by remember { mutableStateOf(Screen.SPLASH) }
            when (screen) {
                Screen.SPLASH -> SplashScreen(onFinished = { screen = Screen.SETTINGS })
                Screen.SETTINGS -> SettingsScreen(onContinue = { screen = Screen.DASHBOARD })
                Screen.DASHBOARD -> DashboardScreen()
            }
        }
    }
}
