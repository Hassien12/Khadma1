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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.ReportSummaryResponse
import kotlinx.coroutines.launch
import com.example.khadma.ui.theme.theme.PurplePrimary

// Helper extension function outside the screen to map JobItem to JobOrderItem
fun com.example.khadma.ui.theme.api.JobItem.toOrderItem() = com.example.khadma.ui.theme.api.JobOrderItem(
    id = this.id.toString(),
    jobId = this.id.toString(),
    title = this.title ?: "Untitled Project",
    description = this.description ?: "",
    status = this.status ?: "Open",
    amount = when(val b = this.budget) {
        is Number -> b.toDouble()
        is String -> b.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0
        else -> 0.0
    },
    date = this.createdAt,
    category = this.category
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreelancerDashboardScreen(navController: NavController) {
    var selectedFilter by remember { mutableStateOf("Pending") }
    var reportSummary by remember { mutableStateOf<ReportSummaryResponse?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    var isProfileMissing by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var ongoingJobsList by remember { mutableStateOf<List<com.example.khadma.ui.theme.api.JobOrderItem>>(emptyList()) }
    var pendingJobsList by remember { mutableStateOf<List<com.example.khadma.ui.theme.api.JobOrderItem>>(emptyList()) }
    var completedJobsList by remember { mutableStateOf<List<com.example.khadma.ui.theme.api.JobOrderItem>>(emptyList()) }

    fun loadDashboardData() {
        isLoading = true
        scope.launch {
            try {
                val apiService = RetrofitClient.getClient(context)
                
                // 1. جلب ملخص التقارير (الإحصائيات)
                try {
                    val summaryRes = apiService.getReportSummary()
                    if (summaryRes.isSuccess && summaryRes.data != null) {
                        reportSummary = summaryRes.data
                        isProfileMissing = false
                        android.util.Log.d("FreelancerDashboard", "Summary: Earnings=${reportSummary?.totalEarnings}, Rating=${reportSummary?.rating}")
                    } else {
                        // If response is not success but not an exception, check if it's a "not found" scenario
                        if (summaryRes.errors?.any { it.toString().contains("404") || it.toString().contains("not found", true) } == true) {
                            isProfileMissing = true
                        }
                    }
                } catch (e: retrofit2.HttpException) {
                    if (e.code() == 404) {
                        isProfileMissing = true
                        android.util.Log.w("FreelancerDashboard", "Dashboard summary not found (404). Profile might be incomplete.")
                    } else {
                        throw e
                    }
                }

                // 2. جلب الطلبات الفعلية من السيرفر
                try {
                    val ordersRes = apiService.getMyOrders()
                    if (ordersRes.isSuccess && ordersRes.data != null) {
                        val allOrders = ordersRes.data
                        android.util.Log.d("FreelancerDashboard", "Total Orders Fetched: ${allOrders.size}")

                        // تقسيم الطلبات حسب حالتها الحقيقية القادمة من السيرفر
                        pendingJobsList = allOrders.filter { it.status == null || it.status.contains("Pending", ignoreCase = true) || it.status.isBlank() }.map { it.toOrderItem() }
                        ongoingJobsList = allOrders.filter { it.status?.contains("InProgress", ignoreCase = true) == true || it.status?.contains("Open", ignoreCase = true) == true }.map { it.toOrderItem() }
                        completedJobsList = allOrders.filter { it.status?.contains("Completed", ignoreCase = true) == true }.map { it.toOrderItem() }
                    }
                } catch (e: retrofit2.HttpException) {
                    if (e.code() != 404) throw e
                    // Ignore 404 for orders, just show empty list
                }

            } catch (e: Exception) {
                android.util.Log.e("FreelancerDashboard", "Error loading dashboard", e)
                val errorMsg = com.example.khadma.util.network.ErrorHandler.parseError(e)
                // Only show toast if it's not a 404 we already handled
                if (!errorMsg.contains("404") && !isProfileMissing) {
                    scope.launch(kotlinx.coroutines.Dispatchers.Main) {
                        android.widget.Toast.makeText(context, errorMsg, android.widget.Toast.LENGTH_LONG).show()
                    }
                }
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadDashboardData()
    }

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
            if (isProfileMissing) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AccountCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("Complete Your Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("You need to set up your professional info to start seeing your dashboard statistics.", textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { navController.navigate("profile") }) {
                                Text("Go to Profile")
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
            
            // Stats Row
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        DashboardStatCard(
                            modifier = Modifier.width(150.dp),
                            value = (reportSummary?.completedJobs ?: 0).plus(reportSummary?.ongoingJobs ?: 0).toString(),
                            label = "Total Jobs",
                            containerColor = PurplePrimary,
                            contentColor = Color.White,
                            icon = Icons.Default.BusinessCenter,
                            iconBg = Color.White.copy(alpha = 0.2f)
                        )
                    }
                    item {
                        DashboardStatCard(
                            modifier = Modifier.width(150.dp),
                            value = reportSummary?.ongoingJobs?.toString() ?: "0",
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
                            modifier = Modifier.width(150.dp),
                            value = reportSummary?.completedJobs?.toString() ?: "0",
                            label = "Completed Jobs",
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            icon = Icons.Default.CheckCircle,
                            iconColor = Color(0xFF4CAF50),
                            iconBg = Color(0xFF4CAF50).copy(alpha = 0.1f)
                        )
                    }
                }
            }

            // Small Stats Row
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    InfoChip(
                        modifier = Modifier.weight(1f), 
                        icon = Icons.Default.Star, 
                        label = "Rating", 
                        value = "${reportSummary?.rating ?: 0.0}", 
                        iconColor = PurplePrimary,
                        bgColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    InfoChip(
                        modifier = Modifier.weight(1f), 
                        icon = Icons.AutoMirrored.Filled.TrendingUp, 
                        label = "Total Earnings", 
                        value = "$${reportSummary?.totalEarnings ?: 0.0}",
                        iconColor = Color(0xFF4CAF50),
                        bgColor = MaterialTheme.colorScheme.surfaceVariant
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
                    Text(
                        text = when(selectedFilter) {
                            "Pending" -> "Pending Applications"
                            "In-Progress" -> "Jobs In-Progress"
                            "Completed" -> "Completed Jobs"
                            else -> "Recent Applications"
                        }, 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 16.sp, 
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = { navController.navigate("proposals") }) {
                        Text("View All", color = PurplePrimary, fontSize = 12.sp)
                    }
                }
            }

            // Application Cards (Filtered)
            val currentList = when(selectedFilter) {
                "Pending" -> pendingJobsList
                "In-Progress" -> ongoingJobsList
                else -> completedJobsList
            }

            if (currentList.isEmpty() && !isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        Text("No jobs found in this category", color = Color.Gray)
                    }
                }
            } else {
                items(currentList.size) { index ->
                    val job = currentList[index]
                    ApplicationCard(
                        title = job.title,
                        status = job.status,
                        statusColor = when {
                            job.status.contains("Completed", ignoreCase = true) -> Color(0xFF4CAF50)
                            job.status.contains("InProgress", ignoreCase = true) || job.status.contains("Open", ignoreCase = true) -> PurplePrimary
                            else -> Color(0xFFFFB74D) // Pending or other
                        },
                        date = job.date ?: "No date",
                        price = "$${job.amount}",
                        duration = job.category ?: "General",
                        buttonText = if(job.status.contains("InProgress", ignoreCase = true)) "Submit Work" else "View Details",
                        onClick = { navController.navigate("order_tracking/${job.id}") }
                    )
                    Spacer(Modifier.height(12.dp))
                }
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
        modifier = modifier.height(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(iconBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = contentColor)
                Text(
                    text = label, 
                    fontSize = 11.sp, 
                    color = contentColor.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun InfoChip(modifier: Modifier, icon: ImageVector, label: String, value: String, iconColor: Color, bgColor: Color) {
    Card(
        modifier = modifier.height(70.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), 
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal)
                Text(text = value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun DashboardFilterChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (isSelected) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                when(text) {
                    "Pending" -> Icons.Default.Pending
                    "In-Progress" -> Icons.Default.Update
                    else -> Icons.Default.TaskAlt
                },
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Search, 
                    contentDescription = null, 
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Find Your Next Project", 
                color = MaterialTheme.colorScheme.onPrimaryContainer, 
                fontWeight = FontWeight.Bold, 
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Browse thousands of jobs matching your skills",
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                fontSize = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { navController.navigate("discover") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary, 
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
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
            BottomNavItem("freelancer_dashboard", Icons.Filled.Home, Icons.Outlined.Home, "Home"),
            BottomNavItem("discover", Icons.Filled.Search, Icons.Outlined.Search, "Discover"),
            BottomNavItem("wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "Wallet"),
            BottomNavItem("settings", Icons.Filled.Settings, Icons.Outlined.Settings, "Settings")
        )

        items.forEach { item ->
            val selected = currentRoute == item.route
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
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PurplePrimary,
                    selectedTextColor = PurplePrimary,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = PurplePrimary.copy(alpha = 0.1f)
                )
            )
        }
    }
}
