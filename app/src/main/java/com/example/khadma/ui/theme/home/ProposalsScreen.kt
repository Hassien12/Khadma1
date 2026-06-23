package com.example.khadma.ui.theme.home
import android.widget.Toast
import androidx.compose.material.icons.filled.Warning
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import coil.compose.AsyncImage
import com.example.khadma.R
import com.example.khadma.ui.theme.api.ProposalItem
import com.example.khadma.ui.theme.api.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalsScreen(navController: NavController, jobId: String) {
    var proposals by remember { mutableStateOf<List<ProposalItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var refreshTrigger by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(jobId, refreshTrigger) {
        scope.launch {
            try {
                isLoading = true
                errorMessage = null
                val apiService = RetrofitClient.getClient(context)
                if (jobId != "0" && jobId.isNotEmpty()) {
                    android.util.Log.d("Proposals", "Fetching for jobId: $jobId")
                    
                    // Path 1: Offers
                    try {
                        val response = apiService.getJobOffers(jobId)
                        if (response.isSuccess && !response.data.isNullOrEmpty()) {
                            android.util.Log.d("Proposals", "getJobOffers succeeded")
                            proposals = response.data.map { 
                                ProposalItem(
                                    id = it.offer?.id?.toString() ?: it.id ?: "",
                                    freelancerId = it.provider?.providerId ?: it.providerId ?: "",
                                    freelancerName = it.provider?.providerName ?: it.providerName ?: "Freelancer",
                                    coverLetter = it.offer?.description ?: it.description ?: "",
                                    bidAmount = it.offer?.amount ?: it.offerAmount ?: 0.0,
                                    estimatedDays = 3, 
                                    status = it.status ?: "Pending",
                                    createdAt = it.createdAt ?: ""
                                )
                            }
                            isLoading = false
                            return@launch
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("Proposals", "Path 1 (Offers) failed: ${e.message}", e)
                        if (e is retrofit2.HttpException && e.code() == 500) {
                            errorMessage = "Server error (500) when fetching offers."
                        }
                    }

                    // Path 2: Proposals
                    try {
                        val response = apiService.getJobProposals(jobId)
                        if (response.isSuccess && !response.data.isNullOrEmpty()) {
                            android.util.Log.d("Proposals", "getJobProposals succeeded")
                            proposals = response.data
                            isLoading = false
                            return@launch
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("Proposals", "Path 2 (proposals) failed: ${e.message}", e)
                        if (errorMessage == null && e is retrofit2.HttpException && e.code() == 500) {
                            errorMessage = "Server error (500) when fetching proposals."
                        }
                    }

                    // Path 3: Job Details (Check if Job exists at all)
                    try {
                        val jobDetails = apiService.getJobDetails(jobId)
                        android.util.Log.d("Proposals", "Fetched job details for jobId: $jobId. Status: ${jobDetails.status}")
                    } catch (e: Exception) {
                        android.util.Log.e("Proposals", "Path 3 (Job Details) failed: ${e.message}", e)
                        if (errorMessage == null) {
                            errorMessage = "Job not found or inaccessible."
                        }
                    }

                    if (proposals.isEmpty() && errorMessage == null) {
                        errorMessage = "No proposals found for this job."
                    }
                } else {
                    errorMessage = "Invalid Job ID."
                }
            } catch (e: Exception) {
                android.util.Log.e("Proposals", "Global error: ${e.message}", e)
                errorMessage = "Unexpected error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Proposals", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (errorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, null, modifier = Modifier.size(48.dp), tint = Color.Red)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(errorMessage!!, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(onClick = { refreshTrigger++ }) {
                            Text("Retry")
                        }
                    }
                }
            } else {
                Text(
                    text = "All Proposals (${proposals.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(proposals) { proposal ->
                        ProposalCardItemOriginal(proposal, jobId, navController) {
                            // Update the local state when a proposal is accepted
                            proposals = proposals.map { 
                                if (it.id == proposal.id) it.copy(status = "Accepted") else it 
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProposalCardItemOriginal(
    proposal: ProposalItem, 
    jobId: String, 
    navController: NavController,
    onAcceptSuccess: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var isAccepting by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = RetrofitClient.formatImageUrl(null), // Assuming we'd get a URL from proposal eventually
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentScale = ContentScale.Crop,
                    error = painterResource(id = R.drawable.pro),
                    placeholder = painterResource(id = R.drawable.pro)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = proposal.freelancerName ?: "",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Freelancer",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            Text(
                text = "$${proposal.bidAmount}",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = proposal.coverLetter ?: "",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { 
                    val targetId = if (proposal.freelancerId.isNullOrEmpty()) "unknown" else proposal.freelancerId
                    navController.navigate("profile/$targetId") 
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                    Text("Profile")
                }
                
                Button(
                    onClick = {
                        isAccepting = true
                        scope.launch {
                            try {
                                val response = RetrofitClient.getClient(context).startJob(
                                    jobId = jobId,
                                    offerId = proposal.id.toString()
                                )
                                if (response.success) {
                                    Toast.makeText(context, "Job Started! Redirecting...", Toast.LENGTH_SHORT).show()
                                    onAcceptSuccess()
                                    // Redirect to order tracking after a short delay
                                    navController.navigate("order_tracking/${proposal.id}")
                                } else {
                                    Toast.makeText(context, response.message ?: "Failed", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            } finally {
                                isAccepting = false
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isAccepting && proposal.status != "Accepted"
                ) {
                    if (isAccepting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    else Text(if (proposal.status == "Accepted") "Accepted" else "Accept")
                }
            }
        }
    }
}
