package com.example.rubikscube.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Timer : Screen("timer", "Таймер", Icons.Outlined.Timer)
    data object History : Screen("history", "История", Icons.Outlined.List)
    data object Algorithms : Screen("algorithms", "Формулы", Icons.Outlined.MenuBook)
    data object Wca : Screen("wca", "WCA", Icons.Outlined.EmojiEvents)
    data object Profile : Screen("profile", "Профиль", Icons.Outlined.Person)
}
val bottomNavItems = listOf(
    Screen.Timer,
    Screen.History,
    Screen.Algorithms,
    Screen.Wca,
    Screen.Profile
)