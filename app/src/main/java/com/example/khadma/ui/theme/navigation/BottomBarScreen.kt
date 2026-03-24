package com.example.khadma.ui.theme.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomBarScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomBarScreen(
        route = "home",
        title = "Home",
        icon = Icons.Default.Home
    )

    object Discover : BottomBarScreen(
        route = "discover",
        title = "Discover",
        icon = Icons.Default.Search
    )

    object TopRated : BottomBarScreen(
        route = "top_rated",
        title = "Top Rated",
        icon = Icons.Default.Star
    )

    object Messages : BottomBarScreen(
        route = "messages",
        title = "Messages",
        icon = Icons.Default.Message
    )

    object Profile : BottomBarScreen(
        route = "profile",
        title = "Profile",
        icon = Icons.Default.Person
    )
}
