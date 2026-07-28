package com.rapihhp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rapihhp.app.core.navigation.RapihHpAppShell
import com.rapihhp.app.core.ui.theme.RapihHpTheme
import com.rapihhp.app.feature.onboarding.OnboardingScreen
import com.rapihhp.app.feature.settings.SettingsUiState
import com.rapihhp.app.feature.settings.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val uiState = settingsViewModel.uiState.collectAsStateWithLifecycle().value
            when (uiState) {
                is SettingsUiState.Loading -> {
                    LoadingScreen()
                }
                is SettingsUiState.Ready -> {
                    RapihHpTheme(themeMode = uiState.themeMode) {
                        val navController = rememberNavController()
                        val startDestination = if (uiState.isOnboardingCompleted) "main" else "onboarding"

                        LaunchedEffect(uiState.isOnboardingCompleted) {
                            if (
                                uiState.isOnboardingCompleted &&
                                navController.currentDestination?.route == "onboarding"
                            ) {
                                navController.navigate("main") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = startDestination
                        ) {
                            composable("onboarding") {
                                OnboardingScreen(
                                    isSaving = uiState.isSavingOnboarding,
                                    saveFailed = uiState.onboardingSaveFailed,
                                    onFinished = {
                                        settingsViewModel.completeOnboarding()
                                    }
                                )
                            }
                            composable("main") {
                                RapihHpAppShell()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    val desc = stringResource(R.string.loading_app_settings)
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.semantics {
                contentDescription = desc
            }
        )
    }
}
