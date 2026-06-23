package com.example.khadma.ui.theme.navigation
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.khadma.ui.theme.auth.LoginScreen
import com.example.khadma.ui.theme.auth.SignUpScreen
import com.example.khadma.ui.theme.auth.ChooseAccountScreen
import com.example.khadma.ui.theme.auth.ForgetPasswordScreen
import com.example.khadma.ui.theme.auth.VerifyCodeScreen
import com.example.khadma.ui.theme.auth.ResetPasswordScreen
import com.example.khadma.ui.theme.auth.social.SocialAuthWebScreen
import com.example.khadma.ui.theme.home.ChangePasswordScreen
import com.example.khadma.ui.theme.home.DiscoverScreen
import com.example.khadma.ui.theme.home.HomeScreen
import com.example.khadma.ui.theme.home.MessageDetailScreen
import com.example.khadma.ui.theme.home.MessagesScreen
import com.example.khadma.ui.theme.home.NotificationScreen
import com.example.khadma.ui.theme.profile.ProfileScreen
import com.example.khadma.ui.theme.home.PostJobScreen
import com.example.khadma.ui.theme.home.ProposalsScreen
import com.example.khadma.ui.theme.home.FreelancerDashboardScreen
import com.example.khadma.ui.theme.home.ClientDashboardScreen
import com.example.khadma.ui.theme.home.SettingsScreen
import com.example.khadma.ui.theme.home.TopRatedFreelancersScreen
import com.example.khadma.ui.theme.home.EarningsScreen
import com.example.khadma.ui.theme.home.PaymentScreen
import com.example.khadma.ui.theme.home.JobDetailScreen
import com.example.khadma.ui.theme.home.OrderTrackingScreen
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
import com.example.khadma.ui.theme.home.ConsultationScreen
import com.example.khadma.ui.theme.splash.Screen9
import com.example.khadma.ui.theme.splash.SplashScreen

import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.ui.theme.api.RetrofitClient
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.khadma.ui.viewmodel.StartupViewModel

@Composable
fun AppNavGraph(darkTheme: Boolean, onToggleDarkMode: () -> Unit) {
    val navController = rememberNavController()
    val startupViewModel: StartupViewModel = hiltViewModel()
    val state by startupViewModel.state

    val startDestination = "freelancer_dashboard" // Temporary bypass for testing

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -1000 }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 1000 }) + fadeOut() }
    ) {
        composable("splash") { SplashScreen(navController) }

        // Animated Splash Screens
        composable("screen2", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Screen2(navController) }
        composable("screen3", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Screen3(navController) }
        composable("screen4", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Screen4(navController) }
        composable("screen5", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Screen5(navController) }
        composable("screen6", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Screen6(navController) }
        composable("screen7", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Screen7(navController) }
        composable("screen8", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Screen8(navController) }
        composable("screen9", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Screen9(navController) }

        // Interactive Splash Screens
        composable("splash1", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Splash1(navController) }
        composable("splash2", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Splash2(navController) }
        composable("splash3", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Splash3(navController) }
        composable("splash4", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) { Splash4(navController) }

        // Auth
        composable("choose_account") { ChooseAccountScreen(navController) }
        composable("login") { LoginScreen(navController) }
        // composable("signup") { SignUpScreen(navController) } // Removed as per user request
        
        composable(
            route = "social_auth/{platform}",
            arguments = listOf(navArgument("platform") { type = NavType.StringType })
        ) { backStackEntry ->
            val platform = backStackEntry.arguments?.getString("platform") ?: "Google"
            SocialAuthWebScreen(navController, platform)
        }

        composable("forget_password") { ForgetPasswordScreen(navController) }
        
        composable(
            route = "verify_code/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            VerifyCodeScreen(navController, email)
        }

        composable(
            route = "reset_password/{email}/{code}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("code") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val code = backStackEntry.arguments?.getString("code") ?: ""
            ResetPasswordScreen(navController, email, code)
        }

        // Main App
        composable("home") { HomeScreen(navController) }
        composable("freelancer_dashboard") { FreelancerDashboardScreen(navController) }
        composable("client_dashboard") { ClientDashboardScreen(navController) }
        composable("post_job") { PostJobScreen(navController) }
        
        composable(
            route = "job_detail/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            JobDetailScreen(navController, jobId)
        }
        
        composable(
            route = "proposals/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: "0"
            ProposalsScreen(navController, jobId)
        }

        composable("proposals") { ProposalsScreen(navController, "0") }
        composable("discover") { DiscoverScreen(navController) }
        composable("top_rated_freelancers") { TopRatedFreelancersScreen(navController) }
        composable("earnings") { PaymentScreen(navController) }
        composable("wallet") { PaymentScreen(navController) }
        
        composable(
            route = "payment?orderId={orderId}&isJobOrder={isJobOrder}",
            arguments = listOf(
                navArgument("orderId") { 
                    type = NavType.IntType
                    defaultValue = -1 
                },
                navArgument("isJobOrder") { 
                    type = NavType.BoolType
                    defaultValue = true
                }
            )
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getInt("orderId").let { if (it == -1) null else it }
            val isJobOrder = backStackEntry.arguments?.getBoolean("isJobOrder") ?: true
            PaymentScreen(navController, orderId, isJobOrder)
        }
        
        composable(
            route = "order_tracking/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderTrackingScreen(navController, orderId)
        }
        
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
            route = "message_detail/{userId}/{userName}",
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("userName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            val userName = backStackEntry.arguments?.getString("userName")
            MessageDetailScreen(navController, userId, userName)
        }
        
        composable("message_detail") { MessageDetailScreen(navController, null, null) }

        composable("notification") { NotificationScreen(navController) }
        composable("consultation") { ConsultationScreen(navController) }
        composable("settings") { SettingsScreen(navController = navController, darkTheme = darkTheme, onToggleDarkMode = onToggleDarkMode) }
        composable("change_password") { ChangePasswordScreen(navController) }
    }
}
