package com.rapihhp.app.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.rapihhp.app.R

enum class TopLevelDestination(
    val route: String,
    val icon: ImageVector,
    @StringRes val iconLabelId: Int,
    @StringRes val titleTextId: Int
) {
    HOME(
        route = "home",
        icon = Icons.Default.Home,
        iconLabelId = R.string.nav_home,
        titleTextId = R.string.nav_home
    ),
    CLEAN(
        route = "clean",
        icon = Icons.Default.DeleteSweep,
        iconLabelId = R.string.nav_cleanup,
        titleTextId = R.string.nav_cleanup
    ),
    APPS(
        route = "apps",
        icon = Icons.Default.Apps,
        iconLabelId = R.string.nav_apps,
        titleTextId = R.string.apps_title
    ),
    SETTINGS(
        route = "settings",
        icon = Icons.Default.Settings,
        iconLabelId = R.string.nav_settings,
        titleTextId = R.string.settings_title
    )
}
