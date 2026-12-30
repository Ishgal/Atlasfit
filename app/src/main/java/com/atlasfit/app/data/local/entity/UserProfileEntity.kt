package com.atlasfit.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: Long = 1,
    val age: Int,
    val heightCm: Float,
    val weightKg: Float,
    val targetWeightKg: Float?,
    val activityLevel: String,
    val primaryGoal: String,
    val onboardingComplete: Boolean,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
