package com.lifecore.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lifecore.app.navigation.LifeCoreRoot
import com.lifecore.app.theme.LifeCoreTheme
import com.lifecore.app.ui.settings.SettingsViewModel
import com.lifecore.app.ui.settings.SettingsViewModelFactory

class MainActivity : ComponentActivity() {
    private val container by lazy { AppContainer(application as LifeCoreApplication) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val factory = SettingsViewModelFactory(container.settingsRepository)
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
            val themeMode by settingsViewModel.themeMode.collectAsState()
            LifeCoreTheme(themeMode = themeMode) {
                LifeCoreRoot(
                    container = container,
                    themeMode = themeMode,
                    onThemeChange = settingsViewModel::setThemeMode,
                )
            }
        }
    }
}