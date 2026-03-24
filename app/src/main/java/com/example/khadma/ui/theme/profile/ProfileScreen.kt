package com.example.khadma.ui.theme.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.khadma.R
import com.example.khadma.ui.theme.theme.PurplePrimary

@Preview(showBackground = true)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF9F9F9))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Section
            ProfileHeaderCard()

            Spacer(modifier = Modifier.height(16.dp))

            // Professional Title
            ProfileInfoSection(title = "Professional Title", content = "Senior UI/UX Designer & Front-end Developer")

            Spacer(modifier = Modifier.height(16.dp))

            // Hourly Rate
            ProfileInfoSection(title = "Hourly Rate", content = "$85 /hour")

            Spacer(modifier = Modifier.height(16.dp))

            // About
            ProfileInfoSection(
                title = "About",
                content = "Experienced UI/UX designer with 5+ years in creating user-centered digital solutions. Specialized in mobile app design, web interfaces, and design systems. Passionate about solving complex user problems through innovative design thinking."
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Skills
            SkillsSection()

            Spacer(modifier = Modifier.height(16.dp))

            // Portfolio
            PortfolioSection()

            Spacer(modifier = Modifier.height(16.dp))

            // Education
            EducationSection()

            Spacer(modifier = Modifier.height(16.dp))

            // Certificates
            CertificatesSection()

            Spacer(modifier = Modifier.height(16.dp))

            // Experience
            ExperienceSection()
        }
    }
}

@Composable
fun ProfileHeaderCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.image),
                        contentDescription = "Profile Image",
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.LightGray, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .background(PurplePrimary, CircleShape)
                            .border(1.5.dp, Color.White, CircleShape)
                            .padding(4.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = "Hessian Mostafa", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = "Member since March 2021", color = Color.Gray, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                        Text(text = "San Francisco, CA", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatItem(label = "Years Experience", value = "5", modifier = Modifier.weight(1f))
                StatItem(label = "Hours/Week", value = "40", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Contact", color = Color.White, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(65.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(text = label, color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
fun ProfileInfoSection(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = content, color = Color.DarkGray, fontSize = 14.sp, lineHeight = 22.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Skills", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SkillTag("UI/UX Design")
                SkillTag("Figma")
                SkillTag("Adobe Creative Suite")
                SkillTag("HTML/CSS")
                SkillTag("React")
                SkillTag("Prototyping")
            }
        }
    }
}

@Composable
fun SkillTag(name: String) {
    Text(
        text = name,
        color = PurplePrimary,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal
    )
}

@Composable
fun PortfolioSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Portfolio", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Icon(Icons.Default.Add, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PortfolioItem(imageRes = R.drawable.happy, title = "FinTech App", modifier = Modifier.weight(1f))
                PortfolioItem(imageRes = R.drawable.happy, title = "E-commerce Site", modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun PortfolioItem(imageRes: Int, title: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            modifier = Modifier
                .height(100.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Normal, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun EducationSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Education", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Icon(Icons.Default.Add, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = "Bachelor of Design", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = "Stanford University", color = Color.Gray, fontSize = 13.sp)
                    Text(text = "2016 - 2020", color = Color.Gray, fontSize = 13.sp)
                }
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun CertificatesSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Certificates", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Icon(Icons.Default.Add, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            CertificateItem(title = "UX Design Professional Certificate", issuer = "Google", date = "January 2021")
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF5F5F5))
            CertificateItem(title = "Advanced Figma Certification", issuer = "Figma Academy", date = "March 2022")
        }
    }
}

@Composable
fun CertificateItem(title: String, issuer: String, date: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text = issuer, color = Color.Gray, fontSize = 13.sp)
            Text(text = date, color = Color.Gray, fontSize = 13.sp)
        }
        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun ExperienceSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Experience", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Icon(Icons.Default.Add, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            ExperienceItem(
                title = "Senior UX Designer",
                company = "TechCorp Inc.",
                duration = "2022 - Present",
                desc = "Led design initiatives for mobile and web applications, collaborating with cross-functional teams to deliver user-centered solutions.",
                isLast = false,
                dotColor = PurplePrimary
            )
            ExperienceItem(
                title = "UX Designer",
                company = "Digital Agency",
                duration = "2020 - 2022",
                desc = "Designed digital experiences for various clients across different industries, focusing on user research and interface design.",
                isLast = true,
                dotColor = Color(0xFFB0BEC5)
            )
        }
    }
}

@Composable
fun ExperienceItem(title: String, company: String, duration: String, desc: String, isLast: Boolean, dotColor: Color) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(10.dp).background(dotColor, CircleShape))
            if (!isLast) {
                Box(modifier = Modifier.width(1.dp).height(110.dp).background(Color(0xFFEEEEEE)))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = company, color = PurplePrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(text = duration, color = Color.Gray, fontSize = 12.sp)
                }
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = desc, color = Color.DarkGray, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}
