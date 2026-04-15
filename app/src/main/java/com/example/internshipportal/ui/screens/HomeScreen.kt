package com.example.internshipportal.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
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
import com.example.internshipportal.data.models.Internship
import com.example.internshipportal.data.models.NotificationEntity
import com.example.internshipportal.ui.components.*
import com.example.internshipportal.ui.theme.*
import com.example.internshipportal.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onNavigateToJobDetail: (String) -> Unit,
    onNavigateToNotificationDetail: (Int) -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    val internships by homeViewModel.filteredInternships.collectAsState()
    val searchQuery by homeViewModel.searchQuery.collectAsState()
    val locationQuery by homeViewModel.locationQuery.collectAsState()
    val selectedCategory by homeViewModel.selectedCategory.collectAsState()
    val showNotifications by homeViewModel.showNotifications.collectAsState()
    val notifications by homeViewModel.notifications.collectAsState()
    val unreadCount by homeViewModel.unreadNotifCount.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        val listState = rememberLazyListState()
        
        Column(modifier = Modifier.fillMaxSize()) {
            HomeStickyHeader(
                onNotificationClick = { homeViewModel.onNotificationClick() },
                searchQuery = searchQuery,
                onSearchChange = { homeViewModel.onSearchQueryChange(it) },
                locationQuery = locationQuery,
                onLocationChange = { homeViewModel.onLocationQueryChange(it) },
                unreadCount = unreadCount
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                item {
                    CategoryFilterSection(
                        selectedCategory = selectedCategory,
                        onCategorySelected = { homeViewModel.onCategorySelected(it) }
                    )
                }

                item {
                    JobsTitleSection(count = internships.size)
                }

                itemsIndexed(internships, key = { _, job -> job.id }) { index, job ->
                    Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                        InternshipCard(
                            job = job,
                            onClick = { onNavigateToJobDetail(job.id) },
                            onBookmarkClick = { homeViewModel.onBookmarkClick(job.id) }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showNotifications,
            enter = fadeIn() + scaleIn(transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 0f)),
            exit = fadeOut() + scaleOut(transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 0f)),
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            NotificationDropdown(
                notifications = notifications,
                unreadCount = unreadCount,
                onDismiss = { homeViewModel.onNotificationClick() },
                onMarkAsRead = { homeViewModel.markAsRead(it) },
                onDelete = { homeViewModel.deleteNotification(it) },
                onMarkAllRead = { homeViewModel.markAllRead() },
                onNotifClick = { 
                    homeViewModel.markAsRead(it.id)
                    onNavigateToNotificationDetail(it.id)
                }
            )
        }
    }
}

@Composable
fun HomeStickyHeader(
    onNotificationClick: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    locationQuery: String,
    onLocationChange: (String) -> Unit,
    unreadCount: Int
) {
    Surface(
        color = Color.White.copy(alpha = 0.15f),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💼", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "InternHub",
                        style = Typography.displayLarge.copy(fontSize = 24.sp, color = Color.White)
                    )
                }
                Box {
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier.background(Color.White.copy(0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                    }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .background(PinkAccent, CircleShape)
                                .border(2.dp, DarkestRed, CircleShape)
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(unreadCount.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Good Morning! 👋",
                style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Bold)
            )
            Text(
                "Find your dream internship",
                style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.7f))
            )

            Spacer(modifier = Modifier.height(20.dp))

            GlassTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = "Search job title or company...",
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            GlassTextField(
                value = locationQuery,
                onValueChange = onLocationChange,
                placeholder = "Enter city or locality...",
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) }
            )
        }
    }
}

@Composable
fun NotificationDropdown(
    notifications: List<NotificationEntity>,
    unreadCount: Int,
    onDismiss: () -> Unit,
    onMarkAsRead: (Int) -> Unit,
    onDelete: (NotificationEntity) -> Unit,
    onMarkAllRead: () -> Unit,
    onNotifClick: (NotificationEntity) -> Unit
) {
    Box(
        modifier = Modifier
            .padding(top = 90.dp, end = 24.dp)
            .width(320.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(NotifDark)
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Notifications", style = Typography.titleLarge.copy(fontSize = 18.sp, color = Color.White))
                    if (unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.background(PinkAccent, CircleShape).padding(horizontal = 6.dp)) {
                            Text(unreadCount.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                TextButton(onClick = onMarkAllRead) {
                    Text("Mark all read", style = Typography.labelLarge.copy(color = PinkAccent, fontSize = 12.sp))
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (notifications.isEmpty()) {
                Text("No notifications", color = Color.White.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 20.dp).align(Alignment.CenterHorizontally))
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(notifications) { notif ->
                        NotificationItem(
                            notification = notif,
                            onMarkAsRead = { onMarkAsRead(notif.id) },
                            onDelete = { onDelete(notif) },
                            onClick = { onNotifClick(notif) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: NotificationEntity,
    onMarkAsRead: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val icon = when(notification.type) {
        "briefcase" -> Icons.Default.Work
        "message" -> Icons.AutoMirrored.Filled.Message
        else -> Icons.Default.CheckCircle
    }
    
    Column(modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick() }
        .padding(vertical = 12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(if(notification.isRead) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if(notification.isRead) Color.White.copy(0.3f) else Color.White.copy(0.6f), modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(notification.title, style = Typography.bodyLarge.copy(color = if(notification.isRead) Color.White.copy(0.6f) else Color.White, fontWeight = FontWeight.Bold))
                    if (!notification.isRead) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.size(6.dp).background(PinkAccent, CircleShape))
                    }
                }
                Text(notification.message, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.6f)), maxLines = 2)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(notification.time, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp))
                    Row {
                        if (!notification.isRead) {
                            IconButton(onClick = { 
                                onMarkAsRead() 
                            }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Default.Check, contentDescription = "Mark as Read", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                            }
                        }
                        IconButton(onClick = { 
                            onDelete() 
                        }, modifier = Modifier.size(20.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.White.copy(0.3f), modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
    }
}

@Composable
fun CategoryFilterSection(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf("All", "Tech", "Design", "Marketing", "Business", "Finance")
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(categories) { category ->
            val isSelected = selectedCategory == category
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Cream else Color.White.copy(alpha = 0.2f))
                    .border(
                        1.dp,
                        if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.25f),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onCategorySelected(category) }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = category,
                    style = Typography.bodyLarge.copy(
                        color = if (isSelected) DarkRed else Color.White,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
fun JobsTitleSection(count: Int) {
    Row(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Jobs For You", style = Typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Black))
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .background(PinkAccent, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(count.toString(), style = Typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun InternshipCard(
    job: Internship,
    onClick: () -> Unit,
    onBookmarkClick: () -> Unit
) {
    val accentColor = when (job.category.lowercase()) {
        "tech" -> TechPurple
        "design" -> DesignPink
        "marketing" -> MarketingOrange
        "business" -> BusinessBlue
        "finance" -> FinanceEmerald
        else -> Color.White
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(100.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor)
                    .align(Alignment.CenterVertically)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(
                            job.title,
                            style = Typography.titleLarge.copy(fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            job.company,
                            style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                        )
                    }
                    IconButton(onClick = onBookmarkClick, modifier = Modifier.size(24.dp)) {
                        Icon(
                            if (job.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            tint = if (job.isBookmarked) PinkAccent else Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JobBadge(text = job.category.uppercase(), color = accentColor)
                    JobBadge(text = job.type, color = Color.White.copy(alpha = 0.2f))
                    JobBadge(text = job.duration, color = Color.White.copy(alpha = 0.2f))
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(job.location, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp))
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(job.salary, style = Typography.labelLarge.copy(color = DarkRed, fontWeight = FontWeight.Black, fontSize = 12.sp))
                    }
                }
            }
        }
    }
}

@Composable
fun JobBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, style = Typography.labelLarge.copy(color = Color.White, fontSize = 10.sp))
    }
}
