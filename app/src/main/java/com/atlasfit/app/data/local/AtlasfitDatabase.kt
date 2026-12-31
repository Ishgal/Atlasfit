package com.atlasfit.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
        GroceryItemEntity::class,
        SleepSessionEntity::class,
        PhoneUsageNightEntity::class,
        AiPlanCacheEntity::class,
    ],
    version = 3,
    exportSchema = false,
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
    abstract fun groceryDao(): GroceryDao
    abstract fun sleepDao(): SleepDao
    abstract fun aiPlanCacheDao(): AiPlanCacheDao

    companion object {
        fun create(context: Context): AtlasfitDatabase =
            Room.databaseBuilder(context, AtlasfitDatabase::class.java, "atlasfit.db")
                .addMigrations(MIGRATION_1_2)
                .addMigrations(MIGRATION_2_3)
                .fallbackToDestructiveMigration()
                .build()

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `grocery_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profileId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `quantity` REAL NOT NULL,
                        `unit` TEXT NOT NULL,
                        `available` INTEGER NOT NULL,
                        `periodStartEpochDay` INTEGER NOT NULL,
                        `periodEndEpochDay` INTEGER NOT NULL,
                        FOREIGN KEY(`profileId`) REFERENCES `user_profiles`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_grocery_items_profileId` ON `grocery_items` (`profileId`)",
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_grocery_items_profileId_periodStartEpochDay` ON `grocery_items` (`profileId`, `periodStartEpochDay`)",
                )
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sleep_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profileId` INTEGER NOT NULL,
                        `sleepStartEpochMillis` INTEGER NOT NULL,
                        `wakeAtEpochMillis` INTEGER,
                        `durationMinutes` INTEGER,
                        `source` TEXT NOT NULL,
                        FOREIGN KEY(`profileId`) REFERENCES `user_profiles`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_sleep_sessions_profileId` ON `sleep_sessions` (`profileId`)",
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_sleep_sessions_profileId_sleepStartEpochMillis` ON `sleep_sessions` (`profileId`, `sleepStartEpochMillis`)",
                )
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `phone_usage_night` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profileId` INTEGER NOT NULL,
                        `occurredAtEpochMillis` INTEGER NOT NULL,
                        `hourOfDay` INTEGER NOT NULL,
                        `reason` TEXT,
                        FOREIGN KEY(`profileId`) REFERENCES `user_profiles`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_phone_usage_night_profileId` ON `phone_usage_night` (`profileId`)",
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_phone_usage_night_profileId_occurredAtEpochMillis` ON `phone_usage_night` (`profileId`, `occurredAtEpochMillis`)",
                )
            }

        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_plan_cache` (
                        `id` INTEGER NOT NULL,
                        `jsonText` TEXT NOT NULL,
                        `generatedAtEpochMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}
