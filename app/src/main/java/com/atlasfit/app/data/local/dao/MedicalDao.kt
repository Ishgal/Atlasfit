package com.atlasfit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.atlasfit.app.data.local.entity.MedicalConditionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicalDao {
    @Query("SELECT * FROM medical_conditions WHERE profileId = :profileId ORDER BY name")
    fun observeConditions(profileId: Long): Flow<List<MedicalConditionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(condition: MedicalConditionEntity): Long

    @Query("DELETE FROM medical_conditions WHERE id = :id")
    suspend fun delete(id: Long)
}
