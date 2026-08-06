package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AuthMode
import com.example.ui.components.StyledTextField
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    authMode: AuthMode,
    errorMessage: String?,
    successMessage: String?,
    isLoading: Boolean,
    generatedOtp: String?,
    onLoginSubmit: (String, String, Boolean) -> Unit,
    onRegisterSubmit: (String, String, String, String, String, String) -> Unit,
    onRequestOtp: (String) -> Unit,
    onVerifyOtpAndReset: (String, String) -> Unit,
    onSwitchMode: (AuthMode) -> Unit
) {
    val scrollState = rememberScrollState()

    // Form inputs
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("United States") }
    var referralCode by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }
    var passwordVisible by remember { mutableStateOf(false) }

    // OTP Timer
    var timerSeconds by remember { mutableIntStateOf(60) }
    var canResendOtp by remember { mutableStateOf(false) }

    LaunchedEffect(authMode) {
        if (authMode == AuthMode.OTP_VERIFY) {
            timerSeconds = 60
            canResendOtp = false
            while (timerSeconds > 0) {
                delay(1000L)
                timerSeconds--
            }
            canResendOtp = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Brand Logo Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = Icons.Default.MilitaryTech,
                    contentDescription = "Logo",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "RewardHub Pro",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = EmeraldLight,
                letterSpacing = 1.sp
            )

            Text(
                text = "Premium Verified Rewards Platform",
                fontSize = 12.sp,
                color = TextMuted,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Error / Success banners
            if (!errorMessage.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoseError.copy(alpha = 0.15f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = errorMessage,
                        fontSize = 12.sp,
                        color = RoseError,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (!successMessage.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldSuccess.copy(alpha = 0.15f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = successMessage,
                        fontSize = 12.sp,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Mode Forms
            when (authMode) {
                AuthMode.LOGIN -> {
                    Text(
                        text = "Sign In to Your Account",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    StyledTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email Address",
                        leadingIcon = Icons.Default.Email,
                        testTag = "login_email_input"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    StyledTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        leadingIcon = Icons.Default.Lock,
                        testTag = "login_password_input",
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = TextMuted
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = EmeraldPrimary,
                                    uncheckedColor = TextMuted
                                ),
                                modifier = Modifier.testTag("remember_me_checkbox")
                            )
                            Text(text = "Remember Me", fontSize = 12.sp, color = TextPrimary)
                        }

                        Text(
                            text = "Forgot Password?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight,
                            modifier = Modifier
                                .testTag("forgot_password_link")
                                .clickable { onSwitchMode(AuthMode.FORGOT_PASSWORD) }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { onLoginSubmit(email, password, rememberMe) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_submit_button"),
                        enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = DarkBackground),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = DarkBackground)
                        } else {
                            Text(text = "SIGN IN", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Demo Login Quick Action
                    OutlinedButton(
                        onClick = { onLoginSubmit("demo@rewardhub.pro", "password123", true) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("quick_demo_login_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(text = "Quick Demo Login (Alex Vance)", fontSize = 12.sp, color = GoldLight)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Don't have an account? ", fontSize = 13.sp, color = TextMuted)
                        Text(
                            text = "Register Now",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight,
                            modifier = Modifier
                                .testTag("go_to_register_link")
                                .clickable { onSwitchMode(AuthMode.REGISTER) }
                        )
                    }
                }

                AuthMode.REGISTER -> {
                    Text(
                        text = "Create New Account",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Get Instant $5.00 Sign-up Welcome Bonus!", fontSize = 12.sp, color = EmeraldSuccess, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(16.dp))

                    StyledTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Full Name",
                        leadingIcon = Icons.Default.Person,
                        testTag = "register_name_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    StyledTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email Address",
                        leadingIcon = Icons.Default.Email,
                        testTag = "register_email_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    StyledTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Phone Number",
                        leadingIcon = Icons.Default.Phone,
                        testTag = "register_phone_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    StyledTextField(
                        value = country,
                        onValueChange = { country = it },
                        label = "Country",
                        leadingIcon = Icons.Default.Public,
                        testTag = "register_country_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    StyledTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        leadingIcon = Icons.Default.Lock,
                        testTag = "register_password_input",
                        visualTransformation = PasswordVisualTransformation()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    StyledTextField(
                        value = referralCode,
                        onValueChange = { referralCode = it },
                        label = "Referral Code (Optional)",
                        leadingIcon = Icons.Default.Badge,
                        testTag = "register_referral_input"
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { onRegisterSubmit(name, email, phone, country, password, referralCode) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("register_submit_button"),
                        enabled = !isLoading && name.isNotBlank() && email.isNotBlank() && password.length >= 6,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkBackground),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = DarkBackground)
                        } else {
                            Text(text = "REGISTER & CLAIM $5.00", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Already registered? ", fontSize = 13.sp, color = TextMuted)
                        Text(
                            text = "Sign In",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight,
                            modifier = Modifier
                                .testTag("go_to_login_link")
                                .clickable { onSwitchMode(AuthMode.LOGIN) }
                        )
                    }
                }

                AuthMode.FORGOT_PASSWORD -> {
                    Text(
                        text = "Reset Your Password",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Enter your registered email address below. We'll send you a 6-digit OTP code.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    StyledTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email Address",
                        leadingIcon = Icons.Default.Email,
                        testTag = "forgot_email_input"
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { onRequestOtp(email) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("request_otp_button"),
                        enabled = !isLoading && email.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkBackground),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(text = "SEND 6-DIGIT OTP", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Back to Login",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        modifier = Modifier
                            .testTag("back_to_login_from_forgot")
                            .clickable { onSwitchMode(AuthMode.LOGIN) }
                    )
                }

                AuthMode.OTP_VERIFY -> {
                    Text(
                        text = "Enter 6-Digit OTP Code",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    if (generatedOtp != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "DEMO MODE OTP CODE: $generatedOtp",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = GoldLight
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    StyledTextField(
                        value = otpCode,
                        onValueChange = { if (it.length <= 6) otpCode = it },
                        label = "6-Digit OTP Code",
                        leadingIcon = Icons.Default.Key,
                        testTag = "otp_code_input"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    StyledTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = "New Password",
                        leadingIcon = Icons.Default.Lock,
                        testTag = "new_password_input",
                        visualTransformation = PasswordVisualTransformation()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (timerSeconds > 0) "Resend in ${timerSeconds}s" else "Code expired",
                            fontSize = 12.sp,
                            color = TextMuted
                        )

                        Text(
                            text = "Resend OTP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canResendOtp) GoldLight else TextMuted,
                            modifier = Modifier
                                .testTag("resend_otp_button")
                                .clickable(enabled = canResendOtp) { onRequestOtp(email) }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { onVerifyOtpAndReset(otpCode, newPassword) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("verify_otp_submit_button"),
                        enabled = !isLoading && otpCode.length == 6 && newPassword.length >= 6,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkBackground),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(text = "RESET PASSWORD & SIGN IN", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
