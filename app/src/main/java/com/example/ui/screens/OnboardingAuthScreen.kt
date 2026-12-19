package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.data.model.FitnessLevel
import com.example.data.model.UserPreferences
import com.example.data.model.WeightUnit
import com.example.ui.components.AnimatedHeroShowcase
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.RedAlert
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite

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
    onAuthSuccess: () -> Unit,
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
    var name by remember {
        mutableStateOf(
            if (prefs.userName == "Athlete" || prefs.userName == "Guest") "" else prefs.userName
        )
    }
    var selectedWeightKg by remember { mutableStateOf(prefs.currentWeightKg) }
    var selectedGoalKg by remember { mutableStateOf(prefs.goalWeightKg) }
    var selectedUnit by remember { mutableStateOf(prefs.weightUnit) }
    var selectedLevel by remember { mutableStateOf(prefs.fitnessLevel) }
    var authError by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (!isFirebaseSignedIn && !isModalFromSettings) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = {
                    onAuthSuccess()
                    step = OnboardingStep.PROFILE_SETUP
                },
                onUnauthenticated = {},
            )
        }
    }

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
        AnimatedHeroShowcase(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 200.dp)
        )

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
                                    text = "Welcome to FitPulse",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Sign in with Google to sync your profile, or train offline with local storage.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate600,
                                    textAlign = TextAlign.Center,
                                )

                                if (authError != null) {
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = authError!!,
                                        color = RedAlert,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                    )
                                }

                                Spacer(Modifier.height(22.dp))

                                AthleticPrimaryButton(
                                    text = if (isBusy) "Signing In..." else "Sign in with Google",
                                    icon = Icons.Default.Security,
                                    enabled = !isBusy,
                                    onClick = {
                                        isBusy = true
                                        authError = null
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onAuthSuccess = {
                                                isBusy = false
                                                onAuthSuccess()
                                                if (isModalFromSettings) {
                                                    onDismissModal()
                                                } else {
                                                    step = OnboardingStep.PROFILE_SETUP
                                                }
                                            },
                                            onAuthError = { err ->
                                                isBusy = false
                                                authError = err
                                            },
                                            onAuthCancelled = {
                                                isBusy = false
                                            },
                                        )
                                    },
                                    modifier = Modifier.testTag("google_signin_button"),
                                )

                                if (!isModalFromSettings) {
                                    Spacer(Modifier.height(12.dp))
                                    TextButton(
                                        onClick = {
                                            onContinueGuest()
                                            step = OnboardingStep.PROFILE_SETUP
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("continue_guest_button"),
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
                            initialWeightKg = selectedWeightKg,
                            initialGoalKg = selectedGoalKg,
                            initialUnit = selectedUnit,
                            initialLevel = selectedLevel,
                            onComplete = { resolvedName, weightKg, goalKg, unit, level ->
                                name = resolvedName
                                selectedWeightKg = weightKg
                                selectedGoalKg = goalKg
                                selectedUnit = unit
                                selectedLevel = level
                                step = OnboardingStep.SAFETY_DISCLAIMER
                            },
                        )
                    }

                    OnboardingStep.SAFETY_DISCLAIMER -> {
                        SafetyDisclaimerStep(
                            onAccept = {
                                onCompleteOnboarding(
                                    name.ifBlank { "Athlete" },
                                    selectedWeightKg,
                                    selectedGoalKg,
                                    selectedUnit,
                                    selectedLevel,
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
    var unit by remember { mutableStateOf(initialUnit) }
    var weightInput by remember { mutableStateOf(formatWeightValue(unit.fromKg(initialWeightKg))) }
    var goalInput by remember { mutableStateOf(formatWeightValue(unit.fromKg(initialGoalKg))) }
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
                text = "STEP 1 OF 2",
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
                WeightUnit.entries.forEach { option ->
                    val selected = unit == option
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable {
                                if (option != unit) {
                                    val curKg = unit.toKg(weightInput.toFloatOrNull() ?: 74f)
                                    val golKg = unit.toKg(goalInput.toFloatOrNull() ?: 66f)
                                    unit = option
                                    weightInput = formatWeightValue(option.fromKg(curKg))
                                    goalInput = formatWeightValue(option.fromKg(golKg))
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) CoralSoft else Slate100,
                        border = BorderStroke(1.dp, if (selected) CoralPrimary else Slate200),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(
                                text = option.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) CoralDark else Slate600,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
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

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FitnessLevel.entries.forEach { option ->
                    val selected = level == option
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { level = option },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) EmeraldSoft else Slate100,
                        border = BorderStroke(1.dp, if (selected) EmeraldDark else Slate200),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) EmeraldDark else Slate600,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            AthleticPrimaryButton(
                text = "Continue to Safety Guide",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {
                    val wKg = unit.toKg(weightInput.toFloatOrNull() ?: unit.fromKg(initialWeightKg))
                    val gKg = unit.toKg(goalInput.toFloatOrNull() ?: unit.fromKg(initialGoalKg))
                    onComplete(profileName, wKg, gKg, unit, level)
                },
                modifier = Modifier.testTag("complete_profile_button"),
            )
        }
    }
}

private fun formatWeightValue(value: Float): String =
    if (value % 1f == 0f) value.toInt().toString() else String.format(java.util.Locale.US, "%.1f", value)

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
            TextButton(
                onClick = onBack,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("Back", color = Slate600)
            }
        }
    }
}
