package com.rapihhp.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.rapihhp.app.feature.apps.AppsScreen
import com.rapihhp.app.feature.cleanup.CleanupScreen
import com.rapihhp.app.feature.dashboard.DashboardScreen
import com.rapihhp.app.feature.settings.SettingsScreen

@Composable
fun RapihHpNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = TopLevelDestination.HOME.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(TopLevelDestination.HOME.route) {
            DashboardScreen()
        }
        composable(TopLevelDestination.CLEAN.route) {
            CleanupScreen()
        }
        composable(TopLevelDestination.APPS.route) {
            AppsScreen()
        }
        composable(TopLevelDestination.SETTINGS.route) {
            SettingsScreen()
        }
    }
}
