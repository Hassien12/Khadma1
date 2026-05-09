package com.example.khadma.ui.theme.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import com.example.khadma.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.ui.theme.theme.OrangeAccent
import kotlinx.coroutines.delay

@Composable
fun Screen9(navController: NavController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val scale = remember { Animatable(0.8f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // أنميشن الدخول للعناصر
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        alpha.animateTo(1f, animationSpec = tween(1000))
        
        delay(2000L)

        // نذهب دائماً لشاشات الترحيب التفاعلية (Splash1) بعد الأنميشن
        navController.navigate("splash1") {
            popUpTo(0) { inclusive = true }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            modifier = Modifier.alpha(alpha.value).scale(scale.value),
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
                    append("KHADMA ")
                }
                withStyle(style = SpanStyle(color = OrangeAccent, fontWeight = FontWeight.Bold)) {
                    append("HUB")
                }
            },
            fontSize = 32.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        Image(
            modifier = Modifier
                .size(200.dp)
                .scale(scale.value)
                .alpha(alpha.value),
            painter = painterResource(id = R.drawable.happy), 
            contentDescription = null
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            modifier = Modifier.alpha(alpha.value),
            text = "LOREM IPSUM",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            modifier = Modifier.alpha(alpha.value),
            text = "Lorem Ipsum is a dummy text\nused as placeholder",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
