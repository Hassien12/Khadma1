package com.example.khadma.ui.theme.home

import android.content.Context
import android.net.Uri
import android.widget.Toast
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.khadma.R
import com.example.khadma.ui.theme.api.PortfolioRequest
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.ui.theme.api.PortfolioItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.*

// Data Models
data class Education(val id: Int, val degree: String, val university: String, val duration: String)
data class Certificate(val id: Int, val title: String, val issuer: String, val date: String)
data class Experience(val id: Int, val role: String, val company: String, val duration: String, val description: String)
data class PortfolioData(val id: Int, val title: String, val imageUri: Uri? = null, val imageRes: Int? = null)

// Helper function to save image to internal storage
fun saveImageToInternalStorage(context: Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(context.contentResolver.getType(uri)) ?: "jpg"
        val fileName = "portfolio_${UUID.randomUUID()}.$extension"
        val file = File(context.filesDir, fileName)
        val outputStream = FileOutputStream(file)
        inputStream?.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        file
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, userId: String? = null) {
    val context = LocalContext.current
    
    val sessionManager = remember { SessionManager(context) }
    val currentUserId = sessionManager.getUserId() ?: ""
    val targetUserId = if (userId == null || userId == "current_user") currentUserId else userId
    val isOwnProfile = userId == null || userId == "current_user" || userId == currentUserId

    // Loading State
    var isLoading by remember { mutableStateOf(false) }

    // States for Full Profile Info
    var name by remember { mutableStateOf("Loading...") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var professionalTitle by remember { mutableStateOf("") }
    var hourlyRate by remember { mutableStateOf("0") }
    var aboutMe by remember { mutableStateOf("") }
    var profileImageUrl by remember { mutableStateOf<String?>(null) }
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        profileImageUri = uri
    }
    
    // Lists States
    val educationList = remember { mutableStateListOf<Education>() }
    val certificatesList = remember { mutableStateListOf<Certificate>() }
    val experienceList = remember { mutableStateListOf<Experience>() }
    val portfolioList = remember { mutableStateListOf<PortfolioData>() }
    val skills = remember { mutableStateListOf<String>() }

    // Fetch Full Profile Data from API
    LaunchedEffect(targetUserId) {
        if (targetUserId.isEmpty()) return@LaunchedEffect
        isLoading = true
        try {
            val response = RetrofitClient.getClient(context).getFreelancerProfile(targetUserId)
            val data = response.data
            if (response.isSuccess && data != null) {
                name = data.fullName
                // Fetch email from session if it's our own profile, or we might need another API call for other users
                if (isOwnProfile) {
                    val sharedPreferences = context.getSharedPreferences("khadma_prefs", Context.MODE_PRIVATE)
                    email = sharedPreferences.getString("user_email", "") ?: ""
                }
                professionalTitle = data.jobTitle ?: ""
                hourlyRate = data.hourlyRate.toString()
                aboutMe = data.bio ?: ""
                profileImageUrl = data.profilePictureUrl
                
                // Clear and Fill Lists
                educationList.clear()
                
                // Get email and names from session if it's our own profile
                if (isOwnProfile) {
                    email = sessionManager.getEmail() ?: ""
                    firstName = sessionManager.getFirstName() ?: ""
                    lastName = sessionManager.getLastName() ?: ""
                }
                
                data.education?.forEachIndexed { index, it -> 
                    educationList.add(Education(index, it.degree, it.schoolName, "${it.startDate} - ${it.endDate ?: "Present"}"))
                }
                
                portfolioList.clear()
                data.portfolio?.forEachIndexed { index, it -> 
                    portfolioList.add(PortfolioData(index, it.title, imageUri = it.imageUrl?.let { Uri.parse(it) }))
                 }

                skills.clear()
                data.skills?.forEach {
                    when (it) {
                        is String -> skills.add(it)
                        is Map<*, *> -> {
                            val skillName = it["name"] as? String
                            if (skillName != null) skills.add(skillName)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(if (isOwnProfile) "Profile" else "$name's Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                actions = {
                    if (isOwnProfile) {
                        val apiScope = rememberCoroutineScope()
                        IconButton(onClick = { 
                            apiScope.launch {
                                isLoading = true
                                try {
                                    val updateRequest = com.example.khadma.ui.theme.api.UpdateBasicInfoRequest(
                                        jobTitle = professionalTitle,
                                        bio = aboutMe,
                                        hourlyRate = hourlyRate.toDoubleOrNull() ?: 0.0,
                                        experienceYears = 5 // قيمة افتراضية أو يمكن إضافتها لاحقاً
                                    )
                                    val response = RetrofitClient.getClient(context).updateBasicInfo(updateRequest)
                                    if (response.success) {
                                        // Save names and email to session manager
                                        sessionManager.saveUserName(name)
                                        sessionManager.saveFirstAndLastName(firstName, lastName)
                                        sessionManager.saveEmail(email)

                                        Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Failed to update profile", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                } finally {
                                    isLoading = false
                                }
                            }
                        }) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Save, contentDescription = "Save", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        IconButton(onClick = { 
                            val sharedPreferences = context.getSharedPreferences("khadma_prefs", Context.MODE_PRIVATE)
                            sharedPreferences.edit().putBoolean("is_logged_in", false).apply()
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }) {
                            Icon(Icons.Default.Logout, contentDescription = "Logout", tint = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        IconButton(onClick = { navController.navigate("message_detail/$userId") }) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Connect", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            if (!isOwnProfile) {
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate("message_detail/$userId") },
                    icon = { Icon(Icons.AutoMirrored.Filled.Chat, "Connect") },
                    text = { Text("Connect") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Profile Header Card
            EditableProfileHeader(
                name = name,
                onNameChange = { name = it },
                firstName = firstName,
                onFirstNameChange = { firstName = it },
                lastName = lastName,
                onLastNameChange = { lastName = it },
                email = email,
                onEmailChange = { email = it },
                imageUri = profileImageUri,
                imageUrl = profileImageUrl,
                onPickImage = { imageLauncher.launch("image/*") },
                isEditable = isOwnProfile,
                onMessageClick = {
                    navController.navigate("message_detail/$targetUserId/$name")
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            EditableInfoSection(title = "Professional Title", content = professionalTitle, onContentChange = { professionalTitle = it }, isEditable = isOwnProfile)
            Spacer(modifier = Modifier.height(16.dp))
            EditableInfoSection(title = "Hourly Rate ($)", content = hourlyRate, onContentChange = { hourlyRate = it }, isEditable = isOwnProfile)
            Spacer(modifier = Modifier.height(16.dp))
            EditableInfoSection(title = "About", content = aboutMe, onContentChange = { aboutMe = it }, isMultiline = true, isEditable = isOwnProfile)
            Spacer(modifier = Modifier.height(16.dp))
            SkillsSection(isEditable = isOwnProfile)
            Spacer(modifier = Modifier.height(16.dp))
            PortfolioSection(portfolioList, isEditable = isOwnProfile)
            Spacer(modifier = Modifier.height(16.dp))
            EducationSection(educationList, isEditable = isOwnProfile)
            Spacer(modifier = Modifier.height(16.dp))
            CertificatesSection(certificatesList, isEditable = isOwnProfile)
            Spacer(modifier = Modifier.height(16.dp))
            ExperienceSection(experienceList, isEditable = isOwnProfile)
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun EditableProfileHeader(
    name: String, 
    onNameChange: (String) -> Unit, 
    firstName: String,
    onFirstNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    imageUri: Uri?, 
    imageUrl: String?, 
    onPickImage: () -> Unit, 
    isEditable: Boolean, 
    onMessageClick: () -> Unit = {}
) {
    var isEditing by remember { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.clickable(enabled = isEditable) { onPickImage() }) {
                    if (imageUri != null) {
                        AsyncImage(model = imageUri, contentDescription = "Profile Image", modifier = Modifier.size(80.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape), contentScale = ContentScale.Crop)
                    } else if (imageUrl != null) {
                        AsyncImage(model = imageUrl, contentDescription = "Profile Image", modifier = Modifier.size(80.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape), contentScale = ContentScale.Crop)
                    } else {
                        Image(painter = painterResource(id = R.drawable.pro), contentDescription = "Profile Image", modifier = Modifier.size(80.dp).clip(CircleShape).border(1.dp, Color.LightGray, CircleShape), contentScale = ContentScale.Crop)
                    }
                    if (isEditable) {
                        Box(modifier = Modifier.align(Alignment.BottomEnd).size(24.dp).background(MaterialTheme.colorScheme.primary, CircleShape).border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape).padding(4.dp)) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    if (isEditing && isEditable) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = firstName, 
                                onValueChange = onFirstNameChange, 
                                modifier = Modifier.weight(1f), 
                                label = { Text("First Name", fontSize = 10.sp) },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = lastName, 
                                onValueChange = onLastNameChange, 
                                modifier = Modifier.weight(1f), 
                                label = { Text("Last Name", fontSize = 10.sp) },
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = email, 
                            onValueChange = onEmailChange, 
                            modifier = Modifier.fillMaxWidth(), 
                            label = { Text("Email", fontSize = 10.sp) },
                            singleLine = true,
                            trailingIcon = { IconButton(onClick = { isEditing = false }) { Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.Green) } }
                        )
                    } else {
                        val displayName = if (firstName.isNotEmpty()) "$firstName $lastName" else name
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = displayName, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                            if (isEditable) {
                                IconButton(onClick = { isEditing = true }) { Icon(Icons.Default.Edit, contentDescription = "Edit Name", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) }
                            }
                        }
                        if (email.isNotEmpty()) {
                            Text(text = email, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        } else {
                            Text(text = "Recently Joined", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        }
                        Text(text = "Member since March 2021", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }
            }
            if (!isEditable) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onMessageClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Message", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EditableInfoSection(title: String, content: String, onContentChange: (String) -> Unit, isMultiline: Boolean = false, isEditable: Boolean) {
    var isEditing by remember { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    IconButton(onClick = { isEditing = !isEditing }) { Icon(if (isEditing) Icons.Default.Check else Icons.Default.Edit, contentDescription = null, tint = if (isEditing) Color.Green else MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (isEditing && isEditable) {
                OutlinedTextField(value = content, onValueChange = onContentChange, modifier = Modifier.fillMaxWidth(), minLines = if (isMultiline) 3 else 1, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant))
            } else {
                Text(text = content, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, lineHeight = 22.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsSection(isEditable: Boolean) {
    val skills = remember { mutableStateListOf("UI/UX Design", "Figma", "Android", "React") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newSkill by remember { mutableStateOf("") }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Skills", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    IconButton(onClick = { showAddDialog = true }) { Icon(Icons.Default.Add, contentDescription = "Add Skill", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                skills.forEach { skill -> 
                    AssistChip(
                        onClick = { if (isEditable) skills.remove(skill) }, 
                        label = { Text(skill, fontSize = 12.sp) }, 
                        trailingIcon = { if (isEditable) Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    ) 
                }
            }
        }
    }
    if (showAddDialog && isEditable) {
        AlertDialog(onDismissRequest = { showAddDialog = false }, title = { Text("Add Skill") }, text = { OutlinedTextField(value = newSkill, onValueChange = { newSkill = it }, label = { Text("Skill name") }, singleLine = true) }, confirmButton = { Button(onClick = { if (newSkill.isNotBlank()) { skills.add(newSkill); newSkill = ""; showAddDialog = false } }) { Text("Add") } }, dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PortfolioSection(list: MutableList<PortfolioData>, isEditable: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var title by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<PortfolioData?>(null) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            showDialog = true
        }
    }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Portfolio", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    IconButton(onClick = { 
                        editingItem = null
                        title = ""
                        selectedImageUri = null
                        pickerLauncher.launch("image/*") 
                    }) { 
                        Icon(Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.primary) 
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            // استخدام FlowRow لعرض العناصر كـ Grid (2 في كل صف)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                maxItemsInEachRow = 2
            ) {
                list.forEach { item ->
                    PortfolioItem(
                        item = item, 
                        isEditable = isEditable,
                        onEdit = { 
                            editingItem = item
                            title = item.title
                            selectedImageUri = item.imageUri
                            showDialog = true
                        },
                        onDelete = {
                            isUploading = true
                            scope.launch {
                                try {
                                    val response = RetrofitClient.getClient(context).deletePortfolioItem(item.id)
                                    if (response.isSuccess) {
                                        list.remove(item)
                                        Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                } finally {
                                    isUploading = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                // لإكمال الشكل إذا كان العدد فردياً
                if (list.size % 2 != 0) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    if (showDialog && isEditable) {
        AlertDialog(
            onDismissRequest = { 
                if (!isUploading) {
                    showDialog = false
                    editingItem = null
                }
            },
            title = { Text(if (editingItem == null) "Add Portfolio Item" else "Edit Portfolio Item") },
            text = {
                Column {
                    Box(modifier = Modifier.fillMaxWidth().height(120.dp).clickable { pickerLauncher.launch("image/*") }) {
                        AsyncImage(
                            model = selectedImageUri ?: R.drawable.img,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Box(modifier = Modifier.align(Alignment.Center).background(Color.Black.copy(alpha = 0.4f), CircleShape).padding(8.dp)) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Project Title") }, modifier = Modifier.fillMaxWidth(), enabled = !isUploading)
                    if (isUploading) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && !isUploading,
                    onClick = {
                        isUploading = true
                        scope.launch {
                            try {
                                var finalImageUrl = editingItem?.imageUri?.toString() ?: ""
                                
                                // إذا تم اختيار صورة جديدة، نرفعها أولاً
                                if (selectedImageUri != null && selectedImageUri != editingItem?.imageUri) {
                                    val file = withContext(Dispatchers.IO) { saveImageToInternalStorage(context, selectedImageUri!!) }
                                    if (file != null) {
                                        val requestFile = file.asRequestBody(context.contentResolver.getType(selectedImageUri!!)?.toMediaTypeOrNull())
                                        val body = MultipartBody.Part.createFormData("image", file.name, requestFile)
                                        val uploadRes = RetrofitClient.getClient(context).uploadImage(body)
                                        if (uploadRes.isSuccess) finalImageUrl = uploadRes.data?.imageUrl ?: ""
                                    }
                                }
                                
                                val request = PortfolioRequest(
                                    title = title,
                                    description = "Updated Project",
                                    imageUrl = finalImageUrl,
                                    projectUrl = "",
                                    completionDate = "2024-01-01T00:00:00",
                                    schoolName = "N/A",
                                    degree = "N/A",
                                    fieldOfStudy = "N/A",
                                    company = "N/A",
                                    startDate = "2024-01-01T00:00:00"
                                )

                                val response = if (editingItem == null) {
                                    RetrofitClient.getClient(context).addPortfolioItem(request)
                                } else {
                                    RetrofitClient.getClient(context).updatePortfolioItem(editingItem!!.id, request)
                                }

                                if (response.isSuccess) {
                                    if (editingItem == null) {
                                        list.add(PortfolioData(UUID.randomUUID().hashCode(), title, imageUri = Uri.parse(finalImageUrl)))
                                    } else {
                                        val index = list.indexOfFirst { it.id == editingItem!!.id }
                                        if (index != -1) list[index] = PortfolioData(editingItem!!.id, title, imageUri = Uri.parse(finalImageUrl))
                                    }
                                    Toast.makeText(context, "Saved successfully!", Toast.LENGTH_SHORT).show()
                                    showDialog = false
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            } finally {
                                isUploading = false
                                editingItem = null
                            }
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(enabled = !isUploading, onClick = { showDialog = false; editingItem = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun PortfolioItem(item: PortfolioData, isEditable: Boolean, onEdit: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Box {
            if (item.imageRes != null) {
                Image(
                    painter = painterResource(id = item.imageRes),
                    contentDescription = null,
                    modifier = Modifier.height(100.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(enabled = isEditable) { onEdit() },
                    contentScale = ContentScale.Crop
                )
            } else {
                AsyncImage(
                    model = item.imageUri,
                    contentDescription = null,
                    modifier = Modifier.height(100.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(enabled = isEditable) { onEdit() },
                    contentScale = ContentScale.Crop,
                    error = painterResource(R.drawable.img)
                )
            }
            if (isEditable) {
                Row(modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(24.dp).background(Color.White.copy(alpha = 0.7f), CircleShape)) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp).background(Color.White.copy(alpha = 0.7f), CircleShape)) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = item.title, fontSize = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun EducationSection(list: MutableList<Education>, isEditable: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<Education?>(null) }
    var isOperating by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Education", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    IconButton(onClick = { editingItem = null; showDialog = true }) { Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                }
            }
            if (isOperating) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Spacer(modifier = Modifier.height(8.dp))
            list.forEach { item ->
                EducationItem(
                    item = item, 
                    isEditable = isEditable, 
                    onEdit = { editingItem = it; showDialog = true }, 
                    onDelete = { 
                        isOperating = true
                        scope.launch {
                            try {
                                val response = RetrofitClient.getClient(context).deleteEducation(it.id)
                                if (response.success) {
                                    list.remove(it)
                                    Toast.makeText(context, "Education deleted", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            } finally {
                                isOperating = false
                            }
                        }
                    }
                )
            }
        }
    }

    if (showDialog && isEditable) {
        EducationDialog(
            item = editingItem,
            onDismiss = { showDialog = false },
            onConfirm = { degree, university, duration ->
                isOperating = true
                scope.launch {
                    try {
                        val dates = duration.split("-")
                        val start = if (dates.isNotEmpty()) dates[0].trim() else "2020"
                        val end = if (dates.size > 1) dates[1].trim() else null
                        
                        val request = com.example.khadma.ui.theme.api.AddEducationRequest(
                            schoolName = university,
                            degree = degree,
                            fieldOfStudy = "General",
                            description = "",
                            startDate = "${start}-01-01T00:00:00",
                            endDate = if (end != null) "${end}-01-01T00:00:00" else null
                        )
                        
                        val response = RetrofitClient.getClient(context).addEducation(request)
                        if (response.success) {
                            // إعادة جلب البيانات أو التحديث يدوياً (هنا سنحدث يدوياً للسرعة)
                            if (editingItem != null) {
                                val index = list.indexOfFirst { it.id == editingItem!!.id }
                                if (index != -1) list[index] = Education(editingItem!!.id, degree, university, duration)
                            } else {
                                // ملاحظة: الـ ID الحقيقي سيأتي من السيرفر عند إعادة التحميل، هنا نضع مؤقت
                                list.add(Education(Random().nextInt(), degree, university, duration))
                            }
                            Toast.makeText(context, "Education saved successfully", Toast.LENGTH_SHORT).show()
                            showDialog = false
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error saving: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    } finally {
                        isOperating = false
                    }
                }
            }
        )
    }
}

@Composable
fun EducationItem(item: Education, isEditable: Boolean, onEdit: (Education) -> Unit, onDelete: (Education) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.degree, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = item.university, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = item.duration, fontSize = 12.sp, color = Color.Gray)
        }
        if (isEditable) {
            Row {
                IconButton(onClick = { onEdit(item) }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = { onDelete(item) }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp)) }
            }
        }
    }
}

@Composable
fun EducationDialog(item: Education?, onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var degree by remember { mutableStateOf(item?.degree ?: "") }
    var university by remember { mutableStateOf(item?.university ?: "") }
    var duration by remember { mutableStateOf(item?.duration ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Add Education" else "Edit Education") },
        text = {
            Column {
                OutlinedTextField(value = degree, onValueChange = { degree = it }, label = { Text("Degree") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = university, onValueChange = { university = it }, label = { Text("University") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration (e.g. 2016-2020)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onConfirm(degree, university, duration) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun CertificatesSection(list: MutableList<Certificate>, isEditable: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<Certificate?>(null) }
    var isOperating by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Certificates", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    IconButton(onClick = { editingItem = null; showDialog = true }) { Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                }
            }
            if (isOperating) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            list.forEachIndexed { index, item ->
                CertificateItem(item, isEditable = isEditable, onEdit = { editingItem = it; showDialog = true }, onDelete = { list.remove(item) })
                if (index < list.size - 1) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }

    if (showDialog && isEditable) {
        CertificateDialog(
            item = editingItem,
            onDismiss = { showDialog = false },
            onConfirm = { title, issuer, date ->
                isOperating = true
                scope.launch {
                    try {
                        val response = RetrofitClient.getClient(context).addCertificate(
                            com.example.khadma.ui.theme.api.AddCertificateRequest(title, issuer, "Course", 2023)
                        )
                        if (response.isSuccess) {
                            list.add(Certificate(Random().nextInt(), title, issuer, date))
                            showDialog = false
                            Toast.makeText(context, "Certificate added successfully", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    } finally {
                        isOperating = false
                    }
                }
            }
        )
    }
}

@Composable
fun CertificateItem(item: Certificate, isEditable: Boolean, onEdit: (Certificate) -> Unit, onDelete: (Certificate) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = item.issuer, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = item.date, fontSize = 12.sp, color = Color.Gray)
        }
        if (isEditable) {
            Row {
                IconButton(onClick = { onEdit(item) }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = { onDelete(item) }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp)) }
            }
        }
    }
}

@Composable
fun CertificateDialog(item: Certificate?, onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf(item?.title ?: "") }
    var issuer by remember { mutableStateOf(item?.issuer ?: "") }
    var date by remember { mutableStateOf(item?.date ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Add Certificate" else "Edit Certificate") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Certificate Title") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = issuer, onValueChange = { issuer = it }, label = { Text("Issuer (e.g. Google)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (e.g. Jan 2021)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onConfirm(title, issuer, date) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ExperienceSection(list: MutableList<Experience>, isEditable: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<Experience?>(null) }
    var isOperating by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Experience", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    IconButton(onClick = { editingItem = null; showDialog = true }) { Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                }
            }
            if (isOperating) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            list.forEachIndexed { index, item ->
                ExperienceItem(item, isLast = index == list.size - 1, isEditable = isEditable, onEdit = { editingItem = it; showDialog = true }, onDelete = { list.remove(item) })
                if (index < list.size - 1) Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showDialog && isEditable) {
        ExperienceDialog(
            item = editingItem,
            onDismiss = { showDialog = false },
            onConfirm = { role, company, duration, desc ->
                isOperating = true
                scope.launch {
                    try {
                        val response = RetrofitClient.getClient(context).addExperience(
                            com.example.khadma.ui.theme.api.AddExperienceRequest(role, company, "2022-01-01T00:00:00", null, desc)
                        )
                        if (response.success) {
                            list.add(Experience(Random().nextInt(), role, company, duration, desc))
                            showDialog = false
                            Toast.makeText(context, "Experience added successfully", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    } finally {
                        isOperating = false
                    }
                }
            }
        )
    }
}

@Composable
fun ExperienceItem(item: Experience, isLast: Boolean, isEditable: Boolean, onEdit: (Experience) -> Unit, onDelete: (Experience) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(12.dp).background(if (!isLast) MaterialTheme.colorScheme.primary else Color.LightGray, CircleShape))
            if (!isLast) Box(modifier = Modifier.width(1.dp).height(140.dp).background(Color.LightGray))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = item.role, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    Row {
                        IconButton(onClick = { onEdit(item) }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = { onDelete(item) }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp)) }
                    }
                }
            }
            Text(text = item.company, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
            Text(text = item.duration, fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = item.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp)
        }
    }
}

@Composable
fun ExperienceDialog(item: Experience?, onDismiss: () -> Unit, onConfirm: (String, String, String, String) -> Unit) {
    var role by remember { mutableStateOf(item?.role ?: "") }
    var company by remember { mutableStateOf(item?.company ?: "") }
    var duration by remember { mutableStateOf(item?.duration ?: "") }
    var desc by remember { mutableStateOf(item?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Add Experience" else "Edit Experience") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            }
        },
        confirmButton = { Button(onClick = { onConfirm(role, company, duration, desc) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
