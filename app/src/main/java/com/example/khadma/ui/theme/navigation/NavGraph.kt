package com.example.khadma.ui.theme.navigation
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.khadma.ui.theme.auth.LoginScreen
import com.example.khadma.ui.theme.auth.SignUpScreen
import com.example.khadma.ui.theme.auth.ChooseAccountScreen
import com.example.khadma.ui.theme.home.ChangePasswordScreen
import com.example.khadma.ui.theme.home.DiscoverScreen
import com.example.khadma.ui.theme.home.HomeScreen
import com.example.khadma.ui.theme.home.MessageDetailScreen
import com.example.khadma.ui.theme.home.MessagesScreen
import com.example.khadma.ui.theme.home.NotificationScreen
import com.example.khadma.ui.theme.home.ProfileScreen
import com.example.khadma.ui.theme.home.PostJobScreen
import com.example.khadma.ui.theme.home.ProposalsScreen
import com.example.khadma.ui.theme.home.FreelancerDashboardScreen
import com.example.khadma.ui.theme.home.ClientDashboardScreen
import com.example.khadma.ui.theme.home.SettingsScreen
import com.example.khadma.ui.theme.home.TopRatedFreelancersScreen
import com.example.khadma.ui.theme.home.EarningsScreen
import com.example.khadma.ui.theme.splash.Splash1
import com.example.khadma.ui.theme.splash.Splash2
import com.example.khadma.ui.theme.splash.Splash3
import com.example.khadma.ui.theme.splash.Splash4
import com.example.khadma.ui.theme.splash.Screen2
import com.example.khadma.ui.theme.splash.Screen3
import com.example.khadma.ui.theme.splash.Screen4
import com.example.khadma.ui.theme.splash.Screen5
import com.example.khadma.ui.theme.splash.Screen6
import com.example.khadma.ui.theme.splash.Screen7
import com.example.khadma.ui.theme.splash.Screen8
import com.example.khadma.ui.theme.splash.Screen9

@Composable
fun AppNavGraph(darkTheme: Boolean, onToggleDarkMode: () -> Unit) {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "screen2"
    ) {
        // Animated Splash Screens
        composable("screen2") { Screen2(navController) }
        composable("screen3") { Screen3(navController) }
        composable("screen4") { Screen4(navController) }
        composable("screen5") { Screen5(navController) }
        composable("screen6") { Screen6(navController) }
        composable("screen7") { Screen7(navController) }
        composable("screen8") { Screen8(navController) }
        composable("screen9") { Screen9(navController) }

        // Interactive Splash Screens
        composable("splash1") { Splash1(navController) }
        composable("splash2") { Splash2(navController) }
        composable("splash3") { Splash3(navController) }
        composable("splash4") { Splash4(navController) }

        // Auth
        composable("choose_account") { ChooseAccountScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("signup") { SignUpScreen(navController) }

        // Main App
        composable("home") { HomeScreen(navController) }
        composable("freelancer_dashboard") { FreelancerDashboardScreen(navController) }
        composable("client_dashboard") { ClientDashboardScreen(navController) }
        composable("post_job") { PostJobScreen(navController) }
        composable("proposals") { ProposalsScreen(navController) }
        composable("discover") { DiscoverScreen(navController) }
        composable("top_rated_freelancers") { TopRatedFreelancersScreen(navController) }
        composable("earnings") { EarningsScreen(navController) }
        
        // Dynamic Profile Route
        composable(
            route = "profile/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            ProfileScreen(navController, userId) 
        }
        
        composable("profile") { ProfileScreen(navController) }

        composable("messages") { MessagesScreen(navController) }
        
        // Dynamic Message Detail Route
        composable(
            route = "message_detail/{chatId}",
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId")
            MessageDetailScreen(navController, chatId)
        }
        
        composable("message_detail") { MessageDetailScreen(navController) }

        composable("notification") { NotificationScreen(navController) }
        composable("settings") { SettingsScreen(navController = navController, darkTheme = darkTheme, onToggleDarkMode = onToggleDarkMode) }
        composable("change_password") { ChangePasswordScreen(navController) }
    }
}
