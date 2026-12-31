package com.atlasfit.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableIntStateOf
import com.atlasfit.app.ui.components.Notice
import com.atlasfit.app.ui.components.PrimaryButton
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

    var step by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = step > 0) { step-- }
    val stepValid = when (step) {
        0 -> parsedAge != null && parsedAge in 13..120 &&
            parsedHeight != null && parsedHeight in 100f..250f &&
            parsedWeight != null && parsedWeight in 25f..400f
        1 -> targetWeight.isBlank() || parsedTarget != null && parsedTarget in 25f..400f
        else -> valid
    }
    val progress by animateFloatAsState((step + 1) / 3f, label = "step")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(painterResource(R.drawable.ic_logo), contentDescription = "Atlasfit")
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Notice("Paso ${step + 1} de 3")

        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (fadeIn(tween(250)) + slideInHorizontally(tween(250)) { direction * it / 6 }) togetherWith
                    fadeOut(tween(100))
            },
            label = "onboarding",
        ) { current ->
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (current) {
                    0 -> {
                        Title("Primero, cuéntanos de ti")
                        NumberField(age, { age = it }, "Edad", "De 13 a 120 años", KeyboardType.Number,
                            parsedAge == null || parsedAge !in 13..120)
                        NumberField(height, { height = it }, "Altura (cm)", "En centímetros, por ejemplo 170", KeyboardType.Decimal,
                            parsedHeight == null || parsedHeight !in 100f..250f)
                        NumberField(weight, { weight = it }, "Peso actual (kg)", "De 25 a 400 kg", KeyboardType.Decimal,
                            parsedWeight == null || parsedWeight !in 25f..400f)
                    }
                    1 -> {
                        Title("¿Cuál es tu meta?")
                        NumberField(targetWeight, { targetWeight = it }, "Peso objetivo (kg, opcional)",
                            "Si lo dejas vacío, la IA evaluará tu objetivo.", KeyboardType.Decimal,
                            parsedTarget == null || parsedTarget !in 25f..400f)
                    }
                    else -> {
                        Title("¿Tienes alguna condición?")
                        Notice("Puedes dejarlo sin marcar.")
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
                        Notice(
                            "Tus registros se guardan en este teléfono. Para crear tu plan, se envían " +
                                "a Google Gemini tu edad, altura, peso, objetivo, condiciones médicas " +
                                "y lista de mercado.",
                        )
                    }
                }
            }
        }

        PrimaryButton(
            text = if (step < 2) "Continuar" else "Crear mi plan",
            enabled = stepValid,
            onClick = {
                if (step < 2) {
                    step++
                } else {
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
                }
            },
        )
        if (step > 0) {
            TextButton(onClick = { step-- }) { Text("Atrás") }
        }
    }
}

@Composable
private fun Title(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun NumberField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    hint: String,
    type: KeyboardType,
    invalid: Boolean,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        supportingText = { Text(hint) },
        isError = value.isNotBlank() && invalid,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
    )
}
