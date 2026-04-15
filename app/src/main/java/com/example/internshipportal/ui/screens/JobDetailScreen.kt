package com.example.internshipportal.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.internshipportal.data.models.Internship
import com.example.internshipportal.viewmodel.HomeViewModel
import com.example.internshipportal.ui.components.*
import com.example.internshipportal.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun JobDetailScreen(
    jobId: String,
    onBack: () -> Unit,
    onApplySuccess: () -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    val internships by homeViewModel.filteredInternships.collectAsState()
    val job = internships.find { it.id == jobId } ?: return
    
    var isAppliedState by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            DetailHeader(
                title = job.title,
                company = job.company,
                onBack = onBack,
                isBookmarked = job.isBookmarked,
                onBookmarkClick = { homeViewModel.onBookmarkClick(job.id) }
            )
            
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 140.dp)
            ) {
                item { CompanyCard(job) }
                
                item {
                    DetailSection(title = "Job Benefits", color = SuccessGreen) {
                        BenefitsGrid(job)
                    }
                }

                item {
                    DetailSection(title = "Profile Insights", color = BusinessBlue) {
                        ProfileInsightsContent(job)
                    }
                }

                item {
                    DetailSection(title = "Skills Required", color = PinkAccent) {
                        val skillsList = job.requiredSkills.split(",").map { it.trim() }
                        SkillsContent(skillsList)
                    }
                }

                item {
                    DetailSection(title = "Job Description", color = MarketingOrange) {
                        FullDescriptionContent(job)
                    }
                }

                item {
                    TextButton(
                        onClick = { /* Report */ },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Report this Job", color = Color.White.copy(alpha = 0.4f), style = Typography.labelLarge)
                    }
                }
            }
        }
        
        // Sticky Bottom Bar - Fixed visibility
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter),
            color = DarkestRed.copy(alpha = 0.95f),
            tonalElevation = 8.dp
        ) {
            ApplyBottomBar(
                isApplied = isAppliedState,
                onApply = {
                    homeViewModel.applyToJob(job.id)
                    isAppliedState = true
                },
                onApplyAnimationEnd = onApplySuccess
            )
        }
    }
}

@Composable
fun DetailHeader(
    title: String,
    company: String,
    onBack: () -> Unit,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
        }
        
        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Text(
                title,
                style = Typography.titleLarge.copy(fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold),
                maxLines = 1
            )
            Text(
                company,
                style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp),
                maxLines = 1
            )
        }
        
        Row {
            IconButton(onClick = { /* Share */ }) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
            }
            IconButton(onClick = onBookmarkClick) {
                Icon(
                    if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = null,
                    tint = if (isBookmarked) PinkAccent else Color.White
                )
            }
        }
    }
}

@Composable
fun CompanyCard(job: Internship) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    job.company.take(2).uppercase(),
                    style = Typography.titleLarge.copy(color = Color.White)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(job.company, style = Typography.titleLarge.copy(color = Color.White))
                Text(job.jobType, style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.6f)))
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoTile(Modifier.weight(1f), Icons.Default.Payments, "Salary", job.salary)
            InfoTile(Modifier.weight(1f), Icons.Default.Work, "Job Type", job.jobType)
        }
    }
}

@Composable
fun InfoTile(modifier: Modifier, icon: ImageVector, label: String, value: String) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(12.dp)
    ) {
        Column {
            Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp))
            Text(value, style = Typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp))
        }
    }
}

@Composable
fun BenefitsGrid(job: Internship) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BenefitRow("Paid Time Off", job.pto)
        BenefitRow("Sick Time", job.sickTime)
        BenefitRow("Provident Fund (PF)", job.pf)
        
        if (job.benefits.isNotBlank()) {
            job.benefits.split(",").forEach { benefit ->
                BenefitRow(benefit.trim(), true)
            }
        }
    }
}

@Composable
fun BenefitRow(label: String, isAvailable: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (isAvailable) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (isAvailable) SuccessGreen else Color.White.copy(alpha = 0.2f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            label,
            style = Typography.bodyLarge.copy(
                color = if (isAvailable) Color.White else Color.White.copy(alpha = 0.4f),
                fontSize = 14.sp
            )
        )
    }
}

@Composable
fun ProfileInsightsContent(job: Internship) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        InsightItem(Icons.Default.School, "Education", job.education)
        InsightItem(Icons.Default.LocationOn, "Location", job.location)
        InsightItem(Icons.Default.Verified, "Category", job.category.uppercase())
    }
}

@Composable
fun InsightItem(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(label, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp))
            Text(value, style = Typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsContent(skills: List<String>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        skills.forEach { skill ->
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(skill, color = Color.White, style = Typography.labelLarge.copy(fontSize = 12.sp))
            }
        }
    }
}

@Composable
fun FullDescriptionContent(job: Internship) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        DescriptionSection("About Company", job.companyInfo)
        DescriptionSection("Job Location", job.location)
        DescriptionSection("Role Overview", job.roleOverview)
        
        Column {
            Text("Key Responsibilities", style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = Color.White))
            Spacer(modifier = Modifier.height(8.dp))
            job.responsibilities.split(",").forEach { resp ->
                Row(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text("•", color = PinkAccent, modifier = Modifier.padding(end = 8.dp))
                    Text(resp.trim(), style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp))
                }
            }
        }

        Column {
            Text("Must Have", style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = Color.White))
            Spacer(modifier = Modifier.height(8.dp))
            job.mustHave.split(",").forEach { item ->
                Row(modifier = Modifier.padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(item.trim(), style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp))
                }
            }
        }
    }
}

@Composable
fun DescriptionSection(title: String, content: String) {
    Column {
        Text(title, style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = Color.White))
        Spacer(modifier = Modifier.height(4.dp))
        Text(content, style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp))
    }
}

@Composable
fun DetailSection(title: String, color: Color, content: @Composable () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.width(4.dp).height(20.dp).background(color, RoundedCornerShape(2.dp)))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, style = Typography.titleLarge.copy(fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold))
        }
        Spacer(modifier = Modifier.height(16.dp))
        content()
    }
}

@Composable
fun ApplyBottomBar(isApplied: Boolean, onApply: () -> Unit, onApplyAnimationEnd: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        LaunchedEffect(isApplied) {
            if (isApplied) {
                delay(1200)
                onApplyAnimationEnd()
            }
        }

        val buttonColor by animateColorAsState(if (isApplied) SuccessGreen else Cream, label = "color")
        val buttonText = if (isApplied) "✓ Applied Successfully!" else "Apply for this Job"

        Button(
            onClick = onApply,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonColor,
                contentColor = if (isApplied) Color.White else DarkRed
            ),
            shape = RoundedCornerShape(12.dp),
            enabled = !isApplied
        ) {
            Text(
                buttonText,
                style = Typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
