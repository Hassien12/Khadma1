package com.example.khadma.ui.theme.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreelancerDashboardScreen(navController: NavController) {
    var selectedFilter by remember { mutableStateOf("Pending") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Freelancer Dashboard", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            FreelancerBottomNavigationBar(navController = navController)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            
            // Stats Row: Total Jobs Applied, Ongoing Jobs, Completed
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        DashboardStatCard(
                            modifier = Modifier.width(130.dp),
                            value = "24",
                            label = "Total Jobs Applied",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                            icon = Icons.Default.Work,
                            iconBg = Color.White.copy(alpha = 0.2f)
                        )
                    }
                    item {
                        DashboardStatCard(
                            modifier = Modifier.width(130.dp),
                            value = "5",
                            label = "Ongoing Jobs",
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            icon = Icons.Default.Sync,
                            iconColor = Color(0xFFFFB74D),
                            iconBg = Color(0xFFFFB74D).copy(alpha = 0.1f)
                        )
                    }
                    item {
                        DashboardStatCard(
                            modifier = Modifier.width(130.dp),
                            value = "18",
                            label = "Completed",
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            icon = Icons.Default.CheckCircle,
                            iconColor = Color(0xFF4CAF50),
                            iconBg = Color(0xFF4CAF50).copy(alpha = 0.1f)
                        )
                    }
                }
            }

            // Small Stats Row: Weekly Hours & Earnings
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoChip(
                        modifier = Modifier.weight(1f), 
                        icon = Icons.Default.Timer, 
                        label = "Weekly Hours", 
                        value = "32.5 hrs", 
                        iconColor = MaterialTheme.colorScheme.primary,
                        bgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                    )
                    InfoChip(
                        modifier = Modifier.weight(1f).clickable { navController.navigate("earnings") }, 
                        icon = Icons.Default.TrendingUp, 
                        label = "Earnings This Month", 
                        value = "$4,850", 
                        iconColor = Color(0xFF4CAF50),
                        bgColor = Color(0xFF4CAF50).copy(alpha = 0.05f)
                    )
                }
            }

            // Filter Tabs
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DashboardFilterChip("Pending", selectedFilter == "Pending") { selectedFilter = "Pending" }
                    DashboardFilterChip("In-Progress", selectedFilter == "In-Progress") { selectedFilter = "In-Progress" }
                    DashboardFilterChip("Completed", selectedFilter == "Completed") { selectedFilter = "Completed" }
                }
            }

            // Recent Applications Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Applications", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                    TextButton(onClick = { /* Could navigate to a filtered list */ }) {
                        Text("View All", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
            }

            // Application Cards based on design
            item {
                ApplicationCard(
                    title = "Mobile App UI/UX Design",
                    status = "Pending",
                    statusColor = Color(0xFFFFB74D),
                    date = "Posted 2 days ago",
                    price = "$800 - $1,200",
                    duration = "2 weeks",
                    buttonText = "View Details",
                    onClick = { /* Detail action */ }
                )
            }

            item {
                ApplicationCard(
                    title = "E-commerce Website Development",
                    status = "In-Progress",
                    statusColor = MaterialTheme.colorScheme.primary,
                    date = "Posted 5 days ago",
                    price = "$2,500 Fixed",
                    duration = "4 weeks",
                    buttonText = "Submit Work",
                    onClick = { /* Submit work action */ }
                )
            }

            item {
                ApplicationCard(
                    title = "Logo Design for Tech Startup",
                    status = "Completed",
                    statusColor = Color(0xFF4CAF50),
                    date = "Posted 1 week ago",
                    price = "$300 Fixed",
                    duration = "1 week",
                    buttonText = "View Receipt",
                    onClick = { /* View receipt action */ }
                )
            }

            // Find Next Project Banner
            item {
                SearchProjectBanner(navController)
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun DashboardStatCard(
    modifier: Modifier,
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector,
    iconColor: Color = contentColor,
    iconBg: Color
) {
    Card(
        modifier = modifier.height(130.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBg, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = contentColor)
                Text(text = label, fontSize = 11.sp, color = contentColor.copy(alpha = 0.7f), lineHeight = 14.sp)
            }
        }
    }
}

@Composable
fun InfoChip(modifier: Modifier, icon: ImageVector, label: String, value: String, iconColor: Color, bgColor: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun DashboardFilterChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                when(text) {
                    "Pending" -> Icons.Default.Pending
                    "In-Progress" -> Icons.Default.WorkOutline
                    else -> Icons.Default.CheckCircleOutline
                },
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun ApplicationCard(
    title: String,
    status: String,
    statusColor: Color,
    date: String,
    price: String,
    duration: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                Text(text = status, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text(text = date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = price, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = duration, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onClick,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (buttonText.contains("Receipt")) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                        contentColor = if (buttonText.contains("Receipt")) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
                    )
                ) {
                    Text(buttonText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.MoreVert, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun SearchProjectBanner(navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { navController.navigate("discover") },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Search, 
                    contentDescription = null, 
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Find Your Next Project", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Browse thousands of jobs matching your skills",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { navController.navigate("discover") },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Text("Browse New Jobs", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun FreelancerBottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            BottomNavItem("home", Icons.Filled.Home, Icons.Outlined.Home, "Home"),
            BottomNavItem("discover", Icons.Filled.Search, Icons.Outlined.Search, "Discover"),
            BottomNavItem("earnings", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "Earnings"),
            BottomNavItem("messages", Icons.Filled.Message, Icons.Outlined.Message, "Messages"),
            BottomNavItem("settings", Icons.Filled.Settings, Icons.Outlined.Settings, "Settings")
        )

        items.forEach { item ->
            val selected = currentRoute?.startsWith(item.route) == true
            NavigationBarItem(
                icon = { Icon(if (selected) item.selectedIcon else item.unselectedIcon, contentDescription = item.label) },
                label = { Text(item.label, fontSize = 10.sp) },
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo("home") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
