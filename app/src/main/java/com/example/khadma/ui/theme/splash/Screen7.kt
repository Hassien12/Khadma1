package com.example.khadma.ui.theme.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.khadma.ui.theme.theme.OrangeAccent
import com.example.khadma.ui.theme.theme.PurplePrimary
import kotlinx.coroutines.delay

@Composable
fun Screen7(navController: NavController) {
    val offsetY = remember { Animatable(-300f) }
    
    LaunchedEffect(Unit) {
        offsetY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        Box(
            modifier = Modifier
                .offset(y = offsetY.value.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.35f)
                .clip(VeeShape())
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(OrangeAccent, PurplePrimary)
                    )
                )
        )
    }

    LaunchedEffect(key1 = true) {
        delay(1500L)
        navController.navigate("screen8") {
            popUpTo("screen7") { inclusive = true }
        }
    }
}

private class VeeShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height * 0.6f)
            lineTo(size.width / 2f, size.height)
            lineTo(0f, size.height * 0.6f)
            close()
        }
        return Outline.Generic(path)
    }
}
