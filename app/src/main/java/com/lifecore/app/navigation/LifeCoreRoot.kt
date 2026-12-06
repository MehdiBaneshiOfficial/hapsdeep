package com.lifecore.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lifecore.app.AppContainer
import com.lifecore.app.R
import com.lifecore.app.domain.model.ThemeMode

/** The five top-level tabs. Activities is a detail screen reached from the dashboard. */
enum class LifeCoreDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
) {
    Dashboard("dashboard", R.string.nav_dashboard, Icons.Outlined.Home),
    Timeline("timeline", R.string.nav_timeline, Icons.Outlined.Schedule),
    Goals("goals", R.string.nav_goals, Icons.Outlined.Flag),
    History("history", R.string.nav_history, Icons.Outlined.History),
    Settings("settings", R.string.nav_settings, Icons.Outlined.Settings),
}

const val ACTIVITIES_ROUTE = "activities"

@Composable
fun LifeCoreRoot(
    container: AppContainer,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val topLevel = LifeCoreDestination.entries.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (topLevel) {
                LifeCoreBottomBar(
                    navController = navController,
                    currentRoute = currentRoute,
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = LifeCoreDestination.Dashboard.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(LifeCoreDestination.Dashboard.route) {
                DashboardRoute(
                    container = container,
                    onManageActivities = { navController.navigate(ACTIVITIES_ROUTE) },
                )
            }
            composable(ACTIVITIES_ROUTE) {
                ActivitiesRoute(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(LifeCoreDestination.Timeline.route) {
                TimelineRoute(container = container)
            }
            composable(LifeCoreDestination.Goals.route) {
                GoalsRoute(container = container)
            }
            composable(LifeCoreDestination.History.route) {
                HistoryRoute(container = container)
            }
            composable(LifeCoreDestination.Settings.route) {
                SettingsRoute(
                    themeMode = themeMode,
                    onThemeChange = onThemeChange,
                )
            }
        }
    }
}

@Composable
private fun LifeCoreBottomBar(
    navController: NavHostController,
    currentRoute: String?,
) {
    NavigationBar {
        LifeCoreDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = {
                    if (currentRoute != destination.route) {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = stringResource(destination.labelRes),
                    )
                },
                label = { Text(stringResource(destination.labelRes)) },
            )
        }
    }
}