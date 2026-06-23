package com.example.khadma.ui.theme.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.khadma.ui.theme.api.JobItem
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SubmitOfferRequest
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JobDetailScreen(navController: NavController, jobId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<JobItem?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showApplyDialog by remember { mutableStateOf(false) }

    val formattedDate = remember(job?.createdAt) {
        try {
            val dateStr = job?.createdAt ?: ""
            if (dateStr.contains("T")) {
                val datePart = dateStr.split("T")[0]
                val parts = datePart.split("-")
                if (parts.size == 3) {
                    val months = listOf("", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                    "${months[parts[1].toInt()]} ${parts[2]}, ${parts[0]}"
                } else datePart
            } else dateStr
        } catch (e: Exception) { job?.createdAt ?: "N/A" }
    }

    LaunchedEffect(jobId) {
        try {
            val response = RetrofitClient.getClient(context).getJobDetails(jobId)
            job = response
        } catch (e: Exception) {
            android.util.Log.e("JobDetail", "Error: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Details", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp) },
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
            if (job != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Button(
                        onClick = { showApplyDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = com.example.khadma.ui.theme.theme.PurplePrimary),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text("Apply Now", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = com.example.khadma.ui.theme.theme.PurplePrimary)
            }
        } else if (job == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ErrorOutline, null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Spacer(Modifier.height(16.dp))
                    Text("Job not found", color = Color.Gray)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Client Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = com.example.khadma.R.drawable.pro),
                        contentDescription = null,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "Client Profile", fontSize = 12.sp, color = Color.Gray)
                        Text(text = "Khadma Client", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                val displayTitle = if (job?.title?.contains("retrieved successfully", ignoreCase = true) == true) {
                    "Untitled Job"
                } else {
                    job?.title ?: "Untitled Job"
                }
                
                Text(
                    text = displayTitle,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    lineHeight = 32.sp
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Surface(
                    color = com.example.khadma.ui.theme.theme.PurplePrimary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = job?.category ?: "General",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = com.example.khadma.ui.theme.theme.PurplePrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val budgetText = when (val b = job?.budget) {
                        is Number -> if ((job?.budgetMax ?: 0.0) > b.toDouble()) "$b$ - ${job?.budgetMax}$" else "$b$"
                        is String -> b
                        else -> "${job?.budget ?: 0.0}$"
                    }
                    JobInfoItem(
                        icon = Icons.Default.Payments,
                        label = "Budget",
                        value = budgetText,
                        modifier = Modifier.weight(1f),
                        color = com.example.khadma.ui.theme.theme.PurplePrimary
                    )
                    JobInfoItem(
                        icon = Icons.Default.CalendarMonth,
                        label = "Posted On",
                        value = formattedDate,
                        modifier = Modifier.weight(1f),
                        color = com.example.khadma.ui.theme.theme.OrangeAccent
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                Text(text = "Job Description", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = job?.description ?: "No description provided.",
                    fontSize = 16.sp,
                    lineHeight = 26.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                if (!job?.skills.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(text = "Skills Required", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        job?.skills?.forEach { skill ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.LightGray.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = skill,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }

    if (showApplyDialog) {
        ApplyJobDialog(
            jobId = jobId,
            navController = navController,
            onDismiss = { showApplyDialog = false },
            onSuccess = {
                showApplyDialog = false
                Toast.makeText(context, "Application submitted successfully!", Toast.LENGTH_LONG).show()
                navController.popBackStack()
            }
        )
    }
}

@Composable
fun JobInfoItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, modifier: Modifier, color: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun ApplyJobDialog(jobId: String, navController: NavController, onDismiss: () -> Unit, onSuccess: () -> Unit) {
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var userServices by remember { mutableStateOf<List<com.example.khadma.ui.theme.api.ServiceItemResponse>>(emptyList()) }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Fetch user services to get a valid providerServiceId
    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.getClient(context).getMyServices()
            if (response.isSuccess) {
                userServices = response.data ?: emptyList()
            } else {
                android.util.Log.e("ApplyJob", "Failed to fetch services: ${response.message}")
            }
        } catch (e: Exception) {
            android.util.Log.e("ApplyJob", "Error fetching services", e)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Proposal", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (userServices.isEmpty() && !isLoading) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                "Note: You need to add at least one service to your profile to apply.",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(4.dp))
                            TextButton(
                                onClick = { 
                                    onDismiss()
                                    navController.navigate("profile") 
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Go to Profile to add a service", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Your Bid Amount ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Describe your approach...") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    enabled = !isLoading
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val serviceId = userServices.firstOrNull()?.id?.toString()
                    if (serviceId == null) {
                        Toast.makeText(context, "Please add a service to your profile first", Toast.LENGTH_LONG).show()
                        return@Button
                    }

                    isLoading = true
                    scope.launch {
                        try {
                            val futureDeadline = LocalDateTime.now().plusDays(7).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                            
                            val textMediaType = "text/plain".toMediaTypeOrNull()
                            val rbServiceId = serviceId.toRequestBody(textMediaType)
                            val rbAmount = amount.toRequestBody(textMediaType)
                            val rbDescription = description.toRequestBody(textMediaType)
                            val rbDeadline = futureDeadline.toRequestBody(textMediaType)
                            val rbTime = "1".toRequestBody(textMediaType) // PartTime
                            val rbExp = "1".toRequestBody(textMediaType) // Entry
                            
                            val response = RetrofitClient.getClient(context).submitOffer(
                                jobId = jobId,
                                providerServiceId = rbServiceId,
                                offerAmount = rbAmount,
                                description = rbDescription,
                                deadline = rbDeadline,
                                timeCommitment = rbTime,
                                experienceLevel = rbExp
                            )
                            
                            if (response.success) onSuccess()
                            else Toast.makeText(context, "Error: ${response.message}", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            android.util.Log.e("ApplyJob", "Submission Error", e)
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading && amount.isNotEmpty() && userServices.isNotEmpty()
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                else Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) { Text("Cancel") }
        }
    )
}
