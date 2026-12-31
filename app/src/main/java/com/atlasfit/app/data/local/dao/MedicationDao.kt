package com.atlasfit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.atlasfit.app.data.local.entity.MedicationEntity
import com.atlasfit.app.data.local.entity.MedicationScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {
    @Query("SELECT * FROM medications WHERE profileId = :profileId ORDER BY name")
    fun observeMedications(profileId: Long): Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medication_schedules WHERE medicationId = :medicationId")
    fun observeSchedules(medicationId: Long): Flow<List<MedicationScheduleEntity>>

    @Query("SELECT * FROM medications")
    suspend fun getAllMedications(): List<MedicationEntity>

    @Query("SELECT * FROM medication_schedules WHERE medicationId = :medicationId")
    suspend fun getSchedules(medicationId: Long): List<MedicationScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: MedicationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: MedicationScheduleEntity): Long

    @Query("DELETE FROM medications WHERE id = :id")
    suspend fun deleteMedication(id: Long)
}
