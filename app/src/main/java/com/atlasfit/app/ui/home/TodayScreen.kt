package com.atlasfit.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.atlasfit.app.data.ai.AiPlan
import com.atlasfit.app.data.local.entity.MedicationEntity
import com.atlasfit.app.data.local.entity.PhoneUsageNightEntity
import com.atlasfit.app.data.local.entity.SleepSessionEntity
import com.atlasfit.app.data.local.entity.UserProfileEntity
import com.atlasfit.app.ui.components.FormSheet
import com.atlasfit.app.ui.components.ModuleCard
import com.atlasfit.app.ui.components.Page
import com.atlasfit.app.ui.components.PrimaryButton
import com.atlasfit.app.ui.components.ProgressRing
import com.atlasfit.app.ui.components.SkeletonCard
import com.atlasfit.app.ui.components.appear
import com.atlasfit.app.ui.theme.Agua
import com.atlasfit.app.ui.theme.Coral
import com.atlasfit.app.ui.theme.Lavanda
import com.atlasfit.app.ui.theme.Lima
import com.atlasfit.app.ui.theme.Mango
import com.atlasfit.app.ui.theme.Noche
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private const val GLASS_ML = 250
const val WATER_GOAL_ML = 8 * GLASS_ML
private val Spanish = Locale("es")

@Composable
internal fun TodayScreen(
    modifier: Modifier,
    profile: UserProfileEntity?,
    waterMl: Int,
    waterGoalDays: List<Long>,
    onAddWater: (() -> Unit)?,
    onUndoWater: (() -> Unit)?,
    aiPlan: AiPlan?,
    aiError: String?,
    generating: Boolean,
    onRetry: (() -> Unit)?,
    medications: List<MedicationEntity>,
    onUpdateWeight: ((Float) -> Unit)?,
    sleepSessions: List<SleepSessionEntity>,
    nightUsage: List<PhoneUsageNightEntity>,
    onStartSleep: (() -> Unit)?,
    onFinishSleep: (() -> Unit)?,
    onUpdateNightReason: ((PhoneUsageNightEntity, String) -> Unit)?,
    onEnableNightTracking: (() -> Unit)?,
    onOpenTab: (Int) -> Unit,
) {
    val today = LocalDate.now()
    val date = today.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Spanish))
        .replaceFirstChar { it.uppercase() }
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Buenos días"
        in 12..18 -> "Buenas tardes"
        else -> "Buenas noches"
    }
    val sleptToday = sleepSessions.any { session ->
        session.wakeAtEpochMillis?.let {
            Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() == today
        } == true
    }
    val waterFraction = (waterMl.toFloat() / WATER_GOAL_ML).coerceIn(0f, 1f)

    Page(modifier, greeting, subtitle = date) {
        DayCard(
            progress = (waterFraction + if (sleptToday) 1f else 0f) / 2f,
            waterDone = waterMl >= WATER_GOAL_ML,
            sleptToday = sleptToday,
            goalDays = waterGoalDays,
            modifier = Modifier.appear(0),
        )
        WaterCard(waterMl, waterFraction, onAddWater, onUndoWater, Modifier.appear(1))
        SleepCard(sleepSessions, onStartSleep, onFinishSleep, Modifier.appear(2))

        val night = nightUsage.firstOrNull()
        if (night != null && night.reason == null && onUpdateNightReason != null) {
            NightCard(night, onUpdateNightReason, Modifier.appear(3))
        }

        val exercises = aiPlan?.workoutGym?.size ?: 0
        ShortcutCard(
            "Entrenamiento",
            if (exercises > 0) "Tu rutina está lista: $exercises ejercicios" else "Ver tu entrenador",
            Lima, Modifier.appear(3),
        ) { onOpenTab(1) }
        val mealType = when (LocalTime.now().hour) {
            in 0..10 -> "Desayuno"
            in 11..14 -> "Almuerzo"
            in 15..17 -> "Merienda"
            else -> "Cena"
        }
        val meal = aiPlan?.diet?.firstOrNull { it.mealType.equals(mealType, ignoreCase = true) }
        ShortcutCard(mealType, meal?.name ?: "Ver tu plan de comidas", Mango, Modifier.appear(4)) {
            onOpenTab(2)
        }
        ShortcutCard(
            "Medicinas",
            when (medications.size) {
                0 -> "Añade tus medicinas para recordarlas"
                1 -> medications.first().name
                else -> "${medications.size} medicinas registradas"
            },
            Lavanda, Modifier.appear(5),
        ) { onOpenTab(3) }

        when {
            generating -> SkeletonCard()
            aiError != null -> ModuleCard(color = Coral) {
                Text("No pudimos crear tu plan", style = MaterialTheme.typography.titleMedium)
                Text("Revisa tu conexión e inténtalo de nuevo.")
                if (onRetry != null) PrimaryButton("Reintentar", onRetry)
            }
            aiPlan != null -> {
                ModuleCard {
                    Text("Recomendación de la IA", style = MaterialTheme.typography.titleMedium)
                    Text(aiPlan.goalEvaluation)
                }
                aiPlan.warnings.forEach {
                    ModuleCard(color = Coral) {
                        Text("Ten en cuenta", style = MaterialTheme.typography.titleMedium)
                        Text(it)
                    }
                }
            }
        }

        if (profile != null) WeightCard(profile, onUpdateWeight)

        if (onEnableNightTracking != null) {
            ModuleCard {
                Text("Registro nocturno (opcional)", style = MaterialTheme.typography.titleMedium)
                Text("Si lo activas, Atlasfit anota el uso del teléfono entre las 11 p. m. y las 6 a. m.")
                TextButton(onClick = onEnableNightTracking) { Text("Activar en Ajustes") }
            }
        }
    }
}

/** Días seguidos cumpliendo la meta. Hoy no rompe la racha si aún está pendiente. */
private fun streak(goalDays: Set<Long>, today: Long): Int {
    var day = if (today in goalDays) today else today - 1
    var count = 0
    while (day in goalDays) {
        count++
        day--
    }
    return count
}

@Composable
private fun DayCard(
    progress: Float,
    waterDone: Boolean,
    sleptToday: Boolean,
    goalDays: List<Long>,
    modifier: Modifier,
) {
    val today = LocalDate.now()
    val done = goalDays.toSet()
    val days = streak(done, today.toEpochDay())
    ModuleCard(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProgressRing(progress, "Progreso de agua y sueño: ${(progress * 100).toInt()} por ciento")
            Column {
                Text(
                    if (waterDone && sleptToday) "¡Día redondo!" else "Tu día",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(if (waterDone) "Agua: lista" else "Agua: pendiente")
                Text(if (sleptToday) "Sueño: registrado" else "Sueño: sin registrar")
            }
        }
        Text(
            when (days) {
                0 -> "Completa tu agua de hoy para empezar una racha."
                1 -> "Racha de agua: 1 día. ¡Buen comienzo!"
                else -> "Racha de agua: $days días seguidos."
            },
            style = MaterialTheme.typography.titleSmall,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (6 downTo 0).forEach { back ->
                val day = today.minusDays(back.toLong())
                val reached = day.toEpochDay() in done
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "${day.dayOfWeek.getDisplayName(TextStyle.FULL, Spanish)}: " +
                            if (reached) "meta cumplida" else "sin cumplir"
                    },
                ) {
                    Text(
                        day.dayOfWeek.getDisplayName(TextStyle.NARROW, Spanish).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (reached) Agua
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (reached) Text("✓", color = Noche)
                    }
                }
            }
        }
    }
}

@Composable
private fun WaterCard(
    waterMl: Int,
    fraction: Float,
    onAdd: (() -> Unit)?,
    onUndo: (() -> Unit)?,
    modifier: Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val shownMl by animateIntAsState(waterMl, tween(450), label = "ml")
    val shownFraction by animateFloatAsState(fraction, tween(600), label = "water")
    ModuleCard(modifier, color = Agua) {
        Text("Agua", style = MaterialTheme.typography.titleMedium)
        Text("$shownMl ml", style = MaterialTheme.typography.displaySmall)
        Text("${waterMl / GLASS_ML} de ${WATER_GOAL_ML / GLASS_ML} vasos")
        LinearProgressIndicator(
            progress = { shownFraction },
            modifier = Modifier.fillMaxWidth().heightIn(min = 10.dp),
            color = Noche,
            trackColor = Color.White.copy(alpha = 0.6f),
        )
        AnimatedVisibility(waterMl >= WATER_GOAL_ML) {
            Text("¡Meta de hoy cumplida!", style = MaterialTheme.typography.titleSmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onAdd != null) {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAdd()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Noche, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text("+1 vaso") }
            }
            if (onUndo != null && waterMl > 0) {
                TextButton(
                    onClick = onUndo,
                    colors = ButtonDefaults.textButtonColors(contentColor = Noche),
                ) { Text("Deshacer") }
            }
        }
    }
}

@Composable
private fun SleepCard(
    sessions: List<SleepSessionEntity>,
    onStart: (() -> Unit)?,
    onFinish: (() -> Unit)?,
    modifier: Modifier,
) {
    val open = sessions.firstOrNull { it.wakeAtEpochMillis == null }
    val minutes = sessions.firstOrNull { it.durationMinutes != null }?.durationMinutes
    ModuleCard(modifier) {
        Text("Sueño", style = MaterialTheme.typography.titleMedium)
        Text(
            when {
                open != null -> "Que descanses. Al levantarte, pulsa “Desperté”."
                minutes != null -> "Último sueño: ${minutes / 60} h ${minutes % 60} min"
                else -> "Pulsa “Me voy a dormir” al acostarte."
            },
        )
        if (open == null) {
            if (onStart != null) PrimaryButton("Me voy a dormir", onStart)
        } else if (onFinish != null) {
            PrimaryButton("Desperté", onFinish)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NightCard(
    night: PhoneUsageNightEntity,
    onReason: (PhoneUsageNightEntity, String) -> Unit,
    modifier: Modifier,
) {
    ModuleCard(modifier) {
        Text("¿Qué pasó anoche?", style = MaterialTheme.typography.titleMedium)
        Text("Usaste el teléfono cerca de las ${night.hourOfDay}:00.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Insomnio", "Ir al baño", "Uso del celular", "Otro").forEach { reason ->
                AssistChip(onClick = { onReason(night, reason) }, label = { Text(reason) })
            }
        }
    }
}

@Composable
private fun ShortcutCard(
    title: String,
    body: String,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    ModuleCard(
        modifier.clip(MaterialTheme.shapes.large).clickable(onClickLabel = "Abrir $title", onClick = onClick),
        color = color,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body)
            }
            Text("›", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun WeightCard(profile: UserProfileEntity, onUpdate: ((Float) -> Unit)?) {
    var editing by rememberSaveable { mutableStateOf(false) }
    val meters = profile.heightCm / 100f
    val bmi = profile.weightKg / (meters * meters)
    val category = when {
        bmi < 18.5f -> "bajo peso"
        bmi < 25f -> "peso saludable"
        bmi < 30f -> "sobrepeso"
        else -> "obesidad"
    }
    ModuleCard {
        Text("Tu peso", style = MaterialTheme.typography.titleMedium)
        Text("${profile.weightKg} kg", style = MaterialTheme.typography.headlineMedium)
        profile.targetWeightKg?.let { Text("Objetivo: $it kg") }
        Text(
            "IMC ${"%.1f".format(bmi)} ($category). Es solo una referencia.",
            style = MaterialTheme.typography.bodySmall,
        )
        if (onUpdate != null) TextButton(onClick = { editing = true }) { Text("Actualizar peso") }
    }
    if (editing && onUpdate != null) {
        var weight by rememberSaveable { mutableStateOf(profile.weightKg.toString()) }
        val parsed = weight.replace(',', '.').toFloatOrNull()
        val valid = parsed != null && parsed in 25f..400f
        FormSheet("Actualizar peso", onDismiss = { editing = false }) {
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Peso actual (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = !valid,
                modifier = Modifier.fillMaxWidth(),
            )
            PrimaryButton("Guardar", enabled = valid, onClick = {
                onUpdate(parsed!!)
                editing = false
            })
        }
    }
}
