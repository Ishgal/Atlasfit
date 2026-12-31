package com.atlasfit.app.data.ai

data class AiPlan(
    val goalEvaluation: String,
    val workoutGym: List<AiExercise>,
    val workoutHome: List<AiExercise>,
    val diet: List<AiMeal>,
    val warnings: List<String>,
)

data class AiExercise(
    val name: String,
    val muscleGroup: String,
    val equipment: String?,
    val instructions: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
)

data class AiMeal(
    val mealType: String,
    val name: String,
    val notes: String,
)
