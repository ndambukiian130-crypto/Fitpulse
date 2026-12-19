package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.WorkoutCatalog
import com.example.data.model.WorkoutPlan
import com.example.ui.MainUiState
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
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SkySoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay

@Composable
fun WorkoutsHomeScreen(
    uiState: MainUiState,
    isPlanUnlocked: (WorkoutPlan) -> Boolean,
    onStartPlan: (WorkoutPlan) -> Unit,
    onUnlockPlanToday: (String) -> Unit,
    onEnableProPreview: () -> Unit,
    onAddWaterCup: () -> Unit,
    onRemoveWaterCup: () -> Unit,
    onSaveCustomRoutine: (String, List<String>) -> Unit,
    onDeleteCustomRoutine: (Long) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val freePlans = remember { WorkoutCatalog.allPlans.filter { !it.isPro } }
    val proPlans = remember { WorkoutCatalog.allPlans.filter { it.isPro } }
    var lockedModalPlan by remember { mutableStateOf<WorkoutPlan?>(null) }
    var showRoutineBuilder by remember { mutableStateOf(false) }

    val authLabel = when {
        uiState.prefs.isSignedIn && uiState.prefs.biometricEnabled -> "Verified + Bio"
        uiState.prefs.isSignedIn -> "Verified • ${uiState.prefs.verificationChannel.label}"
        else -> "Offline Guest"
    }
    val authIcon = when {
        uiState.prefs.isSignedIn && uiState.prefs.biometricEnabled -> Icons.Default.Fingerprint
        uiState.prefs.isSignedIn -> Icons.Default.VerifiedUser
        else -> Icons.Default.LockOpen
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Greeting Header
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        text = authLabel,
                        icon = authIcon,
                        containerColor = if (uiState.prefs.isSignedIn) EmeraldSoft else Slate200.copy(alpha = 0.7f),
                        contentColor = if (uiState.prefs.isSignedIn) EmeraldDark else Slate600,
                    )
                    StatusPill(
                        text = "${uiState.stats.streakDays}d Streak",
                        icon = Icons.Default.LocalFireDepartment,
                        containerColor = CoralSoft,
                        contentColor = CoralDark,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Hey, ${uiState.prefs.userName.split(" ").firstOrNull() ?: "Athlete"}!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Slate900,
                )
                Text(
                    text = "${uiState.prefs.fitnessLevel.label} • ${uiState.prefs.workDurationSec}s/${uiState.prefs.restDurationSec}s • ${uiState.prefs.weightUnit.formatFromKg(uiState.prefs.currentWeightKg)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600,
                )
            }
        }

        // 3 Summary Metric Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricSummaryCard(
                    label = "Streak",
                    value = "${uiState.stats.streakDays}",
                    unit = "days",
                    icon = Icons.Default.LocalFireDepartment,
                    accentColor = CoralPrimary,
                    accentBg = CoralSoft,
                    modifier = Modifier.weight(1f),
                )
                MetricSummaryCard(
                    label = "Active",
                    value = "${uiState.stats.weeklyActiveMinutes}",
                    unit = "min/wk",
                    icon = Icons.Default.AccessTime,
                    accentColor = EmeraldDark,
                    accentBg = EmeraldSoft,
                    modifier = Modifier.weight(1f),
                )
                MetricSummaryCard(
                    label = "Burned",
                    value = "${uiState.stats.weeklyCalories}",
                    unit = "kcal",
                    icon = Icons.Default.FitnessCenter,
                    accentColor = AmberGold,
                    accentBg = AmberSoft,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Compact Daily Water Tracker (+1 Cup / Target 8)
        item {
            WaterTrackerCard(
                cups = uiState.stats.waterCupsToday,
                target = uiState.stats.waterTargetCups,
                onAddCup = onAddWaterCup,
                onRemoveCup = onRemoveWaterCup,
            )
        }

        // Custom Routines Section + Create Button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "My Custom Routines",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900,
                )
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { showRoutineBuilder = true }
                        .testTag("open_routine_builder_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = CoralSoft,
                    border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = CoralDark, modifier = Modifier.size(16.dp))
                        Text("Create", style = MaterialTheme.typography.labelLarge, color = CoralDark)
                    }
                }
            }
        }

        if (uiState.customPlans.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRoutineBuilder = true },
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, Slate200),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(CoralSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = CoralDark)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Build Your Own Fat-Burn Mix", style = MaterialTheme.typography.titleSmall, color = Slate900)
                            Text("Pick moves from the animated exercise library & save offline.", style = MaterialTheme.typography.bodySmall, color = Slate600)
                        }
                    }
                }
            }
        } else {
            items(uiState.customPlans, key = { it.id }) { plan ->
                CustomRoutineCard(
                    plan = plan,
                    onStart = { onStartPlan(plan) },
                    onDelete = { plan.customDbId?.let(onDeleteCustomRoutine) },
                )
            }
        }

        // Section: Free Plans
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Free Fat-Burn Plans",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900,
                )
                Text(
                    text = "MET-calibrated",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldDark,
                )
            }
        }

        items(freePlans, key = { it.id }) { plan ->
            val realCal = plan.estimatedCaloriesForWeight(
                uiState.prefs.currentWeightKg,
                uiState.prefs.workDurationSec,
                uiState.prefs.restDurationSec,
            )
            WorkoutPlanCard(
                plan = plan,
                displayCalories = realCal,
                isLocked = false,
                isUnlockedToday = false,
                onClick = { onStartPlan(plan) },
            )
        }

        // Section: Pro Plans
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Pro Shred Plans",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900,
                )
                StatusPill(
                    text = if (uiState.prefs.isProUnlocked) "PRO ACTIVE" else "PRO",
                    icon = Icons.Default.Star,
                    containerColor = if (uiState.prefs.isProUnlocked) EmeraldSoft else AmberSoft,
                    contentColor = if (uiState.prefs.isProUnlocked) EmeraldDark else Slate900,
                )
            }
        }

        items(proPlans, key = { it.id }) { plan ->
            val unlocked = isPlanUnlocked(plan)
            val realCal = plan.estimatedCaloriesForWeight(
                uiState.prefs.currentWeightKg,
                uiState.prefs.workDurationSec,
                uiState.prefs.restDurationSec,
            )
            WorkoutPlanCard(
                plan = plan,
                displayCalories = realCal,
                isLocked = !unlocked,
                isUnlockedToday = plan.isPro && unlocked && !uiState.prefs.isProUnlocked,
                onClick = {
                    if (unlocked) onStartPlan(plan) else lockedModalPlan = plan
                },
            )
        }
    }

    if (showRoutineBuilder) {
        CustomRoutineBuilderModal(
            userWeightKg = uiState.prefs.currentWeightKg,
            workDurationSec = uiState.prefs.workDurationSec,
            restDurationSec = uiState.prefs.restDurationSec,
            onSaveRoutine = onSaveCustomRoutine,
            onDismiss = { showRoutineBuilder = false },
        )
    }

    lockedModalPlan?.let { plan ->
        ProPlanUnlockDialog(
            plan = plan,
            onDismiss = { lockedModalPlan = null },
            onUnlockForToday = {
                onUnlockPlanToday(plan.id)
                lockedModalPlan = null
                onStartPlan(plan)
            },
            onEnableProPreview = {
                onEnableProPreview()
                lockedModalPlan = null
                onStartPlan(plan)
            },
        )
    }
}

@Composable
private fun WaterTrackerCard(
    cups: Int,
    target: Int,
    onAddCup: () -> Unit,
    onRemoveCup: () -> Unit,
) {
    val progress = (cups.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, if (cups >= target) EmeraldAccent else SkyInfo.copy(alpha = 0.25f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (cups >= target) EmeraldSoft else SkySoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.WaterDrop,
                            contentDescription = "Daily hydration",
                            tint = if (cups >= target) EmeraldDark else SkyInfo,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (cups >= target) "Hydration Goal Hit!" else "Daily Water",
                            style = MaterialTheme.typography.titleSmall,
                            color = Slate900,
                        )
                        Text(
                            text = "$cups / $target cups",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (cups >= target) EmeraldDark else SkyInfo,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRemoveCup,
                        enabled = cups > 0,
                        modifier = Modifier.testTag("water_minus_button"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Slate100,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Remove, contentDescription = "Remove 1 cup", tint = Slate900, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onAddCup)
                            .testTag("water_plus_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = SkyInfo,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(16.dp))
                            Text("1 Cup", style = MaterialTheme.typography.labelLarge, color = SurfaceWhite)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (cups >= target) EmeraldAccent else SkyInfo,
                trackColor = Slate100,
            )
        }
    }
}

@Composable
private fun CustomRoutineCard(
    plan: WorkoutPlan,
    onStart: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onStart)
            .testTag("custom_routine_${plan.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = CoralPrimary,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Start ${plan.title}", tint = SurfaceWhite)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(plan.title, style = MaterialTheme.typography.titleMedium, color = Slate900)
                Text(
                    text = "${plan.exercises.size} moves · ~${plan.durationMinutes} min · ${plan.estimatedCalories} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_custom_${plan.id}"),
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete ${plan.title}", tint = Slate500)
            }
        }
    }
}

@Composable
private fun MetricSummaryCard(
    label: String,
    value: String,
    unit: String,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accentBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium,
                color = Slate900,
                maxLines = 1,
            )
            Text(
                text = "$label · $unit",
                style = MaterialTheme.typography.labelSmall,
                color = Slate600,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WorkoutPlanCard(
    plan: WorkoutPlan,
    displayCalories: Int,
    isLocked: Boolean,
    isUnlockedToday: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("workout_card_${plan.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (isLocked) BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)) else null,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp),
            ) {
                Image(
                    painter = painterResource(id = plan.bannerRes),
                    contentDescription = plan.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x220F172A), Color(0xCC0F172A))
                            )
                        )
                        .padding(14.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopStart),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(
                            text = plan.difficulty.uppercase(),
                            containerColor = Color(0xCCFFFFFF),
                            contentColor = Slate900,
                        )
                        if (isLocked) {
                            StatusPill(
                                text = "LOCKED • PRO",
                                icon = Icons.Default.Lock,
                                containerColor = AmberGold,
                                contentColor = Slate900,
                            )
                        } else if (isUnlockedToday) {
                            StatusPill(
                                text = "24H PREVIEW",
                                icon = Icons.Default.LockOpen,
                                containerColor = EmeraldAccent,
                                contentColor = SurfaceWhite,
                            )
                        }
                    }

                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                        Text(plan.title, style = MaterialTheme.typography.titleLarge, color = SurfaceWhite)
                        Text(plan.subtitle, style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.9f), maxLines = 1)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MiniSpec(Icons.Default.Timer, "${plan.durationMinutes} min")
                    MiniSpec(Icons.Default.LocalFireDepartment, "$displayCalories kcal")
                    MiniSpec(Icons.Default.FitnessCenter, "${plan.exercises.size} moves")
                }

                Surface(
                    shape = CircleShape,
                    color = if (isLocked) AmberSoft else CoralPrimary,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.PlayArrow,
                            contentDescription = if (isLocked) "Unlock ${plan.title}" else "Start ${plan.title}",
                            tint = if (isLocked) Slate900 else SurfaceWhite,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniSpec(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Slate600, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = Slate600)
    }
}

@Composable
private fun ProPlanUnlockDialog(
    plan: WorkoutPlan,
    onDismiss: () -> Unit,
    onUnlockForToday: () -> Unit,
    onEnableProPreview: () -> Unit,
) {
    var previewCountdownRunning by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(5) }

    LaunchedEffect(previewCountdownRunning) {
        if (previewCountdownRunning) {
            while (countdown > 0) {
                delay(1000L)
                countdown -= 1
            }
            onUnlockForToday()
        }
    }

    AlertDialog(
        onDismissRequest = { if (!previewCountdownRunning) onDismiss() },
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (previewCountdownRunning) "Preparing Warm-Up Preview" else "Unlock ${plan.title}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900,
                )
            }
        },
        text = {
            if (previewCountdownRunning) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Quick Form Tip: Roll your shoulders back, brace your core, and exhale on every effort.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "${countdown}s",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.displayMedium,
                        color = CoralPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (5 - countdown) / 5f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                        color = CoralPrimary,
                        trackColor = Slate200,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Access all ${plan.exercises.size} guided bodyweight moves with articulated animations, voice cues, and MET tracking.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600,
                    )
                    Surface(shape = RoundedCornerShape(12.dp), color = EmeraldSoft, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Ad-free preview • Creator Program compliant. Ready for Google Play Billing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldDark,
                            )
                        }
                    }
                    AthleticPrimaryButton(
                        text = "Try Free 24-Hour Preview (5s)",
                        icon = Icons.Default.LockOpen,
                        onClick = { previewCountdownRunning = true },
                        modifier = Modifier.testTag("unlock_today_preview_button"),
                    )
                    AthleticOutlinedButton(
                        text = "Activate Pro Preview (Demo)",
                        icon = Icons.Default.Star,
                        borderColor = AmberGold,
                        contentColor = Slate900,
                        onClick = onEnableProPreview,
                        modifier = Modifier.testTag("activate_pro_preview_button"),
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            if (!previewCountdownRunning) {
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Not Now", color = Slate600)
                }
            }
        },
    )
}
