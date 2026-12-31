package com.atlasfit.app.data.repository

import com.atlasfit.app.data.local.AtlasfitDatabase
import com.atlasfit.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

class AtlasfitRepository(private val database: AtlasfitDatabase) {
    val profile: Flow<UserProfileEntity?> = database.profileDao().observeProfile()

    suspend fun saveProfile(profile: UserProfileEntity) =
        database.profileDao().save(profile)

    suspend fun updateProfile(profile: UserProfileEntity) =
        database.profileDao().update(profile)

    suspend fun addCondition(condition: MedicalConditionEntity) =
        database.medicalDao().insert(condition)

    suspend fun addMedication(
        medication: MedicationEntity,
        schedules: List<MedicationScheduleEntity>,
    ): Long {
        val medicationId = database.medicationDao().insertMedication(medication)
        schedules.forEach {
            database.medicationDao().insertSchedule(it.copy(medicationId = medicationId))
        }
        return medicationId
    }

    fun observeWaterDay(profileId: Long, dateEpochDay: Long): Flow<List<WaterLogEntity>> =
        database.waterDao().observeDay(profileId, dateEpochDay)

    fun observeWaterTotal(profileId: Long, dateEpochDay: Long): Flow<Int> =
        database.waterDao().observeDayTotal(profileId, dateEpochDay)

    fun observeWaterGoalDays(profileId: Long, goalMl: Int): Flow<List<Long>> =
        database.waterDao().observeGoalDays(profileId, goalMl)

    suspend fun undoWater(profileId: Long, dateEpochDay: Long) =
        database.waterDao().deleteLast(profileId, dateEpochDay)

    suspend fun addWater(log: WaterLogEntity) =
        database.waterDao().insert(log)

    fun observeMeals(profileId: Long, dateEpochDay: Long): Flow<List<MealEntryEntity>> =
        database.nutritionDao().observeDay(profileId, dateEpochDay)

    suspend fun addMeal(meal: MealEntryEntity) =
        database.nutritionDao().insert(meal)

    fun observePlans(profileId: Long): Flow<List<WorkoutPlanEntity>> =
        database.workoutDao().observePlans(profileId)

    fun observeExercises(planId: Long): Flow<List<ExerciseEntity>> =
        database.workoutDao().observeExercises(planId)

    suspend fun addPlan(plan: WorkoutPlanEntity, exercises: List<ExerciseEntity>): Long {
        val planId = database.workoutDao().insertPlan(plan)
        exercises.forEach {
            database.workoutDao().insertExercise(it.copy(planId = planId))
        }
        return planId
    }

    suspend fun addWorkoutSession(session: WorkoutSessionEntity, sets: List<WorkoutSetEntity>): Long {
        val sessionId = database.workoutDao().insertSession(session)
        sets.forEach {
            database.workoutDao().insertSet(it.copy(sessionId = sessionId))
        }
        return sessionId
    }

    suspend fun addCheckIn(checkIn: DailyCheckInEntity) =
        database.checkInDao().insert(checkIn)

    suspend fun addHealthMetric(metric: HealthMetricEntity) =
        database.healthMetricDao().insert(metric)

    fun observeConditions(profileId: Long): Flow<List<MedicalConditionEntity>> =
        database.medicalDao().observeConditions(profileId)

    fun observeMedications(profileId: Long): Flow<List<MedicationEntity>> =
        database.medicationDao().observeMedications(profileId)

    fun observeGrocery(profileId: Long, periodStartEpochDay: Long): Flow<List<GroceryItemEntity>> =
        database.groceryDao().observePeriod(profileId, periodStartEpochDay)

    suspend fun addGrocery(item: GroceryItemEntity) =
        database.groceryDao().insert(item)

    suspend fun updateGrocery(item: GroceryItemEntity) =
        database.groceryDao().update(item)

    fun observeSleepSessions(profileId: Long): Flow<List<SleepSessionEntity>> =
        database.sleepDao().observeSessions(profileId)

    suspend fun getOpenSleepSession(profileId: Long): SleepSessionEntity? =
        database.sleepDao().getOpenSession(profileId)

    suspend fun startSleep(session: SleepSessionEntity): Long =
        database.sleepDao().insertSession(session)

    suspend fun finishSleep(session: SleepSessionEntity) =
        database.sleepDao().updateSession(session)

    suspend fun addNightUsage(usage: PhoneUsageNightEntity): Long =
        database.sleepDao().insertNightUsage(usage)

    suspend fun updateNightReason(id: Long, reason: String) =
        database.sleepDao().updateNightReason(id, reason)

    fun observeNightUsage(profileId: Long): Flow<List<PhoneUsageNightEntity>> =
        database.sleepDao().observeNightUsage(profileId)

    fun observeAiPlanCache(): Flow<AiPlanCacheEntity?> =
        database.aiPlanCacheDao().observe()

    suspend fun getAiPlanCache(): AiPlanCacheEntity? =
        database.aiPlanCacheDao().get()

    suspend fun saveAiPlanCache(cache: AiPlanCacheEntity) =
        database.aiPlanCacheDao().save(cache)

    fun observeCheckIn(profileId: Long, dateEpochDay: Long): Flow<DailyCheckInEntity?> =
        database.checkInDao().observeDay(profileId, dateEpochDay)

    fun observeHealthMetrics(profileId: Long, type: String): Flow<List<HealthMetricEntity>> =
        database.healthMetricDao().observeType(profileId, type)

    fun observeWorkoutSessions(profileId: Long, dateEpochDay: Long): Flow<List<WorkoutSessionEntity>> =
        database.workoutDao().observeSessions(profileId, dateEpochDay)

    fun observeMedicationSchedules(medicationId: Long): Flow<List<MedicationScheduleEntity>> =
        database.medicationDao().observeSchedules(medicationId)

}
