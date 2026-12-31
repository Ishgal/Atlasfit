package com.atlasfit.app.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.atlasfit.app.R
import com.atlasfit.app.data.ai.AiPlan
import com.atlasfit.app.data.local.entity.GroceryItemEntity
import com.atlasfit.app.data.local.entity.MedicationEntity
import com.atlasfit.app.data.local.entity.PhoneUsageNightEntity
import com.atlasfit.app.data.local.entity.SleepSessionEntity
import com.atlasfit.app.data.local.entity.UserProfileEntity
import com.atlasfit.app.ui.theme.Agua
import com.atlasfit.app.ui.theme.Lavanda
import com.atlasfit.app.ui.theme.Lima
import com.atlasfit.app.ui.theme.Mango
import com.atlasfit.app.ui.theme.Noche
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class Tab(val label: String, @DrawableRes val icon: Int)

data class MedicationDraft(
    val name: String,
    val dose: String,
    val unit: String,
    val frequency: String,
    val timeMinutes: Int,
)

data class GroceryDraft(
    val name: String,
    val quantity: Float,
    val unit: String,
    val available: Boolean,
)

private val tabs = listOf(
    Tab("Hoy", R.drawable.ic_nav_today),
    Tab("Entreno", R.drawable.ic_nav_workout),
    Tab("Dieta", R.drawable.ic_nav_food),
    Tab("Salud", R.drawable.ic_nav_health),
)

/**
 * Solo interfaz. Para conectar datos, pasa [waterMl] y [onAddWater] desde el
 * repositorio. Las demás pantallas muestran su estado vacío.
 */
@Composable
fun HomeScreen(
    profile: UserProfileEntity? = null,
    waterMl: Int = 0,
    onAddWater: (() -> Unit)? = null,
    aiPlan: AiPlan? = null,
    aiError: String? = null,
    onGeneratePlan: (() -> Unit)? = null,
    medications: List<MedicationEntity> = emptyList(),
    onAddMedication: ((MedicationDraft) -> Unit)? = null,
    groceryItems: List<GroceryItemEntity> = emptyList(),
    onAddGrocery: ((GroceryDraft) -> Unit)? = null,
    onToggleGrocery: ((GroceryItemEntity) -> Unit)? = null,
    onUpdateWeight: ((Float) -> Unit)? = null,
    sleepSessions: List<SleepSessionEntity> = emptyList(),
    nightUsage: List<PhoneUsageNightEntity> = emptyList(),
    onStartSleep: (() -> Unit)? = null,
    onFinishSleep: (() -> Unit)? = null,
    onUpdateNightReason: ((PhoneUsageNightEntity, String) -> Unit)? = null,
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when (selected) {
            0 -> TodayScreen(
                modifier,
                waterMl,
                onAddWater,
                profile,
                aiPlan,
                onUpdateWeight,
                sleepSessions,
                nightUsage,
                onStartSleep,
                onFinishSleep,
                onUpdateNightReason,
            )
            1 -> WorkoutScreen(modifier, aiPlan, aiError, onGeneratePlan)
            2 -> FoodScreen(
                modifier,
                aiPlan,
                aiError,
                onGeneratePlan,
                groceryItems,
                onAddGrocery,
                onToggleGrocery,
            )
            else -> HealthScreen(modifier, medications, onAddMedication)
        }
    }
}

@Composable
private fun Page(modifier: Modifier, title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        content()
    }
}

/** Tarjeta de módulo. Sin [color] usa la superficie del tema. */
@Composable
private fun InfoCard(title: String, body: String, color: Color? = null) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = color ?: MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (color != null) Noche else MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Notice(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun TodayScreen(
    modifier: Modifier,
    waterMl: Int,
    onAddWater: (() -> Unit)?,
    profile: UserProfileEntity?,
    aiPlan: AiPlan?,
    onUpdateWeight: ((Float) -> Unit)?,
    sleepSessions: List<SleepSessionEntity>,
    nightUsage: List<PhoneUsageNightEntity>,
    onStartSleep: (() -> Unit)?,
    onFinishSleep: (() -> Unit)?,
    onUpdateNightReason: ((PhoneUsageNightEntity, String) -> Unit)?,
) {
    var showProfile by rememberSaveable { mutableIntStateOf(0) }
    val date = LocalDate.now()
        .format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es")))
        .replaceFirstChar { it.uppercase() }
    Page(modifier, "Hoy") {
        Notice(date)
        if (profile != null) {
            val bmi = profile.weightKg / ((profile.heightCm / 100f) * (profile.heightCm / 100f))
            val bmiCategory = when {
                bmi < 18.5f -> "Bajo peso"
                bmi < 25f -> "Peso saludable"
                bmi < 30f -> "Sobrepeso"
                else -> "Obesidad"
            }
            val openSleep = sleepSessions.firstOrNull { it.wakeAtEpochMillis == null }
            InfoCard(
                "Sueño",
                if (openSleep != null) {
                    "Sueño iniciado. Pulsa “Desperté” al levantarte."
                } else {
                    val last = sleepSessions.firstOrNull()
                    if (last?.durationMinutes != null) {
                        "Último sueño: ${last.durationMinutes / 60} h ${last.durationMinutes % 60} min."
                    } else {
                        "Pulsa “Iniciar sueño” cuando te acuestes."
                    }
                },
                Lavanda,
            )
            if (openSleep == null) {
                if (onStartSleep != null) {
                    Button(onClick = onStartSleep, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Iniciar sueño")
                    }
                }
            } else if (onFinishSleep != null) {
                Button(onClick = onFinishSleep, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Desperté")
                }
            }
            val recentNight = nightUsage.firstOrNull()
            var showReason by rememberSaveable { mutableIntStateOf(0) }
            if (recentNight != null) {
                InfoCard(
                    "Uso nocturno del celular",
                    "Último evento a las ${recentNight.hourOfDay}:00. Puede indicar insomnio, baño o uso inesperado.",
                    Mango,
                )
                if (onUpdateNightReason != null && recentNight.reason == null) {
                    Button(
                        onClick = { showReason = 1 },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text("Registrar motivo") }
                }
            }
            InfoCard(
                "Tu perfil",
                "Peso actual: ${profile.weightKg} kg · IMC: ${"%.1f".format(bmi)} · $bmiCategory",
                Lima,
            )
            if (onUpdateWeight != null) {
                Button(
                    onClick = { showProfile = 1 },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text("Actualizar peso") }
            }
            if (showReason == 1 && recentNight != null) {
                NightReasonDialog(
                    onDismiss = { showReason = 0 },
                    onSave = { reason ->
                        onUpdateNightReason?.invoke(recentNight, reason)
                        showReason = 0
                    },
                )
            }
        }

        if (aiPlan != null) {
            InfoCard("Recomendación IA", aiPlan.goalEvaluation, Agua)
            aiPlan.warnings.forEach { InfoCard("Advertencia", it, Color(0xFFFFC9C2)) }
        } else {
            InfoCard("Recomendaciones", "Generando recomendaciones con Gemini...", Agua)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = Agua, contentColor = Noche),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Agua", style = MaterialTheme.typography.titleSmall)
                    Text("${waterMl / 250}/8 vasos", style = MaterialTheme.typography.headlineMedium)
                    Text("$waterMl ml", style = MaterialTheme.typography.bodySmall)
                }
                if (onAddWater != null) {
                    Button(
                        onClick = onAddWater,
                        colors = ButtonDefaults.buttonColors(containerColor = Noche, contentColor = Color.White),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text("+1 vaso") }
                }
            }
        }
        InfoCard("Entrenamiento", "Aún no tienes una rutina para hoy.", Lima)
        InfoCard("Comidas", "Aún no hay comidas registradas.", Mango)
        InfoCard("Medicinas", "Aún no hay tomas programadas.", Lavanda)
    }
    if (showProfile == 1 && profile != null) {
        WeightDialog(
            currentWeight = profile.weightKg,
            onDismiss = { showProfile = 0 },
            onSave = {
                onUpdateWeight?.invoke(it)
                showProfile = 0
            },
        )
    }
}

@Composable
private fun WeightDialog(
    currentWeight: Float,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit,
) {
    var weight by rememberSaveable { mutableStateOf(currentWeight.toString()) }
    val parsed = weight.replace(',', '.').toFloatOrNull()
    val valid = parsed != null && parsed in 25f..400f
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Actualizar peso") },
        text = {
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Peso actual (kg)") },
            )
        },
        confirmButton = {
            Button(enabled = valid, onClick = { onSave(parsed!!) }) { Text("Guardar") }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun WorkoutScreen(
    modifier: Modifier,
    aiPlan: AiPlan?,
    aiError: String?,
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
        if (aiError != null) {
            InfoCard("No se pudo generar el plan", aiError, Color(0xFFFFC9C2))
        }
        val exercises = if (place == 0) aiPlan?.workoutGym else aiPlan?.workoutHome
        if (exercises.isNullOrEmpty()) {
            InfoCard(
                if (place == 0) "Rutina de gym" else "Rutina en casa",
                if (aiPlan == null) "Generando plan con Gemini..." else "Sin ejercicios.",
            )
        } else {
            exercises.forEach { exercise ->
                InfoCard(
                    exercise.name,
                    "${exercise.muscleGroup} · ${exercise.sets} series × ${exercise.reps}\n${exercise.instructions}",
                    if (place == 0) Lima else Agua,
                )
            }
        }
        if (onGeneratePlan != null) {
            Button(onClick = onGeneratePlan, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Generar plan nuevamente")
            }
        }
        Notice("Si sientes dolor en el pecho, mareo o falta de aire, detente y busca atención médica.")
    }
}

@Composable
private fun FoodScreen(
    modifier: Modifier,
    aiPlan: AiPlan?,
    aiError: String?,
    onGeneratePlan: (() -> Unit)?,
    groceryItems: List<GroceryItemEntity>,
    onAddGrocery: ((GroceryDraft) -> Unit)?,
    onToggleGrocery: ((GroceryItemEntity) -> Unit)?,
) {
    var showMarket by rememberSaveable { mutableIntStateOf(0) }
    Page(modifier, "Tu plan de comidas") {
        Button(
            onClick = { showMarket = 1 },
            modifier = Modifier.heightIn(min = 48.dp),
        ) { Text("Mercado 15 días") }
        if (aiError != null) {
            InfoCard("No se pudo generar la dieta", aiError, Color(0xFFFFC9C2))
        }
        val meals = aiPlan?.diet
        if (meals.isNullOrEmpty()) {
            listOf("Desayuno", "Almuerzo", "Merienda", "Cena").forEach {
                InfoCard(it, if (aiPlan == null) "Generando dieta con Gemini..." else "Sin registrar.")
            }
        } else {
            meals.forEach { meal ->
                InfoCard(meal.mealType, "${meal.name}\n${meal.notes}", Mango)
            }
        }
        if (onGeneratePlan != null) {
            Button(onClick = onGeneratePlan, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Generar dieta nuevamente")
            }
        }
        Notice("Guía general. Confirma tu plan con tu médico o nutricionista.")
    }
    if (showMarket == 1) {
        MarketDialog(
            items = groceryItems,
            onDismiss = { showMarket = 0 },
            onAdd = onAddGrocery,
            onToggle = onToggleGrocery,
        )
    }
}

@Composable
private fun MarketDialog(
    items: List<GroceryItemEntity>,
    onDismiss: () -> Unit,
    onAdd: ((GroceryDraft) -> Unit)?,
    onToggle: ((GroceryItemEntity) -> Unit)?,
) {
    var showAdd by rememberSaveable { mutableIntStateOf(0) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mercado 15 días") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Marca lo disponible y ajusta la cantidad.")
                items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = item.available,
                            onCheckedChange = { onToggle?.invoke(item) },
                        )
                        Text("${item.name}: ${item.quantity} ${item.unit}")
                    }
                }
                if (onAdd != null) {
                    Button(
                        onClick = { showAdd = 1 },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text("Agregar artículo") }
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Cerrar") } },
    )
    if (showAdd == 1) {
        GroceryDialog(
            onDismiss = { showAdd = 0 },
            onSave = {
                onAdd?.invoke(it)
                showAdd = 0
            },
        )
    }
}

@Composable
private fun GroceryDialog(
    onDismiss: () -> Unit,
    onSave: (GroceryDraft) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("unidades") }
    var available by rememberSaveable { mutableStateOf(true) }
    val parsed = quantity.replace(',', '.').toFloatOrNull()
    val valid = name.isNotBlank() && parsed != null && parsed > 0f
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar artículo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Artículo") })
                OutlinedTextField(quantity, { quantity = it }, label = { Text("Cantidad") })
                OutlinedTextField(unit, { unit = it }, label = { Text("Unidad") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(available, { available = it })
                    Text("Disponible")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = {
                    onSave(
                        GroceryDraft(
                            name = name.trim(),
                            quantity = parsed!!,
                            unit = unit.trim().ifBlank { "unidades" },
                            available = available,
                        ),
                    )
                },
            ) { Text("Guardar") }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun HealthScreen(
    modifier: Modifier,
    medications: List<MedicationEntity>,
    onAddMedication: ((MedicationDraft) -> Unit)?,
) {
    var showDialog by rememberSaveable { mutableIntStateOf(0) }
    Page(modifier, "Tus medicinas") {
        if (onAddMedication != null) {
            Button(
                onClick = { showDialog = 1 },
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text("Agregar medicina") }
        }

        if (medications.isEmpty()) {
            InfoCard("Sin medicinas", "Aquí verás tus próximas tomas.", Lavanda)
        } else {
            medications.forEach { medication ->
                InfoCard(
                    medication.name,
                    "${medication.dose} ${medication.unit} · ${medication.frequency}",
                    Lavanda,
                )
            }
        }
        Notice("Atlasfit solo te recuerda lo que indicó tu médico. No cambies dosis sin consultarlo.")
    }
    if (showDialog == 1) {
        MedicationDialog(
            onDismiss = { showDialog = 0 },
            onSave = {
                onAddMedication?.invoke(it)
                showDialog = 0
            },
        )
    }
}

@Composable
private fun MedicationDialog(
    onDismiss: () -> Unit,
    onSave: (MedicationDraft) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var dose by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("mg") }
    var frequency by rememberSaveable { mutableStateOf("Cada día") }
    var time by rememberSaveable { mutableStateOf("08:00") }
    val valid = name.isNotBlank() && dose.isNotBlank() &&
        time.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$"))
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar medicina") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") })
                OutlinedTextField(dose, { dose = it }, label = { Text("Dosis") })
                OutlinedTextField(unit, { unit = it }, label = { Text("Unidad") })
                OutlinedTextField(frequency, { frequency = it }, label = { Text("Frecuencia") })
                OutlinedTextField(time, { time = it }, label = { Text("Hora inicial HH:mm") })
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = {
                    val parts = time.split(":")
                    onSave(
                        MedicationDraft(
                            name = name.trim(),
                            dose = dose.trim(),
                            unit = unit.trim().ifBlank { "mg" },
                            frequency = frequency.trim().ifBlank { "Cada día" },
                            timeMinutes = parts[0].toInt() * 60 + parts[1].toInt(),
                        ),
                    )
                },
            ) { Text("Guardar") }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun NightReasonDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    val reasons = listOf("Insomnio", "Ir al baño", "Uso del celular", "Otro")
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Qué ocurrió?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                reasons.forEach { reason ->
                    Button(
                        onClick = { onSave(reason) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(reason) }
                }
            }
        },
        confirmButton = {},
        dismissButton = { Button(onClick = onDismiss) { Text("Cancelar") } },
    )
}
