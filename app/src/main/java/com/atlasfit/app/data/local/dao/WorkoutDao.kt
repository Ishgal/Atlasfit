package com.atlasfit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.atlasfit.app.data.local.entity.ExerciseEntity
import com.atlasfit.app.data.local.entity.WorkoutPlanEntity
import com.atlasfit.app.data.local.entity.WorkoutSessionEntity
import com.atlasfit.app.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_plans WHERE profileId = :profileId ORDER BY active DESC, startDateEpochDay DESC")
    fun observePlans(profileId: Long): Flow<List<WorkoutPlanEntity>>

    @Query("SELECT * FROM exercises WHERE planId = :planId ORDER BY orderIndex")
    fun observeExercises(planId: Long): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM workout_sessions WHERE profileId = :profileId AND dateEpochDay = :date")
    fun observeSessions(profileId: Long, date: Long): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: WorkoutPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: WorkoutSetEntity): Long
}
