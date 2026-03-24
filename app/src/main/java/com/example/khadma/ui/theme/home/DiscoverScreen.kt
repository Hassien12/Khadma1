package com.example.khadma.ui.theme.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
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
import com.example.khadma.ui.theme.theme.OrangeAccent
import com.example.khadma.ui.theme.theme.PurplePrimary

data class JobPost(
    val id: Int,
    val title: String,
    val postTime: String,
    val budget: String,
    val description: String,
    val tags: List<String>
)

@Composable
fun DiscoverScreen(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Top Background Half
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(MaterialTheme.colorScheme.primary, OrangeAccent)
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            HomeHeader(navController)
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
    var selectedTabIndex by remember { mutableStateOf(0) }

    // قائمة البيانات التجريبية
    val allJobs = remember {
        listOf(
            JobPost(
                id = 1,
                title = "Need UI designer to create 12 Screens",
                postTime = "12 mins ago",
                budget = "200$",
                description = "Design a user interface for an all-encompassing freelance gig platform app.",
                tags = listOf("UI/UX", "App design", "Figma")
            ),
            JobPost(
                id = 2,
                title = "Graphic Designer for Brand Identity",
                postTime = "30 mins ago",
                budget = "260$",
                description = "In search of a creative graphic designer to revamp our brand identity.",
                tags = listOf("Branding", "Logo", "Illustrator")
            ),
            JobPost(
                id = 3,
                title = "Android Developer for E-commerce App",
                postTime = "1 hour ago",
                budget = "1500$",
                description = "Looking for an expert Kotlin developer to build a modern shopping app.",
                tags = listOf("Kotlin", "Android", "MVVM")
            ),
            JobPost(
                id = 4,
                title = "Backend Developer (Node.js)",
                postTime = "2 hours ago",
                budget = "800$",
                description = "Need a backend developer to create REST APIs using Express and MongoDB.",
                tags = listOf("Node.js", "API", "MongoDB")
            )
        )
    }

    // تصفية القائمة بناءً على نص البحث
    val filteredJobs = if (searchQuery.isEmpty()) {
        allJobs
    } else {
        allJobs.filter { 
            it.title.contains(searchQuery, ignoreCase = true) || 
            it.tags.any { tag -> tag.contains(searchQuery, ignoreCase = true) } 
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                CustomSearchBar(value = searchQuery, onValueChange = { searchQuery = it })
            }
            item {
                SecondaryTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary,
                    divider = {}
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Most Relevant", fontWeight = if(selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal) }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Recently Posted", fontWeight = if(selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
            
            // عرض النتائج المفلترة
            if (filteredJobs.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                        Text("No results found for \"$searchQuery\"", color = Color.Gray)
                    }
                }
            } else {
                items(filteredJobs) { job ->
                    JobPostCard(
                        title = job.title,
                        postTime = job.postTime,
                        budget = job.budget,
                        description = job.description,
                        tags = job.tags
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobPostCard(
    title: String,
    postTime: String,
    budget: String,
    description: String,
    tags: List<String>
) {
    var isBookmarked by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { isBookmarked = !isBookmarked }
                )
            }
            Text(text = "Posted $postTime", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Budget: $budget", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tags.take(3).forEach {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = it, 
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
