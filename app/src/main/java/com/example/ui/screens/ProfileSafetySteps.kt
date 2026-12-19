package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FitnessLevel
import com.example.data.model.WeightUnit
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.RedAlert
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite
import java.util.Locale

@Composable
fun ProfileSetupStep(
    initialName: String,
    initialWeightKg: Float,
    initialGoalKg: Float,
    initialUnit: WeightUnit,
    initialLevel: FitnessLevel,
    onBack: () -> Unit,
    onNext: (String, Float, Float, WeightUnit, FitnessLevel) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var unit by remember { mutableStateOf(initialUnit) }
    var currentText by remember {
        mutableStateOf(String.format(Locale.US, "%.1f", initialUnit.fromKg(initialWeightKg)))
    }
    var goalText by remember {
        mutableStateOf(String.format(Locale.US, "%.1f", initialUnit.fromKg(initialGoalKg)))
    }
    var level by remember { mutableStateOf(initialLevel) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Slate900)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Your Starting Baseline",
            style = MaterialTheme.typography.headlineLarge,
            color = Slate900,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Personalize your weight unit, goal target, and daily workout pace.",
            style = MaterialTheme.typography.bodyMedium,
            color = Slate600,
        )
        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Display Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CoralPrimary,
                        unfocusedBorderColor = Slate200,
                    ),
                )

                Spacer(Modifier.height(14.dp))

                // Weight Unit Toggle (kg default)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Weight Unit", style = MaterialTheme.typography.titleSmall, color = Slate900)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Slate100,
                    ) {
                        Row(modifier = Modifier.padding(3.dp)) {
                            WeightUnit.entries.forEach { candidate ->
                                val selected = candidate == unit
                                Surface(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            if (candidate != unit) {
                                                val currVal = currentText.toFloatOrNull()
                                                val goalVal = goalText.toFloatOrNull()
                                                if (currVal != null) {
                                                    val kg = unit.toKg(currVal)
                                                    currentText = String.format(Locale.US, "%.1f", candidate.fromKg(kg))
                                                }
                                                if (goalVal != null) {
                                                    val kg = unit.toKg(goalVal)
                                                    goalText = String.format(Locale.US, "%.1f", candidate.fromKg(kg))
                                                }
                                                unit = candidate
                                            }
                                        }
                                        .testTag("unit_toggle_${candidate.label}"),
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

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = currentText,
                        onValueChange = { currentText = it; error = null },
                        label = { Text("Current (${unit.label})") },
                        leadingIcon = { Icon(Icons.Default.MonitorWeight, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_current_weight_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoralPrimary,
                            unfocusedBorderColor = Slate200,
                        ),
                    )
                    OutlinedTextField(
                        value = goalText,
                        onValueChange = { goalText = it; error = null },
                        label = { Text("Goal (${unit.label})") },
                        leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_goal_weight_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = Slate200,
                        ),
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text("Fitness Level", style = MaterialTheme.typography.titleSmall, color = Slate900)
                Spacer(Modifier.height(8.dp))

                FitnessLevel.entries.forEach { item ->
                    val selected = level == item
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { level = item }
                            .testTag("fitness_level_${item.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) CoralSoft else Slate50,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) CoralPrimary else Slate200,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (selected) Icons.Default.CheckCircle else Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = if (selected) CoralDark else Slate600,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) CoralDark else Slate900,
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate600,
                                )
                            }
                        }
                    }
                }

                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(text = error!!, color = RedAlert, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        AthleticPrimaryButton(
            text = "Continue to Safety Notice",
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            onClick = {
                val curr = currentText.toFloatOrNull()
                val goal = goalText.toFloatOrNull()
                when {
                    curr == null || curr <= 20f -> error = "Enter a valid current weight."
                    goal == null || goal <= 20f -> error = "Enter a valid goal weight."
                    else -> onNext(
                        name.trim().ifBlank { "Athlete" },
                        unit.toKg(curr),
                        unit.toKg(goal),
                        unit,
                        level,
                    )
                }
            },
            modifier = Modifier.testTag("profile_next_button"),
        )
    }
}

@Composable
fun SafetyDisclaimerStep(
    userName: String,
    onBack: () -> Unit,
    onAcceptAndStart: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Slate900)
        }
        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(24.dp)),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_morning_burn_1797658026588),
                contentDescription = "Morning athletic energy artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x110F172A), Color(0xBB0F172A))
                        )
                    )
                    .padding(18.dp),
                contentAlignment = Alignment.BottomStart,
            ) {
                Text(
                    text = "You're almost ready, $userName!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SurfaceWhite,
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(EmeraldSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = "Safety disclaimer",
                            tint = EmeraldDark,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "Safety First",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Slate900,
                    )
                }

                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Slate50,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.disclaimer_text),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = Slate900,
                        modifier = Modifier.padding(16.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))
                SafetyBullet("Start with 2–3 minutes of light marching or arm circles.")
                SafetyBullet("Stop immediately if you feel sharp joint pain or dizziness.")
                SafetyBullet("Keep water nearby and breathe steadily on every rep.")
            }
        }

        Spacer(Modifier.height(24.dp))
        AthleticPrimaryButton(
            text = stringResource(R.string.disclaimer_cta),
            icon = Icons.Default.CheckCircle,
            containerColor = EmeraldAccent,
            onClick = onAcceptAndStart,
            modifier = Modifier.testTag("safety_accept_start_button"),
        )
    }
}

@Composable
private fun SafetyBullet(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = EmeraldAccent,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = Slate600)
    }
}
