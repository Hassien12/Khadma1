package com.example.khadma.ui.theme.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.khadma.R
import com.example.khadma.ui.theme.components.AppTextField

@Composable
fun LoginScreen(navController: NavController) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    val performLogin = {
        if (username.isNotEmpty() && password.isNotEmpty()) {
            val sharedPreferences = context.getSharedPreferences("khadma_prefs", Context.MODE_PRIVATE)
            val selectedRole = sharedPreferences.getString("selected_role", "home")
            sharedPreferences.edit().putBoolean("is_logged_in", true).apply()
            val destination = when(selectedRole) {
                "freelancer" -> "freelancer_dashboard"
                "client" -> "client_dashboard"
                else -> "home"
            }
            navController.navigate(destination) { popUpTo(0) }
        } else {
            Toast.makeText(context, "Please enter username and password", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Left Shape (Orange to Purple Gradient)
                val path1 = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.52f, 0f)
                    lineTo(0f, size.height * 0.9f)
                    close()
                }
                drawPath(
                    path = path1,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFFA000), Color(0xFF6200EE)),
                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.3f, size.height * 0.6f)
                    )
                )

                // Right Shape (Purple Triangle TIP)
                val path2 = Path().apply {
                    moveTo(size.width * 0.45f, 0f)
                    lineTo(size.width * 0.85f, 0f)
                    lineTo(size.width * 0.65f, size.height * 0.45f)
                    close()
                }
                drawPath(
                    path = path2,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF8E24AA), Color(0xFF6200EE)),
                        start = androidx.compose.ui.geometry.Offset(size.width * 0.45f, 0f),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.7f, size.height * 0.3f)
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 2. Logo Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "KHADMA ",
                    style = TextStyle(
                        color = Color(0xFF6200EE),
                        fontSize = 46.sp,
                        fontFamily = FontFamily.Serif
                    )
                )
                Text(
                    text = "HUB",
                    style = TextStyle(
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFA000),
                        drawStyle = Stroke(miter = 10f, width = 3f, join = StrokeJoin.Round)
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Welcome back!",
                style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color.Black)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Log in to existing khadma hub account",
                style = TextStyle(fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 3. Input Fields
            AppTextField(
                value = username,
                onValueChange = { username = it },
                label = "Username",
                leadingIcon = {
                    Icon(Icons.Outlined.Person, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            AppTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                isPassword = true,
                leadingIcon = {
                    Icon(Icons.Outlined.Lock, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                }
            )

            TextButton(
                onClick = { Toast.makeText(context, "Forgot Password Clicked", Toast.LENGTH_SHORT).show() },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Forgot Password?", color = Color.DarkGray, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Login Button
            Button(
                onClick = { performLogin() },
                modifier = Modifier.fillMaxWidth(0.85f).height(54.dp),
                shape = RoundedCornerShape(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        brush = Brush.horizontalGradient(colors = listOf(Color(0xFF4A148C), Color(0xFF8E24AA)))
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("login", color = Color.White, fontSize = 32.sp)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
            
            TextButton(onClick = { navController.navigate("signup") }) {
                Text(buildAnnotatedString {
                    append("Don't have an account? ")
                    withStyle(style = SpanStyle(color = Color(0xFF6200EE), fontWeight = FontWeight.Bold)) {
                        append("Sign Up")
                    }
                })
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SocialLoginIcon(R.drawable.facebook_16423) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com"))
                    context.startActivity(intent)
                }
                SocialLoginIcon(R.drawable.google) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://accounts.google.com"))
                    context.startActivity(intent)
                }
                SocialLoginIcon(R.drawable.apple) {
                    Toast.makeText(context, "Apple Sign-In Selected", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

@Composable
fun SocialLoginIcon(iconRes: Int, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(50.dp)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}
