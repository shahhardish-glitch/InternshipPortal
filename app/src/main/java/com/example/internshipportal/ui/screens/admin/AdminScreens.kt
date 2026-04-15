package com.example.internshipportal.ui.screens.admin

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.internshipportal.ui.components.*
import com.example.internshipportal.ui.theme.*
import com.example.internshipportal.viewmodel.HomeViewModel
import com.example.internshipportal.data.models.Internship
import com.example.internshipportal.data.models.UserAccount
import java.util.UUID

@Composable
fun AdminDashboardScreen(
    onNavigateToJobs: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToApplications: () -> Unit,
    onLogout: () -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    val internships by homeViewModel.allInternships.collectAsState()
    val appliedJobs by homeViewModel.appliedJobs.collectAsState()
    val users by homeViewModel.allUsers.collectAsState()
    
    AnimatedGradientBackground {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Spacer(modifier = Modifier.height(40.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Admin Hub", style = Typography.displayMedium.copy(color = Color.White))
                IconButton(onClick = onLogout, modifier = Modifier.background(Color.White.copy(0.1f), CircleShape)) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AdminStatCard(Modifier.weight(1f), "Jobs", internships.size.toString(), TechPurple)
                // Replaced "Apps" with "Applied" as requested for better clarity
                AdminStatCard(Modifier.weight(1f), "Applied", appliedJobs.size.toString(), SuccessGreen)
                AdminStatCard(Modifier.weight(1f), "Users", users.size.toString(), BusinessBlue)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Text("Management", style = Typography.titleLarge.copy(color = Color.White.copy(0.7f)))
            Spacer(modifier = Modifier.height(16.dp))
            
            AdminMenuButton("Manage Internships", Icons.Default.Work, MarketingOrange, onNavigateToJobs)
            AdminMenuButton("Registered Users", Icons.Default.People, BusinessBlue, onNavigateToUsers)
            AdminMenuButton("All Applications", Icons.Default.Description, PinkAccent, onNavigateToApplications)
            AdminMenuButton("Push Notifications", Icons.Default.Notifications, Color.Yellow, {})
        }
    }
}

@Composable
fun AdminStatCard(modifier: Modifier, title: String, count: String, color: Color) {
    GlassCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(count, style = Typography.displayLarge.copy(fontSize = 28.sp, color = color))
            Text(title, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp))
        }
    }
}

@Composable
fun AdminMenuButton(title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Box(modifier = Modifier.padding(vertical = 6.dp).animatedPress()) {
        GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }, cornerRadius = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(title, style = Typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.3f))
            }
        }
    }
}

@Composable
fun AdminJobManagementScreen(onBack: () -> Unit, homeViewModel: HomeViewModel = viewModel()) {
    val internships by homeViewModel.allInternships.collectAsState()
    var showAddModal by remember { mutableStateOf(false) }
    
    AnimatedGradientBackground {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            AdminHeader("Manage Jobs", onBack)
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                items(internships) { job ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(job.title, style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = Color.White))
                                Text(job.company, style = Typography.labelLarge.copy(color = Color.White.copy(0.6f)))
                            }
                            IconButton(onClick = { homeViewModel.deleteInternship(job) }) { 
                                Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed.copy(0.7f)) 
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryCTAButton(text = "Add New Internship", onClick = { showAddModal = true })
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showAddModal) {
            AddJobModal(
                onDismiss = { showAddModal = false },
                onAdd = { newJob ->
                    homeViewModel.addInternship(newJob)
                    showAddModal = false
                }
            )
        }
    }
}

@Composable
fun AdminUserManagementScreen(onBack: () -> Unit, homeViewModel: HomeViewModel = viewModel()) {
    val users by homeViewModel.allUsers.collectAsState()

    AnimatedGradientBackground {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            AdminHeader("Registered Users", onBack)
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(users) { user ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(0.1f)), contentAlignment = Alignment.Center) {
                                Text(user.fullName.take(1).uppercase(), color = Color.White)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.fullName, color = Color.White, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(user.designation, color = PinkAccent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text(" • ", color = Color.White.copy(0.3f))
                                    Text(user.email, color = Color.White.copy(0.6f), fontSize = 11.sp)
                                }
                            }
                            
                            // Delete User Button - Now accessible to Admin
                            if (user.role != "admin") {
                                IconButton(onClick = { homeViewModel.deleteUser(user) }) {
                                    Icon(Icons.Default.PersonRemove, contentDescription = "Delete User", tint = ErrorRed.copy(0.7f))
                                }
                            } else {
                                Text("ADMIN", color = TechPurple, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminApplicationManagementScreen(onBack: () -> Unit, homeViewModel: HomeViewModel = viewModel()) {
    val appliedJobs by homeViewModel.appliedJobs.collectAsState()
    
    AnimatedGradientBackground {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            AdminHeader("Applications", onBack)
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(appliedJobs) { app ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Internship ID: ${app.internshipId}", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Applied on: ${app.appliedDate}", color = Color.White.copy(0.6f), fontSize = 12.sp)
                            }
                            Box(modifier = Modifier.background(SuccessGreen.copy(0.2f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                                Text(app.status, color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddJobModal(onDismiss: () -> Unit, onAdd: (Internship) -> Unit) {
    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Bangalore, India") }
    var salary by remember { mutableStateOf("₹20,000/mo") }
    var category by remember { mutableStateOf("tech") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = NotifDark) {
        Column(modifier = Modifier.padding(24.dp).padding(bottom = 40.dp).verticalScroll(rememberScrollState())) {
            Text("Add Internship", style = Typography.displayMedium.copy(fontSize = 24.sp, color = Color.White))
            Spacer(modifier = Modifier.height(24.dp))
            GlassTextField(value = title, onValueChange = { title = it }, placeholder = "Job Title")
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = company, onValueChange = { company = it }, placeholder = "Company Name")
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = location, onValueChange = { location = it }, placeholder = "Location")
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = salary, onValueChange = { salary = it }, placeholder = "Salary")
            Spacer(modifier = Modifier.height(32.dp))
            PrimaryCTAButton(text = "Post Job", onClick = {
                if(title.isNotEmpty() && company.isNotEmpty()) {
                    onAdd(Internship(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        company = company,
                        location = location,
                        salary = salary,
                        category = category,
                        description = "New job posting.",
                        companyInfo = "Company details...",
                        roleOverview = "Role details...",
                        responsibilities = "Task 1, Task 2",
                        requiredSkills = "Skill 1, Skill 2",
                        mustHave = "Requirement 1",
                        benefits = "Benefit 1",
                        duration = "6 months",
                        type = "Remote",
                        jobType = "Temporary",
                        pto = true, sickTime = true, pf = false,
                        education = "Any Degree",
                        postedDays = 0, isBookmarked = false,
                        gradientStart = "#6B0F1A", gradientEnd = "#8B1A2A"
                    ))
                }
            })
        }
    }
}

@Composable
fun AdminHeader(title: String, onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.background(Color.White.copy(0.1f), CircleShape)) { 
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White) 
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, style = Typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
    }
}
