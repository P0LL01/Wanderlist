package com.etraveli.wanderlist

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.etraveli.wanderlist.ui.WanderlistApp
import com.etraveli.wanderlist.ui.theme.ThemeViewModel
import com.etraveli.wanderlist.ui.theme.WanderlistTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModel.Factory)
            val savedDarkTheme by themeViewModel.darkTheme.collectAsStateWithLifecycle()
            // Nothing saved yet? Follow the phone's setting
            val darkTheme = savedDarkTheme ?: isSystemInDarkTheme()

            // The status bar icons follow the app theme, not only the phone's setting
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                )
                onDispose {}
            }

            WanderlistTheme(darkTheme = darkTheme) {
                WanderlistApp(
                    darkTheme = darkTheme,
                    onDarkThemeChange = themeViewModel::onDarkThemeChange,
                )
            }
        }
    }
}
