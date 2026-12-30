package com.atlasfit.app.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.atlasfit.app.R
import com.atlasfit.app.data.local.entity.MedicalConditionEntity
import com.atlasfit.app.data.local.entity.UserProfileEntity

private val conditionOptions = listOf(
    "CARDIOVASCULAR" to "Condición cardiovascular",
    "DIABETES" to "Diabetes",
    "INSULIN_RESISTANCE" to "Resistencia a la insulina",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onComplete: (UserProfileEntity, List<MedicalConditionEntity>) -> Unit,
) {
    var age by rememberSaveable { mutableStateOf("") }
    var height by rememberSaveable { mutableStateOf("") }
    var weight by rememberSaveable { mutableStateOf("") }
    var targetWeight by rememberSaveable { mutableStateOf("") }
    val selectedConditions = rememberSaveable { mutableStateOf(listOf<String>()) }

    val parsedAge = age.toIntOrNull()
    val parsedHeight = height.replace(',', '.').toFloatOrNull()
    val parsedWeight = weight.replace(',', '.').toFloatOrNull()
    val parsedTarget = targetWeight.replace(',', '.').toFloatOrNull()
    val valid = parsedAge != null && parsedAge in 13..120 &&
        parsedHeight != null && parsedHeight in 100f..250f &&
        parsedWeight != null && parsedWeight in 25f..400f &&
        (targetWeight.isBlank() || parsedTarget != null && parsedTarget in 25f..400f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(painterResource(R.drawable.ic_logo), contentDescription = "Atlasfit")
        Text(
            "Primero, cuéntanos de ti",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            "Tus datos se guardan únicamente en este dispositivo.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
            value = age,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            onValueChange = { age = it },
            label = { Text("Edad") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = height,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            onValueChange = { height = it },
            label = { Text("Altura (cm)") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = weight,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            onValueChange = { weight = it },
            label = { Text("Peso actual (kg)") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = targetWeight,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            onValueChange = { targetWeight = it },
            label = { Text("Peso objetivo (kg, opcional)") },
            supportingText = {
                Text("Si lo dejas vacío, la IA evaluará el objetivo con tus datos.")
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            "¿Tienes alguna condición?",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            conditionOptions.forEach { (type, label) ->
                val selected = type in selectedConditions.value
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedConditions.value =
                            if (selected) selectedConditions.value - type
                            else selectedConditions.value + type
                    },
                    label = { Text(label) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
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
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text("Guardar perfil")
        }
    }
}
