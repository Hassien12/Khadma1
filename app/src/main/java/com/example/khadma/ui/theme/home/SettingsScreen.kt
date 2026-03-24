package com.example.khadma.ui.theme.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, darkTheme: Boolean, onToggleDarkMode: () -> Unit) {
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("khadma_settings", Context.MODE_PRIVATE) }

    // الحالات الخاصة بالمفاتيح الداخلية للتطبيق
    var emailNotifications by remember {
        mutableStateOf(sharedPreferences.getBoolean("email_notifications", false))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Notifications", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                SettingsItem(
                    icon = Icons.Outlined.Email,
                    title = "Email Notifications",
                    subtitle = "Job Post, Job Bid & Other Activities",
                    hasSwitch = true,
                    isChecked = emailNotifications,
                    onCheckedChange = {
                        emailNotifications = it
                        sharedPreferences.edit().putBoolean("email_notifications", it).apply()
                        Toast.makeText(context, "Email notifications ${if(it) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
                    }
                )
                SettingsItem(
                    icon = Icons.Outlined.Notifications,
                    title = "Push Notifications",
                    subtitle = "Manage App Notification Settings",
                    hasArrow = true,
                    onClick = {
                        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                        } else {
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                        }
                        context.startActivity(intent)
                    }
                )
            }
            item {
                Text("Security", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                SettingsItem(
                    icon = Icons.Outlined.Fingerprint,
                    title = "Biometrics & Fingerprint",
                    subtitle = "Manage System Biometric Settings",
                    hasArrow = true,
                    onClick = {
                        // يفتح إعدادات الأمان حيث توجد البصمة
                        val intent = Intent(Settings.ACTION_SECURITY_SETTINGS)
                        context.startActivity(intent)
                    }
                )
                SettingsItem(
                    icon = Icons.Outlined.Lock,
                    title = "Change Password",
                    subtitle = "Change Your App Password",
                    hasArrow = true,
                    onClick = { navController.navigate("change_password") }
                )
                SettingsItem(
                    icon = Icons.Outlined.LocationOn,
                    title = "Location Services",
                    subtitle = "Manage System Location Settings",
                    hasArrow = true,
                    onClick = {
                        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                        context.startActivity(intent)
                    }
                )
            }
            item {
                Text("Appearance", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                SettingsItem(
                    icon = Icons.Outlined.DarkMode,
                    title = "Dark Mode",
                    subtitle = "Enable/disable dark mode in app",
                    hasSwitch = true,
                    isChecked = darkTheme,
                    onCheckedChange = { onToggleDarkMode() }
                )
                SettingsItem(
                    icon = Icons.Outlined.DisplaySettings,
                    title = "Display Settings",
                    subtitle = "Go to System Display Settings",
                    hasArrow = true,
                    onClick = {
                        val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS)
                        context.startActivity(intent)
                    }
                )
            }

            item {
                Text("System", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                SettingsItem(
                    icon = Icons.Outlined.Info,
                    title = "App Info",
                    subtitle = "Permissions, Storage & Usage",
                    hasArrow = true,
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                )
                SettingsItem(
                    icon = Icons.Outlined.Language,
                    title = "Language Settings",
                    subtitle = "Change System Language",
                    hasArrow = true,
                    onClick = {
                        val intent = Intent(Settings.ACTION_LOCALE_SETTINGS)
                        context.startActivity(intent)
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    hasSwitch: Boolean = false,
    hasArrow: Boolean = false,
    onClick: () -> Unit = {},
    isChecked: Boolean = false,
    onCheckedChange: (Boolean) -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 12.sp)
        }
        if (hasSwitch) {
            Switch(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
        if (hasArrow) {
            Icon(imageVector = Icons.Outlined.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        }
    }
}
