package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WorkoutLogEntity::class,
        WeighInEntity::class,
        PlanUnlockEntity::class,
        DailyWaterEntity::class,
        CustomRoutineEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class FitPulseDatabase : RoomDatabase() {
    abstract fun fitPulseDao(): FitPulseDao

    companion object {
        @Volatile
        private var instance: FitPulseDatabase? = null

        fun getInstance(context: Context): FitPulseDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitPulseDatabase::class.java,
                    "fitpulse_local.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
