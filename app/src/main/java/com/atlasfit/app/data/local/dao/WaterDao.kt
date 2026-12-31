package com.atlasfit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.atlasfit.app.data.local.entity.WaterLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_logs WHERE profileId = :profileId AND dateEpochDay = :date ORDER BY loggedAtEpochMillis")
    fun observeDay(profileId: Long, date: Long): Flow<List<WaterLogEntity>>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_logs WHERE profileId = :profileId AND dateEpochDay = :date")
    fun observeDayTotal(profileId: Long, date: Long): Flow<Int>

    @Query("SELECT dateEpochDay FROM water_logs WHERE profileId = :profileId GROUP BY dateEpochDay HAVING SUM(amountMl) >= :goalMl ORDER BY dateEpochDay DESC LIMIT 400")
    fun observeGoalDays(profileId: Long, goalMl: Int): Flow<List<Long>>

    @Query("DELETE FROM water_logs WHERE id = (SELECT id FROM water_logs WHERE profileId = :profileId AND dateEpochDay = :date ORDER BY loggedAtEpochMillis DESC, id DESC LIMIT 1)")
    suspend fun deleteLast(profileId: Long, date: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: WaterLogEntity): Long

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun delete(id: Long)
}
