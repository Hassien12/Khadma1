package com.example.khadma.ui.theme.home

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.JobOrderItem
import com.example.khadma.ui.theme.theme.OrangeAccent
import com.example.khadma.ui.theme.theme.PurplePrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navController: NavController,
    orderId: Int? = null,
    isJobOrder: Boolean = true,
    viewModel: com.example.khadma.ui.viewmodel.WalletViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val state by viewModel.state
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Wallet", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        Text("Manage your balance and transactions", fontSize = 12.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadWalletData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black,
                    navigationIconContentColor = Color.Black
                )
            )
        },
        containerColor = Color(0xFFF8F9FA)
    ) { padding ->
        if (state.isLoading && state.transactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF2D0C63))
            }
        } else if (state.error != null && state.transactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Error: ${state.error}", color = Color.Red)
                    Button(onClick = { viewModel.loadWalletData() }) {
                        Text("Retry")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }

                // Balance Cards
                item {
                    BalanceCard(
                        title = "Total Balance",
                        amount = "$${String.format("%.2f", state.balance.totalBalance)}",
                        icon = Icons.Default.AccountBalanceWallet,
                        iconColor = Color(0xFF673AB7),
                        graphColor = Color(0xFF9575CD)
                    )
                }
                item {
                    BalanceCard(
                        title = "Available Balance",
                        amount = "$${String.format("%.2f", state.balance.availableBalance)}",
                        icon = Icons.Default.CheckCircle,
                        iconColor = Color(0xFF2E7D32),
                        graphColor = Color(0xFF81C784)
                    )
                }
                item {
                    BalanceCard(
                        title = "Pending Balance",
                        amount = "$${String.format("%.2f", state.balance.pendingBalance)}",
                        icon = Icons.Default.Schedule,
                        iconColor = Color(0xFFEF6C00),
                        graphColor = Color(0xFFFFB74D)
                    )
                }
                item {
                    BalanceCard(
                        title = "Withdrawable Balance",
                        amount = "$${String.format("%.2f", state.balance.withdrawableBalance)}",
                        icon = Icons.Default.ArrowUpward,
                        iconColor = Color(0xFF1976D2),
                        graphColor = Color(0xFF64B5F6)
                    )
                }

                // Action Buttons
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { /* Withdraw logic */ },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D0C63)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Upload, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Withdraw", fontSize = 13.sp)
                            }
                        }

                        OutlinedButton(
                            onClick = { /* Pay logic */ },
                            modifier = Modifier
                                .weight(1.1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFF2D0C63)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2D0C63)),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pay Balance", fontSize = 13.sp)
                            }
                        }

                        OutlinedButton(
                            onClick = { /* Top Up logic */ },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFF2D0C63)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2D0C63)),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AddCircleOutline, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Top Up Wallet", fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Transaction History Section
                item {
                    Text(
                        "Transaction History",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterDropdown(Modifier.weight(1f), "All Types")
                        FilterDropdown(Modifier.weight(1f), "All Status")
                        FilterDropdown(Modifier.weight(1.2f), "Select Date", Icons.Default.CalendarToday)
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search by ID or user...", fontSize = 14.sp) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                                focusedBorderColor = Color.Gray
                            ),
                            singleLine = true
                        )

                        Surface(
                            modifier = Modifier.height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Sort, null, tint = Color.Gray)
                                Spacer(Modifier.width(4.dp))
                                Text("Sort by", fontSize = 14.sp, color = Color.Gray)
                                Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.Gray)
                            }
                        }
                    }
                }

                // Transaction List
                items(state.transactions) { tx ->
                    TransactionRow(tx)
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f), thickness = 0.5.dp)
                }

                if (state.isLoading && state.transactions.isNotEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    }
                }

                item {
                    PaginationRow(
                        totalCount = state.totalCount,
                        pageSize = 10,
                        currentPage = state.currentPage,
                        onNext = { viewModel.loadNextPage() },
                        onPrev = { /* Handle prev */ }
                    )
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun BalanceCard(title: String, amount: String, icon: ImageVector, iconColor: Color, graphColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(title, color = Color.Gray, fontSize = 14.sp)
                    Text(amount, fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color.Black)
                }
            }
            
            // Mock mini graph
            Icon(
                Icons.Default.Timeline,
                null,
                tint = graphColor,
                modifier = Modifier.size(32.dp).alpha(0.6f)
            )
        }
    }
}

@Composable
fun FilterDropdown(modifier: Modifier, text: String, icon: ImageVector = Icons.Default.KeyboardArrowDown) {
    Surface(
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
        color = Color.White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text, fontSize = 12.sp, color = Color.DarkGray, maxLines = 1)
            Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun TransactionRow(tx: com.example.khadma.ui.theme.api.TransactionItemData) {
    val icon = when(tx.type) {
        "Withdrawal" -> Icons.Default.Upload
        "Payment" -> Icons.Default.ArrowUpward
        "Top Up" -> Icons.Default.CheckCircleOutline
        else -> Icons.Default.Payments
    }
    
    val amountColor = if (tx.amount >= 0) Color(0xFF4CAF50) else Color.Red
    val amountText = if (tx.amount >= 0) "+$${String.format("%.2f", tx.amount)}" else "-$${String.format("%.2f", kotlin.math.abs(tx.amount))}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFFF1F3F4)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color(0xFF5F6368), modifier = Modifier.size(20.dp))
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(tx.id, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(tx.type, color = Color(0xFF673AB7), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.width(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.width(100.dp)) {
            Box(modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.LightGray)) {
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier
                    .align(Alignment.Center)
                    .size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(tx.userName, fontSize = 13.sp, maxLines = 1)
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(amountText, fontWeight = FontWeight.Bold, color = amountColor, fontSize = 14.sp)

            val statusBg = when (tx.status) {
                "Success" -> Color(0xFFE8F5E9)
                "Pending" -> Color(0xFFFFF3E0)
                else -> Color(0xFFFFEBEE)
            }
            val statusText = when (tx.status) {
                "Success" -> Color(0xFF2E7D32)
                "Pending" -> Color(0xFFEF6C00)
                else -> Color(0xFFC62828)
            }

            Surface(
                color = statusBg,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    tx.status,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusText
                )
            }

            Text(tx.createdAt, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
        }

        IconButton(onClick = {}) {
            Icon(Icons.Default.MoreVert, null, tint = Color.Gray)
        }
    }
}

@Composable
fun PaginationRow(
    totalCount: Int,
    pageSize: Int,
    currentPage: Int,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    val startEntry = ((currentPage - 1) * pageSize) + 1
    val endEntry = minOf(currentPage * pageSize, totalCount)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Showing $startEntry to $endEntry of $totalCount entries", fontSize = 12.sp, color = Color.Gray)

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrev, enabled = currentPage > 1, modifier = Modifier.size(24.dp)) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = if (currentPage > 1) Color.Black else Color.Gray, modifier = Modifier.size(18.dp))
            }

            PageButton(currentPage.toString(), true)
            
            IconButton(onClick = onNext, enabled = endEntry < totalCount, modifier = Modifier.size(24.dp)) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = if (endEntry < totalCount) Color.Black else Color.Gray, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun PageButton(text: String, isSelected: Boolean) {
    Surface(
        modifier = Modifier.size(32.dp),
        shape = RoundedCornerShape(4.dp),
        color = if (isSelected) Color(0xFF2D0C63) else Color.Transparent,
        border = if (!isSelected) BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text,
                fontSize = 12.sp,
                color = if (isSelected) Color.White else Color.Black,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
