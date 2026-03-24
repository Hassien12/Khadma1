package com.example.khadma.ui.theme.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.khadma.R
import com.example.khadma.ui.theme.theme.PurplePrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopRatedFreelancersScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Top-rated freelancers", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                    value = "",
                    onValueChange = {},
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

            val freelancers = listOf(
                FreelancerDetails(1, "Michael Chen", "Full-stack developer",
                    R.drawable.chat, 5.0f, "$4,500", 127, "14 days", "I have 8+ years of experience in full-stack development with React, Node.js, and PostgreSQL. I've delivered similar projects for Fortune 500 companies and can provide a comprehensive solution that exceeds your requirements.."),
                FreelancerDetails(2, "Sarah Johnson", "Senior developer",
                    R.drawable.chat, 4.9f, "$3,800", 89, "10 days", "As a senior developer with expertise in modern web technologies, I can deliver a scalable and maintainable solution. My approach focuses on clean code, performance optimization, and thorough testing..."),
                FreelancerDetails(3, "Will Parker", "UX designer",
                    R.drawable.chat, 4.4f, "$45 / hour", 140, "15 days", "Experienced UX designer focusing on user-centered design principles."),
                FreelancerDetails(4, "Alan Robert", "Graphics designer",
                    R.drawable.chat, 4.2f, "$38 / hour", 102, "7 days", "Creative graphics designer with a passion for visual storytelling."),
                FreelancerDetails(5, "Ran Williams", "Youtube Thumbnail designer",
                    R.drawable.chat, 4.8f, "$26 / hour", 33, "3 days", "Specialized in creating eye-catching thumbnails that drive engagement.")
            )

            items(freelancers) { freelancer ->
                FreelancerListItem(freelancer, navController)
            }
        }
    }
}

data class FreelancerDetails(
    val id: Int,
    val name: String,
    val role: String,
    val imageRes: Int,
    val rating: Float,
    val rate: String,
    val reviews: Int,
    val deliveryTime: String,
    val description: String
)

@Composable
fun FreelancerListItem(freelancer: FreelancerDetails, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = freelancer.imageRes),
                    contentDescription = freelancer.name,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(freelancer.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(5) { index ->
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = if (index < freelancer.rating.toInt()) Color(0xFFFFC107) else Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${freelancer.rating} (${freelancer.reviews} reviews)",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = freelancer.rate,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = freelancer.deliveryTime, color = Color.Gray, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = freelancer.description,
                color = Color.DarkGray,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { navController.navigate("profile/${freelancer.id}") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("View Profile", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
