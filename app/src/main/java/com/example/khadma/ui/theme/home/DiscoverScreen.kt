package com.example.khadma.ui.theme.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.khadma.ui.theme.api.RetrofitClient
import kotlinx.coroutines.launch
import com.example.khadma.ui.theme.api.JobItem
import com.example.khadma.ui.theme.theme.OrangeAccent
import com.example.khadma.ui.theme.theme.PurplePrimary
import com.example.khadma.ui.theme.home.BottomNavigationBar
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Event

@Composable
fun DiscoverScreen(navController: NavController) {
    val context = LocalContext.current
    var userName by remember { mutableStateOf("User") }
    var userEmail by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val sharedPreferences = context.getSharedPreferences("khadma_prefs", Context.MODE_PRIVATE)
        val firstName = sharedPreferences.getString("first_name", "") ?: ""
        val lastName = sharedPreferences.getString("last_name", "") ?: ""
        val storedName = sharedPreferences.getString("user_name", "User") ?: "User"
        
        userName = if (firstName.isNotEmpty()) "$firstName $lastName".trim() else storedName
        userEmail = sharedPreferences.getString("user_email", "") ?: ""
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Top Background Half
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(PurplePrimary, OrangeAccent),
                    ),
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            HomeHeader(navController, userName, userEmail)
            DiscoverContent(navController)
        }
        BottomNavigationBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverContent(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    var jobsList by remember { mutableStateOf<List<JobItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(value = false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(searchQuery, selectedTabIndex, navController.currentBackStackEntry) {
        isLoading = true
        scope.launch {
            try {
                val apiService = RetrofitClient.getClient(context)
                
                // 1. محاولة جلب الوظائف من api/Jobs
                val response = apiService.getJobs(search = searchQuery.ifEmpty { null })
                var list = response.jobCards ?: emptyList()
                val servicesCount = response.services?.size ?: 0
                
                android.util.Log.d("API_DEBUG", "api/Jobs -> Jobs: ${list.size}, Categories: $servicesCount")
                
                // 2. إذا كانت القائمة فارغة، نحاول جلبها من api/Home/Discover أو api/Home
                if (list.isEmpty()) {
                    android.util.Log.d("API_DEBUG", "Trying fallback to api/Home/Discover...")
                    val discoverRes = apiService.getDiscoverData()
                    list = discoverRes.jobCards ?: emptyList()
                    android.util.Log.d("API_DEBUG", "api/Home/Discover -> Jobs: ${list.size}")
                }
                
                if (list.isEmpty()) {
                    android.util.Log.d("API_DEBUG", "Trying fallback to api/Home...")
                    val homeRes = apiService.getHomeData()
                    if (homeRes.isSuccess) {
                        list = homeRes.data?.jobCards ?: emptyList()
                    }
                    android.util.Log.d("API_DEBUG", "api/Home -> Jobs: ${list.size}")
                }
                
                // 3. ترتيب النتائج إذا كان التبويب المختار هو "الأحدث"
                if (selectedTabIndex == 1) {
                    list = list.sortedByDescending { it.createdAt ?: "" }
                }
                
                jobsList = list
            } catch (e: Exception) {
                android.util.Log.e("API_DEBUG", "Error fetching jobs: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    val filteredJobs = jobsList // API already filters, so no need to filter again locally unless needed for extra logic


    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                CustomSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search jobs..."
                )
            }
            item {
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary,
                    divider = {},
                    indicator = { tabPositions ->
                        if (selectedTabIndex < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Most Relevant", fontWeight = if(selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal) },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Recently Posted", fontWeight = if(selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal) },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else if (filteredJobs.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                        Text("No results found for \"$searchQuery\"", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(filteredJobs) { job ->
                    val budgetText = when (val b = job.budget) {
                        is Number -> if ((job.budgetMax ?: 0.0) > b.toDouble()) "$b$ - ${job.budgetMax}$" else "$b$"
                        is String -> b
                        else -> "${job.budget ?: 0.0}$"
                    }
                    JobPostCard(
                        title = job.title ?: "No Title",
                        postTime = job.createdAt ?: "",
                        budget = budgetText,
                        description = job.description ?: "",
                        tags = if (job.category != null) listOf(job.category) else emptyList()
                    ) {
                        navController.navigate("job_detail/${job.id}")
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}


@Composable
fun JobPostCard(
    title: String,
    postTime: String,
    budget: String,
    description: String,
    tags: List<String>,
    onClick: () -> Unit = {}
) {
    var isBookmarked by remember { mutableStateOf(false) }
    val formattedDate = remember(postTime) {
        try {
            // Simple check if it's an ISO date string
            if (postTime.contains("T")) {
                val datePart = postTime.split("T")[0]
                val parts = datePart.split("-")
                if (parts.size == 3) {
                    val months = listOf("", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                    "${months[parts[1].toInt()]} ${parts[2]}, ${parts[0]}"
                } else datePart
            } else postTime
        } catch (e: Exception) { postTime }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Client Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = com.example.khadma.R.drawable.pro),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Client Name", // Placeholder as API doesn't provide client name yet
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = tags.firstOrNull() ?: "General",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { isBookmarked = !isBookmarked }) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) PurplePrimary else MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Posted $formattedDate",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = PurplePrimary.copy(alpha = 0.05f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Budget: $budget",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PurplePrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                lineHeight = 20.sp,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tags.forEach {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = it,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
