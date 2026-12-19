package com.example.data.repository

import com.example.data.local.CustomRoutineEntity
import com.example.data.local.DailyWaterEntity
import com.example.data.local.FitPulseDao
import com.example.data.local.PlanUnlockEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.WeighInEntity
import com.example.data.local.WorkoutLogEntity
import com.example.data.model.FitnessLevel
import com.example.data.model.UserPreferences
import com.example.data.model.VerificationChannel
import com.example.data.model.WeightUnit
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FitPulseRepository(
    private val dao: FitPulseDao,
    val preferencesManager: PreferencesManager,
) {
    val userPreferences: Flow<UserPreferences> = preferencesManager.userPreferences
    val workoutLogs: Flow<List<WorkoutLogEntity>> = dao.observeWorkoutLogs()
    val weighIns: Flow<List<WeighInEntity>> = dao.observeWeighIns()
    val customRoutines: Flow<List<CustomRoutineEntity>> = dao.observeCustomRoutines()

    fun observeTodayUnlocks(): Flow<List<PlanUnlockEntity>> =
        dao.observeUnlocksForDate(todayDateKey())

    fun observeTodayWater(): Flow<DailyWaterEntity?> =
        dao.observeWaterForDate(todayDateKey())

    suspend fun setWaterCupsToday(cups: Int) {
        val clamped = cups.coerceIn(0, 20)
        dao.upsertWater(
            DailyWaterEntity(
                dateKey = todayDateKey(),
                cups = clamped,
                targetCups = 8,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        )
    }

    suspend fun saveCustomRoutine(name: String, exerciseIds: List<String>) {
        if (name.isBlank() || exerciseIds.isEmpty()) return
        dao.insertCustomRoutine(
            CustomRoutineEntity(
                name = name.trim(),
                exerciseIdsCsv = exerciseIds.joinToString(","),
                createdAtEpochMs = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteCustomRoutine(id: Long) {
        dao.deleteCustomRoutineById(id)
    }

    suspend fun logWorkout(
        planId: String,
        planTitle: String,
        durationSeconds: Int,
        caloriesBurned: Int,
        exercisesCompleted: Int,
    ) {
        val now = System.currentTimeMillis()
        dao.insertWorkoutLog(
            WorkoutLogEntity(
                planId = planId,
                planTitle = planTitle,
                completedAtEpochMs = now,
                dateKey = dateKeyFromEpoch(now),
                durationSeconds = durationSeconds,
                caloriesBurned = caloriesBurned,
                exercisesCompleted = exercisesCompleted,
            )
        )
    }

    suspend fun logWeighIn(weightKg: Float, note: String = "") {
        val now = System.currentTimeMillis()
        dao.insertWeighIn(
            WeighInEntity(
                weightKg = weightKg,
                recordedAtEpochMs = now,
                dateKey = dateKeyFromEpoch(now),
                note = note.trim(),
            )
        )
        preferencesManager.updateCurrentWeightKg(weightKg)
    }

    suspend fun deleteWeighIn(id: Long) {
        dao.deleteWeighInById(id)
    }

    suspend fun unlockPlanForToday(planId: String) {
        dao.insertPlanUnlock(
            PlanUnlockEntity(
                planId = planId,
                dateKey = todayDateKey(),
                unlockedAtEpochMs = System.currentTimeMillis(),
            )
        )
    }

    suspend fun saveAccount(
        name: String,
        contact: String,
        channel: VerificationChannel,
        passwordRaw: String,
        verified: Boolean,
        twoFactorEnabled: Boolean,
        backupCode: String,
        biometricEnabled: Boolean,
    ) = preferencesManager.saveAccountMetadata(
        name = name,
        contact = contact,
        channel = channel,
        passwordRaw = passwordRaw,
        verified = verified,
        twoFactorEnabled = twoFactorEnabled,
        backupCode = backupCode,
        biometricEnabled = biometricEnabled,
    )

    suspend fun completeProfileAndStart(
        name: String,
        currentWeightKg: Float,
        goalWeightKg: Float,
        weightUnit: WeightUnit,
        fitnessLevel: FitnessLevel,
        safetyAccepted: Boolean,
    ) {
        preferencesManager.saveProfileAndStart(
            name = name,
            currentWeightKg = currentWeightKg,
            goalWeightKg = goalWeightKg,
            weightUnit = weightUnit,
            fitnessLevel = fitnessLevel,
            safetyAccepted = safetyAccepted,
        )
        if (safetyAccepted) {
            logWeighIn(currentWeightKg, note = "Starting weight")
        }
    }

    suspend fun resetAllProgress() {
        dao.clearWorkoutLogs()
        dao.clearWeighIns()
        dao.clearPlanUnlocks()
        dao.clearWater()
        dao.clearCustomRoutines()
        preferencesManager.resetProgressKeepOnboarding()
    }

    companion object {
        fun todayDateKey(): String = dateKeyFromEpoch(System.currentTimeMillis())

        fun dateKeyFromEpoch(epochMs: Long): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(Date(epochMs))
        }

        fun computeCurrentStreakDays(logs: List<WorkoutLogEntity>): Int {
            if (logs.isEmpty()) return 0
            val uniqueDays = logs.map { it.dateKey }.toSet()
            val cal = Calendar.getInstance()
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            var streak = 0
            // Allow streak to stay alive if user hasn't worked out yet today but did yesterday
            if (!uniqueDays.contains(fmt.format(cal.time))) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            while (uniqueDays.contains(fmt.format(cal.time))) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            return streak
        }

        fun computeWeeklyActiveMinutes(logs: List<WorkoutLogEntity>): Int {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -6)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            val weekStartMs = cal.timeInMillis
            val totalSeconds = logs.filter { it.completedAtEpochMs >= weekStartMs }
                .sumOf { it.durationSeconds }
            return totalSeconds / 60
        }

        fun computeWeeklyCalories(logs: List<WorkoutLogEntity>): Int {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -6)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            val weekStartMs = cal.timeInMillis
            return logs.filter { it.completedAtEpochMs >= weekStartMs }
                .sumOf { it.caloriesBurned }
        }
    }
}
