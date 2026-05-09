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
import com.example.khadma.ui.theme.api.JobOrderItem
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SubmitWorkRequest
import com.example.khadma.ui.theme.api.CompleteJobOrderRequest
import kotlinx.coroutines.launch
import com.example.khadma.ui.theme.theme.PurplePrimary
import com.example.khadma.ui.theme.theme.OrangeAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderTrackingScreen(navController: NavController, orderId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var order by remember { mutableStateOf<JobOrderItem?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showSubmitWorkDialog by remember { mutableStateOf(false) }
    var showCompleteOrderDialog by remember { mutableStateOf(false) }

    LaunchedEffect(orderId) {
        try {
            val response = RetrofitClient.getClient(context).getJobOrderDetails(orderId)
            if (response.isSuccess) {
                order = response.data
            } else {
                Toast.makeText(context, "Error: ${response.errors?.firstOrNull()}", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order Status", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (order == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Order not found")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Status Header
                StatusBanner(order?.status ?: "")

                Spacer(modifier = Modifier.height(24.dp))

                Text(text = order?.title ?: "", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Amount: $${order?.amount}", color = PurplePrimary, fontWeight = FontWeight.Bold)
                
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Project Description", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(text = order?.description ?: "", color = Color.Gray, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(32.dp))

                // Actions based on status
                when (order?.status) {
                    "InProgress" -> {
                        Button(
                            onClick = { showSubmitWorkDialog = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                        ) {
                            Icon(Icons.Default.CloudUpload, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Deliver Final Work")
                        }
                    }
                    "Submitted" -> {
                        Column {
                            Button(
                                onClick = { showCompleteOrderDialog = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                            ) {
                                Icon(Icons.Default.DoneAll, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Accept & Pay Freelancer")
                            }
                            
                            Spacer(Modifier.height(12.dp))
                            
                            OutlinedButton(
                                onClick = { /* Dispute logic */ },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                            ) {
                                Icon(Icons.Default.ReportProblem, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Request Revision")
                            }
                        }
                    }
                    "Completed" -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF4CAF50))
                                Spacer(Modifier.width(12.dp))
                                Text("This project is completed and funds are released.", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

            }
        }
    }

    if (showSubmitWorkDialog) {
        SubmitWorkDialog(
            orderId = orderId,
            onDismiss = { showSubmitWorkDialog = false },
            onSuccess = {
                showSubmitWorkDialog = false
                navController.popBackStack()
            }
        )
    }

    if (showCompleteOrderDialog) {
        CompleteOrderDialog(
            orderId = orderId,
            onDismiss = { showCompleteOrderDialog = false },
            onSuccess = {
                showCompleteOrderDialog = false
                navController.popBackStack()
            }
        )
    }
}

@Composable
fun StatusBanner(status: String) {
    val color = when(status) {
        "InProgress" -> Color(0xFF7700CC)
        "Submitted" -> Color(0xFFFF9800)
        "Completed" -> Color(0xFF4CAF50)
        else -> Color.Gray
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, null, tint = color)
            Spacer(Modifier.width(12.dp))
            Text(text = "Order is currently: $status", fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun SubmitWorkDialog(orderId: String, onDismiss: () -> Unit, onSuccess: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Project Work") },
        text = {
            Column {
                Text("Write a message to the client about your submission:", fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    placeholder = { Text("Link to project or details...") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                isLoading = true
                scope.launch {
                    try {
                        val response = RetrofitClient.getClient(context).submitWork(orderId, SubmitWorkRequest(message, null))
                        if (response.success) onSuccess()
                    } catch (e: Exception) {
                        Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                    } finally { isLoading = false }
                }
            }, enabled = message.isNotEmpty() && !isLoading) {
                Text("Submit")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun CompleteOrderDialog(orderId: String, onDismiss: () -> Unit, onSuccess: () -> Unit) {
    var rating by remember { mutableStateOf(5) }
    var feedback by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Complete & Rate") },
        text = {
            Column {
                Text("Rate the freelancer's work:", fontSize = 14.sp)
                Row {
                    repeat(5) { index ->
                        IconButton(onClick = { rating = index + 1 }) {
                            Icon(
                                Icons.Default.Star,
                                null,
                                tint = if (index < rating) Color(0xFFFFC107) else Color.LightGray
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text("Feedback (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                isLoading = true
                scope.launch {
                    try {
                        val response = RetrofitClient.getClient(context).completeOrder(
                            orderId.toInt(),
                            CompleteJobOrderRequest("Review", feedback, rating, orderId.toInt())
                        )
                        if (response.success) onSuccess()
                    } catch (e: Exception) {
                        Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                    } finally { isLoading = false }
                }
            }, enabled = !isLoading) {
                Text("Complete")
            }
        }
    )
}
