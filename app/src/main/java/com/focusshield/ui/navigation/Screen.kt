package com.focusshield.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Apps : Screen("apps", "Apps", Icons.Default.Apps)
    data object Stats : Screen("stats", "Stats", Icons.Default.BarChart)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    data object CreateSession : Screen("create_session", "Create Session", Icons.Default.Home)
    data object SelectApps : Screen("select_apps/{sessionId}", "Select Apps", Icons.Default.Apps) {
        fun createRoute(sessionId: Long) = "select_apps/$sessionId"
    }
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Apps,
    Screen.Stats,
    Screen.Settings
)
