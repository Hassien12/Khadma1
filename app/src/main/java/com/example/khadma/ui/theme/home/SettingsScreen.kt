package com.example.khadma.ui.theme.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.khadma.R
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SessionManager
import android.content.Context
import com.example.khadma.ui.theme.theme.PurplePrimary
import com.example.khadma.ui.theme.theme.OrangeAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, darkTheme: Boolean, onToggleDarkMode: () -> Unit) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    
    val sharedPreferences = context.getSharedPreferences("khadma_prefs", Context.MODE_PRIVATE)
    val userName = sharedPreferences.getString("user_name", "User Name") ?: "User Name"
    val userEmail = sharedPreferences.getString("user_email", "user@example.com") ?: "user@example.com"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable { navController.navigate("profile") },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = RetrofitClient.formatImageUrl(null), // Should fetch from profile eventually
                        contentDescription = null,
                        modifier = Modifier.size(60.dp).clip(CircleShape).background(PurplePrimary.copy(alpha = 0.1f)),
                        contentScale = ContentScale.Crop,
                        error = painterResource(id = R.drawable.happy),
                        placeholder = painterResource(id = R.drawable.happy)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = userName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
                        Text(text = userEmail, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Outlined.ArrowForwardIos, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }

            item {
                SettingsCategoryHeader("General")
                SettingsItemOriginal(
                    icon = Icons.Outlined.Notifications,
                    title = "Notifications",
                    onClick = { /* Open notifications */ }
                )
                SettingsItemOriginal(
                    icon = if (darkTheme) Icons.Outlined.LightMode else Icons.Default.DarkMode,
                    title = "Dark Mode",
                    hasSwitch = true,
                    isChecked = darkTheme,
                    onCheckedChange = { onToggleDarkMode() }
                )
            }

            item {
                SettingsCategoryHeader("Privacy & Security")
                SettingsItemOriginal(
                    icon = Icons.Outlined.Lock,
                    title = "Change Password",
                    onClick = { navController.navigate("change_password") }
                )
                SettingsItemOriginal(
                    icon = Icons.Outlined.Fingerprint,
                    title = "Biometrics",
                    onClick = { }
                )
            }

            item {
                SettingsCategoryHeader("Support")
                SettingsItemOriginal(
                    icon = Icons.Outlined.HelpOutline,
                    title = "Help Center",
                    onClick = { }
                )
                SettingsItemOriginal(
                    icon = Icons.Outlined.Info,
                    title = "About Us",
                    onClick = { }
                )
            }

            item {
                SettingsCategoryHeader("Advanced Settings")
                var serverIp by remember { mutableStateOf(RetrofitClient.BASE_URL) }
                OutlinedTextField(
                    value = serverIp,
                    onValueChange = { serverIp = it },
                    label = { Text("Server Base URL", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        TextButton(onClick = {
                            sessionManager.saveBaseUrl(serverIp)
                            RetrofitClient.updateBaseUrl(serverIp)
                            android.widget.Toast.makeText(context, "URL Updated!", android.widget.Toast.LENGTH_SHORT).show()
                        }) {
                            Text("Apply", color = PurplePrimary)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        sessionManager.logout()
                        RetrofitClient.authToken = null
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Logout", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun SettingsCategoryHeader(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(16.dp),
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = PurplePrimary
    )
}

@Composable
fun SettingsItemOriginal(
    icon: ImageVector,
    title: String,
    hasSwitch: Boolean = false,
    isChecked: Boolean = false,
    onCheckedChange: (Boolean) -> Unit = {},
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { if (!hasSwitch) onClick() },
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, modifier = Modifier.weight(1f), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
            if (hasSwitch) {
                Switch(
                    checked = isChecked, 
                    onCheckedChange = onCheckedChange,
                    thumbContent = {
                        if (isChecked) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                        checkedIconColor = MaterialTheme.colorScheme.onPrimary,
                        uncheckedIconColor = MaterialTheme.colorScheme.surface
                    )
                )
            } else {
                Icon(Icons.Outlined.ArrowForwardIos, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
            }
        }
    }
}
