package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingDown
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.WeighInEntity
import com.example.data.model.WeightUnit
import com.example.ui.MainUiState
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.StatusPill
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun ProgressTrackerScreen(
    uiState: MainUiState,
    onLogWeighIn: (Float, String) -> Unit,
    onDeleteWeighIn: (Long) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val unit = uiState.prefs.weightUnit
    val currentKg = uiState.weighIns.lastOrNull()?.weightKg ?: uiState.prefs.currentWeightKg
    val goalKg = uiState.prefs.goalWeightKg
    val deltaDisplay = unit.fromKg(currentKg) - unit.fromKg(goalKg)
    val deltaLabel = if (deltaDisplay > 0.05f) {
        String.format(Locale.US, "%.1f %s to goal", abs(deltaDisplay), unit.label)
    } else if (deltaDisplay < -0.05f) {
        String.format(Locale.US, "%.1f %s below goal", abs(deltaDisplay), unit.label)
    } else {
        "Goal reached!"
    }

    var weighInput by remember(unit) {
        mutableStateOf(String.format(Locale.US, "%.1f", unit.fromKg(currentKg)))
    }
    var noteInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }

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
                Text(
                    text = "Progress & Weight",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Slate900,
                )
                Text(
                    text = "Track weigh-ins and stay consistent across the month.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600,
                )
            }
        }

        // Current vs Goal Weight Summary
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "CURRENT WEIGHT",
                            style = MaterialTheme.typography.labelSmall,
                            color = SurfaceWhite.copy(alpha = 0.7f),
                        )
                        Text(
                            text = unit.formatFromKg(currentKg),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineLarge,
                            color = SurfaceWhite,
                        )
                        Spacer(Modifier.height(4.dp))
                        StatusPill(
                            text = deltaLabel,
                            icon = Icons.Default.TrendingDown,
                            containerColor = EmeraldAccent,
                            contentColor = SurfaceWhite,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "GOAL TARGET",
                            style = MaterialTheme.typography.labelSmall,
                            color = SurfaceWhite.copy(alpha = 0.7f),
                        )
                        Text(
                            text = unit.formatFromKg(goalKg),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineMedium,
                            color = CoralPrimary,
                        )
                    }
                }
            }
        }

        // Weight vs Goal Chart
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShowChart, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Weight vs. Goal", style = MaterialTheme.typography.titleLarge, color = Slate900)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendDot("Actual", CoralPrimary)
                            LegendDot("Goal", EmeraldAccent)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    WeightLineChart(
                        weighIns = uiState.weighIns,
                        goalKg = goalKg,
                        unit = unit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                    )
                }
            }
        }

        // Log Weekly Weigh-In Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Log Weigh-In (${unit.label})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate900,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = weighInput,
                            onValueChange = { weighInput = it; inputError = null },
                            label = { Text("Weight (${unit.label})") },
                            leadingIcon = { Icon(Icons.Default.MonitorWeight, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weighin_value_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CoralPrimary,
                                unfocusedBorderColor = Slate200,
                            ),
                        )
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            label = { Text("Note (optional)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weighin_note_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CoralPrimary,
                                unfocusedBorderColor = Slate200,
                            ),
                        )
                    }
                    if (inputError != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(inputError!!, style = MaterialTheme.typography.bodySmall, color = RedAlert)
                    }
                    Spacer(Modifier.height(12.dp))
                    AthleticPrimaryButton(
                        text = "Save Weigh-In",
                        icon = Icons.Default.Add,
                        onClick = {
                            val parsed = weighInput.toFloatOrNull()
                            if (parsed == null || parsed <= 20f || parsed >= 650f) {
                                inputError = "Enter a realistic weight in ${unit.label}."
                            } else {
                                onLogWeighIn(parsed, noteInput)
                                noteInput = ""
                            }
                        },
                        modifier = Modifier.testTag("save_weighin_button"),
                    )
                }
            }
        }

        // Monthly Workout Heatmap
        item {
            MonthlyHeatmapCard(completedDateKeys = uiState.stats.completedDateKeys)
        }

        // Recent Weigh-In History
        if (uiState.weighIns.isNotEmpty()) {
            item {
                Text(
                    text = "Weigh-In History",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            items(uiState.weighIns.reversed().take(8), key = { it.id }) { entry ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, Slate200),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = unit.formatFromKg(entry.weightKg),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                            )
                            Text(
                                text = buildString {
                                    append(formatShortDate(entry.recordedAtEpochMs))
                                    if (entry.note.isNotBlank()) {
                                        append(" • ")
                                        append(entry.note)
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600,
                            )
                        }
                        IconButton(
                            onClick = { onDeleteWeighIn(entry.id) },
                            modifier = Modifier.testTag("delete_weighin_${entry.id}"),
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Delete weigh-in",
                                tint = Slate500,
                            )
                        }
                    }
                }
            }
        }

        // Recent Workout Logs
        item {
            Text(
                text = "Recent Workouts (${uiState.workoutLogs.size})",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        if (uiState.workoutLogs.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, Slate200),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = CoralPrimary,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No completed sessions yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                        )
                        Text(
                            text = "Finish any workout timer to light up your heatmap!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(uiState.workoutLogs.take(10), key = { "log_${it.id}" }) { log ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, Slate200),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmeraldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = EmeraldDark,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.planTitle, style = MaterialTheme.typography.titleSmall, color = Slate900)
                            Text(
                                text = "${log.dateKey} • ${log.durationSeconds / 60}m ${log.durationSeconds % 60}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600,
                            )
                        }
                        StatusPill(
                            text = "${log.caloriesBurned} kcal",
                            containerColor = CoralSoft,
                            contentColor = CoralDark,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeightLineChart(
    weighIns: List<WeighInEntity>,
    goalKg: Float,
    unit: WeightUnit,
    modifier: Modifier = Modifier,
) {
    val values = remember(weighIns, goalKg, unit) {
        if (weighIns.isEmpty()) listOf(unit.fromKg(goalKg)) else weighIns.map { unit.fromKg(it.weightKg) }
    }
    val goalVal = unit.fromKg(goalKg)
    val minVal = (minOf(values.minOrNull() ?: goalVal, goalVal) - 2f).coerceAtLeast(0f)
    val maxVal = maxOf(values.maxOrNull() ?: goalVal, goalVal) + 2f
    val span = (maxVal - minVal).coerceAtLeast(1f)

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 42.dp, top = 10.dp, end = 12.dp, bottom = 18.dp)
        ) {
            val w = size.width
            val h = size.height

            // Grid lines
            for (i in 0..2) {
                val y = h * (i / 2f)
                drawLine(
                    color = Slate200,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            // Goal dashed line
            val goalY = h - ((goalVal - minVal) / span) * h
            drawLine(
                color = EmeraldAccent,
                start = Offset(0f, goalY),
                end = Offset(w, goalY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
            )

            // Actual weight curve
            if (values.size == 1) {
                val y = h - ((values.first() - minVal) / span) * h
                drawCircle(color = CoralPrimary, radius = 6.dp.toPx(), center = Offset(w / 2f, y))
                drawCircle(color = SurfaceWhite, radius = 2.5.dp.toPx(), center = Offset(w / 2f, y))
            } else {
                val stepX = w / (values.size - 1).coerceAtLeast(1)
                val linePath = Path()
                val fillPath = Path()
                values.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = h - ((v - minVal) / span) * h
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, h)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(w, h)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(CoralPrimary.copy(alpha = 0.24f), Color.Transparent)
                    ),
                )
                drawPath(
                    path = linePath,
                    color = CoralPrimary,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                values.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = h - ((v - minVal) / span) * h
                    drawCircle(color = CoralPrimary, radius = 5.dp.toPx(), center = Offset(x, y))
                    drawCircle(color = SurfaceWhite, radius = 2.dp.toPx(), center = Offset(x, y))
                }
            }
        }

        // Y-axis labels
        Column(
            modifier = Modifier
                .width(38.dp)
                .fillMaxSize()
                .padding(top = 2.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(String.format(Locale.US, "%.0f", maxVal), style = MaterialTheme.typography.labelSmall, color = Slate500)
            Text(String.format(Locale.US, "%.0f", (maxVal + minVal) / 2f), style = MaterialTheme.typography.labelSmall, color = Slate500)
            Text(String.format(Locale.US, "%.0f", minVal), style = MaterialTheme.typography.labelSmall, color = Slate500)
        }
    }
}

@Composable
private fun MonthlyHeatmapCard(completedDateKeys: Set<String>) {
    val cal = remember { Calendar.getInstance() }
    val monthTitle = remember { SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time) }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)
    val todayDay = cal.get(Calendar.DAY_OF_MONTH)

    val daysInMonth = remember { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val firstDayOffset = remember {
        val c = Calendar.getInstance()
        c.set(year, month, 1)
        (c.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY + 7) % 7
    }
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    val totalSlots = firstDayOffset + daysInMonth
    val rows = (totalSlots + 6) / 7
    val completedThisMonth = remember(completedDateKeys) {
        (1..daysInMonth).count { day ->
            val c = Calendar.getInstance().apply { set(year, month, day) }
            completedDateKeys.contains(fmt.format(c.time))
        }
    }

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(monthTitle, style = MaterialTheme.typography.titleLarge, color = Slate900)
                }
                StatusPill(
                    text = "$completedThisMonth active days",
                    containerColor = EmeraldSoft,
                    contentColor = EmeraldDark,
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach { dow ->
                    Text(
                        text = dow,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate500,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))

            for (row in 0 until rows) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (col in 0..6) {
                        val slot = row * 7 + col
                        val dayNum = slot - firstDayOffset + 1
                        if (dayNum in 1..daysInMonth) {
                            val dateKey = remember(year, month, dayNum) {
                                val c = Calendar.getInstance().apply { set(year, month, dayNum) }
                                fmt.format(c.time)
                            }
                            val done = completedDateKeys.contains(dateKey)
                            val isToday = dayNum == todayDay
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = if (done) EmeraldAccent else Slate100,
                                border = if (isToday) BorderStroke(2.dp, CoralPrimary) else null,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$dayNum",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (done) SurfaceWhite else Slate900,
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Slate600)
    }
}

private fun formatShortDate(epochMs: Long): String =
    SimpleDateFormat("MMM d", Locale.US).format(Date(epochMs))
