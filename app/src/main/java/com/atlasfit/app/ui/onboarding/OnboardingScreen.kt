package com.atlasfit.app.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.atlasfit.app.data.local.entity.MedicalConditionEntity
import com.atlasfit.app.data.local.entity.UserProfileEntity

private val conditionOptions = listOf(
    "CARDIOVASCULAR" to "Condición cardiovascular",
    "DIABETES" to "Diabetes",
    "INSULIN_RESISTANCE" to "Resistencia a la insulina",
)

@Composable
fun OnboardingScreen(
    onComplete: (UserProfileEntity, List<MedicalConditionEntity>) -> Unit,
) {
    var age by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var targetWeight by remember { mutableStateOf("") }
    val selectedConditions = remember { mutableStateOf(setOf<String>()) }

    val parsedAge = age.toIntOrNull()
    val parsedHeight = height.toFloatOrNull()
    val parsedWeight = weight.toFloatOrNull()
    val parsedTarget = targetWeight.toFloatOrNull()
    val valid = parsedAge != null && parsedAge in 13..120 &&
        parsedHeight != null && parsedHeight in 100f..250f &&
        parsedWeight != null && parsedWeight in 25f..400f &&
        (targetWeight.isBlank() || parsedTarget != null && parsedTarget in 25f..400f)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Bienvenido a Atlasfit", style = MaterialTheme.typography.headlineLarge)
        Text("Tus datos se guardan únicamente en este dispositivo.")

        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Edad") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = height,
            onValueChange = { height = it },
            label = { Text("Altura (cm)") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it },
            label = { Text("Peso actual (kg)") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = targetWeight,
            onValueChange = { targetWeight = it },
            label = { Text("Peso objetivo (kg, opcional)") },
            supportingText = {
                Text("Si lo dejas vacío, la IA evaluará el objetivo con tus datos.")
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Condiciones médicas", style = MaterialTheme.typography.titleMedium)
        conditionOptions.forEach { (type, label) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = type in selectedConditions.value,
                    onCheckedChange = { checked ->
                        selectedConditions.value =
                            if (checked) selectedConditions.value + type
                            else selectedConditions.value - type
                    },
                )
                Text(label)
            }
        }

        Button(
            onClick = {
                val now = System.currentTimeMillis()
                val profile = UserProfileEntity(
                    age = parsedAge!!,
                    heightCm = parsedHeight!!,
                    weightKg = parsedWeight!!,
                    targetWeightKg = parsedTarget,
                    activityLevel = "UNKNOWN",
                    primaryGoal = if (targetWeight.isBlank()) "AI_EVALUATE" else "WEIGHT_GOAL",
                    onboardingComplete = true,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now,
                )
                val conditions = selectedConditions.value.map {
                    MedicalConditionEntity(
                        profileId = 1,
                        conditionType = it,
                        name = conditionOptions.first { option -> option.first == it }.second,
                        notes = null,
                    )
                }
                onComplete(profile, conditions)
            },
            enabled = valid,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Guardar perfil")
        }
    }
}
