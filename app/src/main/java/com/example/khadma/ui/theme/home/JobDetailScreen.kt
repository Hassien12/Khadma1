package com.example.khadma.ui.theme.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(navController: NavController, jobId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<JobItem?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showApplyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(jobId) {
        try {
            val response = RetrofitClient.getClient(context).getJobDetails(jobId)
            job = response
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (job != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp
                ) {
                    Button(
                        onClick = { showApplyDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Apply Now", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (job == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Job not found")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(text = job?.title ?: "", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(8.dp))
                
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = job?.category ?: "General",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val budgetText = when (val b = job?.budget) {
                        is Number -> if ((job?.budgetMax ?: 0.0) > b.toDouble()) "$b$ - ${job?.budgetMax}$" else "$b$"
                        is String -> b
                        else -> "${job?.budget ?: 0.0}$"
                    }
                    JobInfoItem(
                        icon = Icons.Default.AttachMoney,
                        label = "Budget",
                        value = budgetText,
                        modifier = Modifier.weight(1f)
                    )
                    JobInfoItem(
                        icon = Icons.Default.Event,
                        label = "Posted On",
                        value = job?.createdAt?.take(10) ?: "N/A",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                Text(text = "Description", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = job?.description ?: "",
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = Color.DarkGray
                )
                
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    if (showApplyDialog) {
        ApplyJobDialog(
            jobId = jobId,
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
fun JobInfoItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ApplyJobDialog(jobId: String, onDismiss: () -> Unit, onSuccess: () -> Unit) {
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
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Proposal", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (userServices.isEmpty() && !isLoading) {
                    Text(
                        "Note: You need to add at least one service to your profile to apply.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
                
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Your Bid Amount ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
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
                            val request = SubmitOfferRequest(
                                providerServiceId = serviceId,
                                offerAmount = amount.toDoubleOrNull() ?: 0.0,
                                description = description,
                                similarWorkExamplesURL = null,
                                deadline = futureDeadline,
                                attachment = null,
                                timeCommitment = 1,
                                experienceLevel = 2
                            )
                            val response = RetrofitClient.getClient(context).submitOffer(jobId, request)
                            if (response.success) onSuccess()
                            else Toast.makeText(context, "Error: ${response.message}", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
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
