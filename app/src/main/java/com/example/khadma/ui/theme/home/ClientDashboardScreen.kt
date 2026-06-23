package com.example.khadma.ui.theme.home

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import okhttp3.RequestBody.Companion.toRequestBody
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.viewmodel.ClientDashboardViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.khadma.ui.theme.theme.PurplePrimary
import com.example.khadma.ui.theme.theme.OrangeAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDashboardScreen(
    navController: NavController,
    viewModel: ClientDashboardViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope() // Added scope for test data generation
    
    val myJobs = uiState.myJobs
    val isLoading = uiState.isLoading

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Client Dashboard", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF7700CC))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }
                
                // Overview Section
                item {
                    Text(
                        text = "Overview",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatCardSmallOriginal(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.BusinessCenter,
                            value = myJobs.size.toString(),
                            label = "Total Jobs",
                            iconBg = Color(0xFFF3E5F5),
                            iconColor = PurplePrimary
                        )
                        StatCardSmallOriginal(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Schedule,
                            value = myJobs.count { it.status == "In-Progress" || it.status == "Pending" }.toString(),
                            label = "Active",
                            iconBg = Color(0xFFFFF3E0),
                            iconColor = Color(0xFFFF9800)
                        )
                        StatCardSmallOriginal(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.CheckCircle,
                            value = myJobs.count { it.status == "Completed" }.toString(),
                            label = "Completed",
                            iconBg = Color(0xFFE8F5E9),
                            iconColor = Color(0xFF4CAF50)
                        )
                    }
                }

                // Recent Jobs Section
                item {
                    Text(
                        text = "My Posted Jobs",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (myJobs.isEmpty()) {
                    item {
                        Text("You haven't posted any jobs yet.", color = Color.Gray)
                    }
                } else {
                    items(myJobs) { job ->
                        ClientJobItemOriginal(
                            title = job.title ?: "No Title",
                            subtitle = "${job.budget ?: 0.0}$ - ${job.category ?: "General"}",
                            time = "Created: ${job.createdAt?.take(10) ?: "N/A"}",
                            status = job.status ?: "Open",
                            statusColor = when (job.status) {
                                "Completed" -> Color(0xFF4CAF50)
                                "Pending" -> PurplePrimary
                                else -> OrangeAccent
                            },
                            onClick = {
                                if (job.status == "In-Progress" || job.status == "Submitted") {
                                    navController.navigate("order_tracking/${job.id}")
                                } else {
                                    navController.navigate("proposals/${job.id}")
                                }
                            }
                        )
                    }
                }

                // Quick Actions Section
                item {
                    Text(
                        text = "Quick Actions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ActionCardOriginal(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Visibility,
                            title = "View Proposals",
                            subtitle = "Review bids",
                            iconColor = PurplePrimary,
                            onClick = { 
                                if (myJobs.isNotEmpty()) {
                                    navController.navigate("proposals/${myJobs.first().id}")
                                } else {
                                    Toast.makeText(context, "No jobs posted yet", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        ActionCardOriginal(
                            modifier = Modifier.weight(1f),
                            icon = Icons.AutoMirrored.Filled.Chat,
                            title = "Messages",
                            subtitle = "Chat with freelancers",
                            iconColor = Color(0xFF4CAF50),
                            onClick = { navController.navigate("messages") }
                        )
                    }
                }

                // Post New Job Button
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { navController.navigate("post_job") },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                    ) {
                        Text("+ Post New Job", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    // Added Test Data Button
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { 
                            generateTestData(context, scope) {
                                viewModel.loadMyJobs() // Refresh after generation
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, PurplePrimary)
                    ) {
                        Icon(Icons.Default.BugReport, null, tint = PurplePrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Test Data", color = PurplePrimary)
                    }
                    
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

// Function to generate test data directly in the database
fun generateTestData(context: android.content.Context, scope: kotlinx.coroutines.CoroutineScope, onComplete: () -> Unit) {
    scope.launch {
        val sessionManager = com.example.khadma.ui.theme.api.SessionManager(context)
        val userId = sessionManager.getUserId() ?: ""
        val apiService = RetrofitClient.getClient(context)

        try {
            Toast.makeText(context, "Generating data...", Toast.LENGTH_SHORT).show()
            
            fun createPart(value: Any): okhttp3.RequestBody {
                return value.toString().toRequestBody(okhttp3.MultipartBody.FORM)
            }

            for (i in 1..3) {
                apiService.createJob(
                    userId = createPart(userId),
                    title = createPart("Test Project #$i"),
                    categoryName = createPart("Mobile Development"),
                    description = createPart("This is a sample project description for testing purposes. Project number $i."),
                    skills = listOf("Kotlin", "Android", "Compose").map {
                        okhttp3.MultipartBody.Part.createFormData("Skills", it)
                    },
                    budgetMin = createPart(50.0 * i),
                    budgetMax = createPart(150.0 * i),
                    timeCommitment = createPart(1),
                    experienceLevel = createPart(1),
                    media = null,
                    deadline = createPart("2026-12-01T00:00:00")
                )
            }
            
            Toast.makeText(context, "3 Test Jobs Created Successfully!", Toast.LENGTH_LONG).show()
            onComplete()
        } catch (e: Exception) {
            android.util.Log.e("TestData", "Failed to generate", e)
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun StatCardSmallOriginal(modifier: Modifier, icon: ImageVector, value: String, label: String, iconBg: Color, iconColor: Color) {
    Card(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = iconBg.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun ClientJobItemOriginal(
    title: String, 
    subtitle: String, 
    time: String, 
    status: String, 
    statusColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                Text(text = status, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = time, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun ActionCardOriginal(modifier: Modifier, icon: ImageVector, title: String, subtitle: String, iconColor: Color, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.Start) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(iconColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
