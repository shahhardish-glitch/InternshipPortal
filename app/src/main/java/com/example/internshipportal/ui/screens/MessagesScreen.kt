package com.example.internshipportal.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.internshipportal.ui.components.*
import com.example.internshipportal.ui.theme.*
import com.example.internshipportal.viewmodel.HomeViewModel
import com.example.internshipportal.data.models.MessageEntity

@Composable
fun MessagesScreen(
    homeViewModel: HomeViewModel = viewModel()
) {
    var selectedConversation by remember { mutableStateOf<ConversationData?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(modifier = Modifier.height(40.dp))
            Text("Messages", style = Typography.displayLarge.copy(fontSize = 32.sp, color = Color.White))
            
            Spacer(modifier = Modifier.height(24.dp))
            
            GlassTextField(
                value = "",
                onValueChange = {},
                placeholder = "Search messages...",
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            val conversations = listOf(
                ConversationData("1", "PixelCraft", "Your portfolio is impressive!", "2m ago", 1, true),
                ConversationData("2", "Incipientinfo", "When can you join us?", "1h ago", 0, true),
                ConversationData("3", "GrowthHive", "Thank you for applying.", "Yesterday", 0, false)
            )
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(conversations) { convo ->
                    ConversationRow(convo) { selectedConversation = convo }
                }
            }
        }
        
        AnimatedVisibility(
            visible = selectedConversation != null,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
        ) {
            if (selectedConversation != null) {
                ChatView(
                    conversation = selectedConversation!!, 
                    onBack = { selectedConversation = null },
                    homeViewModel = homeViewModel
                )
            }
        }
    }
}

data class ConversationData(
    val id: String,
    val name: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int,
    val isOnline: Boolean
)

@Composable
fun ConversationRow(convo: ConversationData, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp)) {
                Box(
                    modifier = Modifier.fillMaxSize().clip(CircleShape).background(Brush.linearGradient(listOf(TechPurple, PinkAccent))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(convo.name.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                }
                if (convo.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen)
                            .border(2.dp, DarkestRed, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(convo.name, style = Typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    Text(convo.time, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp))
                }
                Text(convo.lastMessage, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.7f)), maxLines = 1)
            }
            
            if (convo.unreadCount > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(PinkAccent), contentAlignment = Alignment.Center) {
                    Text(convo.unreadCount.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ChatView(conversation: ConversationData, onBack: () -> Unit, homeViewModel: HomeViewModel) {
    var messageText by remember { mutableStateOf("") }
    val messages by homeViewModel.getMessages(conversation.id).collectAsState(initial = emptyList())

    Box(modifier = Modifier.fillMaxSize().background(DarkestRed)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Surface(
                color = Color.White.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).padding(top = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Brush.linearGradient(listOf(TechPurple, PinkAccent))), contentAlignment = Alignment.Center) {
                        Text(conversation.name.take(2).uppercase(), color = Color.White, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(conversation.name, style = Typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                        Text(if (conversation.isOnline) "Online" else "Offline", style = Typography.labelLarge.copy(color = if (conversation.isOnline) SuccessGreen else Color.White.copy(alpha = 0.5f), fontSize = 12.sp))
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color.White)
                    }
                }
            }
            
            // Messages
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item { MessageBubble(text = "Hello! We saw your application.", isMine = false, time = "10:30 AM") }
                
                items(messages) { msg ->
                    MessageBubble(text = msg.text, isMine = msg.isMine, time = "Now")
                }
            }
            
            // Input
            Surface(
                color = Color.White.copy(alpha = 0.05f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp).padding(bottom = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(28.dp)).background(Color.White.copy(alpha = 0.1f)).padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        BasicTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            textStyle = Typography.bodyLarge.copy(color = Color.White),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                if (messageText.isEmpty()) {
                                    Text("Type a message...", color = Color.White.copy(alpha = 0.4f))
                                }
                                innerTextField()
                            }
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (messageText.isNotEmpty()) Cream else Color.White.copy(alpha = 0.1f))
                            .clickable { 
                                if (messageText.isNotEmpty()) {
                                    homeViewModel.sendMessage(conversation.id, messageText)
                                    messageText = "" 
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = if (messageText.isNotEmpty()) DarkRed else Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(text: String, isMine: Boolean, time: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isMine) 16.dp else 0.dp,
                    bottomEnd = if (isMine) 0.dp else 16.dp
                ))
                .background(if (isMine) Color.White else Color.White.copy(alpha = 0.1f))
                .padding(12.dp)
        ) {
            Text(
                text = text,
                color = if (isMine) TechPurple else Color.White,
                style = Typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
            )
        }
        Text(time, style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp), modifier = Modifier.padding(top = 4.dp))
    }
}
