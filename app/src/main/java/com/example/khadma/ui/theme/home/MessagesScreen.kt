package com.example.khadma.ui.theme.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.khadma.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Messages", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        var searchQuery by remember { mutableStateOf("") }
        val messages = listOf(
            Message("Hessian", "Roger that sir, thankyou", "2m ago", R.drawable.image, isRead = true, isOnline = true),
            Message("Ali", "Roger that sir, thankyou", "2m ago", R.drawable.apple, isRead = true, isOnline = false),
            Message("Osama", "Roger that sir, thankyou", "2m ago", R.drawable.google, isRead = true, isOnline = true),
            Message("Hessian", "Roger that sir, thankyou", "2m ago", R.drawable.facebook_16423, isRead = true, isOnline = false),
            Message("Yousef", "Roger that sir, thankyou", "2m ago", R.drawable.apple, isRead = true, isOnline = true),
            Message("Goda", "Roger that sir, thankyou", "2m ago", R.drawable.google, isRead = true, isOnline = false),
        )

        val filteredMessages = if (searchQuery.isEmpty()) {
            messages
        } else {
            messages.filter { it.sender.contains(searchQuery, ignoreCase = true) }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            SearchBar(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.padding(16.dp),
                placeholder = "Search Messages"
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            ) {
                items(filteredMessages) { message ->
                    MessageListItem(message, navController)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = ""
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth(),
        placeholder = { Text(text = placeholder) },
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = CircleShape,
        singleLine = true
    )
}

data class Message(
    val sender: String,
    val lastMessage: String,
    val timestamp: String,
    val imageRes: Int,
    val isRead: Boolean,
    val isOnline: Boolean
)

@Composable
fun MessageListItem(message: Message, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate("message_detail") },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            if (message.imageRes == R.drawable.apple) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = message.imageRes),
                        contentDescription = message.sender,
                        modifier = Modifier.padding(8.dp) // Add padding to make the logo smaller
                    )
                }
            } else {
                Image(
                    painter = painterResource(id = message.imageRes),
                    contentDescription = message.sender,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                )
            }
            if (message.isOnline) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                ) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.presence_online),
                        contentDescription = "Online status",
                        tint = Color(0xFF00C853),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(message.sender, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            Text(message.lastMessage, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f), fontSize = 14.sp)
            Text(message.timestamp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f), fontSize = 12.sp)
        }
        if (message.isRead) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Read", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.Check, contentDescription = "Read", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            }
        }
    }
}
