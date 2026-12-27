package com.calcsphere.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.calcsphere.app.data.AppPreferences
import com.calcsphere.app.ui.CalcSphereApp
import com.calcsphere.app.ui.theme.CalcSphereTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = AppPreferences(this)
        updateKeepScreenOn(preferences.keepScreenOn)

        setContent {
            var darkTheme by remember { mutableStateOf(preferences.darkTheme) }
            var accentIndex by remember { mutableStateOf(preferences.accentColor) }
            CalcSphereTheme(darkTheme = darkTheme, accentIndex = accentIndex) {
                CalcSphereApp(
                    preferences = preferences,
                    onThemeChanged = { darkTheme = it },
                    onAccentChanged = { accentIndex = it },
                    onKeepScreenOnChanged = ::updateKeepScreenOn
                )
            }
        }
    }

    private fun updateKeepScreenOn(enabled: Boolean) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}
