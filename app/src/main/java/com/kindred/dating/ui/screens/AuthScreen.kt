package com.kindred.dating.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kindred.dating.model.UserRole
import com.kindred.dating.ui.theme.CoralPrimary

private enum class AuthStep {
    WELCOME,
    GENDER_SELECT,
    CREDENTIALS,
    OTP_VERIFY,
    REFERRAL_CODE,
    ADMIN_LOGIN
}

@Composable
fun AuthScreen(
    onSignIn: (emailOrPhone: String, isSignUp: Boolean, role: UserRole, referralCode: String) -> Unit,
    onDemoSignIn: (UserRole) -> Unit
) {
    var currentStep by remember { mutableStateOf(AuthStep.WELCOME) }
    var isSignUp by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }
    var referralCode by remember { mutableStateOf("") }
    var usePhoneOtp by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var adminEmail by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var adminPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val gradient = Brush.verticalGradient(
        colors = listOf(
            CoralPrimary.copy(alpha = 0.14f),
            MaterialTheme.colorScheme.background
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(CoralPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (currentStep == AuthStep.ADMIN_LOGIN) {
                        Icons.Rounded.AdminPanelSettings
                    } else {
                        Icons.Rounded.Favorite
                    },
                    contentDescription = "Kindred Logo",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (currentStep == AuthStep.ADMIN_LOGIN) "Kindred Admin" else "Kindred",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = if (currentStep == AuthStep.ADMIN_LOGIN) {
                    "Restricted administration portal"
                } else {
                    "Meaningful connections, crafted for you"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    label = "auth_step_transition"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        when (step) {
                            AuthStep.WELCOME -> {
                                Text(
                                    text = "Welcome",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Choose how you would like to continue.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(22.dp))

                                Button(
                                    onClick = {
                                        isSignUp = true
                                        errorMessage = null
                                        currentStep = AuthStep.GENDER_SELECT
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                                ) {
                                    Text(
                                        text = "Create Account",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedButton(
                                    onClick = {
                                        isSignUp = false
                                        errorMessage = null
                                        currentStep = AuthStep.GENDER_SELECT
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = "Sign In",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            AuthStep.GENDER_SELECT -> {
                                StepHeader(
                                    stepNumber = 1,
                                    totalSteps = if (isSignUp) 3 else 2,
                                    title = if (isSignUp) "Select your gender" else "Sign in as",
                                    subtitle = "We tailor your dashboard and wallet to your profile.",
                                    onBack = {
                                        errorMessage = null
                                        currentStep = AuthStep.WELCOME
                                    }
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                GenderOptionCard(
                                    title = "Male",
                                    subtitle = "Chat & video call access",
                                    icon = Icons.Rounded.Male,
                                    selected = selectedRole == UserRole.MALE,
                                    onClick = {
                                        selectedRole = UserRole.MALE
                                        errorMessage = null
                                        currentStep = AuthStep.CREDENTIALS
                                    }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                GenderOptionCard(
                                    title = "Female",
                                    subtitle = "Earn rewards & manage payouts",
                                    icon = Icons.Rounded.Female,
                                    selected = selectedRole == UserRole.FEMALE,
                                    onClick = {
                                        selectedRole = UserRole.FEMALE
                                        errorMessage = null
                                        currentStep = AuthStep.CREDENTIALS
                                    }
                                )
                            }

                            AuthStep.CREDENTIALS -> {
                                val role = selectedRole ?: UserRole.MALE
                                StepHeader(
                                    stepNumber = 2,
                                    totalSteps = if (isSignUp && role == UserRole.MALE) 3 else 2,
                                    title = if (isSignUp) "Create ${role.label} Account" else "${role.label} Sign In",
                                    subtitle = "Enter your mobile number or email to continue.",
                                    onBack = {
                                        errorMessage = null
                                        currentStep = AuthStep.GENDER_SELECT
                                    }
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    SegmentedButton(
                                        selected = usePhoneOtp,
                                        onClick = {
                                            usePhoneOtp = true
                                            errorMessage = null
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                                    ) {
                                        Text("Phone OTP")
                                    }
                                    SegmentedButton(
                                        selected = !usePhoneOtp,
                                        onClick = {
                                            usePhoneOtp = false
                                            errorMessage = null
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                                    ) {
                                        Text("Email")
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                if (usePhoneOtp) {
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { input ->
                                            phone = input.filter { it.isDigit() }.take(10)
                                            errorMessage = null
                                        },
                                        label = { Text("Mobile number (+91)") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Phone, contentDescription = null)
                                        },
                                        prefix = { Text("+91 ") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Phone,
                                            imeAction = ImeAction.Done
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = {
                                            email = it
                                            errorMessage = null
                                        },
                                        label = { Text("Email address") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Email, contentDescription = null)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Email,
                                            imeAction = ImeAction.Next
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = {
                                            password = it
                                            errorMessage = null
                                        },
                                        label = { Text("Password") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Lock, contentDescription = null)
                                        },
                                        trailingIcon = {
                                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                                Icon(
                                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                    contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                                )
                                            }
                                        },
                                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Password,
                                            imeAction = ImeAction.Done
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (errorMessage != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = errorMessage!!,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Button(
                                    onClick = {
                                        if (usePhoneOtp) {
                                            if (phone.length != 10) {
                                                errorMessage = "Enter a valid 10-digit mobile number."
                                            } else {
                                                errorMessage = null
                                                otpCode = ""
                                                currentStep = AuthStep.OTP_VERIFY
                                            }
                                        } else {
                                            val trimmed = email.trim()
                                            when {
                                                trimmed.isEmpty() || !trimmed.contains("@") -> {
                                                    errorMessage = "Please enter a valid email address."
                                                }
                                                password.length < 6 -> {
                                                    errorMessage = "Password must be at least 6 characters."
                                                }
                                                isSignUp && role == UserRole.MALE -> {
                                                    errorMessage = null
                                                    currentStep = AuthStep.REFERRAL_CODE
                                                }
                                                else -> onSignIn(trimmed, isSignUp, role, "")
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                                ) {
                                    Text(
                                        text = if (usePhoneOtp) "Send OTP" else "Continue",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HorizontalDivider(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "  or  ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    HorizontalDivider(modifier = Modifier.weight(1f))
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = { onDemoSignIn(role) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Quick Demo (${role.label})")
                                }
                            }

                            AuthStep.OTP_VERIFY -> {
                                val role = selectedRole ?: UserRole.MALE
                                StepHeader(
                                    stepNumber = 2,
                                    totalSteps = if (isSignUp && role == UserRole.MALE) 3 else 2,
                                    title = "Verify OTP",
                                    subtitle = "Enter the 6-digit code sent to +91 $phone.",
                                    onBack = {
                                        errorMessage = null
                                        currentStep = AuthStep.CREDENTIALS
                                    }
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                OutlinedTextField(
                                    value = otpCode,
                                    onValueChange = { input ->
                                        otpCode = input.filter { it.isDigit() }.take(6)
                                        errorMessage = null
                                    },
                                    label = { Text("6-digit OTP") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Sms, contentDescription = null)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.NumberPassword,
                                        imeAction = ImeAction.Done
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (errorMessage != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = errorMessage!!,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Button(
                                    onClick = {
                                        if (otpCode.length != 6) {
                                            errorMessage = "Enter the 6-digit OTP."
                                        } else if (isSignUp && role == UserRole.MALE) {
                                            errorMessage = null
                                            currentStep = AuthStep.REFERRAL_CODE
                                        } else {
                                            onSignIn("+91$phone", isSignUp, role, "")
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                                ) {
                                    Text(
                                        text = if (isSignUp && role == UserRole.MALE) "Verify & Continue" else "Verify & Enter",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            AuthStep.REFERRAL_CODE -> {
                                val identifier = if (usePhoneOtp) "+91$phone" else email.trim()
                                StepHeader(
                                    stepNumber = 3,
                                    totalSteps = 3,
                                    title = "Referral Code",
                                    subtitle = "Have a friend's referral code? Get 60 free chat minutes.",
                                    onBack = {
                                        errorMessage = null
                                        currentStep = if (usePhoneOtp) AuthStep.OTP_VERIFY else AuthStep.CREDENTIALS
                                    }
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                OutlinedTextField(
                                    value = referralCode,
                                    onValueChange = { referralCode = it.uppercase().take(12) },
                                    label = { Text("Referral code (optional)") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                Button(
                                    onClick = {
                                        onSignIn(identifier, true, UserRole.MALE, referralCode)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                                ) {
                                    Text(
                                        text = if (referralCode.isNotBlank()) "Apply & Create Account" else "Skip & Create Account",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            AuthStep.ADMIN_LOGIN -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(onClick = {
                                        errorMessage = null
                                        currentStep = AuthStep.WELCOME
                                    }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Back"
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Admin Sign In",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = adminEmail,
                                    onValueChange = {
                                        adminEmail = it
                                        errorMessage = null
                                    },
                                    label = { Text("Admin email") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Email, contentDescription = null)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Next
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = adminPassword,
                                    onValueChange = {
                                        adminPassword = it
                                        errorMessage = null
                                    },
                                    label = { Text("Admin password") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Lock, contentDescription = null)
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { adminPasswordVisible = !adminPasswordVisible }) {
                                            Icon(
                                                imageVector = if (adminPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = if (adminPasswordVisible) "Hide password" else "Show password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (adminPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (errorMessage != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = errorMessage!!,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Button(
                                    onClick = {
                                        val trimmed = adminEmail.trim()
                                        when {
                                            trimmed.isEmpty() || !trimmed.contains("@") -> {
                                                errorMessage = "Please enter a valid admin email."
                                            }
                                            adminPassword.length < 6 -> {
                                                errorMessage = "Password must be at least 6 characters."
                                            }
                                            else -> onSignIn(trimmed, false, UserRole.ADMIN, "")
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                                ) {
                                    Text(
                                        text = "Sign In to Admin",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = { onDemoSignIn(UserRole.ADMIN) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Quick Demo (Admin)")
                                }
                            }
                        }
                    }
                }
            }

            if (currentStep == AuthStep.WELCOME) {
                Spacer(modifier = Modifier.height(20.dp))
                TextButton(
                    onClick = {
                        errorMessage = null
                        currentStep = AuthStep.ADMIN_LOGIN
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Admin Portal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StepHeader(
    stepNumber: Int,
    totalSteps: Int,
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Step $stepNumber of $totalSteps",
                style = MaterialTheme.typography.labelMedium,
                color = CoralPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { stepNumber.toFloat() / totalSteps.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = CoralPrimary
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GenderOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) CoralPrimary else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) CoralPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CoralPrimary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = CoralPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
