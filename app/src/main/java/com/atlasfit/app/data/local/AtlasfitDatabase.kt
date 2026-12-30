package com.atlasfit.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.atlasfit.app.data.local.dao.*
import com.atlasfit.app.data.local.entity.*

@Database(
    entities = [
        UserProfileEntity::class,
        MedicalConditionEntity::class,
        MedicationEntity::class,
        MedicationScheduleEntity::class,
        WaterLogEntity::class,
        MealEntryEntity::class,
        WorkoutPlanEntity::class,
        ExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        DailyCheckInEntity::class,
        HealthMetricEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AtlasfitDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun medicalDao(): MedicalDao
    abstract fun medicationDao(): MedicationDao
    abstract fun waterDao(): WaterDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun checkInDao(): CheckInDao
    abstract fun healthMetricDao(): HealthMetricDao

    companion object {
        fun create(context: Context): AtlasfitDatabase =
            Room.databaseBuilder(context, AtlasfitDatabase::class.java, "atlasfit.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
