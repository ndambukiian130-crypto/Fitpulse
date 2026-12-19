package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.data.model.FitnessLevel
import com.example.data.model.UserPreferences
import com.example.data.model.WeightUnit
import com.example.ui.components.AnimatedHeroShowcase
import com.example.ui.components.AthleticOutlinedButton
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RedAlert
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private enum class OnboardingStep {
    AUTH,
    PROFILE_SETUP,
    SAFETY_DISCLAIMER,
}

@Composable
fun OnboardingAuthScreen(
    prefs: UserPreferences,
    isModalFromSettings: Boolean,
    isFirebaseSignedIn: Boolean = false,
    firebaseUserEmail: String? = null,
    onGoogleSignInSuccess: () -> Unit,
    onContinueGuest: () -> Unit,
    onCompleteOnboarding: (
        name: String,
        currentWeightKg: Float,
        goalWeightKg: Float,
        unit: WeightUnit,
        level: FitnessLevel,
    ) -> Unit,
    onDismissModal: () -> Unit,
) {
    var step by remember { mutableStateOf(OnboardingStep.AUTH) }
    var isSignUp by remember { mutableStateOf(true) }

    var name by remember { mutableStateOf(if (prefs.userName == "Athlete" || prefs.userName == "Guest") "" else prefs.userName) }
    var email by remember { mutableStateOf(firebaseUserEmail ?: prefs.contactValue) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = step != OnboardingStep.AUTH && !isModalFromSettings) {
        when (step) {
            OnboardingStep.PROFILE_SETUP -> step = OnboardingStep.AUTH
            OnboardingStep.SAFETY_DISCLAIMER -> step = OnboardingStep.PROFILE_SETUP
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Slate900, CoralDark.copy(alpha = 0.85f), Slate900)
                )
            )
            .safeDrawingPadding()
    ) {
        // Classy Hero Visual Showcase in Background
        AnimatedHeroShowcase(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 200.dp)
        )

        // Dark-to-light gradient scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Slate900.copy(alpha = 0.92f), Slate900),
                        startY = 100f,
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            if (isModalFromSettings) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    IconButton(
                        onClick = onDismissModal,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_auth_modal_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = SurfaceWhite)
                    }
                }
            } else {
                Spacer(Modifier.height(140.dp))
            }

            AnimatedContent(targetState = step, label = "onboarding_step_animation") { currentStep ->
                when (currentStep) {
                    OnboardingStep.AUTH -> {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_card"),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                StatusPill(
                                    text = "FITPULSE ATHLETICS",
                                    icon = Icons.Default.Security,
                                    containerColor = EmeraldSoft,
                                    contentColor = EmeraldDark,
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = if (isSignUp) "Create Your Account" else "Welcome Back",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Home Weight Loss & Interval Timer",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate600,
                                    textAlign = TextAlign.Center,
                                )

                                Spacer(Modifier.height(20.dp))

                                if (isSignUp) {
                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = { name = it; authError = null },
                                        label = { Text("Full Name") },
                                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = CoralDark) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signup_name_input"),
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    Spacer(Modifier.height(12.dp))
                                }

                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it; authError = null },
                                    label = { Text("Email Address") },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = CoralDark) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_email_input"),
                                    shape = RoundedCornerShape(14.dp),
                                )

                                Spacer(Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it; authError = null },
                                    label = { Text("Password (6+ chars)") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CoralDark) },
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                contentDescription = "Toggle Password",
                                                tint = Slate600,
                                            )
                                        }
                                    },
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_password_input"),
                                    shape = RoundedCornerShape(14.dp),
                                )

                                if (authError != null) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = authError!!,
                                        color = RedAlert,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                    )
                                }

                                Spacer(Modifier.height(20.dp))

                                AthleticPrimaryButton(
                                    text = if (isBusy) "Authenticating..." else if (isSignUp) "Sign Up with Email" else "Sign In with Email",
                                    icon = Icons.Default.CheckCircle,
                                    enabled = !isBusy && email.contains("@") && password.length >= 6,
                                    onClick = {
                                        isBusy = true
                                        authError = null
                                        scope.launch {
                                            try {
                                                val auth = Firebase.auth
                                                if (isSignUp) {
                                                    auth.createUserWithEmailAndPassword(email.trim(), password).await()
                                                    auth.currentUser?.sendEmailVerification()?.await()
                                                } else {
                                                    auth.signInWithEmailAndPassword(email.trim(), password).await()
                                                }
                                                isBusy = false
                                                onGoogleSignInSuccess()
                                                if (!isModalFromSettings) {
                                                    step = OnboardingStep.PROFILE_SETUP
                                                }
                                            } catch (e: Exception) {
                                                isBusy = false
                                                authError = e.localizedMessage ?: "Authentication failed."
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("email_auth_button"),
                                )

                                Spacer(Modifier.height(12.dp))

                                AthleticOutlinedButton(
                                    text = "Continue with Google",
                                    icon = Icons.Default.Security,
                                    onClick = {
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onAuthSuccess = {
                                                onGoogleSignInSuccess()
                                                if (!isModalFromSettings) {
                                                    step = OnboardingStep.PROFILE_SETUP
                                                }
                                            },
                                            onAuthError = { err -> authError = err },
                                        )
                                    },
                                    modifier = Modifier.testTag("google_signin_button"),
                                )

                                Spacer(Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (isSignUp) "Already have an account?" else "Need an account?",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Slate600,
                                    )
                                    TextButton(onClick = { isSignUp = !isSignUp }) {
                                        Text(
                                            text = if (isSignUp) "Sign In" else "Sign Up",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CoralDark,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }

                                if (!isModalFromSettings) {
                                    Spacer(Modifier.height(8.dp))
                                    TextButton(
                                        onClick = {
                                            onContinueGuest()
                                            step = OnboardingStep.PROFILE_SETUP
                                        },
                                        modifier = Modifier.testTag("continue_guest_button"),
                                    ) {
                                        Text(
                                            text = "Continue Offline / Guest",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Slate600,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OnboardingStep.PROFILE_SETUP -> {
                        ProfileSetupStep(
                            initialName = name,
                            initialWeightKg = prefs.currentWeightKg,
                            initialGoalKg = prefs.goalWeightKg,
                            initialUnit = prefs.weightUnit,
                            initialLevel = prefs.fitnessLevel,
                            onComplete = { resolvedName, weightKg, goalKg, unit, level ->
                                name = resolvedName
                                step = OnboardingStep.SAFETY_DISCLAIMER
                            },
                        )
                    }

                    OnboardingStep.SAFETY_DISCLAIMER -> {
                        SafetyDisclaimerStep(
                            onAccept = {
                                onCompleteOnboarding(
                                    name.ifBlank { "Athlete" },
                                    prefs.currentWeightKg,
                                    prefs.goalWeightKg,
                                    prefs.weightUnit,
                                    prefs.fitnessLevel,
                                )
                                if (isModalFromSettings) onDismissModal()
                            },
                            onBack = { step = OnboardingStep.PROFILE_SETUP },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSetupStep(
    initialName: String,
    initialWeightKg: Float,
    initialGoalKg: Float,
    initialUnit: WeightUnit,
    initialLevel: FitnessLevel,
    onComplete: (String, Float, Float, WeightUnit, FitnessLevel) -> Unit,
) {
    var profileName by remember { mutableStateOf(initialName.ifBlank { "Athlete" }) }
    var weightInput by remember { mutableStateOf(initialWeightKg.toString()) }
    var goalInput by remember { mutableStateOf(initialGoalKg.toString()) }
    var unit by remember { mutableStateOf(initialUnit) }
    var level by remember { mutableStateOf(initialLevel) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_setup_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StatusPill(
                text = "STEP 2 OF 2",
                icon = Icons.Default.Person,
                containerColor = CoralSoft,
                contentColor = CoralDark,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Your Athletic Profile",
                style = MaterialTheme.typography.headlineMedium,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = profileName,
                onValueChange = { profileName = it },
                label = { Text("Display Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Current (${unit.label})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it },
                    label = { Text("Goal (${unit.label})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                )
            }

            Spacer(Modifier.height(20.dp))

            AthleticPrimaryButton(
                text = "Continue to Safety Guide",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {
                    val w = weightInput.toFloatOrNull() ?: 74f
                    val g = goalInput.toFloatOrNull() ?: 66f
                    onComplete(profileName, w, g, unit, level)
                },
                modifier = Modifier.testTag("complete_profile_button"),
            )
        }
    }
}

@Composable
private fun SafetyDisclaimerStep(
    onAccept: () -> Unit,
    onBack: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("safety_disclaimer_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StatusPill(
                text = "SAFETY GUIDELINES",
                icon = Icons.Default.Security,
                containerColor = AmberSoft,
                contentColor = Slate900,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Before You Begin",
                style = MaterialTheme.typography.headlineMedium,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.disclaimer_text),
                style = MaterialTheme.typography.bodyMedium,
                color = Slate600,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))

            AthleticPrimaryButton(
                text = stringResource(R.string.disclaimer_cta),
                icon = Icons.Default.CheckCircle,
                onClick = onAccept,
                modifier = Modifier.testTag("accept_safety_button"),
            )
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onBack) {
                Text("Back", color = Slate600)
            }
        }
    }
}
