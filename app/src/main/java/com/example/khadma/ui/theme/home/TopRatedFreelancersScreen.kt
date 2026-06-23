package com.example.khadma.ui.theme.home

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.AccessTime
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
import com.example.khadma.ui.theme.api.FreelancerListItem
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.theme.PurplePrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopRatedFreelancersScreen(navController: NavController) {
    val context = LocalContext.current
    var freelancers by remember { mutableStateOf<List<FreelancerListItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(searchQuery) {
        isLoading = true
        scope.launch {
            try {
                val response = RetrofitClient.getClient(context).getFreelancers(
                    type = if (searchQuery.isNotEmpty()) "Name" else null,
                    value = if (searchQuery.isNotEmpty()) searchQuery else null
                )
                if (response.isSuccess) {
                    freelancers = response.data?.providers ?: emptyList()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error fetching freelancers", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    val filteredList = freelancers // API filters now


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Top-rated freelancers", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search for a freelancer", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color(0xFFF5F5F5),
                        focusedContainerColor = Color(0xFFF5F5F5),
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = PurplePrimary
                    )
                )
            }

            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (filteredList.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No freelancers found", color = Color.Gray)
                    }
                }
            } else {
                items(filteredList) { freelancer ->
                    FreelancerItemRow(freelancer, navController)
                }
            }
        }
    }
}

@Composable
fun FreelancerItemRow(freelancer: FreelancerListItem, navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { freelancer.id?.let { navController.navigate("profile/$it") } },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(65.dp),
                    shape = CircleShape,
                    color = Color(0xFFF5F5F5),
                    border = BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.2f))
                ) {
                    AsyncImage(
                        model = freelancer.profileImageUrl ?: R.drawable.pro,
                        contentDescription = freelancer.fullName,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        error = painterResource(R.drawable.pro)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = freelancer.fullName ?: "", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color.Black)
                    Text(text = freelancer.jobTitle ?: "Freelancer", color = PurplePrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${freelancer.rating}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                    }
                }
                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "$${freelancer.hourlyRate ?: 0}/hr",
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontSize = 13.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Available Now", color = Color.Gray, fontSize = 12.sp)
                }
                
                Text(
                    text = "View Profile", 
                    color = PurplePrimary, 
                    fontWeight = FontWeight.ExtraBold, 
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { freelancer.id?.let { navController.navigate("profile/$it") } }
                )
            }
        }
    }
}
