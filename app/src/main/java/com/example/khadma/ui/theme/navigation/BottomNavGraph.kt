package com.example.khadma.ui.theme.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.khadma.ui.theme.discover.DiscoverScreen
//import com.example.khadma.ui.theme.home.HomeScreen
import com.example.khadma.ui.theme.messages.MessagesScreen

@Composable
fun BottomNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController, 
        startDestination = BottomBarScreen.Home.route
    ) {
      /*  composable(route = BottomBarScreen.Home.route) {
            HomeScreen()
        }*/
        composable(route = BottomBarScreen.Discover.route) {
            DiscoverScreen(navController)
        }
        composable(route = BottomBarScreen.TopRated.route) {
            // Top Rated Screen - Placeholder
        }
        composable(route = BottomBarScreen.Messages.route) {
            MessagesScreen(navController)
        }
        composable(route = BottomBarScreen.Profile.route) {
            // Profile Screen - Placeholder
        }
    }
}