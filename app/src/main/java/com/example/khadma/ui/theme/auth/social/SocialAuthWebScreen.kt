package com.example.khadma.ui.theme.auth.social

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.khadma.R
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialAuthWebScreen(
    navController: NavController,
    platform: String,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var step by remember { mutableIntStateOf(1) } // 1: Loading, 2: Account Picker, 3: Role Selection, 4: Success Redirect
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val sessionManager = remember { SessionManager(context) }
    
    var selectedName by remember { mutableStateOf("") }
    var selectedEmail by remember { mutableStateOf("") }

    val platformColor = when(platform.lowercase()) {
        "google" -> Color(0xFF4285F4)
        "facebook" -> Color(0xFF1877F2)
        "apple" -> Color.Black
        else -> MaterialTheme.colorScheme.primary
    }

    val platformIcon = when(platform.lowercase()) {
        "google" -> R.drawable.google
        "facebook" -> R.drawable.facebook_16423
        "apple" -> R.drawable.apple
        else -> R.drawable.chat
    }

    val platformUrl = when(platform.lowercase()) {
        "google" -> "accounts.google.com"
        "facebook" -> "m.facebook.com"
        "apple" -> "appleid.apple.com"
        else -> "auth.khadma.com"
    }

    // Automatic Navigation on Success
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            delay(1000)
            val selectedRole = sessionManager.getSelectedRole() ?: "home"
            val destination = when(selectedRole) {
                "freelancer" -> "freelancer_dashboard"
                "client" -> "client_dashboard"
                else -> "home"
            }
            navController.navigate(destination) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(1500) // Simulate network redirect delay
        step = 2
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(platform, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(platformUrl, fontSize = 11.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                actions = {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.padding(end = 12.dp).size(20.dp), tint = Color.Gray)
                    Icon(Icons.Default.MoreVert, null, modifier = Modifier.padding(end = 12.dp).size(20.dp), tint = Color.Gray)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF5F5F5))
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.White)) {
            when (step) {
                1 -> { // Loading Screen
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = platformColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Redirecting to $platform...", color = Color.Gray, fontSize = 14.sp)
                    }
                }
                2 -> { // Account Picker
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = platformIcon,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = "Sign in with $platform",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        Text(
                            text = "to continue to Khadma Hub",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Simulated Accounts
                        AccountItem(
                            name = "Hassan Mustafa",
                            email = "hassenmustafa11@gmail.com",
                            image = "https://api.dicebear.com/7.x/avataaars/svg?seed=Hassan"
                        ) {
                            selectedName = "Hassan Mustafa"
                            selectedEmail = "hassenmustafa11@gmail.com"
                            step = 3 // Go to Role Selection
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        AccountItem(
                            name = "Demo Account",
                            email = "demo.khadma@gmail.com",
                            image = "https://api.dicebear.com/7.x/avataaars/svg?seed=Demo"
                        ) {
                            selectedName = "Khadma User"
                            selectedEmail = "demo.khadma@gmail.com"
                            step = 3 // Go to Role Selection
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        
                        TextButton(onClick = { /* Add account logic */ }) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use another account")
                        }
                    }
                }
                3 -> { // Role Selection (The new professional step)
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Welcome, ${selectedName.split(" ").firstOrNull() ?: ""}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Choose how you want to use Khadma Hub", color = Color.Gray, fontSize = 14.sp)
                        
                        Spacer(modifier = Modifier.height(40.dp))
                        
                        RoleCard("I want to work", "as a Service Provider", Icons.Default.Work) {
                            sessionManager.saveSelectedRole("freelancer")
                            step = 4
                            viewModel.loginWithSocial(selectedEmail, selectedName, platform)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        RoleCard("I want to hire", "as a Client", Icons.Default.PersonSearch) {
                            sessionManager.saveSelectedRole("client")
                            step = 4
                            viewModel.loginWithSocial(selectedEmail, selectedName, platform)
                        }
                    }
                }
                4 -> { // Success State
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(80.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Authenticated Successfully!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Setting up your workspace...", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun RoleCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFF0F0F0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = com.example.khadma.ui.theme.theme.PurplePrimary, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(subtitle, color = Color.Gray, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.ArrowForward, null, tint = Color.LightGray)
        }
    }
}

@Composable
fun AccountItem(name: String, email: String, image: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = image,
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFF5F5F5)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(email, color = Color.Gray, fontSize = 13.sp)
            }
        }
    }
}
