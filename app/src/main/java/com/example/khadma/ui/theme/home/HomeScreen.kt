package com.example.khadma.ui.theme.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.HomeResponse
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.khadma.ui.viewmodel.HomeViewModel
import coil.compose.AsyncImage
import com.example.khadma.R
import com.example.khadma.ui.theme.theme.OrangeAccent

@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // سحب التصنيفات بشكل مستقل لو السيرفر بعت بيانات قديمة
    var independentCategories by remember { mutableStateOf<List<String>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val apiService = RetrofitClient.getClient(context)
                val response = apiService.getJobs()
                independentCategories = response.services?.map { it.name } ?: emptyList()
            } catch (e: Exception) { }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // ... (Background)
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
            val displayName = if (uiState.firstName.isNotEmpty()) "${uiState.firstName} ${uiState.lastName}".trim() else uiState.userName
            HomeHeader(navController, displayName, uiState.userEmail)
            
            if (uiState.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Error: ${uiState.error}", color = Color.Red, modifier = Modifier.padding(16.dp))
                        Button(onClick = { viewModel.loadHomeData() }) {
                            Text("Retry")
                        }
                    }
                }
            } else if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else {
                HomeContent(navController, uiState.homeData, independentCategories, uiState.isLoading)
            }
        }
        BottomNavigationBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController
        )
    }
}

@Composable
fun HomeHeader(navController: NavController, userName: String, userEmail: String) {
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
                modifier = Modifier.clickable { navController.navigate("profile") },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.chat), // Changed from happy to chat as a generic icon
                    contentDescription = "User profile",
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.3f)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Welcome back,", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    Text(text = userName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (userEmail.isNotEmpty()) {
                        Text(text = userEmail, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                    }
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
fun HomeContent(
    navController: NavController, 
    homeData: HomeResponse?, 
    extraCategories: List<String> = emptyList(),
    isLoading: Boolean = false
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    
    // دمج التصنيفات من السيرفر مع التصنيفات المستقلة (لضمان ظهور الإنجليزية)
    val serverCategories = homeData?.servicesCategories ?: emptyList()
    val categories = if (serverCategories.any { it.contains("no categories") }) extraCategories else serverCategories
    
    val freelancers = homeData?.topFreelancers ?: emptyList()
    val services = homeData?.featuredServices ?: emptyList()

    val filteredFreelancers = freelancers.filter { 
        it.name.contains(searchQuery, ignoreCase = true) || 
        (it.jobTitle?.contains(searchQuery, ignoreCase = true) ?: false)
    }

    val filteredServices = services.filter { it.title.contains(searchQuery, ignoreCase = true) }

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
                    RecentMessagesSection(navController)
                }

                if (categories.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Categories", on_view_all_clicked = { navController.navigate("discover") })
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(categories) { category ->
                                SuggestionChip(
                                    onClick = { /* Navigate to category search */ },
                                    label = { Text(category) },
                                    shape = RoundedCornerShape(20.dp)
                                )
                            }
                        }
                    }
                }
                
                if (services.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Featured Services", on_view_all_clicked = { navController.navigate("discover") })
                        Spacer(Modifier.height(8.dp))
                        ServiceCard(title = services[0].title, subtitle = services[0].subtitle)
                    }
                } else if (!isLoading) {
                    item {
                        Text("No featured services available", color = Color.Gray, fontSize = 14.sp)
                    }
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
                
                if (filteredFreelancers.isEmpty() && filteredServices.isEmpty() && searchQuery.isNotEmpty()) {
                    Text("No matches found for \"$searchQuery\"", color = Color.Gray, modifier = Modifier.padding(vertical = 20.dp))
                } else if (filteredFreelancers.isEmpty() && !isLoading) {
                    Text("No freelancers found", color = Color.Gray, modifier = Modifier.padding(vertical = 10.dp))
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(filteredFreelancers) { freelancer ->
                            FreelancerCard(
                                name = freelancer.name, 
                                category = freelancer.jobTitle ?: "Freelancer", 
                                imageUrl = freelancer.imageUrl?.toString(),
                                rating = freelancer.rating,
                                onClick = { navController.navigate("profile/${freelancer.id}") },
                                onMessageClick = {
                                    if (freelancer.id.isNotEmpty()) {
                                        navController.navigate("message_detail/${freelancer.id}/${freelancer.name}")
                                    } else {
                                        android.widget.Toast.makeText(context, "Invalid Freelancer ID", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title, 
                fontSize = 13.sp, 
                fontWeight = FontWeight.Bold, 
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun RecentMessagesSection(navController: NavController) {
    val context = LocalContext.current
    var conversations by remember { mutableStateOf<List<com.example.khadma.ui.theme.api.ConversationItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val apiService = RetrofitClient.getClient(context)
            val response = apiService.getJobOrderConversations()
            conversations = response.data?.take(3) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "Recent Messages", on_view_all_clicked = { navController.navigate("messages") })
        Spacer(Modifier.height(12.dp))
        
        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
        } else if (conversations.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "No recent messages", 
                    modifier = Modifier.padding(24.dp).align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                conversations.forEach { conversation ->
                    RecentMessageItem(conversation) {
                        navController.navigate("message_detail/${conversation.userId}/${conversation.userName}")
                    }
                }
            }
        }
    }
}

@Composable
fun RecentMessageItem(conversation: com.example.khadma.ui.theme.api.ConversationItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = conversation.userImage ?: R.drawable.chat,
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = conversation.userName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = conversation.lastMessage, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text(text = conversation.timestamp.take(5), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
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
                Icon(Icons.AutoMirrored.Outlined.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun ServiceCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.AutoMirrored.Outlined.ArrowForwardIos, 
                contentDescription = null, 
                tint = MaterialTheme.colorScheme.primary, 
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun JoinAsFreelancerCard(navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { navController.navigate("freelancer_dashboard") },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Join as Freelancer", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimary)
                Text(text = "Start earning today!", fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
            }
            Button(
                onClick = { navController.navigate("freelancer_dashboard") },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Join Now", fontWeight = FontWeight.Bold)
            }
        }
    }
}


@Composable
fun FreelancerCard(name: String, category: String, imageUrl: String?, rating: Double, onClick: () -> Unit, onMessageClick: () -> Unit) {
    Card(
        modifier = Modifier.width(160.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column {
            Box {
                val resolvedImageUrl = RetrofitClient.formatImageUrl(imageUrl)
                if (resolvedImageUrl != null) {
                    AsyncImage(
                        model = resolvedImageUrl,
                        contentDescription = name,
                        modifier = Modifier.height(120.dp).fillMaxWidth(),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.img),
                        error = painterResource(R.drawable.img)
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img),
                        contentDescription = name,
                        modifier = Modifier.height(120.dp).fillMaxWidth(),
                        contentScale = ContentScale.Crop
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = rating.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(2.dp))
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(10.dp))
                }
                
                IconButton(
                    onClick = onMessageClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f), CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Message, 
                        contentDescription = null, 
                        tint = MaterialTheme.colorScheme.onPrimary, 
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = name, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 14.sp, 
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = category, 
                    fontSize = 12.sp, 
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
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
        contentColor = MaterialTheme.colorScheme.primary,
        tonalElevation = 8.dp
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
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                )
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
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() })
    )
}
