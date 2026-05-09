package com.example.khadma.ui.theme.home

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.khadma.R
import com.example.khadma.ui.theme.api.CreateJobRequest
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SessionManager
import java.util.*
import kotlinx.coroutines.launch
import com.example.khadma.ui.theme.theme.PurplePrimary
import com.example.khadma.ui.theme.theme.OrangeAccent

@Composable
fun LabelWithAsterisk(label: String) {
    Row {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text(" *", color = Color.Red, fontSize = 14.sp)
    }
}

@Composable
fun ExperienceCard(title: String, subtitle: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) PurplePrimary else MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if(title == "Expert") Icons.Default.EmojiEvents else if(title == "Intermediate") Icons.Default.Timeline else Icons.Default.Eco,
                contentDescription = null,
                tint = if (isSelected) PurplePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (isSelected) PurplePrimary else MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun JobPreviewCard(title: String, desc: String, category: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(if (category == "Select a category") "General" else category, color = PurplePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(title.ifEmpty { "Job Title" }, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface)
            Text(desc, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostJobScreen(navController: NavController) {
    var jobTitle by remember { mutableStateOf("") }
    var jobDescription by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Select a category") }
    var isCategoryMenuExpanded by remember { mutableStateOf(false) }
    var categoriesList by remember { mutableStateOf<List<com.example.khadma.ui.theme.api.ServiceItemResponse>>(emptyList()) }
    var isCategoriesLoading by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isCategoriesLoading = true
        try {
            val apiService = RetrofitClient.getClient(context)
            
            // 1. محاولة أولى من مسار api/Jobs
            val response = apiService.getJobs()
            val servicesFromApi = response.services
            if (!servicesFromApi.isNullOrEmpty()) {
                categoriesList = servicesFromApi
                android.util.Log.d("PostJobDebug", "Loaded from Jobs: ${categoriesList.size}")
            } else {
                // 2. محاولة ثانية من api/Home (لجلب الأسماء فقط)
                val homeResponse = apiService.getHomeData()
                val fromHome = if (homeResponse.isSuccess) homeResponse.data?.servicesCategories else null
                if (!fromHome.isNullOrEmpty()) {
                    categoriesList = fromHome.mapIndexed { i, name ->
                        com.example.khadma.ui.theme.api.ServiceItemResponse(i + 1, name)
                    }
                    android.util.Log.d("PostJobDebug", "Loaded from Home: ${categoriesList.size}")
                }
            }
            
            if (categoriesList.isEmpty()) {
                Toast.makeText(context, "Server returned empty categories. Please check DB.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) { 
            android.util.Log.e("PostJobDebug", "Error: ${e.message}")
            Toast.makeText(context, "Connection Error: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            isCategoriesLoading = false
        }
    }

    var budgetFrom by remember { mutableStateOf("") }
    var budgetTo by remember { mutableStateOf("") }
    var selectedExperience by remember { mutableStateOf("Intermediate") }
    var day by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    val skillsList = remember { mutableStateListOf("Kotlin", "Android", "Jetpack Compose") }
    
    val sessionManager = remember { SessionManager(context) }
    val userId = sessionManager.getUserId() ?: ""
    
    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.chat),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(sessionManager.getUserName() ?: "User", fontWeight = FontWeight.Bold, color = PurplePrimary)
                    }
                    Row {
                        Icon(Icons.Outlined.Notifications, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(Icons.Default.Menu, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Text("Back to Dashboard", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Text("Post a New Job", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    LabelWithAsterisk("Category")
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { isCategoryMenuExpanded = true },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if(selectedCategory == "Select a category") Color.Transparent else PurplePrimary.copy(alpha = 0.5f))
                        ) {
                            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                if (isCategoriesLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(selectedCategory, color = if(selectedCategory == "Select a category") MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                                    Icon(Icons.Default.KeyboardArrowDown, null, tint = PurplePrimary)
                                }
                            }
                        }
                        DropdownMenu(
                            expanded = isCategoryMenuExpanded,
                            onDismissRequest = { isCategoryMenuExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f).background(MaterialTheme.colorScheme.surface)
                        ) {
                            categoriesList.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name, color = MaterialTheme.colorScheme.onSurface) },
                                    onClick = {
                                        selectedCategory = category.name
                                        isCategoryMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    LabelWithAsterisk("Job Title")
                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = { jobTitle = it },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        placeholder = { Text("e.g. Logo Designer") },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant, focusedBorderColor = PurplePrimary)
                    )

                    LabelWithAsterisk("Job Description")
                    OutlinedTextField(
                        value = jobDescription,
                        onValueChange = { jobDescription = it },
                        modifier = Modifier.fillMaxWidth().height(150.dp).padding(vertical = 8.dp),
                        placeholder = { Text("Min 20 characters...") },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant, focusedBorderColor = PurplePrimary)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LabelWithAsterisk("Budget ($)")
                    Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = budgetFrom, onValueChange = { budgetFrom = it }, modifier = Modifier.weight(1f), placeholder = { Text("Min") }, shape = RoundedCornerShape(20.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = budgetTo, onValueChange = { budgetTo = it }, modifier = Modifier.weight(1f), placeholder = { Text("Max") }, shape = RoundedCornerShape(20.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    LabelWithAsterisk("Experience")
                    Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExperienceCard("Beginner", "Entry", selectedExperience == "Beginner", Modifier.weight(1f)) { selectedExperience = "Beginner" }
                        ExperienceCard("Intermediate", "2-5y", selectedExperience == "Intermediate", Modifier.weight(1f)) { selectedExperience = "Intermediate" }
                        ExperienceCard("Expert", "5y+", selectedExperience == "Expert", Modifier.weight(1f)) { selectedExperience = "Expert" }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    LabelWithAsterisk("Deadline (DD / MM / YYYY)")
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = day,
                            onValueChange = { if (it.length <= 2) day = it },
                            modifier = Modifier.width(65.dp),
                            placeholder = { Text("DD") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant, focusedBorderColor = PurplePrimary),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Text("/", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = month,
                            onValueChange = { if (it.length <= 2) month = it },
                            modifier = Modifier.width(65.dp),
                            placeholder = { Text("MM") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant, focusedBorderColor = PurplePrimary),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Text("/", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = year,
                            onValueChange = { if (it.length <= 4) year = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("YYYY") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant, focusedBorderColor = PurplePrimary),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Icon(Icons.Default.CalendarMonth, null, tint = PurplePrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val minB = budgetFrom.toDoubleOrNull() ?: 0.0
                    val maxB = budgetTo.toDoubleOrNull() ?: 0.0
                    // التحقق من التاريخ قبل الإرسال
                    val calendar = Calendar.getInstance()
                    val currentYear = calendar.get(Calendar.YEAR)
                    val currentMonth = calendar.get(Calendar.MONTH) + 1
                    val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
                    
                    val selectedD = day.toIntOrNull() ?: 0
                    val selectedM = month.toIntOrNull() ?: 0
                    val selectedY = year.toIntOrNull() ?: 0
                    
                    val isDateInFuture = when {
                        selectedY > currentYear -> true
                        selectedY == currentYear && selectedM > currentMonth -> true
                        selectedY == currentYear && selectedM == currentMonth && selectedD > currentDay -> true
                        else -> false
                    }

                    if (jobTitle.isNotEmpty() && jobDescription.length >= 20 && selectedCategory != "Select a category" && maxB >= minB) {
                        if (!isDateInFuture) {
                            Toast.makeText(context, "Deadline must be in the future!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isLoading = true
                        scope.launch {
                            try {
                                val catObj = categoriesList.find { it.name == selectedCategory }
                                val request = CreateJobRequest(
                                    userId = userId,
                                    customerId = userId,
                                    categoryId = catObj?.id ?: 1,
                                    title = jobTitle.trim(),
                                    categoryName = selectedCategory,
                                    description = jobDescription.trim(),
                                    skills = skillsList.toList(),
                                    budgetMin = minB,
                                    budgetMax = maxB,
                                    timeCommitment = 1, // FullTime
                                    experienceLevel = if(selectedExperience == "Expert") 2 else if(selectedExperience == "Intermediate") 1 else 0,
                                    status = "Open", 
                                    projectLength = "Medium",
                                    media = emptyList(),
                                    deadline = "$year-${month.padStart(2, '0')}-${day.padStart(2, '0')}T00:00:00"
                                )
                                
                                android.util.Log.d("PostJobDebug", "Sending Request: $request")
                                val response = RetrofitClient.getClient(context).createJob(request)
                                android.util.Log.d("PostJobDebug", "Server Response: success=${response.success}, message=${response.message}")
                                
                                if (response.success) {
                                    Toast.makeText(context, "Posted Successfully!", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                } else {
                                    Toast.makeText(context, "Error from Server: ${response.message}", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                            } finally { isLoading = false }
                        }
                    } else {
                        Toast.makeText(context, "Check all fields", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                shape = RoundedCornerShape(24.dp),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("Post Job", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))
            JobPreviewCard(jobTitle, jobDescription, selectedCategory)
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
