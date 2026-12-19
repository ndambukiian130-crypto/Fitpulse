package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: String,
    val planTitle: String,
    val completedAtEpochMs: Long,
    val dateKey: String,
    val durationSeconds: Int,
    val caloriesBurned: Int,
    val exercisesCompleted: Int,
)

@Entity(tableName = "weigh_ins")
data class WeighInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weightKg: Float,
    val recordedAtEpochMs: Long,
    val dateKey: String,
    val note: String = "",
)

@Entity(tableName = "plan_unlocks", primaryKeys = ["planId", "dateKey"])
data class PlanUnlockEntity(
    val planId: String,
    val dateKey: String,
    val unlockedAtEpochMs: Long,
)

@Entity(tableName = "daily_water")
data class DailyWaterEntity(
    @PrimaryKey val dateKey: String,
    val cups: Int = 0,
    val targetCups: Int = 8,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_routines")
data class CustomRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val exerciseIdsCsv: String,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
)
