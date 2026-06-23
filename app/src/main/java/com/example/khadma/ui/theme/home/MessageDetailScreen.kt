package com.example.khadma.ui.theme.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.khadma.R
import com.example.khadma.ui.theme.api.ChatMessage
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SendMessageRequest
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.ui.theme.api.SignalRManager
import com.example.khadma.ui.viewmodel.ChatViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageDetailScreen(
    navController: NavController, 
    userId: String?, 
    userName: String?,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val uiState by viewModel.uiState.collectAsState()
    
    // استخدام userId مباشرة كنص لدعم معرفات UUID
    val currentPartnerId = userId ?: ""
    val signalRManager = remember { SignalRManager(context) }

    LaunchedEffect(currentPartnerId) {
        if (currentPartnerId.isNotEmpty()) {
            viewModel.initChat(currentPartnerId)
            try {
                signalRManager.connect { newMessage ->
                    // التحقق من أن الرسالة تخص هذه المحادثة
                    if (newMessage.conversationId == currentPartnerId || newMessage.senderId == currentPartnerId) {
                        viewModel.saveReceivedMessage(newMessage)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("SignalR", "Failed to connect SignalR", e)
            }
        }
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            signalRManager.disconnect()
        }
    }

    val onSendMessage: (String) -> Unit = remember(userId, viewModel, signalRManager) {
        { text ->
            if (text.isNotBlank() && userId != null) {
                // إرسال عبر SignalR لضمان التفاعل اللحظي
                signalRManager.sendMessage(userId, text)
                // إرسال عبر API للحفظ في الداتا وضمان الاستمرارية
                viewModel.sendMessage(text)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    Box(modifier = Modifier.size(40.dp).clickable { 
                        if (userId != null) navController.navigate("profile/$userId")
                    }) {
                        AsyncImage(
                            model = RetrofitClient.formatImageUrl(null), // Needs to be passed or fetched
                            contentDescription = "User Image",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                            error = painterResource(id = R.drawable.pro),
                            placeholder = painterResource(id = R.drawable.pro)
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color.Green, CircleShape)
                                .border(1.5.dp, Color.White, CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column(modifier = Modifier.weight(1f).clickable { 
                        if (userId != null) navController.navigate("profile/$userId")
                    }) {
                        Text(
                            text = userName ?: "Chat", 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 16.sp,
                            maxLines = 1,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Online", 
                            fontSize = 12.sp, 
                            color = Color.Green
                        )
                    }
                    
                    IconButton(onClick = { 
                        // Navigate to payment screen - using a placeholder for orderId/isJobOrder
                        // In a real scenario, these should be passed from the conversation or fetched
                        navController.navigate("payment?orderId=1&isJobOrder=true") 
                    }) { 
                        Icon(Icons.Default.Payment, contentDescription = "Pay", tint = MaterialTheme.colorScheme.primary) 
                    }
                    IconButton(onClick = { 
                        Toast.makeText(context, "Calling ${userName ?: "user"}...", Toast.LENGTH_SHORT).show()
                    }) { Icon(Icons.Default.Call, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary) }
                    
                    var showDetailMenu by remember { mutableStateOf(false) }
                    IconButton(onClick = { showDetailMenu = true }) { 
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.onSurface) 
                    }
                    DropdownMenu(
                        expanded = showDetailMenu,
                        onDismissRequest = { showDetailMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("View Profile") },
                            onClick = { 
                                showDetailMenu = false
                                if (userId != null) navController.navigate("profile/$userId")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Clear Chat") },
                            onClick = { 
                                showDetailMenu = false
                                Toast.makeText(context, "Chat cleared locally", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Block User") },
                            onClick = { 
                                showDetailMenu = false
                                Toast.makeText(context, "${userName ?: "User"} blocked", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .consumeWindowInsets(paddingValues)
                .imePadding()
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (uiState.isLoading && uiState.messages.isEmpty()) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        items(uiState.messages) { message ->
                            MessageBubble(message)
                        }
                    }
                }
            }
            
            MessageInput(onSendMessage = onSendMessage)
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    val isArabic = message.content.any { it in '\u0600'..'\u06FF' }
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = if (message.isMe) Alignment.End else Alignment.Start
    ) {
        if (!message.isMe) {
            Text(
                text = message.timestamp.takeLast(8),
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
            )
        }
        
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Surface(
                color = if (message.isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(
                    topStart = 16.dp, 
                    topEnd = 16.dp,
                    bottomStart = if (message.isMe) 16.dp else 2.dp,
                    bottomEnd = if (message.isMe) 2.dp else 16.dp
                ),
                shadowElevation = 0.5.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        text = message.content,
                        color = if (message.isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        if (message.isMe) {
            Text(
                text = message.timestamp.takeLast(8),
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.padding(end = 8.dp, top = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageInput(onSendMessage: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val isArabic = text.any { it in '\u0600'..'\u06FF' }

    LaunchedEffect(Unit) {
        // ننتظر وقتاً كافياً حتى تستقر الواجهة ويختفي أي أنيميشن انتقال
        delay(300)
        focusRequester.requestFocus()
        keyboardController?.show()
    }
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                placeholder = { 
                    Text("Type message...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), fontSize = 14.sp)
                },
                shape = RoundedCornerShape(24.dp),
                textStyle = TextStyle(
                    fontSize = 15.sp,
                    textAlign = if (isArabic) TextAlign.Right else TextAlign.Left
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                onSendMessage(text)
                                text = ""
                                // المحافظة على التركيز بعد الإرسال
                                focusRequester.requestFocus()
                            }
                        },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "Send", 
                            tint = MaterialTheme.colorScheme.onPrimary, 
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                maxLines = 4,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    imeAction = androidx.compose.ui.text.input.ImeAction.Send,
                    autoCorrect = true
                ),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onSend = {
                        if (text.isNotBlank()) {
                            onSendMessage(text)
                            text = ""
                            focusRequester.requestFocus()
                        }
                    }
                )
            )
        }
    }
}
