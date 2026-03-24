package com.example.khadma.ui.theme.auth

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.khadma.ui.theme.theme.OrangeAccent
import com.example.khadma.ui.theme.theme.PurplePrimary

@Composable
fun ChooseAccountScreen(navController: NavController) {
    var selectedRole by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // Decorative shapes at the top
        Canvas(modifier = Modifier.fillMaxWidth().height(240.dp)) {
            val path1 = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width * 0.48f, 0f)
                lineTo(0f, size.height * 0.82f)
                close()
            }
            drawPath(
                path = path1,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFA000), Color(0xFF6200EE)),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.35f, size.height * 0.5f)
                )
            )

            val path2 = Path().apply {
                moveTo(size.width * 0.44f, 0f)
                lineTo(size.width * 0.85f, 0f)
                lineTo(size.width * 0.65f, size.height * 0.42f)
                close()
            }
            drawPath(
                path = path2,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF8E24AA), Color(0xFF6200EE)),
                    start = Offset(size.width * 0.45f, 0f),
                    end = Offset(size.width * 0.7f, size.height * 0.3f)
                )
            )
        }

        // Skip Button
        TextButton(
            onClick = { 
                val sharedPreferences = context.getSharedPreferences("khadma_prefs", Context.MODE_PRIVATE)
                sharedPreferences.edit().putString("selected_role", "home").apply()
                navController.navigate("home") {
                    popUpTo(0)
                }
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 16.dp)
        ) {
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(200.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = PurplePrimary, fontSize = 36.sp, fontWeight = FontWeight.Bold)) {
                        append("KHADMA ")
                    }
                    withStyle(style = SpanStyle(color = OrangeAccent, fontSize = 36.sp, fontWeight = FontWeight.Bold)) {
                        append("HUB")
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Welcome !",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(48.dp))

            AccountTypeItem(
                title = "Log in as",
                role = "freelancer",
                isSelected = selectedRole == "freelancer",
                onClick = { selectedRole = "freelancer" }
            )

            Spacer(modifier = Modifier.height(16.dp))

            AccountTypeItem(
                title = "Log in as",
                role = "client",
                isSelected = selectedRole == "client",
                onClick = { selectedRole = "client" }
            )

            Spacer(modifier = Modifier.weight(1f))


            Button(
                onClick = { 
                    val sharedPreferences = context.getSharedPreferences("khadma_prefs", Context.MODE_PRIVATE)
                    // إذا لم يختار المستخدم، نضع قيمة افتراضية "home" أو نتركها
                    sharedPreferences.edit().putString("selected_role", selectedRole ?: "home").apply()
                    navController.navigate("login")
                },
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(50.dp),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF4A148C), Color(0xFF9C27B0))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "get start", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
fun AccountTypeItem(
    title: String,
    role: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFF3E5F5) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 0.dp else 2.dp),
        border = if (isSelected) BorderStroke(1.dp, Color(0xFF4A148C)) else null
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFF4A148C) else Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(text = title, fontSize = 12.sp, color = Color.Gray)
                Text(
                    text = role,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color(0xFF311B92) else Color.Black
                )
            }
        }
    }
}
