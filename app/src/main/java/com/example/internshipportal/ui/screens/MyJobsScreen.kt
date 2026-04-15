package com.example.internshipportal.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.internshipportal.data.models.AppliedJobEntity
import com.example.internshipportal.data.models.Internship
import com.example.internshipportal.ui.components.*
import com.example.internshipportal.ui.theme.*
import com.example.internshipportal.viewmodel.HomeViewModel

@Composable
fun MyJobsScreen(
    onNavigateToJobDetail: (String) -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    val internships by homeViewModel.allInternships.collectAsState()
    val appliedJobsEntities by homeViewModel.appliedJobs.collectAsState()
    val savedJobs = internships.filter { it.isBookmarked }
    
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("My Applications", style = Typography.displayMedium.copy(color = Color.White))
        
        Spacer(modifier = Modifier.height(24.dp))
        
        TabSwitcher(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            appliedCount = appliedJobsEntities.size,
            savedCount = savedJobs.size
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (selectedTab == 0) {
            AppliedTabContent(
                appliedEntities = appliedJobsEntities, 
                allInternships = internships,
                onStatusChange = { id, status -> homeViewModel.updateJobStatus(id, status) },
                onJobClick = onNavigateToJobDetail
            )
        } else {
            SavedTabContent(
                jobs = savedJobs,
                onJobClick = onNavigateToJobDetail,
                onBookmarkClick = { homeViewModel.onBookmarkClick(it.id) }
            )
        }
    }
}

@Composable
fun TabSwitcher(selectedTab: Int, onTabSelected: (Int) -> Unit, appliedCount: Int, savedCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            TabItem(Modifier.weight(1f), "Applied ($appliedCount)", selectedTab == 0) { onTabSelected(0) }
            TabItem(Modifier.weight(1f), "Saved ($savedCount)", selectedTab == 1) { onTabSelected(1) }
        }
    }
}

@Composable
fun TabItem(modifier: Modifier, text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .background(if (isSelected) Color.White else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = Typography.bodyLarge.copy(
                color = if (isSelected) DarkRed else Color.White.copy(alpha = 0.6f),
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun AppliedTabContent(
    appliedEntities: List<AppliedJobEntity>, 
    allInternships: List<Internship>,
    onStatusChange: (String, String) -> Unit,
    onJobClick: (String) -> Unit
) {
    if (appliedEntities.isEmpty()) {
        EmptyState("📋", "No applications yet", "Apply to jobs from the home page!")
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(appliedEntities) { entity ->
                val internship = allInternships.find { it.id == entity.internshipId }
                if (internship != null) {
                    AppliedJobCard(internship, entity, onStatusChange, onClick = { onJobClick(internship.id) })
                }
            }
        }
    }
}

@Composable
fun SavedTabContent(
    jobs: List<Internship>,
    onJobClick: (String) -> Unit,
    onBookmarkClick: (Internship) -> Unit
) {
    if (jobs.isEmpty()) {
        EmptyState("🔖", "No saved jobs", "Bookmark jobs to see them here")
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(jobs) { job ->
                InternshipCard(job = job, onClick = { onJobClick(job.id) }, onBookmarkClick = { onBookmarkClick(job) })
            }
        }
    }
}

@Composable
fun AppliedJobCard(
    job: Internship, 
    entity: AppliedJobEntity, 
    onStatusChange: (String, String) -> Unit,
    onClick: () -> Unit
) {
    var showStatusDropdown by remember { mutableStateOf(false) }

    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(job.company.take(2).uppercase(), color = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(job.title, style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = Color.White))
                Text(job.company, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.6f)))
                
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                    Text(job.location, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Applied: ${entity.appliedDate}", style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp))
                }
            }
            
            Box {
                StatusPill(entity.status) { showStatusDropdown = true }
                
                DropdownMenu(
                    expanded = showStatusDropdown,
                    onDismissRequest = { showStatusDropdown = false },
                    modifier = Modifier.background(NotifDark).border(1.dp, Color.White.copy(0.1f), RoundedCornerShape(8.dp))
                ) {
                    val statuses = listOf(
                        "Applied" to Color(0xFF3B82F6),
                        "Interviewing" to Color(0xFFF59E0B),
                        "Offer Received" to Color(0xFF10B981),
                        "Hired" to SuccessGreen,
                        "Not Selected" to ErrorRed,
                        "No Longer Interested" to Color.White.copy(alpha = 0.4f)
                    )
                    
                    statuses.forEach { (status, color) ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(status, color = Color.White)
                                }
                            },
                            onClick = {
                                onStatusChange(job.id, status)
                                showStatusDropdown = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(status: String, onClick: () -> Unit) {
    val color = when (status) {
        "Applied" -> Color(0xFF3B82F6)
        "Interviewing" -> Color(0xFFF59E0B)
        "Offer Received" -> Color(0xFF10B981)
        "Hired" -> SuccessGreen
        "Not Selected" -> ErrorRed
        else -> Color.White.copy(alpha = 0.4f)
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.2f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
            Spacer(modifier = Modifier.width(6.dp))
            Text(status, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun EmptyState(icon: String, title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, fontSize = 64.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(title, style = Typography.titleLarge.copy(color = Color.White))
        Text(subtitle, style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.6f)))
    }
}
