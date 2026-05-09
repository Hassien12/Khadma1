package com.example.khadma.ui.theme.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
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
import com.example.khadma.ui.theme.api.FreelancerProfileResponse
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.ui.theme.theme.PurplePrimary
import com.example.khadma.ui.viewmodel.ProfileViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.khadma.util.ValidationUtil
import com.example.khadma.util.network.ErrorHandler
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController? = null, 
    userId: String? = null,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    val sessionManager = remember { SessionManager(context) }
    var isUploadingImage by remember { mutableStateOf(false) }
    
    val profileData = uiState.profileData
    val isLoading = uiState.isLoading || isUploadingImage
    val isOwner = uiState.isOwner
    val targetUserId = userId ?: sessionManager.getUserId() ?: ""

    var showAddEducation by remember { mutableStateOf(false) }
    var showAddPortfolio by remember { mutableStateOf(false) }
    var showAddExperience by remember { mutableStateOf(false) }
    var showAddCertificate by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showEditSkills by remember { mutableStateOf(false) }

    var editingPortfolioItem by remember { mutableStateOf<com.example.khadma.ui.theme.api.PortfolioItem?>(null) }

    fun refreshProfile() {
        viewModel.refreshProfile()
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                try {
                    isUploadingImage = true
                    val file = getFileFromUri(context, it)
                    if (file != null) {
                        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                        val body = MultipartBody.Part.createFormData("image", file.name, requestFile)
                        val response = RetrofitClient.getClient(context).uploadImage(body)
                        if (response.isSuccess) {
                            Toast.makeText(context, "Profile picture updated", Toast.LENGTH_SHORT).show()
                            refreshProfile()
                        } else {
                            Toast.makeText(context, "Upload failed", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    val errorMsg = ErrorHandler.parseError(e)
                    Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                } finally {
                    isUploadingImage = false
                }
            }
        }
    }

    LaunchedEffect(targetUserId) {
        viewModel.initProfile(userId)
    }

    val displayData = profileData

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                    }
                },
                actions = {
                    if (isOwner) {
                        IconButton(onClick = { 
                            sessionManager.logout()
                            navController?.navigate("login") { popUpTo(0) { inclusive = true } }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = Color.Red)
                        }
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        if (isLoading && displayData == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PurplePrimary)
            }
        } else if (displayData == null) {
            // استخدام remember لمنع إعادة إنشاء البيانات مع كل حركة في الشاشة (يقلل الـ Davey logs)
            val placeholderData = remember(targetUserId) {
                FreelancerProfileResponse(
                    userId = targetUserId,
                    fullName = sessionManager.getUserName() ?: "User Name",
                    jobTitle = "Professional Member",
                    location = "Not Specified",
                    memberSince = "Recently Joined",
                    rating = 0.0,
                    experienceYears = 0,
                    workingHours = "Full Time",
                    bio = "I am a professional looking for great opportunities.",
                    hourlyRate = 15.0,
                    skills = listOf("Communication", "Professionalism"),
                    portfolio = emptyList(),
                    education = emptyList(),
                    certificates = emptyList(),
                    experience = emptyList(),
                    profilePictureUrl = null,
                    coverPictureUrl = null
                )
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileHeaderCard(placeholderData, isOwner, 
                    onEditClick = { showEditProfile = true },
                    onImageClick = { if (isOwner) imagePickerLauncher.launch("image/*") }
                )
                
                if (isOwner) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text("Please complete your profile information.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                ProfileInfoSection(title = "Professional Title", content = "Not set", isOwner) { showEditProfile = true }
                Spacer(modifier = Modifier.height(16.dp))
                ProfileInfoSection(title = "About", content = "Not provided yet", isOwner) { showEditProfile = true }
                Spacer(modifier = Modifier.height(16.dp))
                SkillsSection(placeholderData.skills ?: emptyList(), isOwner) { showEditSkills = true }
                
                // إضافة الأقسام المفقودة في حالة الـ Placeholder ليتمكن المستخدم من الإضافة
                Spacer(modifier = Modifier.height(16.dp))
                PortfolioSection(
                    portfolio = emptyList(),
                    isOwner = isOwner,
                    onAddClick = { 
                        editingPortfolioItem = null
                        showAddPortfolio = true 
                    },
                    onEditClick = { },
                    onDeleteClick = { }
                )
                Spacer(modifier = Modifier.height(16.dp))
                EducationSection(emptyList(), isOwner) { showAddEducation = true }
                Spacer(modifier = Modifier.height(16.dp))
                CertificatesSection(emptyList(), isOwner) { showAddCertificate = true }
                Spacer(modifier = Modifier.height(16.dp))
                ExperienceSection(emptyList(), 0, isOwner) { showAddExperience = true }
                Spacer(modifier = Modifier.height(40.dp))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileHeaderCard(displayData, isOwner, 
                    onEditClick = { showEditProfile = true },
                    onImageClick = { if (isOwner) imagePickerLauncher.launch("image/*") }
                )
                Spacer(modifier = Modifier.height(16.dp))
                ProfileInfoSection(title = "Professional Title", content = displayData.jobTitle ?: "No Title Set", isOwner) { showEditProfile = true }
                Spacer(modifier = Modifier.height(16.dp))
                ProfileInfoSection(title = "Hourly Rate", content = "$${displayData.hourlyRate} /hour", isOwner) { showEditProfile = true }
                Spacer(modifier = Modifier.height(16.dp))
                ProfileInfoSection(title = "About", content = displayData.bio ?: "No bio available.", isOwner) { showEditProfile = true }
                Spacer(modifier = Modifier.height(16.dp))
                SkillsSection(displayData.skills ?: emptyList(), isOwner) { showEditSkills = true }
                Spacer(modifier = Modifier.height(16.dp))
                PortfolioSection(
                    portfolio = displayData.portfolio ?: emptyList(),
                    isOwner = isOwner,
                    onAddClick = { 
                        editingPortfolioItem = null
                        showAddPortfolio = true 
                    },
                    onEditClick = { item ->
                        editingPortfolioItem = item
                        showAddPortfolio = true
                    },
                    onDeleteClick = { itemId ->
                        viewModel.deletePortfolioItem(itemId)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                EducationSection(displayData.education ?: emptyList(), isOwner) { showAddEducation = true }
                Spacer(modifier = Modifier.height(16.dp))
                CertificatesSection(displayData.certificates ?: emptyList(), isOwner) { showAddCertificate = true }
                Spacer(modifier = Modifier.height(16.dp))
                ExperienceSection(displayData.experience ?: emptyList(), displayData.experienceYears, isOwner) { showAddExperience = true }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    if (showAddEducation) {
        AddEducationDialog(
            onDismiss = { showAddEducation = false },
            onSuccess = { 
                showAddEducation = false
                refreshProfile()
            }
        )
    }

    if (showAddExperience) {
        AddExperienceDialog(
            onDismiss = { showAddExperience = false },
            onSuccess = {
                showAddExperience = false
                refreshProfile()
            }
        )
    }

    if (showAddPortfolio) {
        AddPortfolioDialog(
            item = editingPortfolioItem,
            onDismiss = { 
                showAddPortfolio = false
                editingPortfolioItem = null
            },
            onSuccess = { 
                showAddPortfolio = false
                editingPortfolioItem = null
                refreshProfile()
            }
        )
    }
    if (showAddCertificate) {
        AddCertificateDialog(
            onDismiss = { showAddCertificate = false },
            onSuccess = {
                showAddCertificate = false
                refreshProfile()
            }
        )
    }
    if (showEditProfile) {
        EditProfileDialog(
            profileData = displayData,
            onDismiss = { showEditProfile = false },
            onSuccess = {
                showEditProfile = false
                refreshProfile()
            }
        )
    }

    if (showEditSkills) {
        EditSkillsDialog(
            currentSkills = profileData?.skills ?: emptyList(),
            onDismiss = { showEditSkills = false },
            onSuccess = {
                showEditSkills = false
                refreshProfile()
            }
        )
    }
}

fun getFileFromUri(context: android.content.Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.cacheDir, "upload_image_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        file
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun ProfileHeaderCard(data: FreelancerProfileResponse?, isOwner: Boolean, onEditClick: () -> Unit, onImageClick: () -> Unit) {
    val context = LocalContext.current
    val email = if (isOwner) remember { SessionManager(context).getEmail() ?: "" } else ""
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    AsyncImage(
                        model = RetrofitClient.formatImageUrl(data?.profilePictureUrl) ?: R.drawable.chat,
                        contentDescription = "Profile Image",
                        modifier = Modifier.size(80.dp).clip(CircleShape).border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape).clickable { onImageClick() },
                        contentScale = ContentScale.Crop,
                        error = painterResource(id = R.drawable.chat)
                    )
                    if (isOwner) {
                        Box(modifier = Modifier.align(Alignment.BottomEnd).size(24.dp).background(PurplePrimary, CircleShape).border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape).padding(4.dp).clickable { onImageClick() }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = data?.fullName ?: "Guest User", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                    if (email.isNotEmpty()) {
                        Text(text = email, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                    }
                    Text(text = data?.memberSince ?: "New Member", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Text(text = " ${data?.location ?: "Location not set"}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
                if (isOwner) {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = PurplePrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatItem(label = "Years Experience", value = "${data?.experienceYears ?: 0}", modifier = Modifier.weight(1f))
                StatItem(label = "Hourly Rate", value = "$${data?.hourlyRate ?: 0}", modifier = Modifier.weight(1f))
            }

            if (!isOwner) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { /* Contact logic */ },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Contact", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsSection(skills: List<String>, isOwner: Boolean = false, onEditClick: () -> Unit = {}) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Skills", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isOwner) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(20.dp).clickable { onEditClick() })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (skills.isEmpty()) Text("No skills added", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                else skills.forEach { SkillTag(it) }
            }
        }
    }
}

@Composable
fun PortfolioSection(portfolio: List<com.example.khadma.ui.theme.api.PortfolioItem>, isOwner: Boolean, onAddClick: () -> Unit, onEditClick: (com.example.khadma.ui.theme.api.PortfolioItem) -> Unit, onDeleteClick: (Int) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Portfolio", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isOwner) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(24.dp).clickable { onAddClick() })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (portfolio.isEmpty()) Text("No portfolio items yet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    portfolio.chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            rowItems.forEach { item -> 
                                PortfolioItemRemote(
                                    item = item,
                                    isOwner = isOwner,
                                    onEdit = { onEditClick(item) },
                                    onDelete = { onDeleteClick(item.id) },
                                    modifier = Modifier.weight(1f)
                                ) 
                            }
                            if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PortfolioItemRemote(item: com.example.khadma.ui.theme.api.PortfolioItem, isOwner: Boolean, onEdit: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Box {
            AsyncImage(
                model = RetrofitClient.formatImageUrl(item.imageUrl) ?: R.drawable.img, 
                contentDescription = null, 
                modifier = Modifier.aspectRatio(1.2f).fillMaxWidth().clip(RoundedCornerShape(8.dp)), 
                contentScale = ContentScale.Crop, 
                placeholder = painterResource(id = R.drawable.chat),
                error = painterResource(id = R.drawable.img)
            )
            if (isOwner) {
                Row(modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(24.dp).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), CircleShape)) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = item.title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun EducationSection(educationList: List<com.example.khadma.ui.theme.api.EducationItem>, isOwner: Boolean, onAddClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Education", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isOwner) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(24.dp).clickable { onAddClick() })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (educationList.isEmpty()) Text("No education details added.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            else {
                educationList.forEachIndexed { index, edu ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = edu.degree, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = edu.schoolName, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                            Text(text = "${edu.startDate.take(4)} - ${edu.endDate?.take(4) ?: "Present"}", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 13.sp)
                        }
                        if (isOwner) {
                            Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp).clickable { /* Edit logic */ })
                        }
                    }
                    if (index < educationList.size - 1) HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                }
            }
        }
    }
}

@Composable
fun ExperienceSection(experienceList: List<com.example.khadma.ui.theme.api.ExperienceItem>, experienceYears: Int, isOwner: Boolean, onAddClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Experience", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isOwner) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(24.dp).clickable { onAddClick() })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            if (experienceList.isEmpty()) {
                Text("No experience listed.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            } else {
                experienceList.forEachIndexed { index, exp ->
                    ExperienceTimelineItem(
                        role = exp.role,
                        company = "TechCorp Inc.", // Replace with real company if available in API
                        duration = "2022 - Present", // Replace with real duration
                        description = exp.description,
                        isLast = index == experienceList.size - 1,
                        isFirst = index == 0,
                        isOwner = isOwner
                    )
                }
            }
        }
    }
}

@Composable
fun ExperienceTimelineItem(role: String, company: String, duration: String, description: String?, isLast: Boolean, isFirst: Boolean, isOwner: Boolean) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
            Box(modifier = Modifier.size(10.dp).background(if (isFirst) PurplePrimary else MaterialTheme.colorScheme.outline, CircleShape))
            if (!isLast) {
                Box(modifier = Modifier.width(1.dp).height(120.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)))
            }
        }
        Column(modifier = Modifier.weight(1f).padding(bottom = 24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = role, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = company, color = PurplePrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = duration, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                if (isOwner) {
                    Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp).clickable { /* Edit logic */ })
                }
            }
            if (!description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = description, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
fun CertificatesSection(certificates: List<com.example.khadma.ui.theme.api.CertificationItem>, isOwner: Boolean, onAddClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Certificates", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                if (isOwner) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(24.dp).clickable { onAddClick() })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            if (certificates.isEmpty()) {
                Text("No certificates added.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            } else {
                certificates.forEachIndexed { index, cert ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = cert.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = cert.description ?: "Professional Certification", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                            Text(text = cert.date ?: "", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                        if (isOwner) {
                            Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp).clickable { /* Edit logic */ })
                        }
                    }
                    if (index < certificates.size - 1) HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                }
            }
        }
    }
}

@Composable
fun ProfileInfoSection(title: String, content: String, isOwner: Boolean = false, onEditClick: () -> Unit = {}) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
            if (isOwner) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp).clickable { onEditClick() })
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = content, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
    }
}

@Composable
fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}

@Composable
fun SkillTag(skill: String) {
    Surface(color = PurplePrimary.copy(alpha = 0.08f), shape = RoundedCornerShape(8.dp)) {
        Text(text = skill, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 12.sp, color = PurplePrimary, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun AddEducationDialog(onDismiss: () -> Unit, onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var schoolName by remember { mutableStateOf("") }
    var degree by remember { mutableStateOf("") }
    var fieldOfStudy by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("2020-01-01") }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Education") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = schoolName, onValueChange = { schoolName = it }, label = { Text("School Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = degree, onValueChange = { degree = it }, label = { Text("Degree") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = fieldOfStudy, onValueChange = { fieldOfStudy = it }, label = { Text("Field of Study") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description (Optional)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!ValidationUtil.isNotEmpty(schoolName) || !ValidationUtil.isNotEmpty(degree)) {
                        Toast.makeText(context, "Please fill in school name and degree", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        try {
                            val request = com.example.khadma.ui.theme.api.AddEducationRequest(
                                schoolName = schoolName, 
                                degree = degree, 
                                fieldOfStudy = fieldOfStudy, 
                                description = description.ifEmpty { "N/A" }, 
                                startDate = startDate
                            )
                            val response = RetrofitClient.getClient(context).addEducation(request)
                            if (response.success) onSuccess()
                        } catch (e: Exception) { 
                            val errorMsg = ErrorHandler.parseError(e)
                            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                        }
                        finally { isLoading = false }
                    }
                },
                enabled = !isLoading
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AddPortfolioDialog(item: com.example.khadma.ui.theme.api.PortfolioItem? = null, onDismiss: () -> Unit, onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(item?.title ?: "") }
    var description by remember { mutableStateOf(item?.description ?: "") } 
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Add Portfolio Item" else "Edit Portfolio Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Image Selection
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF5F5F5))
                        .clickable { pickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else if (item?.imageUrl != null) {
                        AsyncImage(
                            model = RetrofitClient.formatImageUrl(item.imageUrl),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                            Text("Select Image", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = title, 
                    onValueChange = { title = it }, 
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
                OutlinedTextField(
                    value = description, 
                    onValueChange = { description = it }, 
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!ValidationUtil.isNotEmpty(title)) {
                        Toast.makeText(context, "Please enter a title", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        try {
                            var finalImageUrl = item?.imageUrl ?: ""

                            // 1. Upload image if a new one was selected
                            if (selectedImageUri != null) {
                                val file = getFileFromUri(context, selectedImageUri!!)
                                if (file != null) {
                                    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                                    val body = MultipartBody.Part.createFormData("image", file.name, requestFile)
                                    val uploadRes = RetrofitClient.getClient(context).uploadImage(body)
                                    if (uploadRes.isSuccess) {
                                        finalImageUrl = uploadRes.data?.imageUrl ?: finalImageUrl
                                    } else {
                                        withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            Toast.makeText(context, "Image upload failed", Toast.LENGTH_SHORT).show()
                                        }
                                        isLoading = false
                                        return@launch
                                    }
                                }
                            }

                            // 2. Save Portfolio Item
                            val request = com.example.khadma.ui.theme.api.PortfolioRequest(
                                title = title, 
                                description = description.ifEmpty { "Project details" }, 
                                imageUrl = finalImageUrl
                            )
                            
                            val apiService = RetrofitClient.getClient(context)
                            val response = if (item == null) {
                                apiService.addPortfolioItem(request)
                            } else {
                                apiService.updatePortfolioItem(item.id, request)
                            }
                            
                            if (response.isSuccess) {
                                withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    Toast.makeText(context, "Saved successfully", Toast.LENGTH_SHORT).show()
                                }
                                onSuccess()
                            } else {
                                // If fail with 404, maybe profile missing
                                val errorMsg = response.errors?.firstOrNull() ?: ""
                                if (errorMsg.contains("404")) {
                                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        Toast.makeText(context, "Please complete your profile details first.", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        Toast.makeText(context, "Failed to save: $errorMsg", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        } catch (e: retrofit2.HttpException) {
                            if (e.code() == 404) {
                                withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    Toast.makeText(context, "Profile not found. Please edit your basic info first.", Toast.LENGTH_LONG).show()
                                }
                            } else {
                                withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) { 
                            val errorMsg = ErrorHandler.parseError(e)
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                            }
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading && title.isNotEmpty() && (selectedImageUri != null || item?.imageUrl != null),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                else Text(if (item == null) "Add" else "Update")
            }
        },
        dismissButton = { 
            TextButton(onClick = onDismiss, enabled = !isLoading) { Text("Cancel") } 
        }
    )
}

@Composable
fun AddCertificateDialog(onDismiss: () -> Unit, onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var issuer by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Professional") }
    var year by remember { mutableStateOf("2024") }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Certificate") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Certificate Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = issuer, onValueChange = { issuer = it }, label = { Text("Issuing Organization") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Year Acquired") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!ValidationUtil.isNotEmpty(title) || !ValidationUtil.isNotEmpty(issuer)) {
                        Toast.makeText(context, "Please fill in certificate name and issuer", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        try {
                            val request = com.example.khadma.ui.theme.api.AddCertificateRequest(
                                title = title,
                                issuer = issuer,
                                type = type,
                                yearAcquired = year.toIntOrNull() ?: 2024
                            )
                            val response = RetrofitClient.getClient(context).addCertificate(request)
                            if (response.isSuccess) onSuccess()
                            else {
                                withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    Toast.makeText(context, "Failed to add certificate", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) { 
                            val errorMsg = ErrorHandler.parseError(e)
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                        finally { isLoading = false }
                    }
                },
                enabled = !isLoading && title.isNotEmpty() && issuer.isNotEmpty()
            ) { 
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                else Text("Add") 
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun EditSkillsDialog(currentSkills: List<String>, onDismiss: () -> Unit, onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var allSkills by remember { mutableStateOf<List<com.example.khadma.ui.theme.api.SkillItem>>(emptyList()) }
    val selectedSkillIds = remember { mutableStateListOf<Int>() }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.getClient(context).getSkills()
            if (response.isSuccess && response.data != null) {
                allSkills = response.data
                // Note: We'd normally pre-select current skills here if we had their IDs
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Skills") },
        text = {
            Box(modifier = Modifier.sizeIn(minHeight = 100.dp, maxHeight = 400.dp)) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PurplePrimary)
                } else {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        allSkills.forEach { skill ->
                            val isSelected = selectedSkillIds.contains(skill.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isSelected) selectedSkillIds.remove(skill.id)
                                        else selectedSkillIds.add(skill.id)
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = isSelected, onCheckedChange = {
                                    if (it) selectedSkillIds.add(skill.id)
                                    else selectedSkillIds.remove(skill.id)
                                })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(skill.name)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isSaving = true
                    scope.launch {
                        try {
                            val response = RetrofitClient.getClient(context).updateSkills(
                                com.example.khadma.ui.theme.api.UpdateSkillsRequest(selectedSkillIds.toList())
                            )
                            if (response.success) onSuccess()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        } finally {
                            isSaving = false
                        }
                    }
                },
                enabled = !isSaving && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                if (isSaving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                else Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AddExperienceDialog(onDismiss: () -> Unit, onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("2020-01-01") }
    var endDate by remember { mutableStateOf<String?>(null) }
    var description by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Experience") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Job Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = companyName, onValueChange = { companyName = it }, label = { Text("Company Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = endDate ?: "", onValueChange = { endDate = it.ifEmpty { null } }, label = { Text("End Date (Optional)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!ValidationUtil.isNotEmpty(title) || !ValidationUtil.isNotEmpty(companyName)) {
                        Toast.makeText(context, "Please fill in job title and company name", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        try {
                            val request = com.example.khadma.ui.theme.api.AddExperienceRequest(
                                title = title,
                                companyName = companyName,
                                startDate = startDate,
                                endDate = endDate,
                                description = description.ifEmpty { null }
                            )
                            val response = RetrofitClient.getClient(context).addExperience(request)
                            if (response.success) onSuccess()
                        } catch (e: Exception) {
                            val errorMsg = ErrorHandler.parseError(e)
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                            }
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading && title.isNotEmpty() && companyName.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                else Text("Add")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun EditProfileDialog(profileData: FreelancerProfileResponse?, onDismiss: () -> Unit, onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }
    
    var firstName by remember { mutableStateOf(sessionManager.getFirstName() ?: "") }
    var lastName by remember { mutableStateOf(sessionManager.getLastName() ?: "") }
    var email by remember { mutableStateOf(sessionManager.getEmail() ?: "") }
    var jobTitle by remember { mutableStateOf(profileData?.jobTitle ?: "") }
    var bio by remember { mutableStateOf(profileData?.bio ?: "") }
    var hourlyRate by remember { mutableStateOf(profileData?.hourlyRate?.toInt()?.toString() ?: "0") }
    var experienceYears by remember { mutableStateOf(profileData?.experienceYears?.toString() ?: "0") }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Basic Info") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = firstName, 
                        onValueChange = { firstName = it }, 
                        label = { Text("First Name") }, 
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lastName, 
                        onValueChange = { lastName = it }, 
                        label = { Text("Last Name") }, 
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = email, 
                    onValueChange = { email = it }, 
                    label = { Text("Email Address") }, 
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jobTitle, 
                    onValueChange = { jobTitle = it }, 
                    label = { Text("Professional Title") }, 
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hourlyRate, 
                    onValueChange = { if (it.all { char -> char.isDigit() }) hourlyRate = it }, 
                    label = { Text("Hourly Rate ($)") }, 
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
                OutlinedTextField(
                    value = experienceYears, 
                    onValueChange = { if (it.all { char -> char.isDigit() }) experienceYears = it }, 
                    label = { Text("Years of Experience") }, 
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
                OutlinedTextField(
                    value = bio, 
                    onValueChange = { bio = it }, 
                    label = { Text("Bio / About") }, 
                    modifier = Modifier.fillMaxWidth(), 
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isLoading = true
                    scope.launch {
                        try {
                            val request = com.example.khadma.ui.theme.api.UpdateBasicInfoRequest(
                                jobTitle = jobTitle,
                                bio = bio,
                                hourlyRate = hourlyRate.toDoubleOrNull() ?: 0.0,
                                experienceYears = experienceYears.toIntOrNull() ?: 0,
                                facebookUrl = null,
                                linkedInUrl = null,
                                githubUrl = null,
                                twitterUrl = null
                            )
                            
                            android.util.Log.d("ProfileUpdate", "Sending request: $request")
                            
                            val apiService = RetrofitClient.getClient(context)
                            val response = apiService.updateBasicInfo(request)
                            
                            if (response.success) {
                                withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    // Save new names and email to session
                                    sessionManager.saveFirstAndLastName(firstName, lastName)
                                    sessionManager.saveEmail(email)
                                    sessionManager.saveUserName("$firstName $lastName")

                                    Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                                }
                                onSuccess()
                            } else {
                                withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    Toast.makeText(context, response.message ?: "Update failed", Toast.LENGTH_LONG).show()
                                }
                            }
                        } catch (e: Exception) { 
                            val errorMsg = ErrorHandler.parseError(e)
                            android.util.Log.e("ProfileUpdate", "Error updating profile", e)
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                            }
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                else Text("Save Changes")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
