package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Chat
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FitnessLevel
import com.example.data.model.UserPreferences
import com.example.data.model.VerificationChannel
import com.example.data.model.WeightUnit
import com.example.data.remote.TotpEnrollment
import com.example.ui.FitPulseViewModel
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
import kotlinx.coroutines.delay

private enum class OnboardingStep {
    AUTH,
    OTP_VERIFY,
    MFA_VERIFY,
    SECURITY_OPT_IN,
    PROFILE_SETUP,
    SAFETY_DISCLAIMER,
}

@Composable
fun OnboardingAuthScreen(
    prefs: UserPreferences,
    isModalFromSettings: Boolean,
    isSupabaseConfigured: Boolean = false,
    supabaseBusy: Boolean = false,
    supabaseError: String? = null,
    totpEnrollment: TotpEnrollment? = null,
    onClearSupabaseError: () -> Unit = {},
    onSupabaseSignUp: (name: String, email: String, password: String, onProceedToOtp: () -> Unit) -> Unit = { _, _, _, cb -> cb() },
    onSupabaseSignIn: (email: String, password: String, onSuccess: (needsMfa: Boolean, factorId: String?) -> Unit) -> Unit = { _, _, cb -> cb(false, null) },
    onVerifySupabaseOtp: (email: String, token: String, onVerified: () -> Unit) -> Unit = { _, _, cb -> cb() },
    onEnrollSupabaseTotp: () -> Unit = {},
    onVerifySupabaseTotp: (factorId: String, code: String, onSuccess: () -> Unit) -> Unit = { _, _, cb -> cb() },
    onVerifyExistingPassword: (String) -> Boolean,
    onAccountVerified: (
        name: String,
        contact: String,
        channel: VerificationChannel,
        passwordRaw: String,
        twoFactorEnabled: Boolean,
        backupCode: String,
        biometricEnabled: Boolean,
    ) -> Unit,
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
    var channel by remember { mutableStateOf(prefs.verificationChannel) }
    var contact by remember { mutableStateOf(prefs.contactValue) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    var generatedOtp by remember { mutableStateOf(FitPulseViewModel.generateOtpCode()) }
    var otpInput by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<String?>(null) }
    var resendSeconds by remember { mutableIntStateOf(60) }

    var pendingMfaFactorId by remember { mutableStateOf<String?>(null) }
    var mfaCodeInput by remember { mutableStateOf("") }

    var twoFactorEnabled by remember { mutableStateOf(prefs.twoFactorEnabled) }
    var backupCode by remember { mutableStateOf(prefs.backupCode.ifBlank { FitPulseViewModel.generateBackupCode() }) }
    var totpVerifyCode by remember { mutableStateOf("") }
    var totpVerified by remember { mutableStateOf(false) }
    var biometricEnabled by remember { mutableStateOf(prefs.biometricEnabled) }
    var biometricTestPassed by remember { mutableStateOf(false) }

    var savedWeightKg by remember { mutableStateOf(prefs.currentWeightKg) }
    var savedGoalKg by remember { mutableStateOf(prefs.goalWeightKg) }
    var savedUnit by remember { mutableStateOf(prefs.weightUnit) }
    var savedLevel by remember { mutableStateOf(prefs.fitnessLevel) }

    val useLiveSupabase = isSupabaseConfigured && channel == VerificationChannel.EMAIL

    LaunchedEffect(step, resendSeconds) {
        if (step == OnboardingStep.OTP_VERIFY && resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    BackHandler(enabled = step != OnboardingStep.AUTH || isModalFromSettings) {
        onClearSupabaseError()
        when (step) {
            OnboardingStep.AUTH -> if (isModalFromSettings) onDismissModal()
            OnboardingStep.OTP_VERIFY -> step = OnboardingStep.AUTH
            OnboardingStep.MFA_VERIFY -> step = OnboardingStep.AUTH
            OnboardingStep.SECURITY_OPT_IN -> step = OnboardingStep.OTP_VERIFY
            OnboardingStep.PROFILE_SETUP -> step = OnboardingStep.AUTH
            OnboardingStep.SAFETY_DISCLAIMER -> step = OnboardingStep.PROFILE_SETUP
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50),
        color = Slate50,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!isModalFromSettings && step == OnboardingStep.AUTH) {
                AnimatedHeroShowcase()
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
            if (isModalFromSettings && step == OnboardingStep.AUTH) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Account Verification",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                    IconButton(
                        onClick = onDismissModal,
                        modifier = Modifier.testTag("close_auth_modal_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate600)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            if (!isModalFromSettings && step != OnboardingStep.AUTH) {
                val progress = when (step) {
                    OnboardingStep.AUTH -> 0.2f
                    OnboardingStep.OTP_VERIFY, OnboardingStep.MFA_VERIFY -> 0.4f
                    OnboardingStep.SECURITY_OPT_IN -> 0.6f
                    OnboardingStep.PROFILE_SETUP -> 0.8f
                    OnboardingStep.SAFETY_DISCLAIMER -> 1.0f
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = CoralPrimary,
                    trackColor = Slate200,
                )
                Spacer(Modifier.height(14.dp))
            }

            AnimatedContent(
                targetState = step,
                label = "onboarding_step",
                modifier = Modifier.fillMaxWidth(),
            ) { currentStep ->
                when (currentStep) {
                    OnboardingStep.AUTH -> AuthFormStep(
                        isSignUp = isSignUp,
                        onToggleMode = {
                            isSignUp = it
                            authError = null
                            onClearSupabaseError()
                        },
                        name = name,
                        onNameChange = { name = it; authError = null; onClearSupabaseError() },
                        channel = channel,
                        onChannelChange = { channel = it; authError = null; onClearSupabaseError() },
                        contact = contact,
                        onContactChange = { contact = it; authError = null; onClearSupabaseError() },
                        password = password,
                        onPasswordChange = { password = it; authError = null; onClearSupabaseError() },
                        passwordVisible = passwordVisible,
                        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                        isSupabaseConfigured = isSupabaseConfigured,
                        isLiveSupabase = useLiveSupabase,
                        isBusy = supabaseBusy,
                        authError = authError ?: supabaseError,
                        showBiometricQuick = prefs.biometricEnabled && prefs.contactValue.isNotBlank(),
                        onBiometricQuickSignIn = {
                            onAccountVerified(
                                prefs.userName,
                                prefs.contactValue,
                                prefs.verificationChannel,
                                "",
                                prefs.twoFactorEnabled,
                                prefs.backupCode,
                                true,
                            )
                            if (!isModalFromSettings) {
                                step = OnboardingStep.PROFILE_SETUP
                            }
                        },
                        onSendVerificationCode = {
                            val trimmedContact = contact.trim()
                            onClearSupabaseError()
                            when {
                                isSignUp && name.trim().length < 2 -> authError = "Please enter your name."
                                channel == VerificationChannel.EMAIL && !trimmedContact.contains("@") ->
                                    authError = "Enter a valid email address."
                                trimmedContact.length < 5 -> authError = "Enter a valid ${channel.label} contact."
                                password.length < 6 -> authError = "Password must be at least 6 characters."
                                useLiveSupabase && isSignUp -> {
                                    onSupabaseSignUp(name.trim(), trimmedContact, password) {
                                        otpInput = ""
                                        otpError = null
                                        resendSeconds = 60
                                        step = OnboardingStep.OTP_VERIFY
                                    }
                                }
                                useLiveSupabase && !isSignUp -> {
                                    onSupabaseSignIn(trimmedContact, password) { needsMfa, factorId ->
                                        if (needsMfa && !factorId.isNullOrBlank()) {
                                            pendingMfaFactorId = factorId
                                            mfaCodeInput = ""
                                            step = OnboardingStep.MFA_VERIFY
                                        } else if (!isModalFromSettings) {
                                            step = OnboardingStep.PROFILE_SETUP
                                        }
                                    }
                                }
                                !isSignUp && prefs.passwordHash.isNotBlank() && !onVerifyExistingPassword(password) ->
                                    authError = "Password does not match your saved local account."
                                else -> {
                                    generatedOtp = FitPulseViewModel.generateOtpCode()
                                    otpInput = ""
                                    otpError = null
                                    resendSeconds = 60
                                    step = OnboardingStep.OTP_VERIFY
                                }
                            }
                        },
                        showGuestButton = !isModalFromSettings,
                        onContinueGuest = {
                            onClearSupabaseError()
                            onContinueGuest()
                            step = OnboardingStep.PROFILE_SETUP
                        },
                    )

                    OnboardingStep.OTP_VERIFY -> OtpVerificationStep(
                        channel = channel,
                        contact = contact.trim(),
                        isLiveSupabase = useLiveSupabase,
                        isBusy = supabaseBusy,
                        generatedOtp = generatedOtp,
                        otpInput = otpInput,
                        onOtpChange = { value ->
                            if (value.length <= 6 && value.all { it.isDigit() }) {
                                otpInput = value
                                otpError = null
                                onClearSupabaseError()
                            }
                        },
                        otpError = otpError ?: supabaseError,
                        resendSeconds = resendSeconds,
                        onResend = {
                            onClearSupabaseError()
                            if (useLiveSupabase) {
                                onSupabaseSignUp(name.trim(), contact.trim(), password) {
                                    resendSeconds = 60
                                    otpError = null
                                }
                            } else {
                                generatedOtp = FitPulseViewModel.generateOtpCode()
                                resendSeconds = 60
                                otpError = null
                            }
                        },
                        onVerify = {
                            onClearSupabaseError()
                            if (useLiveSupabase) {
                                onVerifySupabaseOtp(contact.trim(), otpInput) {
                                    step = OnboardingStep.SECURITY_OPT_IN
                                }
                            } else if (otpInput == generatedOtp) {
                                step = OnboardingStep.SECURITY_OPT_IN
                            } else {
                                otpError = "Code didn't match. Tap Auto-Fill or check the demo hint below."
                            }
                        },
                        onBack = {
                            onClearSupabaseError()
                            step = OnboardingStep.AUTH
                        },
                    )

                    OnboardingStep.MFA_VERIFY -> TotpMfaChallengeStep(
                        code = mfaCodeInput,
                        onCodeChange = { value ->
                            if (value.length <= 6 && value.all { it.isDigit() }) {
                                mfaCodeInput = value
                                onClearSupabaseError()
                            }
                        },
                        isBusy = supabaseBusy,
                        error = supabaseError,
                        onVerify = {
                            val fid = pendingMfaFactorId ?: return@TotpMfaChallengeStep
                            onVerifySupabaseTotp(fid, mfaCodeInput) {
                                if (!isModalFromSettings) {
                                    step = OnboardingStep.PROFILE_SETUP
                                }
                            }
                        },
                        onBack = {
                            onClearSupabaseError()
                            step = OnboardingStep.AUTH
                        },
                    )

                    OnboardingStep.SECURITY_OPT_IN -> SecurityOptInStep(
                        isLiveSupabase = useLiveSupabase,
                        isBusy = supabaseBusy,
                        serverError = supabaseError,
                        twoFactorEnabled = twoFactorEnabled,
                        onToggleTwoFactor = { enabled ->
                            twoFactorEnabled = enabled
                            totpVerified = false
                            totpVerifyCode = ""
                            onClearSupabaseError()
                            if (enabled && useLiveSupabase) {
                                onEnrollSupabaseTotp()
                            } else if (enabled && backupCode.isBlank()) {
                                backupCode = FitPulseViewModel.generateBackupCode()
                            }
                        },
                        backupCode = backupCode,
                        totpEnrollment = totpEnrollment,
                        totpCode = totpVerifyCode,
                        onTotpCodeChange = { value ->
                            if (value.length <= 6 && value.all { it.isDigit() }) {
                                totpVerifyCode = value
                                onClearSupabaseError()
                            }
                        },
                        totpVerified = totpVerified,
                        onVerifyTotp = {
                            val fid = totpEnrollment?.factorId ?: return@SecurityOptInStep
                            onVerifySupabaseTotp(fid, totpVerifyCode) {
                                totpVerified = true
                            }
                        },
                        biometricEnabled = biometricEnabled,
                        biometricTestPassed = biometricTestPassed,
                        onToggleBiometric = {
                            biometricEnabled = it
                            biometricTestPassed = false
                        },
                        onTestBiometric = { biometricTestPassed = true },
                        onContinue = {
                            onAccountVerified(
                                name.trim().ifBlank { prefs.userName.ifBlank { "Athlete" } },
                                contact.trim(),
                                channel,
                                if (useLiveSupabase) "" else password,
                                if (useLiveSupabase) totpVerified else twoFactorEnabled,
                                if (useLiveSupabase) "" else backupCode,
                                biometricEnabled,
                            )
                            if (isModalFromSettings) {
                                onDismissModal()
                            } else {
                                step = OnboardingStep.PROFILE_SETUP
                            }
                        },
                        onBack = {
                            onClearSupabaseError()
                            step = OnboardingStep.OTP_VERIFY
                        },
                    )

                    OnboardingStep.PROFILE_SETUP -> ProfileSetupStep(
                        initialName = name.ifBlank { if (prefs.userName == "Guest") "" else prefs.userName },
                        initialWeightKg = savedWeightKg,
                        initialGoalKg = savedGoalKg,
                        initialUnit = savedUnit,
                        initialLevel = savedLevel,
                        onBack = { step = OnboardingStep.AUTH },
                        onNext = { savedName, currentKg, goalKg, unit, level ->
                            name = savedName
                            savedWeightKg = currentKg
                            savedGoalKg = goalKg
                            savedUnit = unit
                            savedLevel = level
                            step = OnboardingStep.SAFETY_DISCLAIMER
                        },
                    )

                    OnboardingStep.SAFETY_DISCLAIMER -> SafetyDisclaimerStep(
                        userName = name.ifBlank { "Athlete" },
                        onBack = { step = OnboardingStep.PROFILE_SETUP },
                        onAcceptAndStart = {
                            onCompleteOnboarding(
                                name.ifBlank { "Athlete" },
                                savedWeightKg,
                                savedGoalKg,
                                savedUnit,
                                savedLevel,
                            )
                        },
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun AuthFormStep(
    isSignUp: Boolean,
    onToggleMode: (Boolean) -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    channel: VerificationChannel,
    onChannelChange: (VerificationChannel) -> Unit,
    contact: String,
    onContactChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    isSupabaseConfigured: Boolean,
    isLiveSupabase: Boolean,
    isBusy: Boolean,
    authError: String?,
    showBiometricQuick: Boolean,
    onBiometricQuickSignIn: () -> Unit,
    onSendVerificationCode: () -> Unit,
    showGuestButton: Boolean,
    onContinueGuest: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Segmented Sign Up / Sign In switch
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Slate100,
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                val signUpSelected = isSignUp
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable { onToggleMode(true) }
                        .testTag("auth_tab_signup"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (signUpSelected) SurfaceWhite else Color.Transparent,
                    shadowElevation = if (signUpSelected) 1.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Sign Up",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (signUpSelected) Slate900 else Slate600,
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable { onToggleMode(false) }
                        .testTag("auth_tab_signin"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (!signUpSelected) SurfaceWhite else Color.Transparent,
                    shadowElevation = if (!signUpSelected) 1.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (!signUpSelected) Slate900 else Slate600,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        text = if (isLiveSupabase) "SUPABASE CLOUD AUTH" else "LOCAL DEMO MODE",
                        containerColor = if (isLiveSupabase) EmeraldSoft else AmberSoft,
                        contentColor = if (isLiveSupabase) EmeraldDark else Slate900,
                    )
                }
                Spacer(Modifier.height(12.dp))
                if (isSignUp) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_name_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = authFieldColors(),
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Text(
                    text = "Verification Channel",
                    style = MaterialTheme.typography.labelMedium,
                    color = Slate600,
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    VerificationChannel.entries.forEach { item ->
                        val selected = channel == item
                        val icon = when (item) {
                            VerificationChannel.EMAIL -> Icons.Default.Email
                            VerificationChannel.SMS -> Icons.Default.Sms
                            VerificationChannel.WHATSAPP -> Icons.Outlined.Chat
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { onChannelChange(item) }
                                .testTag("channel_${item.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) CoralSoft else Slate50,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) CoralPrimary else Slate200,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = item.label,
                                    tint = if (selected) CoralDark else Slate600,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) CoralDark else Slate600,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = contact,
                    onValueChange = onContactChange,
                    label = { Text(channel.label) },
                    placeholder = { Text(channel.placeholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = when (channel) {
                                VerificationChannel.EMAIL -> Icons.Default.Email
                                VerificationChannel.SMS -> Icons.Default.Sms
                                VerificationChannel.WHATSAPP -> Icons.Outlined.Chat
                            },
                            contentDescription = null,
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (channel == VerificationChannel.EMAIL) {
                            KeyboardType.Email
                        } else {
                            KeyboardType.Phone
                        }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_contact_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = authFieldColors(),
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = onTogglePasswordVisible) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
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
                    colors = authFieldColors(),
                )

                if (password.isNotEmpty()) {
                    val (strengthLabel, strengthColor, strengthValue) = passwordStrength(password)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = { strengthValue },
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50)),
                            color = strengthColor,
                            trackColor = Slate200,
                        )
                        Text(
                            text = strengthLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = strengthColor,
                        )
                    }
                }

                if (authError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = authError,
                        color = RedAlert,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = when {
                        isLiveSupabase -> "Connected to your Supabase project over HTTPS. SMS & WhatsApp stay local."
                        isSupabaseConfigured -> "SMS & WhatsApp verification are simulated locally in this app."
                        else -> "Local demo mode. Add SUPABASE_URL & SUPABASE_ANON_KEY in AI Studio Secrets for cloud email auth."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )

                if (isBusy) {
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50)),
                        color = CoralPrimary,
                        trackColor = Slate200,
                    )
                }

                Spacer(Modifier.height(14.dp))
                AthleticPrimaryButton(
                    text = when {
                        isBusy -> "Connecting..."
                        isLiveSupabase && !isSignUp -> "Sign In"
                        isLiveSupabase && isSignUp -> "Create Account & Send Code"
                        else -> "Send Code via ${channel.label}"
                    },
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    enabled = !isBusy,
                    onClick = onSendVerificationCode,
                    modifier = Modifier.testTag("send_otp_button"),
                )

                if (showBiometricQuick) {
                    Spacer(Modifier.height(10.dp))
                    AthleticOutlinedButton(
                        text = "Sign In with Biometrics (Demo)",
                        icon = Icons.Default.Fingerprint,
                        borderColor = EmeraldAccent,
                        contentColor = EmeraldDark,
                        onClick = onBiometricQuickSignIn,
                        modifier = Modifier.testTag("biometric_quick_signin_button"),
                    )
                }
            }
        }

        if (showGuestButton) {
            Spacer(Modifier.height(12.dp))
            AthleticOutlinedButton(
                text = "Continue Offline / Guest",
                onClick = onContinueGuest,
                modifier = Modifier.testTag("continue_guest_button"),
            )
        }
    }
}

@Composable
private fun OtpVerificationStep(
    channel: VerificationChannel,
    contact: String,
    isLiveSupabase: Boolean,
    isBusy: Boolean,
    generatedOtp: String,
    otpInput: String,
    onOtpChange: (String) -> Unit,
    otpError: String?,
    resendSeconds: Int,
    onResend: () -> Unit,
    onVerify: () -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("otp_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Slate900)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Enter 6-Digit Code",
            style = MaterialTheme.typography.headlineLarge,
            color = Slate900,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isLiveSupabase) {
                "Enter the 6-digit verification code emailed to $contact."
            } else {
                "We simulated sending a code via ${channel.label} to $contact."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Slate600,
        )
        Spacer(Modifier.height(16.dp))

        if (!isLiveSupabase) {
            // Offline Demo Hint Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AmberSoft,
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DEMO TEST CODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate900,
                        )
                        Text(
                            text = generatedOtp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Slate900,
                        )
                    }
                    TextButton(
                        onClick = { onOtpChange(generatedOtp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("autofill_otp_button"),
                    ) {
                        Text("Auto-Fill", fontWeight = FontWeight.Bold, color = CoralDark)
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = otpInput,
            onValueChange = onOtpChange,
            label = { Text("Verification Code") },
            placeholder = { Text("000000") },
            textStyle = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                textAlign = TextAlign.Center,
                letterSpacing = 6.dp.value.spScaled(),
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("otp_code_input"),
            shape = RoundedCornerShape(16.dp),
            colors = authFieldColors(),
        )

        if (otpError != null) {
            Spacer(Modifier.height(8.dp))
            Text(text = otpError, color = RedAlert, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (resendSeconds > 0) {
                Text(
                    text = "Resend code in ${resendSeconds}s",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500,
                )
            } else {
                TextButton(
                    onClick = onResend,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("resend_otp_button"),
                ) {
                    Text("Resend Code", fontWeight = FontWeight.Bold, color = CoralDark)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        if (isBusy) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = CoralPrimary,
                trackColor = Slate200,
            )
            Spacer(Modifier.height(10.dp))
        }
        AthleticPrimaryButton(
            text = if (isBusy) "Verifying..." else "Verify & Continue",
            icon = Icons.Default.CheckCircle,
            enabled = otpInput.length == 6 && !isBusy,
            onClick = onVerify,
            modifier = Modifier.testTag("verify_otp_button"),
        )
    }
}

@Composable
private fun TotpMfaChallengeStep(
    code: String,
    onCodeChange: (String) -> Unit,
    isBusy: Boolean,
    error: String?,
    onVerify: () -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("mfa_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Slate900)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Two-Factor Check",
            style = MaterialTheme.typography.headlineLarge,
            color = Slate900,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Enter the 6-digit code from your authenticator app to complete sign-in.",
            style = MaterialTheme.typography.bodyMedium,
            color = Slate600,
        )
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChange,
            label = { Text("Authenticator Code") },
            placeholder = { Text("000000") },
            textStyle = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                textAlign = TextAlign.Center,
                letterSpacing = 6.dp.value.spScaled(),
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mfa_code_input"),
            shape = RoundedCornerShape(16.dp),
            colors = authFieldColors(),
        )
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(text = error, color = RedAlert, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(18.dp))
        AthleticPrimaryButton(
            text = if (isBusy) "Verifying..." else "Verify & Sign In",
            icon = Icons.Default.Security,
            enabled = code.length == 6 && !isBusy,
            onClick = onVerify,
            modifier = Modifier.testTag("verify_mfa_button"),
        )
    }
}

@Composable
private fun SecurityOptInStep(
    isLiveSupabase: Boolean,
    isBusy: Boolean,
    serverError: String?,
    twoFactorEnabled: Boolean,
    onToggleTwoFactor: (Boolean) -> Unit,
    backupCode: String,
    totpEnrollment: TotpEnrollment?,
    totpCode: String,
    onTotpCodeChange: (String) -> Unit,
    totpVerified: Boolean,
    onVerifyTotp: () -> Unit,
    biometricEnabled: Boolean,
    biometricTestPassed: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onTestBiometric: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Slate900)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Secure Your Account",
            style = MaterialTheme.typography.headlineLarge,
            color = Slate900,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isLiveSupabase) {
                "Enroll an authenticator app (TOTP) with Supabase, and set your local biometric preference."
            } else {
                "Optional protections stored locally on this device (simulated for offline preview)."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Slate600,
        )
        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(EmeraldSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldDark)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Two-Factor Auth (2FA)", style = MaterialTheme.typography.titleMedium, color = Slate900)
                        Text(
                            if (isLiveSupabase) "Google Authenticator / Authy / 1Password" else "Authenticator / backup code check",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600,
                        )
                    }
                    Switch(
                        checked = twoFactorEnabled,
                        onCheckedChange = onToggleTwoFactor,
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldAccent),
                        modifier = Modifier.testTag("toggle_2fa_onboarding"),
                    )
                }
                if (twoFactorEnabled) {
                    Spacer(Modifier.height(12.dp))
                    if (isLiveSupabase) {
                        when {
                            totpVerified -> {
                                StatusPill(
                                    text = "TOTP 2FA VERIFIED",
                                    icon = Icons.Default.CheckCircle,
                                    containerColor = EmeraldSoft,
                                    contentColor = EmeraldDark,
                                )
                            }
                            totpEnrollment != null -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Slate50,
                                    border = BorderStroke(1.dp, Slate200),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            "Setup Key (add to authenticator app)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Slate600,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = totpEnrollment.secret,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = Slate900,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = totpCode,
                                    onValueChange = onTotpCodeChange,
                                    label = { Text("6-digit authenticator code") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("totp_setup_code_input"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = authFieldColors(),
                                )
                                if (serverError != null) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(serverError, color = RedAlert, style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(Modifier.height(10.dp))
                                AthleticPrimaryButton(
                                    text = if (isBusy) "Verifying..." else "Verify Authenticator",
                                    icon = Icons.Default.CheckCircle,
                                    enabled = totpCode.length == 6 && !isBusy,
                                    onClick = onVerifyTotp,
                                    modifier = Modifier.testTag("verify_totp_setup_button"),
                                )
                            }
                            isBusy -> {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = EmeraldAccent,
                                    trackColor = Slate200,
                                )
                            }
                            serverError != null -> {
                                Text(serverError, color = RedAlert, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Slate50,
                            border = BorderStroke(1.dp, Slate200),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Backup code", style = MaterialTheme.typography.labelMedium, color = Slate600)
                                Text(
                                    text = backupCode,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CoralSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, tint = CoralDark)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometric Unlock", style = MaterialTheme.typography.titleMedium, color = Slate900)
                        Text("Local preference (Passkey / Credential Manager ready)", style = MaterialTheme.typography.bodySmall, color = Slate600)
                    }
                    Switch(
                        checked = biometricEnabled,
                        onCheckedChange = onToggleBiometric,
                        colors = SwitchDefaults.colors(checkedTrackColor = CoralPrimary),
                        modifier = Modifier.testTag("toggle_biometric_onboarding"),
                    )
                }
                if (biometricEnabled) {
                    Spacer(Modifier.height(12.dp))
                    AthleticOutlinedButton(
                        text = if (biometricTestPassed) "Fingerprint Confirmed (Demo)" else "Test Local Biometric Prompt",
                        icon = if (biometricTestPassed) Icons.Default.CheckCircle else Icons.Default.Fingerprint,
                        borderColor = if (biometricTestPassed) EmeraldAccent else CoralPrimary,
                        contentColor = if (biometricTestPassed) EmeraldDark else CoralDark,
                        onClick = onTestBiometric,
                        modifier = Modifier.testTag("test_biometric_button"),
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        AthleticPrimaryButton(
            text = "Save & Continue",
            onClick = onContinue,
            modifier = Modifier.testTag("security_continue_button"),
        )
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CoralPrimary,
    unfocusedBorderColor = Slate200,
    focusedLabelColor = CoralDark,
    cursorColor = CoralPrimary,
)

private fun Float.spScaled() = androidx.compose.ui.unit.TextUnit(this, androidx.compose.ui.unit.TextUnitType.Sp)

private fun passwordStrength(password: String): Triple<String, Color, Float> {
    var score = 0
    if (password.length >= 6) score++
    if (password.length >= 10) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { it.isUpperCase() } || password.any { !it.isLetterOrDigit() }) score++
    return when {
        score <= 1 -> Triple("Weak", RedAlert, 0.25f)
        score == 2 -> Triple("Fair", AmberGold, 0.55f)
        score == 3 -> Triple("Good", EmeraldAccent, 0.8f)
        else -> Triple("Strong", EmeraldDark, 1.0f)
    }
}
