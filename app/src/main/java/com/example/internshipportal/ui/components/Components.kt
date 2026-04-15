package com.example.internshipportal.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.internshipportal.ui.theme.*

@Composable
fun AnimatedGradientBackground(content: @Composable () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "gradient")
    
    val colorState1 by infiniteTransition.animateColor(
        initialValue = DeepRed,
        targetValue = MediumRed,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "c1"
    )
    
    val colorState2 by infiniteTransition.animateColor(
        initialValue = DarkRed,
        targetValue = DarkestRed,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "c2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colorState1, colorState2)))
    ) {
        content()
    }
}

fun Modifier.animatedPress() = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "scale"
    )
    this.scale(scale)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(cornerRadius), ambientColor = Color.Black.copy(0.2f))
            .clip(RoundedCornerShape(cornerRadius))
            .background(GlassWhite)
            .border(1.dp, GlassBorder, RoundedCornerShape(cornerRadius))
            .padding(16.dp)
    ) {
        Column {
            content()
        }
    }
}

@Composable
fun PrimaryCTAButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .animatedPress(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Cream,
            contentColor = DarkRed,
            disabledContainerColor = Cream.copy(alpha = 0.5f)
        ),
        enabled = enabled
    ) {
        Text(
            text = text,
            style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = DarkRed)
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .animatedPress(),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White.copy(alpha = 0.2f),
            contentColor = Color.White
        )
    ) {
        Text(text = text, style = Typography.bodyLarge.copy(color = Color.White))
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isError) ErrorRed else if (isFocused) Color.White.copy(0.7f) else Color.White.copy(0.3f),
        label = "border"
    )

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = Color.White.copy(alpha = 0.4f)) },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            isError = isError,
            visualTransformation = visualTransformation,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.White.copy(0.7f),
                unfocusedBorderColor = Color.White.copy(0.3f),
                focusedContainerColor = Color.White.copy(alpha = 0.2f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.2f),
                cursorColor = Color.White,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                errorBorderColor = ErrorRed
            )
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color(0xFFFECACA),
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun PasswordStrengthBar(password: String) {
    val strength = when {
        password.isEmpty() -> 0f
        password.length < 6 -> 0.3f
        password.length < 10 -> 0.6f
        else -> 1f
    }
    val color = when {
        strength < 0.4f -> ErrorRed
        strength < 0.7f -> Color(0xFFF97316) // Orange
        else -> SuccessGreen
    }
    
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Strength", style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.5f)))
            Text(
                if (strength < 0.4f) "Weak" else if (strength < 0.7f) "Medium" else "Strong",
                style = Typography.labelLarge.copy(color = color)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { strength },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = color,
            trackColor = Color.White.copy(alpha = 0.1f),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
fun PasswordRulesList(password: String) {
    val rules = listOf(
        "At least 8 characters" to (password.length >= 8),
        "1 uppercase letter (A-Z)" to password.any { it.isUpperCase() },
        "1 lowercase letter (a-z)" to password.any { it.isLowerCase() },
        "1 special character (!@#$...)" to password.any { !it.isLetterOrDigit() },
        "1 number (1,2,3,...)" to password.any { it.isDigit() }
    )
    
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        rules.forEach { (rule, isValid) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (isValid) Icons.Default.CheckCircle else Icons.Default.Circle,
                    contentDescription = null,
                    tint = if (isValid) SuccessGreen else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    rule,
                    style = Typography.labelLarge.copy(
                        color = if (isValid) SuccessGreen else Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                )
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

@Composable
fun NotificationItem(
    notification: com.example.internshipportal.data.models.NotificationEntity,
    onMarkAsRead: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val icon = when(notification.type) {
        "briefcase" -> Icons.Default.Work
        "message" -> Icons.Default.Message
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
                            IconButton(onClick = onMarkAsRead, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Default.Check, contentDescription = "Mark as Read", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                            }
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(20.dp)) {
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
