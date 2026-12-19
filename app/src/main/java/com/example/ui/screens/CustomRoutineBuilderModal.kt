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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ExerciseLibrary
import com.example.data.model.calculateMetCalories
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.ExerciseDemoCanvas
import com.example.ui.components.StatusPill
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RedAlert
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite

@Composable
fun CustomRoutineBuilderModal(
    userWeightKg: Float,
    workDurationSec: Int,
    restDurationSec: Int,
    onSaveRoutine: (name: String, exerciseIds: List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var routineName by remember { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf<String>() }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val selectedExercises = selectedIds.mapNotNull { ExerciseLibrary.findById(it) }
    val estCalories = selectedExercises.sumOf {
        calculateMetCalories(it.metValue, userWeightKg, workDurationSec).toDouble()
    }.toInt()
    val estMinutes = ((selectedExercises.size * (workDurationSec + restDurationSec)) / 60f)
        .let { kotlin.math.ceil(it).toInt() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Slate50) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .imePadding(),
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Custom Routine Builder", style = MaterialTheme.typography.headlineMedium, color = Slate900)
                        Text("Tap exercises below to build your session.", style = MaterialTheme.typography.bodySmall, color = Slate600)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_routine_builder")) {
                        Icon(Icons.Default.Close, contentDescription = "Close builder", tint = Slate900)
                    }
                }

                // Name input + Live Summary Pill Bar
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = routineName,
                        onValueChange = { routineName = it; errorMsg = null },
                        label = { Text("Routine Name") },
                        placeholder = { Text("e.g., Quick Core Blast") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("routine_name_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoralPrimary,
                            unfocusedBorderColor = Slate200,
                        ),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(
                            text = "${selectedIds.size} selected",
                            containerColor = CoralSoft,
                            contentColor = CoralDark,
                        )
                        StatusPill(
                            text = "~$estMinutes min",
                            containerColor = EmeraldSoft,
                            contentColor = EmeraldDark,
                        )
                        StatusPill(
                            text = "$estCalories kcal",
                            icon = Icons.Default.LocalFireDepartment,
                            containerColor = Slate200.copy(alpha = 0.7f),
                            contentColor = Slate900,
                        )
                    }
                    if (errorMsg != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = RedAlert)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Animated Exercise Library Picker
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(ExerciseLibrary.allLibrary, key = { it.id }) { ex ->
                        val isSelected = selectedIds.contains(ex.id)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    errorMsg = null
                                    if (isSelected) selectedIds.remove(ex.id) else selectedIds.add(ex.id)
                                }
                                .testTag("builder_ex_${ex.id}"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) CoralSoft else SurfaceWhite
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) CoralPrimary else Slate200,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    modifier = Modifier.size(56.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, Slate200),
                                ) {
                                    ExerciseDemoCanvas(
                                        exercise = ex,
                                        accentColor = if (isSelected) CoralPrimary else EmeraldAccent,
                                        compact = true,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp),
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.name, style = MaterialTheme.typography.titleSmall, color = Slate900)
                                    Text(
                                        text = "${ex.targetMuscle} • ${ex.metValue} MET",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) CoralDark else EmeraldDark,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) CoralPrimary else Slate200),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Add,
                                        contentDescription = if (isSelected) "Remove ${ex.name}" else "Add ${ex.name}",
                                        tint = if (isSelected) SurfaceWhite else Slate900,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Save Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceWhite,
                    shadowElevation = 6.dp,
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        AthleticPrimaryButton(
                            text = "Save Custom Routine (${selectedIds.size})",
                            icon = Icons.Default.Save,
                            onClick = {
                                when {
                                    routineName.trim().length < 2 -> errorMsg = "Enter a name for your routine."
                                    selectedIds.isEmpty() -> errorMsg = "Select at least 1 exercise."
                                    else -> {
                                        onSaveRoutine(routineName.trim(), selectedIds.toList())
                                        onDismiss()
                                    }
                                }
                            },
                            modifier = Modifier.testTag("save_custom_routine_button"),
                        )
                    }
                }
            }
        }
    }
}
