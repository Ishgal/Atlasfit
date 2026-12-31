package com.atlasfit.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_plan_cache")
data class AiPlanCacheEntity(
    @PrimaryKey val id: Long = 1,
    val jsonText: String,
    val generatedAtEpochMillis: Long,
)
