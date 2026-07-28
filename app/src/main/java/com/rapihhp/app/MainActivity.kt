package com.rapihhp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rapihhp.app.core.navigation.RapihHpAppShell
import com.rapihhp.app.core.ui.theme.RapihHpTheme
import com.rapihhp.app.feature.settings.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode = settingsViewModel.themeMode.collectAsStateWithLifecycle().value
            RapihHpTheme(themeMode = themeMode) {
                RapihHpAppShell()
            }
        }
    }
}
