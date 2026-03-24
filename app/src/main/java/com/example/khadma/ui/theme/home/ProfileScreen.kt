package com.example.khadma.ui.theme.home

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import java.io.File
import java.io.FileOutputStream
import java.util.*

// Data Models
data class Education(val id: Int, val degree: String, val university: String, val duration: String)
data class Certificate(val id: Int, val title: String, val issuer: String, val date: String)
data class Experience(val id: Int, val role: String, val company: String, val duration: String, val description: String)
data class PortfolioData(val id: Int, val title: String, val imageUri: Uri? = null, val imageRes: Int? = null)

// Helper function to save image to internal storage
fun saveImageToInternalStorage(context: Context, uri: Uri): Uri? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val fileName = "portfolio_${UUID.randomUUID()}.jpg"
        val file = File(context.filesDir, fileName)
        val outputStream = FileOutputStream(file)
        inputStream?.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        Uri.fromFile(file)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, userId: String? = null) {
    val context = LocalContext.current
    
    val isOwnProfile = userId == null || userId == "current_user"
    
    // Editable States for Basic Info
    var name by remember { mutableStateOf(if (isOwnProfile) "Hessian Mostafa" else if (userId == "1") "Michael Chen" else "Sarah Johnson") }
    var professionalTitle by remember { mutableStateOf(if (isOwnProfile) "Senior UI/UX Designer & Front-end Developer" else if (userId == "1") "Full-stack Developer" else "Senior Web Developer") }
    var hourlyRate by remember { mutableStateOf(if (isOwnProfile) "85" else if (userId == "1") "95" else "90") }
    var aboutMe by remember { mutableStateOf(if (isOwnProfile) "Experienced UI/UX designer with 5+ years in creating user-centered digital solutions." else "Expert developer with extensive experience in building scalable web applications.") }
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    
    // Loading State
    var isLoading by remember { mutableStateOf(false) }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        profileImageUri = uri
    }

    // Lists States
    val educationList = remember { mutableStateListOf(
        Education(1, "Bachelor of Design", "Stanford University", "2016 - 2020")
    ) }
    val certificatesList = remember { mutableStateListOf(
        Certificate(1, "UX Design Professional Certificate", "Google", "January 2021"),
        Certificate(2, "Advanced Figma Certification", "Figma Academy", "March 2022")
    ) }
    val experienceList = remember { mutableStateListOf(
        Experience(1, "Senior UX Designer", "TechCorp Inc.", "2022 - Present", "Led design initiatives for mobile and web applications, collaborating with cross-functional teams to deliver user-centered solutions."),
        Experience(2, "UX Designer", "Digital Agency", "2020 - 2022", "Designed digital experiences for various clients across different industries, focusing on user research and interface design.")
    ) }
    val portfolioList = remember { mutableStateListOf(
        PortfolioData(1, "Mobile App", imageRes = R.drawable.imgs),
        PortfolioData(2, "Website", imageRes = R.drawable.img)
    ) }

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
                        IconButton(onClick = { 
                            Toast.makeText(context, "Changes saved successfully", Toast.LENGTH_SHORT).show()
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
                imageUri = profileImageUri,
                onPickImage = { imageLauncher.launch("image/*") },
                isEditable = isOwnProfile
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
fun EditableProfileHeader(name: String, onNameChange: (String) -> Unit, imageUri: Uri?, onPickImage: () -> Unit, isEditable: Boolean) {
    var isEditing by remember { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.clickable(enabled = isEditable) { onPickImage() }) {
                    if (imageUri != null) {
                        AsyncImage(model = imageUri, contentDescription = "Profile Image", modifier = Modifier.size(80.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape), contentScale = ContentScale.Crop)
                    } else {
                        Image(painter = painterResource(id = R.drawable.image), contentDescription = "Profile Image", modifier = Modifier.size(80.dp).clip(CircleShape).border(1.dp, Color.LightGray, CircleShape), contentScale = ContentScale.Crop)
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
                        OutlinedTextField(value = name, onValueChange = onNameChange, modifier = Modifier.fillMaxWidth(), singleLine = true, trailingIcon = { IconButton(onClick = { isEditing = false }) { Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.Green) } })
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                            if (isEditable) {
                                IconButton(onClick = { isEditing = true }) { Icon(Icons.Default.Edit, contentDescription = "Edit Name", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) }
                            }
                        }
                        Text(text = "Member since March 2021", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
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

@Composable
fun PortfolioSection(list: MutableList<PortfolioData>, isEditable: Boolean) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var title by remember { mutableStateOf("") }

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
                    TextButton(onClick = { pickerLauncher.launch("image/*") }) { Text("Add New", color = MaterialTheme.colorScheme.primary) }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                list.forEach { item ->
                    PortfolioItem(item = item, modifier = Modifier.width(150.dp))
                }
            }
        }
    }

    if (showDialog && isEditable) {
        AlertDialog(
            onDismissRequest = { 
                showDialog = false
                selectedImageUri = null
                title = ""
            },
            title = { Text("Add Portfolio Item") },
            text = {
                Column {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = null,
                        modifier = Modifier.height(100.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Project Title") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && selectedImageUri != null) {
                        // Save image to internal storage to make it permanent
                        val savedUri = saveImageToInternalStorage(context, selectedImageUri!!)
                        if (savedUri != null) {
                            list.add(PortfolioData((list.maxOfOrNull { it.id } ?: 0) + 1, title, imageUri = savedUri))
                            Toast.makeText(context, "Image saved!", Toast.LENGTH_SHORT).show()
                        } else {
                            // Fallback if saving fails
                            list.add(PortfolioData((list.maxOfOrNull { it.id } ?: 0) + 1, title, imageUri = selectedImageUri))
                        }
                        title = ""
                        selectedImageUri = null
                        showDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showDialog = false
                    selectedImageUri = null
                    title = ""
                }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun PortfolioItem(item: PortfolioData, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        if (item.imageRes != null) {
            Image(
                painter = painterResource(id = item.imageRes),
                contentDescription = null,
                modifier = Modifier.height(100.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        } else if (item.imageUri != null) {
            AsyncImage(
                model = item.imageUri,
                contentDescription = null,
                modifier = Modifier.height(100.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = item.title, fontSize = 13.sp, fontWeight = FontWeight.Normal, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun EducationSection(list: MutableList<Education>, isEditable: Boolean) {
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<Education?>(null) }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Education", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    IconButton(onClick = { editingItem = null; showDialog = true }) { Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            list.forEach { item ->
                EducationItem(item, isEditable = isEditable, onEdit = { editingItem = it; showDialog = true }, onDelete = { list.remove(it) })
            }
        }
    }

    if (showDialog && isEditable) {
        EducationDialog(
            item = editingItem,
            onDismiss = { showDialog = false },
            onConfirm = { degree, university, duration ->
                if (editingItem != null) {
                    val index = list.indexOfFirst { it.id == editingItem!!.id }
                    if (index != -1) list[index] = Education(editingItem!!.id, degree, university, duration)
                } else {
                    list.add(Education((list.maxOfOrNull { it.id } ?: 0) + 1, degree, university, duration))
                }
                showDialog = false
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
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<Certificate?>(null) }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Certificates", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    IconButton(onClick = { editingItem = null; showDialog = true }) { Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                }
            }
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
                if (editingItem != null) {
                    val index = list.indexOfFirst { it.id == editingItem!!.id }
                    if (index != -1) list[index] = Certificate(editingItem!!.id, title, issuer, date)
                } else {
                    list.add(Certificate((list.maxOfOrNull { it.id } ?: 0) + 1, title, issuer, date))
                }
                showDialog = false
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
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<Experience?>(null) }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Experience", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isEditable) {
                    IconButton(onClick = { editingItem = null; showDialog = true }) { Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                }
            }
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
                if (editingItem != null) {
                    val index = list.indexOfFirst { it.id == editingItem!!.id }
                    if (index != -1) list[index] = Experience(editingItem!!.id, role, company, duration, desc)
                } else {
                    list.add(Experience((list.maxOfOrNull { it.id } ?: 0) + 1, role, company, duration, desc))
                }
                showDialog = false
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
