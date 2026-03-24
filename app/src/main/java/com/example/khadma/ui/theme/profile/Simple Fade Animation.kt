package com.example.khadma.ui.theme.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
//import com.example.khadma.ui.theme.home.HomeScreen

@Composable
fun FadeInContent(content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(800))
    ) {
        content()
       /* FadeInContent {
            HomeScreen()
        }*/
    }
}

