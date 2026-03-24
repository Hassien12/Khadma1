package com.example.khadma.ui.theme.splash

import androidx.compose.foundation.Image
import com.example.khadma.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.khadma.ui.theme.theme.OrangeAccent
import kotlinx.coroutines.delay

@Composable
fun Screen9(navController: NavController) {
    LaunchedEffect(key1 = true) {
        delay(1500L)
        navController.navigate("splash1") {
            popUpTo("screen9") { inclusive = true }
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
            modifier = Modifier.size(200.dp),
            painter = painterResource(id = R.drawable.happy), 
            contentDescription = null
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "LOREM IPSUM",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Lorem Ipsum is a dummy text\nused as placeholder",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
