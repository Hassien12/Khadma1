package com.example.khadma.ui.theme.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ScreenShare
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.khadma.ui.theme.theme.OrangeAccent
import com.example.khadma.ui.theme.theme.PurplePrimary
import com.example.khadma.ui.viewmodel.ConsultationViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultationScreen(navController: NavController, viewModel: ConsultationViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val isFreelancer = state.userRole == "freelancer"

    Scaffold(
        topBar = {
            ConsultationTopBar(state)
        },
        bottomBar = {
            ConsultationControlBar(isFreelancer, onEndCall = { 
                viewModel.endSession()
                navController.popBackStack()
            })
        },
        containerColor = Color(0xFFF5F5F5)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Main Content Area (Whiteboard + Video)
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Whiteboard Section
                Card(
                    modifier = Modifier.weight(1.8f).fillMaxHeight(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = borderStroke()
                ) {
                    WhiteboardComponent()
                }

                // Side Panel (Video + Session Details)
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Video Call Box
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                    ) {
                        // Main Video (Freelancer)
                        AsyncImage(
                            model = "https://img.freepik.com/free-photo/young-bearded-man-with-striped-shirt_273609-5677.jpg",
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        
                        // Inset Video (Client)
                        Card(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(width = 80.dp, height = 100.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = borderStroke(Color.White.copy(alpha = 0.5f))
                        ) {
                            AsyncImage(
                                model = "https://img.freepik.com/free-photo/lifestyle-people-emotions-concept-close-up-confident-young-woman-smiling_1258-59174.jpg",
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        // Labels
                        Surface(
                            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "Alex R. (Freelancer)", 
                                color = Color.White, 
                                fontSize = 10.sp, 
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Session Details Box
                    Card(
                        modifier = Modifier.weight(0.9f).fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = borderStroke()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Session Details", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(Modifier.height(16.dp))
                            
                            DetailRow("Current", "")
                            DetailRow("Duration", state.elapsedTime)
                            
                            Spacer(Modifier.height(8.dp))
                            DetailRow("Current Cost", String.format(Locale.US, "$%.2f", state.currentCost))
                            
                            Spacer(Modifier.weight(1f))
                            
                            Button(
                                onClick = { viewModel.endSession(); navController.popBackStack() },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("End Call", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConsultationTopBar(state: com.example.khadma.ui.viewmodel.ConsultationUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth().statusBarsPadding(),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text("Status", fontSize = 10.sp, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF4CAF50)))
                    Spacer(Modifier.width(4.dp))
                    Text("LIVE", fontWeight = FontWeight.Black, color = Color(0xFF4CAF50), fontSize = 12.sp)
                }
            }

            HeaderStat(Modifier.weight(1.2f), "Freelancer", state.freelancerName)
            HeaderStat(Modifier.weight(1f), "Time", state.elapsedTime)
            HeaderStat(Modifier.weight(1.2f), "Cost", String.format(Locale.US, "$%.2f", state.currentCost))
            HeaderStat(Modifier.weight(0.8f), "Fee", "${state.platformFee}%")
        }
    }
}

@Composable
fun HeaderStat(modifier: Modifier = Modifier, label: String, value: String) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 9.sp, color = Color.Gray, maxLines = 1)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black, maxLines = 1)
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), 
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(1f))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
    }
}

@Composable
fun WhiteboardComponent() {
    val paths = remember { mutableStateListOf<Pair<Path, Color>>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            currentPath = Path().apply { moveTo(offset.x, offset.y) }
                        },
                        onDrag = { change, dragAmount ->
                            currentPath?.lineTo(change.position.x, change.position.y)
                            // Force redraw
                            val p = currentPath
                            currentPath = null
                            currentPath = p
                        },
                        onDragEnd = {
                            currentPath?.let { paths.add(it to PurplePrimary) }
                            currentPath = null
                        }
                    )
                }
        ) {
            paths.forEach { (path, color) ->
                drawPath(path, color, style = Stroke(width = 4f))
            }
            currentPath?.let {
                drawPath(it, PurplePrimary, style = Stroke(width = 4f))
            }
        }

        // Whiteboard Toolbar
        Card(
            modifier = Modifier.align(Alignment.CenterEnd).padding(8.dp).width(44.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ToolbarIcon(Icons.Default.Edit, true)
                ToolbarIcon(Icons.Default.Category, false)
                ToolbarIcon(Icons.Default.Title, false)
                ToolbarIcon(Icons.Default.AutoFixNormal, false)
                IconButton(onClick = { paths.clear() }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.Delete, null, tint = Color.Red, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun ToolbarIcon(icon: ImageVector, selected: Boolean) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(if (selected) PurplePrimary else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = if (selected) Color.White else Color.Gray, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun ConsultationControlBar(isFreelancer: Boolean, onEndCall: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(80.dp),
        color = Color.White,
        shadowElevation = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(if (isFreelancer) 1f else 0.8f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ControlIcon(Icons.Default.Mic, "Mute")
                ControlIcon(Icons.Default.Videocam, "Video Off")
                ControlIcon(Icons.AutoMirrored.Filled.ScreenShare, "Share")
                ControlIcon(Icons.AutoMirrored.Filled.Chat, "Chat")
            }

            if (!isFreelancer) {
                Button(
                    onClick = onEndCall,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                ) {
                    Text("Leave", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ControlIcon(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFF1F3F4)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.Black, modifier = Modifier.size(20.dp))
        }
        Text(label, fontSize = 9.sp, color = Color.Gray)
    }
}

private fun borderStroke(color: Color = Color.LightGray.copy(alpha = 0.5f)) = androidx.compose.foundation.BorderStroke(1.dp, color)
