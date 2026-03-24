package com.example.khadma.ui.theme.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.khadma.R
import com.example.khadma.ui.theme.theme.OrangeAccent

data class Freelancer(
    val id: Int,
    val name: String,
    val category: String,
    val rating: Double,
    val imageRes: Int
)

data class ServiceItem(
    val title: String,
    val subtitle: String
)

@Composable
fun HomeScreen(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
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
            HomeContent(navController)
        }
        BottomNavigationBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController
        )
    }
}

@Composable
fun HomeHeader(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable { navController.navigate("profile/current_user") },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.image),
                    contentDescription = "User profile",
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.3f)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Welcome back,", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    Text(text = "Hessian Mostafa", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Row {
                IconButton(onClick = { navController.navigate("notification") }) {
                    Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = Color.White)
                }
                IconButton(onClick = { navController.navigate("settings") }) {
                    Icon(Icons.Default.Menu, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    
    val allFreelancers = remember {
        listOf(
            Freelancer(1, "Will Parker", "UI Designer", 4.9, R.drawable.happy),
            Freelancer(2, "Alan Robert", "Graphics designer", 4.2, R.drawable.happy),
            Freelancer(3, "Ran William", "Youtube designer", 4.8, R.drawable.near),
            Freelancer(4, "John Doe", "Android Developer", 4.5, R.drawable.image),
            Freelancer(5, "Sara Smith", "UX Specialist", 4.7, R.drawable.near)
        )
    }

    val allServices = remember {
        listOf(
            ServiceItem("UX/UI Design", "696 Freelancers available"),
            ServiceItem("Web Development", "1.2k Freelancers available"),
            ServiceItem("Logo Design", "430 Freelancers available"),
            ServiceItem("Social Media Marketing", "215 Freelancers available")
        )
    }

    val filteredFreelancers = if (searchQuery.isEmpty()) {
        allFreelancers
    } else {
        allFreelancers.filter { 
            it.name.contains(searchQuery, ignoreCase = true) || 
            it.category.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredServices = if (searchQuery.isEmpty()) {
        allServices
    } else {
        allServices.filter { it.title.contains(searchQuery, ignoreCase = true) }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                CustomSearchBar(
                    value = searchQuery, 
                    onValueChange = { searchQuery = it },
                    onSearch = { focusManager.clearFocus() }
                )
            }

            if (searchQuery.isEmpty()) {
                item {
                    Text("Quick Access", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        DashboardShortcutCard(Modifier.weight(1f), "Client", Icons.Default.BusinessCenter, MaterialTheme.colorScheme.primary) { navController.navigate("client_dashboard") }
                        DashboardShortcutCard(Modifier.weight(1f), "Freelancer", Icons.Default.PersonSearch, Color(0xFF4CAF50)) { navController.navigate("freelancer_dashboard") }
                        DashboardShortcutCard(Modifier.weight(1f), "Post Job", Icons.Default.AddBox, Color(0xFFFF9800)) { navController.navigate("post_job") }
                    }
                }
                
                item {
                    SectionHeader(title = "Featured Services", on_view_all_clicked = { navController.navigate("discover") })
                    Spacer(Modifier.height(8.dp))
                    ServiceCard(title = "UX/UI Design", subtitle = "696 Freelancers available")
                }

                item { JoinAsFreelancerCard(navController) }
            }

            // --- Search Results / Top Section ---
            if (searchQuery.isNotEmpty()) {
                if (filteredServices.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Matched Services", on_view_all_clicked = {})
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            filteredServices.forEach { service ->
                                ServiceCard(title = service.title, subtitle = service.subtitle)
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = if (searchQuery.isEmpty()) "Top Freelancers" else "Matched Freelancers", 
                    on_view_all_clicked = { navController.navigate("top_rated_freelancers") }
                )
                Spacer(Modifier.height(12.dp))
                
                if (filteredFreelancers.isEmpty() && filteredServices.isEmpty()) {
                    Text("No matches found for \"$searchQuery\"", color = Color.Gray, modifier = Modifier.padding(vertical = 20.dp))
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(filteredFreelancers) { freelancer ->
                            FreelancerCard(
                                name = freelancer.name, 
                                category = freelancer.category, 
                                imageRes = freelancer.imageRes, 
                                rating = freelancer.rating,
                                onClick = { navController.navigate("profile/${freelancer.id}") }
                            ) 
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun DashboardShortcutCard(modifier: Modifier, title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun SectionHeader(title: String, on_view_all_clicked: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
        TextButton(onClick = on_view_all_clicked) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("View all", color = MaterialTheme.colorScheme.primary)
                Icon(Icons.AutoMirrored.Outlined.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun ServiceCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Outlined.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun JoinAsFreelancerCard(navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { navController.navigate("freelancer_dashboard") },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Join as Freelancer", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(text = "Start earning today!", fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
            }
            Button(
                onClick = { navController.navigate("freelancer_dashboard") },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Join Now")
            }
        }
    }
}

@Composable
fun FreelancerCard(name: String, category: String, imageRes: Int, rating: Double, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(160.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = name,
                    modifier = Modifier.height(120.dp).fillMaxWidth(),
                    contentScale = ContentScale.Crop
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = rating.toString(), color = Color.White, fontSize = 10.sp)
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color.Yellow, modifier = Modifier.size(10.dp))
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(text = name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = category, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    modifier: Modifier = Modifier, 
    navController: NavController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        val items = listOf(
            BottomNavItem("home", Icons.Filled.Home, Icons.Outlined.Home, "Home"),
            BottomNavItem("discover", Icons.Filled.Search, Icons.Outlined.Search, "Discover"),
            BottomNavItem("earnings", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "Earnings"),
            BottomNavItem("messages", Icons.AutoMirrored.Filled.Message, Icons.AutoMirrored.Outlined.Message, "Messages"),
            BottomNavItem("settings", Icons.Filled.Settings, Icons.Outlined.Settings, "Settings")
        )

        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                icon = {
                    Icon(
                        if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

data class BottomNavItem(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomSearchBar(value: String, onValueChange: (String) -> Unit, onSearch: () -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        placeholder = { Text("Search services or freelancers...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() })
    )
}
