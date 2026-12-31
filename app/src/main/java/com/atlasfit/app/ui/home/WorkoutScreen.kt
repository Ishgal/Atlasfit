package com.atlasfit.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.atlasfit.app.data.ai.AiExercise
import com.atlasfit.app.data.ai.AiPlan
import com.atlasfit.app.ui.components.ModuleCard
import com.atlasfit.app.ui.components.Notice
import com.atlasfit.app.ui.components.Page
import com.atlasfit.app.ui.components.PrimaryButton
import com.atlasfit.app.ui.components.SkeletonCard
import com.atlasfit.app.ui.components.appear
import com.atlasfit.app.ui.theme.Coral
import com.atlasfit.app.ui.theme.Lima

@Composable
internal fun WorkoutScreen(
    modifier: Modifier,
    aiPlan: AiPlan?,
    aiError: String?,
    generating: Boolean,
    onGeneratePlan: (() -> Unit)?,
) {
    var place by rememberSaveable { mutableIntStateOf(0) }
    Page(modifier, "Tu entrenador") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Gym", "En casa").forEachIndexed { index, label ->
                FilterChip(
                    selected = place == index,
                    onClick = { place = index },
                    label = { Text(label) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Notice("Si sientes dolor en el pecho, mareo o falta de aire, detente y busca atención médica.")
        val exercises = (if (place == 0) aiPlan?.workoutGym else aiPlan?.workoutHome).orEmpty()
        when {
            generating -> repeat(3) { SkeletonCard() }
            aiError != null -> ModuleCard(color = Coral) {
                Text("No se pudo generar el plan", style = MaterialTheme.typography.titleMedium)
                Text(aiError)
            }
        }
        if (!generating) {
            if (exercises.isEmpty()) {
                ModuleCard {
                    Text("Aún no tienes rutina", style = MaterialTheme.typography.titleMedium)
                    Text("Genera tu plan para empezar.")
                }
            } else {
                // key: cada lugar y cada plan llevan sus propias marcas.
                key(place, exercises) { Routine(exercises) }
            }
            if (onGeneratePlan != null) {
                if (exercises.isEmpty()) {
                    PrimaryButton("Generar mi plan", onGeneratePlan)
                } else {
                    OutlinedButton(onClick = onGeneratePlan) { Text("Generar otra rutina") }
                }
            }
        }
    }
}

@Composable
private fun Routine(exercises: List<AiExercise>) {
    var done by rememberSaveable { mutableStateOf(listOf<Int>()) }
    val progress by animateFloatAsState(done.size.toFloat() / exercises.size, label = "routine")
    val haptics = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            if (done.size == exercises.size) "¡Rutina completada! Gran trabajo."
            else "${done.size} de ${exercises.size} ejercicios",
            style = MaterialTheme.typography.titleMedium,
        )
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        exercises.forEachIndexed { index, exercise ->
            var expanded by rememberSaveable { mutableStateOf(false) }
            val checked = index in done
            ModuleCard(
                Modifier
                    .appear(index)
                    .clickable(onClickLabel = "Ver instrucciones") { expanded = !expanded },
                color = if (checked) Lima else null,
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                        Text("${exercise.sets} series × ${exercise.reps} · ${exercise.muscleGroup}")
                    }
                    Checkbox(
                        checked = checked,
                        onCheckedChange = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            done = if (it) done + index else done - index
                        },
                        modifier = Modifier.semantics { contentDescription = "Hecho: ${exercise.name}" },
                    )
                }
                AnimatedVisibility(expanded) {
                    Text("${exercise.instructions}\nDescanso: ${exercise.restSeconds} s")
                }
                if (!expanded) Text("Toca para ver cómo hacerlo", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
