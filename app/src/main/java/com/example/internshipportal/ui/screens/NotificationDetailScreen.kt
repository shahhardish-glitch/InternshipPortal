package com.example.internshipportal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.internshipportal.ui.components.AnimatedGradientBackground
import com.example.internshipportal.ui.components.GlassCard
import com.example.internshipportal.ui.theme.*
import com.example.internshipportal.viewmodel.HomeViewModel

@Composable
fun NotificationDetailScreen(
    notifId: Int,
    onBack: () -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    val notifications by homeViewModel.notifications.collectAsState()
    val notification = notifications.find { it.id == notifId }

    AnimatedGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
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
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    "Notification",
                    style = Typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
            }

            if (notification != null) {
                Box(modifier = Modifier.padding(24.dp)) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val icon = when (notification.type) {
                            "briefcase" -> Icons.Default.Work
                            "message" -> Icons.AutoMirrored.Filled.Message
                            else -> Icons.Default.CheckCircle
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    notification.title,
                                    style = Typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    notification.time,
                                    style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.5f))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            notification.message,
                            style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.8f), lineHeight = 24.sp)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = {
                                homeViewModel.deleteNotification(notification)
                                onBack()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ErrorRed.copy(alpha = 0.2f), contentColor = ErrorRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Delete Notification", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
