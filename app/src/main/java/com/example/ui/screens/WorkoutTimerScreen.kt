package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.Exercise
import com.example.data.model.ExerciseLibrary
import com.example.data.model.UserPreferences
import com.example.data.model.WorkoutCatalog
import com.example.data.model.WorkoutPlan
import com.example.ui.TimerPhase
import com.example.ui.TimerUiState
import com.example.ui.components.AthleticOutlinedButton
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.ExerciseDemoCanvas
import com.example.ui.components.FullscreenExerciseDemoModal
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
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite

@Composable
fun TimerTabScreen(
    timerState: TimerUiState,
    prefs: UserPreferences,
    customPlans: List<WorkoutPlan>,
    isPlanUnlocked: (WorkoutPlan) -> Boolean,
    onSelectPlan: (WorkoutPlan) -> Unit,
    onToggleVoiceCoach: () -> Unit,
    onToggleWarmUp: () -> Unit,
    onToggleCoolDown: () -> Unit,
    onStartWorkout: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val availablePlans = customPlans + WorkoutCatalog.allPlans.filter { isPlanUnlocked(it) }
    val selectedPlan = timerState.activePlan
    val realCal = selectedPlan.estimatedCaloriesForWeight(
        prefs.currentWeightKg,
        prefs.workDurationSec,
        prefs.restDurationSec,
    )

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
        item {
            Column {
                Text("Interval Timer", style = MaterialTheme.typography.headlineLarge, color = Slate900)
                Text(
                    text = "Articulated form demos, spoken prompts, and MET calories (${prefs.weightUnit.formatFromKg(prefs.currentWeightKg)}).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600,
                )
            }
        }

        // Quick Session Option Toggles (Warm-Up, Cool-Down, Voice Coach)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SessionOptionChip(
                    label = "60s Warm-Up",
                    selected = prefs.includeWarmUp,
                    icon = Icons.Default.LocalFireDepartment,
                    onClick = onToggleWarmUp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chip_toggle_warmup"),
                )
                SessionOptionChip(
                    label = "30s Cool",
                    selected = prefs.includeCoolDown,
                    icon = Icons.Default.SelfImprovement,
                    onClick = onToggleCoolDown,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chip_toggle_cooldown"),
                )
                SessionOptionChip(
                    label = "Voice",
                    selected = prefs.voiceCoachEnabled,
                    icon = if (prefs.voiceCoachEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                    onClick = onToggleVoiceCoach,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chip_toggle_voice"),
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availablePlans, key = { it.id }) { plan ->
                    val selected = plan.id == selectedPlan.id
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onSelectPlan(plan) }
                            .testTag("timer_plan_chip_${plan.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) CoralPrimary else SurfaceWhite,
                        border = BorderStroke(1.dp, if (selected) CoralPrimary else Slate200),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = plan.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) SurfaceWhite else Slate900,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StatusPill(
                        text = "${selectedPlan.exercises.size} MOVES • ${prefs.workDurationSec}S / ${prefs.restDurationSec}S",
                        containerColor = CoralSoft,
                        contentColor = CoralDark,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = selectedPlan.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Slate900,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        IntervalMiniStat("Work", "${prefs.workDurationSec}s", CoralDark)
                        IntervalMiniStat("Rest", "${prefs.restDurationSec}s", EmeraldDark)
                        IntervalMiniStat("Est. Burn", "$realCal kcal", Slate900)
                    }
                    Spacer(Modifier.height(20.dp))
                    AthleticPrimaryButton(
                        text = "Start Full-Screen Timer",
                        icon = Icons.Default.PlayArrow,
                        onClick = onStartWorkout,
                        modifier = Modifier.testTag("start_fullscreen_timer_button"),
                    )
                }
            }
        }

        item {
            Text(
                text = "Exercise Lineup (${selectedPlan.exercises.size})",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        items(selectedPlan.exercises.indices.toList()) { idx ->
            val ex = selectedPlan.exercises[idx]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Slate50,
                        border = BorderStroke(1.dp, Slate200),
                    ) {
                        ExerciseDemoCanvas(
                            exercise = ex,
                            accentColor = CoralPrimary,
                            compact = true,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${idx + 1}. ${ex.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                        )
                        Text(
                            text = "${ex.targetMuscle} • ${ex.metValue} MET",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldDark,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(ex.cueAlignment, style = MaterialTheme.typography.bodySmall, color = Slate600)
                        Text(ex.cueBreathing, style = MaterialTheme.typography.bodySmall, color = Slate600)
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionOptionChip(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) EmeraldSoft else SurfaceWhite,
        border = BorderStroke(1.dp, if (selected) EmeraldAccent else Slate200),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) EmeraldDark else Slate600,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) EmeraldDark else Slate600,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun FullScreenWorkoutTimer(
    timerState: TimerUiState,
    soundEnabled: Boolean,
    voiceCoachEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleVoiceCoach: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPause: () -> Unit,
    onSwapExercise: () -> Unit,
    onSkip: () -> Unit,
    onRestart: () -> Unit,
    onSaveProgress: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    if (timerState.phase == TimerPhase.COMPLETE) {
        WorkoutCompleteScreen(
            timerState = timerState,
            onSaveProgress = onSaveProgress,
            onRestart = onRestart,
            onDone = onClose,
        )
        return
    }

    val plan = timerState.activePlan
    val exercises = timerState.activeExercises
    val currentExercise = when (timerState.phase) {
        TimerPhase.WARM_UP -> ExerciseLibrary.warmUpExercise
        TimerPhase.COOL_DOWN -> ExerciseLibrary.coolDownExercise
        else -> exercises.getOrNull(timerState.currentExerciseIndex) ?: exercises.first()
    }
    val nextExercise = when (timerState.phase) {
        TimerPhase.WARM_UP -> exercises.firstOrNull()
        TimerPhase.COOL_DOWN -> null
        else -> exercises.getOrNull(timerState.currentExerciseIndex + 1)
    }

    val isWork = timerState.phase == TimerPhase.WORK || timerState.phase == TimerPhase.IDLE
    val isWarmUp = timerState.phase == TimerPhase.WARM_UP
    val isCoolDown = timerState.phase == TimerPhase.COOL_DOWN
    val displayExercise = if (timerState.phase == TimerPhase.REST && nextExercise != null) nextExercise else currentExercise
    val swapAvailable = timerState.phase in setOf(TimerPhase.WORK, TimerPhase.IDLE) &&
        ExerciseLibrary.resolveSwap(currentExercise) != null

    var demoModalExercise by remember { mutableStateOf<Exercise?>(null) }
    var wasRunningBeforeDemo by remember { mutableStateOf(false) }

    val phaseTargetColor = when {
        isWarmUp -> AmberGold
        isCoolDown -> SkyInfo
        isWork -> CoralPrimary
        else -> EmeraldAccent
    }
    val phaseTargetBg = when {
        isWarmUp -> AmberSoft
        isCoolDown -> SkySoft
        isWork -> CoralSoft
        else -> EmeraldSoft
    }
    val phaseTextColor = when {
        isWarmUp -> Slate900
        isCoolDown -> SkyInfo
        isWork -> CoralDark
        else -> EmeraldDark
    }

    val phaseColor by animateColorAsState(targetValue = phaseTargetColor, label = "phase_color")
    val phaseBg by animateColorAsState(targetValue = phaseTargetBg, label = "phase_bg")

    val targetProgress = if (timerState.totalPhaseSeconds > 0) {
        timerState.remainingSeconds.toFloat() / timerState.totalPhaseSeconds.toFloat()
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "ring_progress",
    )

    Surface(modifier = Modifier.fillMaxSize(), color = Slate50) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Header with Beep + Voice Coach Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("timer_close_button")) {
                    Icon(Icons.Default.Close, contentDescription = "Exit timer", tint = Slate900)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(plan.title, style = MaterialTheme.typography.titleSmall, color = Slate900, maxLines = 1)
                    val subtitle = when {
                        isWarmUp -> "Dynamic Warm-Up"
                        isCoolDown -> "Cool-Down Stretch"
                        else -> "Exercise ${timerState.currentExerciseIndex + 1} of ${exercises.size}"
                    }
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Slate600)
                }
                IconButton(onClick = onToggleVoiceCoach, modifier = Modifier.testTag("timer_voice_toggle")) {
                    Icon(
                        imageVector = if (voiceCoachEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                        contentDescription = if (voiceCoachEnabled) "Mute voice coach" else "Enable voice coach",
                        tint = if (voiceCoachEnabled) EmeraldDark else Slate600,
                    )
                }
                IconButton(onClick = onToggleSound, modifier = Modifier.testTag("timer_sound_toggle")) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = if (soundEnabled) "Mute sound cues" else "Enable sound cues",
                        tint = if (soundEnabled) CoralDark else Slate600,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            StatusPill(
                text = when (timerState.phase) {
                    TimerPhase.WARM_UP -> "WARM-UP • PREP JOINTS"
                    TimerPhase.REST -> "REST & RECOVER"
                    TimerPhase.COOL_DOWN -> "COOL-DOWN • STRETCH"
                    TimerPhase.IDLE -> "READY TO START"
                    else -> "WORK • GO!"
                },
                containerColor = phaseBg,
                contentColor = phaseTextColor,
            )

            Spacer(Modifier.height(12.dp))

            // Large Circular Countdown Ring with Articulated IK Demo inside
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.80f)
                    .widthIn(max = 286.dp)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 18.dp.toPx()
                    val diameter = size.minDimension - strokePx
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    drawArc(
                        color = Color(0xFFE2E8F0),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = phaseColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp, vertical = 26.dp),
                ) {
                    ExerciseDemoCanvas(
                        exercise = displayExercise,
                        accentColor = phaseColor,
                        compact = false,
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .weight(1f)
                            .clickable {
                                wasRunningBeforeDemo = timerState.isRunning
                                onPause()
                                demoModalExercise = displayExercise
                            }
                            .testTag("ring_exercise_demo"),
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = String.format(java.util.Locale.US, "%02d", timerState.remainingSeconds),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = androidx.compose.ui.unit.TextUnit(46f, androidx.compose.ui.unit.TextUnitType.Sp),
                                lineHeight = androidx.compose.ui.unit.TextUnit(48f, androidx.compose.ui.unit.TextUnitType.Sp),
                            ),
                            color = if (timerState.remainingSeconds in 1..3) CoralDark else Slate900,
                        )
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            Text("SEC", style = MaterialTheme.typography.labelSmall, color = Slate600)
                            Text(
                                text = "${timerState.caloriesBurned} kcal",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDark,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Active Exercise Card with Swap/Easier + Demo Buttons + 2-Line Form Cues
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (timerState.phase == TimerPhase.REST && nextExercise != null) {
                                    "Up Next: ${nextExercise.name}"
                                } else {
                                    currentExercise.name
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = Slate900,
                            )
                            Text(
                                text = "${displayExercise.targetMuscle} • ${displayExercise.metValue} MET",
                                style = MaterialTheme.typography.labelSmall,
                                color = phaseTextColor,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Action Pills: Swap/Easier & Fullscreen Demo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (swapAvailable) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { onSwapExercise() }
                                    .testTag("swap_easier_button"),
                                shape = RoundedCornerShape(14.dp),
                                color = Slate100,
                                border = BorderStroke(1.dp, Slate200),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.SwapHoriz, contentDescription = "Swap exercise", tint = Slate900, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Swap / ${currentExercise.swapLabel ?: "Easier"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Slate900,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable {
                                    wasRunningBeforeDemo = timerState.isRunning
                                    onPause()
                                    demoModalExercise = displayExercise
                                }
                                .testTag("open_fullscreen_demo_button"),
                            shape = RoundedCornerShape(14.dp),
                            color = phaseBg,
                            border = BorderStroke(1.dp, phaseColor.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.OpenInFull, contentDescription = "Open fullscreen form demo", tint = phaseTextColor, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Form Demo", style = MaterialTheme.typography.labelMedium, color = phaseTextColor)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    FormCueRow(Icons.Default.FitnessCenter, "Form", displayExercise.cueAlignment, Slate900)
                    Spacer(Modifier.height(6.dp))
                    FormCueRow(Icons.Default.Air, "Breath", displayExercise.cueBreathing, EmeraldDark)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Next Up Preview Banner with Mini Articulated Thumbnail
            if (nextExercise != null && timerState.phase != TimerPhase.REST) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            wasRunningBeforeDemo = timerState.isRunning
                            onPause()
                            demoModalExercise = nextExercise
                        }
                        .testTag("next_up_preview_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = Slate100,
                    border = BorderStroke(1.dp, Slate200),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, Slate200),
                        ) {
                            ExerciseDemoCanvas(
                                exercise = nextExercise,
                                accentColor = EmeraldAccent,
                                compact = true,
                                modifier = Modifier.fillMaxSize().padding(3.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("NEXT UP • TAP FOR DEMO", style = MaterialTheme.typography.labelSmall, color = CoralDark)
                            Text(
                                text = "${nextExercise.name} · ${nextExercise.targetMuscle}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Slate900,
                                maxLines = 1,
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.OpenInFull,
                            contentDescription = "Preview next exercise demo",
                            tint = Slate600,
                            modifier = Modifier.padding(end = 6.dp).size(16.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Large Thumb-Friendly Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable { onRestart() }
                        .testTag("timer_restart_button"),
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, Slate200),
                    shape = CircleShape,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart workout", tint = Slate900)
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    AthleticPrimaryButton(
                        text = if (timerState.isRunning) "Pause" else if (timerState.phase == TimerPhase.IDLE) "Start" else "Resume",
                        icon = if (timerState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        containerColor = phaseColor,
                        onClick = onTogglePlayPause,
                        modifier = Modifier.testTag("timer_play_pause_button"),
                    )
                }

                Surface(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable { onSkip() }
                        .testTag("timer_skip_button"),
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, Slate200),
                    shape = CircleShape,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Skip exercise", tint = Slate900)
                    }
                }
            }
        }
    }

    demoModalExercise?.let { modalEx ->
        FullscreenExerciseDemoModal(
            exercise = modalEx,
            isWorkPhase = isWork,
            onResume = {
                demoModalExercise = null
                if (wasRunningBeforeDemo && !timerState.isRunning) {
                    onTogglePlayPause()
                }
            },
            onDismiss = { demoModalExercise = null },
        )
    }
}

@Composable
private fun FormCueRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    cue: String,
    tint: Color,
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.padding(top = 2.dp).size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = cue, style = MaterialTheme.typography.bodyMedium, color = Slate600)
    }
}

@Composable
private fun WorkoutCompleteScreen(
    timerState: TimerUiState,
    onSaveProgress: () -> Unit,
    onRestart: () -> Unit,
    onDone: () -> Unit,
) {
    val mins = (timerState.elapsedTotalSeconds / 60).coerceAtLeast(1)
    val secs = timerState.elapsedTotalSeconds % 60
    Surface(modifier = Modifier.fillMaxSize(), color = Slate50) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.size(96.dp).clip(CircleShape).background(EmeraldSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = "Workout complete", tint = EmeraldDark, modifier = Modifier.size(52.dp))
            }
            Spacer(Modifier.height(18.dp))
            StatusPill("SESSION COMPLETE", EmeraldAccent, SurfaceWhite)
            Spacer(Modifier.height(10.dp))
            Text("Crushed It!", style = MaterialTheme.typography.displayMedium, color = Slate900)
            Text(timerState.activePlan.title, style = MaterialTheme.typography.bodyLarge, color = Slate600, textAlign = TextAlign.Center)

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    CompletionStat(Icons.Default.Timer, "Total Time", String.format(java.util.Locale.US, "%d:%02d", mins, secs))
                    CompletionStat(Icons.Default.LocalFireDepartment, "Calories", "${timerState.caloriesBurned}")
                    CompletionStat(Icons.Default.CheckCircle, "Moves", "${timerState.activeExercises.size}")
                }
            }

            Spacer(Modifier.height(24.dp))

            AthleticPrimaryButton(
                text = if (timerState.isSavedToProgress) "Saved to Progress" else "Save to Progress",
                icon = Icons.Default.CheckCircle,
                containerColor = if (timerState.isSavedToProgress) EmeraldDark else CoralPrimary,
                enabled = !timerState.isSavedToProgress,
                onClick = onSaveProgress,
                modifier = Modifier.testTag("save_workout_progress_button"),
            )
            Spacer(Modifier.height(12.dp))
            AthleticOutlinedButton(
                text = "Back to Workouts",
                onClick = onDone,
                modifier = Modifier.testTag("back_to_workouts_button"),
            )
            Spacer(Modifier.height(8.dp))
            AthleticOutlinedButton("Do It Again", onRestart, icon = Icons.Default.Refresh)
        }
    }
}

@Composable
private fun CompletionStat(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium, color = Slate900)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Slate600)
    }
}

@Composable
private fun IntervalMiniStat(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = valueColor)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Slate600)
    }
}
