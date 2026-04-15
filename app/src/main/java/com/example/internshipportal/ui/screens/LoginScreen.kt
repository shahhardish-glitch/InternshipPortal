package com.example.internshipportal.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.internshipportal.ui.components.*
import com.example.internshipportal.ui.theme.*
import com.example.internshipportal.viewmodel.HomeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onNavigateToSignup: () -> Unit,
    onLoginSuccess: () -> Unit,
    onAdminLoginSuccess: () -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    var isForgotPasswordMode by remember { mutableStateOf(false) }

    AnimatedGradientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!isForgotPasswordMode) {
                LoginContent(
                    onNavigateToSignup = onNavigateToSignup,
                    onLoginSuccess = onLoginSuccess,
                    onAdminLoginSuccess = onAdminLoginSuccess,
                    onForgotPassword = { isForgotPasswordMode = true },
                    homeViewModel = homeViewModel
                )
            } else {
                ForgotPasswordContent(
                    onBack = { isForgotPasswordMode = false }
                )
            }
        }
    }
}

@Composable
fun LoginContent(
    onNavigateToSignup: () -> Unit,
    onLoginSuccess: () -> Unit,
    onAdminLoginSuccess: () -> Unit,
    onForgotPassword: () -> Unit,
    homeViewModel: HomeViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var loginError by remember { mutableStateOf<String?>(null) }
    
    val coroutineScope = rememberCoroutineScope()
    val shakeOffset = remember { Animatable(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("💼", fontSize = 40.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                "InternHub",
                style = Typography.displayLarge.copy(fontSize = 28.sp, color = Color.White)
            )
        }

        Spacer(modifier = Modifier.height(48.dp))
        Text(
            "Welcome Back! 👋",
            style = Typography.displayMedium.copy(color = Color.White)
        )
        Text(
            "Your dream internship awaits",
            style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f))
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (loginError != null) {
            Text(
                text = loginError!!,
                color = ErrorRed,
                style = Typography.labelLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        GlassCard(
            modifier = Modifier.offset(x = shakeOffset.value.dp)
        ) {
            GlassTextField(
                value = email,
                onValueChange = { email = it; emailError = null; loginError = null },
                placeholder = "Email Address",
                leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) },
                isError = emailError != null,
                errorMessage = emailError
            )

            Spacer(modifier = Modifier.height(20.dp))

            GlassTextField(
                value = password,
                onValueChange = { password = it; passwordError = null; loginError = null },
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
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = passwordError != null,
                errorMessage = passwordError
            )

            Spacer(modifier = Modifier.height(16.dp))
            PasswordRulesList(password)

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "Forgot Password?",
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { onForgotPassword() },
                style = Typography.labelLarge.copy(color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.SemiBold)
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryCTAButton(
                text = "Login",
                onClick = {
                    var hasError = false
                    if (!email.contains("@")) {
                        emailError = "Invalid email format"
                        hasError = true
                    }
                    
                    val passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$".toRegex()
                    if (!password.matches(passwordRegex)) {
                        passwordError = "Password doesn't meet requirements"
                        hasError = true
                    }

                    if (hasError) {
                        coroutineScope.launch {
                            repeat(3) {
                                shakeOffset.animateTo(10f, spring(stiffness = Spring.StiffnessHigh))
                                shakeOffset.animateTo(-10f, spring(stiffness = Spring.StiffnessHigh))
                            }
                            shakeOffset.animateTo(0f)
                        }
                    } else {
                        coroutineScope.launch {
                            if (email == "admin@internhub.com" && password == "Admin@123") {
                                onAdminLoginSuccess()
                            } else {
                                val success = homeViewModel.loginUser(email, password)
                                if (success) {
                                    onLoginSuccess()
                                } else {
                                    loginError = "Invalid email or password"
                                    repeat(3) {
                                        shakeOffset.animateTo(10f, spring(stiffness = Spring.StiffnessHigh))
                                        shakeOffset.animateTo(-10f, spring(stiffness = Spring.StiffnessHigh))
                                    }
                                    shakeOffset.animateTo(0f)
                                }
                            }
                        }
                    }
                }
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Don\'t have an account? ", color = Color.White.copy(alpha = 0.7f))
            Text(
                "Sign Up",
                modifier = Modifier.clickable { onNavigateToSignup() },
                style = Typography.bodyLarge.copy(fontWeight = FontWeight.Black, color = Color.White)
            )
        }
    }
}

@Composable
fun ForgotPasswordContent(onBack: () -> Unit) {
    var step by remember { mutableIntStateOf(1) }
    
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 16.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(GlassWhite)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Step Progress
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StepCircle(1, step)
            HorizontalDivider(modifier = Modifier.weight(1f).padding(horizontal = 8.dp), color = if (step > 1) SuccessGreen else Color.White.copy(0.2f))
            StepCircle(2, step)
            HorizontalDivider(modifier = Modifier.weight(1f).padding(horizontal = 8.dp), color = if (step > 2) SuccessGreen else Color.White.copy(0.2f))
            StepCircle(3, step)
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (targetState > initialState) {
                    slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                } else {
                    slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                }
            }, label = "step"
        ) { currentStep ->
            when (currentStep) {
                1 -> EnterEmailStep(onNext = { step = 2 })
                2 -> EnterOTPStep(onNext = { step = 3 })
                3 -> ResetPasswordStep(onNext = { step = 4 })
                4 -> SuccessStep(onBackToLogin = onBack)
            }
        }
    }
}

@Composable
fun StepCircle(index: Int, currentStep: Int) {
    val isDone = currentStep > index
    val isActive = currentStep == index
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (isDone) SuccessGreen else if (isActive) Color.White else Color.White.copy(alpha = 0.1f))
            .border(1.dp, if (isActive) Color.White else Color.Transparent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isDone) {
            Icon(Icons.Default.Check, contentDescription = null, tint = DeepRed, modifier = Modifier.size(18.dp))
        } else {
            Text(index.toString(), color = if (isActive) DeepRed else Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun EnterEmailStep(onNext: () -> Unit) {
    var email by remember { mutableStateOf("") }
    Column {
        Icon(Icons.Default.Mail, contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text("Forgot Password?", style = Typography.displayMedium.copy(color = Color.White))
        Text("Enter your registered email to receive an OTP code.", style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f)))
        Spacer(modifier = Modifier.height(40.dp))
        GlassTextField(value = email, onValueChange = { email = it }, placeholder = "Email Address")
        Spacer(modifier = Modifier.height(32.dp))
        PrimaryCTAButton(text = "Send OTP Code", onClick = onNext)
    }
}

@Composable
fun EnterOTPStep(onNext: () -> Unit) {
    var timeLeft by remember { mutableIntStateOf(30) }
    
    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
    }

    Column {
        Icon(Icons.Default.VpnKey, contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text("Verification", style = Typography.displayMedium.copy(color = Color.White))
        Text("Enter the 6-digit code sent to your email.", style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f)))
        Spacer(modifier = Modifier.height(40.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(6) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassWhite)
                        .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            if(timeLeft > 0) "Resend code in ${timeLeft}s" else "Didn\'t receive code? Resend",
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable(enabled = timeLeft == 0) { timeLeft = 30 },
            color = if(timeLeft > 0) Color.White.copy(alpha = 0.5f) else Color.White,
            style = Typography.labelLarge
        )
        Spacer(modifier = Modifier.height(32.dp))
        PrimaryCTAButton(text = "Verify & Proceed", onClick = onNext)
    }
}

@Composable
fun ResetPasswordStep(onNext: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    Column {
        Icon(Icons.Default.LockReset, contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text("New Password", style = Typography.displayMedium.copy(color = Color.White))
        Text("Set a strong password for your account security.", style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f)))
        Spacer(modifier = Modifier.height(40.dp))
        GlassTextField(value = password, onValueChange = { password = it }, placeholder = "New Password", visualTransformation = PasswordVisualTransformation())
        Spacer(modifier = Modifier.height(16.dp))
        GlassTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, placeholder = "Confirm Password", visualTransformation = PasswordVisualTransformation())
        Spacer(modifier = Modifier.height(32.dp))
        PrimaryCTAButton(text = "Reset Password", onClick = onNext)
    }
}

@Composable
fun SuccessStep(onBackToLogin: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(40.dp))
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(100.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Text("Success! 🎉", style = Typography.displayMedium.copy(color = Color.White))
        Text("Your password has been reset successfully.", textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = Typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f)))
        Spacer(modifier = Modifier.height(48.dp))
        PrimaryCTAButton(text = "Proceed to Login", onClick = onBackToLogin)
    }
}
