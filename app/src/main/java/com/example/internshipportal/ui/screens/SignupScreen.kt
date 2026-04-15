package com.example.internshipportal.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.internshipportal.ui.components.*
import com.example.internshipportal.ui.theme.*
import com.example.internshipportal.viewmodel.HomeViewModel

@Composable
fun SignupScreen(
    onNavigateToLogin: () -> Unit,
    onSignupSuccess: () -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedResumeUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        selectedResumeUri = uri
    }

    AnimatedGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            
            // Header: Sparkle + InternHub (Notification removed)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✨", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "InternHub",
                    style = Typography.titleLarge.copy(color = Color.White)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text(
                "Create Account",
                style = Typography.displayMedium.copy(color = Color.White)
            )
            Text(
                "Start your journey today 🚀",
                style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f))
            )

            Spacer(modifier = Modifier.height(32.dp))

            GlassCard {
                GlassTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = "Full Name",
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                GlassTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "Email Address",
                    leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                GlassTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    placeholder = "Mobile Number",
                    leadingIcon = { 
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 12.dp)) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+91", color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                GlassTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Password",
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()
                )

                Spacer(modifier = Modifier.height(16.dp))
                PasswordStrengthBar(password)
                Spacer(modifier = Modifier.height(16.dp))
                PasswordRulesList(password)

                Spacer(modifier = Modifier.height(24.dp))
                
                // Resume upload (Optional)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .border(1.dp, if (selectedResumeUri != null) SuccessGreen.copy(0.5f) else Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .background(if (selectedResumeUri != null) SuccessGreen.copy(0.1f) else Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .clickable { launcher.launch(arrayOf("application/pdf", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (selectedResumeUri != null) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen)
                            Text("Resume Selected", style = Typography.labelLarge.copy(color = SuccessGreen))
                            Text(selectedResumeUri!!.path?.split("/")?.last() ?: "resume.pdf", fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
                        } else {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
                            Text("Upload Resume (Optional)", style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.7f)))
                            Text("PDF, DOC, DOCX up to 5MB", fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                PrimaryCTAButton(
                    text = "Sign Up", 
                    onClick = {
                        // Validation logic
                        val passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$".toRegex()
                        if (fullName.isNotEmpty() && email.contains("@") && password.matches(passwordRegex)) {
                            homeViewModel.registerUser(
                                fullName = fullName,
                                email = email,
                                phone = mobile,
                                password = password
                            )
                            onSignupSuccess()
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Already have an account? ", color = Color.White.copy(alpha = 0.7f))
                Text(
                    "Login",
                    modifier = Modifier.clickable { onNavigateToLogin() },
                    style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
