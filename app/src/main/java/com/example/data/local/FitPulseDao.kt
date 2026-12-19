package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FitPulseDao {
    @Query("SELECT * FROM workout_logs ORDER BY completedAtEpochMs DESC")
    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Query("DELETE FROM workout_logs")
    suspend fun clearWorkoutLogs()

    @Query("SELECT * FROM weigh_ins ORDER BY recordedAtEpochMs ASC")
    fun observeWeighIns(): Flow<List<WeighInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeighIn(entry: WeighInEntity)

    @Query("DELETE FROM weigh_ins WHERE id = :id")
    suspend fun deleteWeighInById(id: Long)

    @Query("DELETE FROM weigh_ins")
    suspend fun clearWeighIns()

    @Query("SELECT * FROM plan_unlocks WHERE dateKey = :dateKey")
    fun observeUnlocksForDate(dateKey: String): Flow<List<PlanUnlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanUnlock(unlock: PlanUnlockEntity)

    @Query("DELETE FROM plan_unlocks")
    suspend fun clearPlanUnlocks()

    @Query("SELECT * FROM daily_water WHERE dateKey = :dateKey LIMIT 1")
    fun observeWaterForDate(dateKey: String): Flow<DailyWaterEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWater(entry: DailyWaterEntity)

    @Query("DELETE FROM daily_water")
    suspend fun clearWater()

    @Query("SELECT * FROM custom_routines ORDER BY createdAtEpochMs DESC")
    fun observeCustomRoutines(): Flow<List<CustomRoutineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomRoutine(routine: CustomRoutineEntity)

    @Query("DELETE FROM custom_routines WHERE id = :id")
    suspend fun deleteCustomRoutineById(id: Long)

    @Query("DELETE FROM custom_routines")
    suspend fun clearCustomRoutines()
}
