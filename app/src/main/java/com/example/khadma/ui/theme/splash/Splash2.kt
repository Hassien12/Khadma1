package com.example.khadma.ui.theme.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.khadma.R
import com.example.khadma.ui.theme.components.PageIndicator
import com.example.khadma.ui.theme.theme.OrangeAccent
import com.example.khadma.ui.theme.theme.PurplePrimary

import com.example.khadma.ui.theme.api.SessionManager
import androidx.compose.runtime.remember

@Composable
fun Splash2(navController: NavHostController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val isLoggedIn = sessionManager.isLoggedIn()

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // زر التخطي يوجه دائماً لصفحة تسجيل الدخول
        TextButton(
            onClick = { 
                navController.navigate("choose_account") { popUpTo(0) }
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 40.dp, end = 24.dp)
        ) {
            Text(
                text = "Skip",
                color = PurplePrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                modifier = Modifier.size(200.dp),
                painter = painterResource(id = R.drawable.work),
                contentDescription = null
            )
            Spacer(modifier = Modifier.height(80.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Mobile Application\nDevelopment",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrangeAccent,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Lorem ipsum dolor sit amet,\nconsectetur adipiscing elit.",
                    fontSize = 16.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(120.dp))
            PageIndicator(pageCount = 4, currentPage = 1)
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { navController.navigate("splash3") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            ) {
                Text(text = "Next")
            }
        }
    }
}
