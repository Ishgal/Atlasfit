package com.atlasfit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.atlasfit.app.data.local.entity.PhoneUsageNightEntity
import com.atlasfit.app.data.local.entity.SleepSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {
    @Query("SELECT * FROM sleep_sessions WHERE profileId = :profileId ORDER BY sleepStartEpochMillis DESC")
    fun observeSessions(profileId: Long): Flow<List<SleepSessionEntity>>

    @Query("SELECT * FROM sleep_sessions WHERE profileId = :profileId AND wakeAtEpochMillis IS NULL ORDER BY sleepStartEpochMillis DESC LIMIT 1")
    suspend fun getOpenSession(profileId: Long): SleepSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SleepSessionEntity): Long

    @Update
    suspend fun updateSession(session: SleepSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNightUsage(usage: PhoneUsageNightEntity): Long

    @Query("UPDATE phone_usage_night SET reason = :reason WHERE id = :id")
    suspend fun updateNightReason(id: Long, reason: String)

    @Query("SELECT * FROM phone_usage_night WHERE profileId = :profileId ORDER BY occurredAtEpochMillis DESC")
    fun observeNightUsage(profileId: Long): Flow<List<PhoneUsageNightEntity>>
}
