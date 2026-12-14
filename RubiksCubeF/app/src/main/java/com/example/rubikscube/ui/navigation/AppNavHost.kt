package com.example.rubikscube.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.rubikscube.ui.screens.algorithms.AlgorithmsScreen
import com.example.rubikscube.ui.screens.history.HistoryScreen
import com.example.rubikscube.ui.screens.timer.TimerScreen
import com.example.rubikscube.ui.screens.wca.WcaScreen
import com.example.rubikscube.ui.screens.profile.ProfileScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(Screen.Timer.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Timer.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Timer.route) { TimerScreen() }
            composable(Screen.History.route) { HistoryScreen() }
            composable(Screen.Algorithms.route) { AlgorithmsScreen() }
            composable(Screen.Wca.route) { WcaScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }
        }
    }
}