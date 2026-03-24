package com.example.khadma.ui.theme.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    // Screen-1: Empty White Screen
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    )

    LaunchedEffect(key1 = true) {
        delay(800L)
        navController.navigate("screen2") {
            popUpTo("splash") { inclusive = true }
        }
    }
}
