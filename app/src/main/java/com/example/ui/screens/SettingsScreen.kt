package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserPreferences
import com.example.data.model.WeightUnit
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
import com.example.ui.theme.RedSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    isSupabaseConfigured: Boolean = false,
    onOpenAuthFlow: () -> Unit,
    onToggleTwoFactor: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onSignOutToGuest: () -> Unit,
    onSetWeightUnit: (WeightUnit) -> Unit,
    onSetWorkDuration: (Int) -> Unit,
    onSetRestDuration: (Int) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetVoiceCoachEnabled: (Boolean) -> Unit,
    onSetIncludeWarmUp: (Boolean) -> Unit,
    onSetIncludeCoolDown: (Boolean) -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Slate900,
                )
                Text(
                    text = "Account security, timer intervals, units, and privacy.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600,
                )
            }
        }

        // Account & Security Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Account & Security", style = MaterialTheme.typography.titleLarge, color = Slate900)
                        StatusPill(
                            text = if (prefs.isSignedIn) "VERIFIED" else "GUEST",
                            icon = if (prefs.isSignedIn) Icons.Default.VerifiedUser else null,
                            containerColor = if (prefs.isSignedIn) EmeraldSoft else Slate100,
                            contentColor = if (prefs.isSignedIn) EmeraldDark else Slate600,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (prefs.isSignedIn && prefs.contactValue.isNotBlank()) {
                            "${prefs.userName} • ${prefs.verificationChannel.label}: ${prefs.contactValue}"
                        } else {
                            "${prefs.userName} • Running locally without an account"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isSupabaseConfigured) {
                            "Auth provider: Supabase Cloud Auth (HTTPS)"
                        } else {
                            "Auth provider: Local demo mode (add SUPABASE_URL & SUPABASE_ANON_KEY in AI Studio Secrets)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSupabaseConfigured) EmeraldDark else Slate600,
                    )

                    Spacer(Modifier.height(12.dp))
                    if (!prefs.isSignedIn) {
                        AthleticPrimaryButton(
                            text = "Sign In / Verify Contact",
                            icon = Icons.Default.VerifiedUser,
                            onClick = onOpenAuthFlow,
                            modifier = Modifier.testTag("settings_open_auth_button"),
                        )
                    } else {
                        AthleticOutlinedButton(
                            text = "Switch to Offline Guest",
                            icon = Icons.AutoMirrored.Filled.Logout,
                            onClick = onSignOutToGuest,
                            modifier = Modifier.testTag("settings_sign_out_button"),
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = Slate200)
                    Spacer(Modifier.height(8.dp))

                    SettingsSwitchRow(
                        icon = Icons.Default.Security,
                        iconBg = EmeraldSoft,
                        iconTint = EmeraldDark,
                        title = "Two-Factor Auth (2FA)",
                        subtitle = if (prefs.twoFactorEnabled && prefs.backupCode.isNotBlank()) {
                            "Backup code: ${prefs.backupCode}"
                        } else if (isSupabaseConfigured) {
                            "TOTP authenticator verified via Supabase"
                        } else {
                            "Optional TOTP / backup code (local demo)"
                        },
                        checked = prefs.twoFactorEnabled,
                        onCheckedChange = onToggleTwoFactor,
                        testTag = "settings_2fa_switch",
                    )

                    SettingsSwitchRow(
                        icon = Icons.Default.Fingerprint,
                        iconBg = CoralSoft,
                        iconTint = CoralDark,
                        title = "Biometric Unlock",
                        subtitle = "Local preference (Credential Manager Passkey ready)",
                        checked = prefs.biometricEnabled,
                        onCheckedChange = onToggleBiometric,
                        testTag = "settings_biometric_switch",
                    )
                }
            }
        }

        // Pro Preview Card (Creator Program Compliant)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = if (prefs.isProUnlocked) BorderStroke(1.5.dp, AmberGold) else null,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsSwitchRow(
                        icon = Icons.Default.Star,
                        iconBg = AmberSoft,
                        iconTint = Slate900,
                        title = "Pro Plans Preview",
                        subtitle = "Ad-free local preview (Google Play Billing ready)",
                        checked = prefs.isProUnlocked,
                        onCheckedChange = onToggleProPreview,
                        testTag = "settings_pro_switch",
                    )
                }
            }
        }

        // Workout & Timer Preferences
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Timer & Units", style = MaterialTheme.typography.titleLarge, color = Slate900)
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Weight Unit", style = MaterialTheme.typography.titleSmall, color = Slate900)
                        Surface(shape = RoundedCornerShape(12.dp), color = Slate100) {
                            Row(modifier = Modifier.padding(3.dp)) {
                                WeightUnit.entries.forEach { candidate ->
                                    val selected = prefs.weightUnit == candidate
                                    Surface(
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clickable { onSetWeightUnit(candidate) }
                                            .testTag("settings_unit_${candidate.label}"),
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (selected) SurfaceWhite else Color.Transparent,
                                        shadowElevation = if (selected) 1.dp else 0.dp,
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 20.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = candidate.label.uppercase(),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) CoralDark else Slate600,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = Slate200)
                    Spacer(Modifier.height(12.dp))

                    DurationStepperRow(
                        label = "Work Duration",
                        seconds = prefs.workDurationSec,
                        onDecrease = { onSetWorkDuration((prefs.workDurationSec - 5).coerceAtLeast(15)) },
                        onIncrease = { onSetWorkDuration((prefs.workDurationSec + 5).coerceAtMost(90)) },
                        accent = CoralDark,
                        tagPrefix = "work_duration",
                    )

                    Spacer(Modifier.height(10.dp))

                    DurationStepperRow(
                        label = "Rest Duration",
                        seconds = prefs.restDurationSec,
                        onDecrease = { onSetRestDuration((prefs.restDurationSec - 5).coerceAtLeast(5)) },
                        onIncrease = { onSetRestDuration((prefs.restDurationSec + 5).coerceAtMost(60)) },
                        accent = EmeraldDark,
                        tagPrefix = "rest_duration",
                    )

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = Slate200)
                    Spacer(Modifier.height(8.dp))

                    SettingsSwitchRow(
                        icon = Icons.Default.VolumeUp,
                        iconBg = CoralSoft,
                        iconTint = CoralDark,
                        title = "Timer Countdown Beeps",
                        subtitle = "Plays 3-2-1 audio cues and finish chime",
                        checked = prefs.soundEnabled,
                        onCheckedChange = onSetSoundEnabled,
                        testTag = "settings_sound_switch",
                    )

                    SettingsSwitchRow(
                        icon = Icons.Default.Mic,
                        iconBg = EmeraldSoft,
                        iconTint = EmeraldDark,
                        title = "Voice Coach Prompts",
                        subtitle = "Spoken cues: Go, Halfway, 3-2-1, Next up",
                        checked = prefs.voiceCoachEnabled,
                        onCheckedChange = onSetVoiceCoachEnabled,
                        testTag = "settings_voice_switch",
                    )

                    SettingsSwitchRow(
                        icon = Icons.Default.LocalFireDepartment,
                        iconBg = AmberSoft,
                        iconTint = Slate900,
                        title = "60s Dynamic Warm-Up",
                        subtitle = "Preps joints before main intervals",
                        checked = prefs.includeWarmUp,
                        onCheckedChange = onSetIncludeWarmUp,
                        testTag = "settings_warmup_switch",
                    )

                    SettingsSwitchRow(
                        icon = Icons.Default.SelfImprovement,
                        iconBg = EmeraldSoft,
                        iconTint = EmeraldDark,
                        title = "30s Cool-Down Stretch",
                        subtitle = "Gentle recovery stretch after finishing",
                        checked = prefs.includeCoolDown,
                        onCheckedChange = onSetIncludeCoolDown,
                        testTag = "settings_cooldown_switch",
                    )
                }
            }
        }

        // Privacy & Reset Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Data & Privacy", style = MaterialTheme.typography.titleLarge, color = Slate900)
                    AthleticOutlinedButton(
                        text = "Privacy Policy & Local Storage",
                        icon = Icons.Default.Policy,
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier.testTag("settings_privacy_button"),
                    )
                    AthleticOutlinedButton(
                        text = "Reset Progress & Logs",
                        icon = Icons.Default.DeleteForever,
                        borderColor = RedAlert.copy(alpha = 0.5f),
                        contentColor = RedAlert,
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("settings_reset_progress_button"),
                    )
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(stringResource(R.string.privacy_policy_title), style = MaterialTheme.typography.titleLarge, color = Slate900)
            },
            text = {
                Text(
                    text = "FitPulse stores your workout logs, weigh-ins, water intake, custom routines, and timer settings locally on your device using Android Room and DataStore Preferences.\n\nWhen SUPABASE_URL and SUPABASE_ANON_KEY are configured in AI Studio Secrets, email sign-up, verification, sign-in, and TOTP 2FA connect to your Supabase project over HTTPS. Session tokens stay in memory and are not logged or written as plaintext. SMS, WhatsApp, and offline guest mode remain local.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Got It", color = CoralDark, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text("Reset All Progress?", style = MaterialTheme.typography.titleLarge, color = Slate900)
            },
            text = {
                Text(
                    text = "This permanently deletes all workout logs, weigh-in entries, and daily plan preview unlocks stored on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_reset_progress_button"),
                ) {
                    Text("Reset", color = RedAlert, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Cancel", color = Slate600)
                }
            },
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Slate900)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Slate600)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = CoralPrimary),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun DurationStepperRow(
    label: String,
    seconds: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    accent: Color,
    tagPrefix: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = Slate900)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrease,
                modifier = Modifier.testTag("${tagPrefix}_minus"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = Slate100,
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease $label", tint = Slate900, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Text(
                text = "${seconds}s",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            IconButton(
                onClick = onIncrease,
                modifier = Modifier.testTag("${tagPrefix}_plus"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = Slate100,
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Add, contentDescription = "Increase $label", tint = Slate900, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
