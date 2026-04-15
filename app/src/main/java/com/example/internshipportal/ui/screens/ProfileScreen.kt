package com.example.internshipportal.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.internshipportal.ui.components.*
import com.example.internshipportal.ui.theme.*
import com.example.internshipportal.viewmodel.HomeViewModel
import com.example.internshipportal.data.models.UserProfile
import android.content.Intent

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var activeModal by remember { mutableStateOf<String?>(null) }
    
    val profileState by homeViewModel.userProfile.collectAsState()
    val profile = profileState ?: UserProfile(name = "User", email = "Loading...", phone = "")
    
    val appliedJobs by homeViewModel.appliedJobs.collectAsState()
    val allInternships by homeViewModel.allInternships.collectAsState()
    val savedCount = allInternships.count { it.isBookmarked }
    val interviewCount = appliedJobs.count { it.status == "Interviewing" }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            homeViewModel.updateProfile(profile.copy(resumePath = it.toString()))
        }
    }

    AnimatedGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            
            // Header Section - Now always visible with name and edit button
            ProfileHeader(profile = profile, onEditClick = { activeModal = "edit" })
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Stats Row
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(Modifier.weight(1f), "Applied", appliedJobs.size.toString(), BusinessBlue)
                StatTile(Modifier.weight(1f), "Saved", savedCount.toString(), PinkAccent)
                StatTile(Modifier.weight(1f), "Interviews", interviewCount.toString(), MarketingOrange)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Resume Section
            ResumeSection(
                isUploaded = profile.resumePath != null,
                fileName = profile.resumePath?.split("/")?.last() ?: "resume.pdf",
                onUpload = { launcher.launch(arrayOf("application/pdf")) },
                onRemove = { homeViewModel.updateProfile(profile.copy(resumePath = null)) },
                onPreview = {
                    profile.resumePath?.let { path ->
                        try {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(Uri.parse(path), "application/pdf")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Open PDF"))
                        } catch (e: Exception) {
                            // Handle error
                        }
                    }
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            SkillsSection()
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuItem(icon = Icons.Default.Description, title = "My Resume", color = BusinessBlue) {
                    if (profile.resumePath != null) {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(Uri.parse(profile.resumePath!!), "application/pdf")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Open PDF"))
                        } catch (e: Exception) {}
                    } else {
                        launcher.launch(arrayOf("application/pdf"))
                    }
                }
                MenuItem(icon = Icons.Default.Notifications, title = "Notifications", color = MarketingOrange) { activeModal = "notifications" }
                MenuItem(icon = Icons.Default.Security, title = "Privacy & Security", color = SuccessGreen) { activeModal = "privacy" }
                MenuItem(icon = Icons.AutoMirrored.Filled.Help, title = "Help & Support", color = TechPurple) { activeModal = "help" }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Logout Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ErrorRed.copy(alpha = 0.15f))
                    .border(1.dp, ErrorRed.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .clickable { onLogout() }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = ErrorRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Out", style = Typography.bodyLarge.copy(color = ErrorRed, fontWeight = FontWeight.Bold))
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Version 1.0.0",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.4f))
            )
            Spacer(modifier = Modifier.height(100.dp))
        }

        when (activeModal) {
            "edit" -> EditProfileModal(
                profile = profile,
                onDismiss = { activeModal = null },
                onSave = { updated ->
                    homeViewModel.updateProfile(updated)
                    activeModal = null
                }
            )
            "notifications" -> NotificationsSettingsModal(onDismiss = { activeModal = null })
            "privacy" -> PrivacySecurityModal(onDismiss = { activeModal = null })
            "help" -> HelpSupportModal(onDismiss = { activeModal = null })
        }
    }
}

@Composable
fun ProfileHeader(profile: UserProfile, onEditClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(TechPurple, PinkAccent))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if(profile.name.isNotEmpty()) profile.name.take(2).uppercase() else "??", 
                    style = Typography.displayLarge.copy(fontSize = 32.sp, color = Color.White)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                if(profile.name.isEmpty()) "Your Name" else profile.name, 
                style = Typography.displayLarge.copy(fontSize = 24.sp, color = Color.White)
            )
            if(profile.email.isNotEmpty()) {
                Text(profile.email, style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f)))
            }
            if(profile.phone.isNotEmpty()) {
                Text(profile.phone, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.5f)))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryCTAButton(
                text = "Edit Profile", 
                onClick = onEditClick, 
                modifier = Modifier.height(48.dp)
            )
        }
    }
}

@Composable
fun StatTile(modifier: Modifier, label: String, count: String, color: Color) {
    GlassCard(modifier = modifier, cornerRadius = 16.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(count, style = Typography.displayMedium.copy(fontSize = 22.sp, color = color))
            Text(label, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp))
        }
    }
}

@Composable
fun ResumeSection(isUploaded: Boolean, fileName: String, onUpload: () -> Unit, onRemove: () -> Unit, onPreview: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Resume", style = Typography.titleLarge.copy(fontSize = 18.sp, color = Color.White))
        Spacer(modifier = Modifier.height(16.dp))
        if (!isUploaded) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .clickable { onUpload() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Upload Resume", style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.7f)))
                    Text("PDF, DOC up to 5MB", fontSize = 10.sp, color = Color.White.copy(alpha = 0.4f))
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SuccessGreen.copy(alpha = 0.15f))
                    .clickable { onPreview() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Description, contentDescription = null, tint = SuccessGreen)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(fileName, style = Typography.bodyLarge.copy(color = Color.White, fontSize = 14.sp), maxLines = 1)
                    Text("Tap to preview", style = Typography.labelLarge.copy(color = SuccessGreen, fontSize = 11.sp))
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsSection() {
    var skills by remember { mutableStateOf(listOf("Kotlin", "Jetpack Compose", "UI Design", "Figma")) }
    var isAdding by remember { mutableStateOf(false) }
    var newSkill by remember { mutableStateOf("") }
    
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Skills", style = Typography.titleLarge.copy(fontSize = 18.sp, color = Color.White))
            Text(
                if(isAdding) "Cancel" else "+ Add Skill", 
                modifier = Modifier.clickable { isAdding = !isAdding }, 
                style = Typography.labelLarge.copy(color = PinkAccent)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        if (isAdding) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlassTextField(
                    value = newSkill,
                    onValueChange = { newSkill = it },
                    placeholder = "Skill name...",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = {
                    if(newSkill.isNotBlank()) {
                        skills = skills + newSkill
                        newSkill = ""
                        isAdding = false
                    }
                }) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = SuccessGreen)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            skills.forEach { skill ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(skill, style = Typography.labelLarge.copy(color = Color.White, fontSize = 12.sp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Close, 
                            contentDescription = null, 
                            tint = Color.White.copy(alpha = 0.5f), 
                            modifier = Modifier.size(14.dp).clickable { 
                                skills = skills.filter { it != skill }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MenuItem(icon: ImageVector, title: String, color: Color, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }, cornerRadius = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, style = Typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White.copy(alpha = 0.3f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileModal(profile: UserProfile, onDismiss: () -> Unit, onSave: (UserProfile) -> Unit) {
    var name by remember { mutableStateOf(profile.name) }
    var email by remember { mutableStateOf(profile.email) }
    var phone by remember { mutableStateOf(profile.phone) }
    var college by remember { mutableStateOf(profile.college) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NotifDark,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.2f)) },
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp).padding(bottom = 40.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Edit Profile", style = Typography.displayLarge.copy(fontSize = 24.sp, color = Color.White))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            GlassTextField(value = name, onValueChange = { name = it }, placeholder = "Name")
            Spacer(modifier = Modifier.height(16.dp))
            GlassTextField(value = email, onValueChange = { email = it }, placeholder = "Email")
            Spacer(modifier = Modifier.height(16.dp))
            GlassTextField(value = phone, onValueChange = { phone = it }, placeholder = "Phone")
            Spacer(modifier = Modifier.height(16.dp))
            GlassTextField(value = college, onValueChange = { college = it }, placeholder = "College")
            Spacer(modifier = Modifier.height(32.dp))
            PrimaryCTAButton(text = "Save Changes", onClick = {
                onSave(profile.copy(name = name, email = email, phone = phone, college = college))
            })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSettingsModal(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NotifDark,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.2f)) }
    ) {
        Column(modifier = Modifier.padding(24.dp).padding(bottom = 40.dp)) {
            Text("Notifications", style = Typography.displayLarge.copy(fontSize = 24.sp, color = Color.White))
            Spacer(modifier = Modifier.height(24.dp))
            NotificationToggle("New Job Matches", true)
            NotificationToggle("Application Updates", true)
            NotificationToggle("Messages", true)
            NotificationToggle("Interview Reminders", false)
            NotificationToggle("Weekly Digest", true)
        }
    }
}

@Composable
fun NotificationToggle(title: String, initialValue: Boolean) {
    var checked by remember { mutableStateOf(initialValue) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color.White, style = Typography.bodyLarge)
        Switch(
            checked = checked,
            onCheckedChange = { checked = it },
            colors = SwitchDefaults.colors(checkedThumbColor = SuccessGreen, checkedTrackColor = SuccessGreen.copy(0.3f))
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecurityModal(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NotifDark,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.2f)) }
    ) {
        Column(modifier = Modifier.padding(24.dp).padding(bottom = 40.dp).verticalScroll(rememberScrollState())) {
            Text("Privacy & Security", style = Typography.displayLarge.copy(fontSize = 24.sp, color = Color.White))
            Spacer(modifier = Modifier.height(24.dp))
            Text("Account Security", style = Typography.titleLarge.copy(fontSize = 18.sp, color = PinkAccent))
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(text = "Change Password", onClick = {})
            Spacer(modifier = Modifier.height(12.dp))
            NotificationToggle("Two-Factor Authentication", false)
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Privacy", style = Typography.titleLarge.copy(fontSize = 18.sp, color = PinkAccent))
            NotificationToggle("Public Profile", true)
            NotificationToggle("Show Online Status", true)
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Data", style = Typography.titleLarge.copy(fontSize = 18.sp, color = PinkAccent))
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(text = "Download My Data", onClick = {})
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed.copy(0.2f), contentColor = ErrorRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Delete Account", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportModal(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NotifDark,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.2f)) }
    ) {
        Column(modifier = Modifier.padding(24.dp).padding(bottom = 40.dp).verticalScroll(rememberScrollState())) {
            Text("Help & Support", style = Typography.displayLarge.copy(fontSize = 24.sp, color = Color.White))
            Spacer(modifier = Modifier.height(24.dp))
            
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(TechPurple.copy(0.15f)).padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Mail, contentDescription = null, tint = TechPurple)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Contact Support", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("support@internhub.com", color = Color.White.copy(0.6f), fontSize = 12.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Frequently Asked Questions", style = Typography.titleLarge.copy(fontSize = 18.sp, color = Color.White))
            Spacer(modifier = Modifier.height(16.dp))
            
            val faqs = listOf(
                "How do I track my applications?" to "You can track them in the 'My Jobs' section.",
                "Can I edit my resume after applying?" to "No, the resume attached at the time of application is sent to the employer.",
                "How long does the review process take?" to "It depends on the employer, usually 1-2 weeks.",
                "Is my data secure?" to "Yes, we use industry-standard encryption to protect your information.",
                "How do I contact an employer?" to "You can use the built-in messaging feature once they initiate a conversation.",
                "What is the PPO opportunity?" to "PPO stands for Pre-Placement Offer, given based on internship performance."
            )
            
            faqs.forEach { (q, a) ->
                FAQItem(q, a)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun FAQItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(0.05f)).clickable { expanded = !expanded }.padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(question, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = Color.White.copy(0.5f)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(answer, color = Color.White.copy(0.7f), modifier = Modifier.padding(top = 8.dp), fontSize = 14.sp)
        }
    }
}
