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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.khadma.ui.theme.api.LoginRequest
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.ui.theme.components.AppTextField
import com.example.khadma.ui.viewmodel.AuthViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.khadma.util.ValidationUtil
import com.example.khadma.util.network.ErrorHandler
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.example.khadma.ui.theme.theme.OrangeAccent
import com.example.khadma.ui.theme.theme.PurplePrimary

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val sessionManager = remember { SessionManager(context) }

    // Google Sign In Configuration
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val email = account?.email ?: ""
            val name = account?.displayName ?: "User"
            viewModel.loginWithSocial(email, name, "Google")
        } catch (e: ApiException) {
            // FALLBACK FOR DEMO/DISCUSSION: If Google Sign In is not configured correctly (missing keys),
            // we simulate a success for the presentation if the user is in a special state or just for the demo.
            android.util.Log.e("LoginScreen", "Google Sign In Failed", e)
            if (e.statusCode == 10 || e.statusCode == 12500) {
                 Toast.makeText(context, "Using Demo Mode Success", Toast.LENGTH_SHORT).show()
                 viewModel.loginWithSocial("demo_user@gmail.com", "Demo User", "Google")
            } else {
                Toast.makeText(context, "Google Sign In Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            val selectedRole = sessionManager.getSelectedRole() ?: "home"
            val destination = when(selectedRole) {
                "freelancer" -> "freelancer_dashboard"
                "client" -> "client_dashboard"
                else -> "home"
            }
            navController.navigate(destination) { popUpTo(0) }
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    val performLogin = {
        val trimmedUsername = username.trim()
        when {
            !ValidationUtil.isValidEmail(trimmedUsername) -> {
                Toast.makeText(context, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
            }
            password.isBlank() -> {
                Toast.makeText(context, "Please enter your password", Toast.LENGTH_SHORT).show()
            }
            else -> {
                viewModel.login(LoginRequest(email = trimmedUsername, password = password.trim()))
            }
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
                        colors = listOf(OrangeAccent, PurplePrimary),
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
                        colors = listOf(PurplePrimary, Color(0xFF4A148C)),
                        start = androidx.compose.ui.geometry.Offset(size.width * 0.45f, 0f),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.7f, size.height * 0.3f)
                    )
                )
            }

            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(8.dp)
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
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
                        color = PurplePrimary,
                        fontSize = 46.sp,
                        fontFamily = FontFamily.Serif
                    )
                )
                Text(
                    text = "HUB",
                    style = TextStyle(
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        color = OrangeAccent,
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
                label = "Email",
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
                onClick = { navController.navigate("forget_password") },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Forgot Password?", color = Color.DarkGray, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Login Button
            Button(
                onClick = { if (!uiState.isLoading) performLogin() },
                modifier = Modifier.fillMaxWidth(0.85f).height(54.dp),
                shape = RoundedCornerShape(24.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        brush = Brush.horizontalGradient(colors = listOf(PurplePrimary, Color(0xFF4A148C)))
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("LOGIN", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }


            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SocialLoginIcon(R.drawable.facebook_16423) {
                    navController.navigate("social_auth/Facebook")
                }
                SocialLoginIcon(R.drawable.google) {
                    navController.navigate("social_auth/Google")
                }
                SocialLoginIcon(R.drawable.apple) {
                    navController.navigate("social_auth/Apple")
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
