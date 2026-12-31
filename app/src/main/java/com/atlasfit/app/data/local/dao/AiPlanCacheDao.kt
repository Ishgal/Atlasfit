package com.atlasfit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.atlasfit.app.data.local.entity.AiPlanCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiPlanCacheDao {
    @Query("SELECT * FROM ai_plan_cache WHERE id = 1")
    fun observe(): Flow<AiPlanCacheEntity?>

    @Query("SELECT * FROM ai_plan_cache WHERE id = 1")
    suspend fun get(): AiPlanCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(cache: AiPlanCacheEntity)
}
