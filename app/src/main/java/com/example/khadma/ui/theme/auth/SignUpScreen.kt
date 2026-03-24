package com.example.khadma.ui.theme.auth

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.khadma.ui.theme.components.AppButton
import com.example.khadma.ui.theme.components.AppTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(navController: NavController) {
    var First_name by remember { mutableStateOf("") }
    var Last_name by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var Confarm_password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Let\'s Get Started",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(24.dp))
            AppTextField(
                value = First_name,
                onValueChange = { First_name = it },
                label = "FirstName",
            )
            AppTextField(
                value = Last_name,
                onValueChange = { Last_name = it },
                label = "LastName"
            )
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = "Name"
            )
            AppTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email"
            )
            AppTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                isPassword = true
            )
            AppTextField(
                value = Confarm_password,
                onValueChange = { Confarm_password = it },
                label = "ConfarmPassword",
                isPassword = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            AppButton(text = "Sign Up") {
                if (email.isNotEmpty() && password.isNotEmpty() && password == Confarm_password) {
                    val sharedPreferences = context.getSharedPreferences("khadma_prefs", Context.MODE_PRIVATE)
                    sharedPreferences.edit().putBoolean("is_logged_in", true).apply()
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                } else if (password != Confarm_password) {
                    Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }

            TextButton(onClick = {
                navController.navigate("login")
            }) {
                Text("Already have an account? Sign in")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
