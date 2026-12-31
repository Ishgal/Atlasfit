package com.atlasfit.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.atlasfit.app.data.local.entity.MedicationEntity
import com.atlasfit.app.ui.components.FormSheet
import com.atlasfit.app.ui.components.ModuleCard
import com.atlasfit.app.ui.components.Notice
import com.atlasfit.app.ui.components.Page
import com.atlasfit.app.ui.components.PrimaryButton
import com.atlasfit.app.ui.components.appear
import com.atlasfit.app.ui.theme.Lavanda

@Composable
internal fun HealthScreen(
    modifier: Modifier,
    medications: List<MedicationEntity>,
    onAddMedication: ((MedicationDraft) -> Unit)?,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    Page(modifier, "Tus medicinas") {
        if (medications.isEmpty()) {
            ModuleCard(color = Lavanda) {
                Text("Todavía no hay medicinas", style = MaterialTheme.typography.titleMedium)
                Text("Añade la primera y te avisaremos a la hora indicada.")
            }
        } else {
            medications.forEachIndexed { index, medication ->
                ModuleCard(Modifier.appear(index), color = Lavanda) {
                    Text(medication.name, style = MaterialTheme.typography.titleMedium)
                    Text("${medication.dose} ${medication.unit} · ${medication.frequency}")
                }
            }
        }
        if (onAddMedication != null) PrimaryButton("Añadir medicina", { adding = true })
        Notice("Atlasfit solo te recuerda lo que indicó tu médico. No cambies dosis sin consultarlo.")
    }
    if (adding && onAddMedication != null) {
        MedicationSheet(onDismiss = { adding = false }) {
            onAddMedication(it)
            adding = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MedicationSheet(onDismiss: () -> Unit, onSave: (MedicationDraft) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var dose by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("mg") }
    var frequency by rememberSaveable { mutableStateOf("Cada día") }
    val time = rememberTimePickerState(initialHour = 8, initialMinute = 0, is24Hour = true)
    FormSheet("Añadir medicina", onDismiss) {
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nombre") })
        OutlinedTextField(
            dose, { dose = it }, Modifier.fillMaxWidth(),
            label = { Text("Dosis") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        OutlinedTextField(unit, { unit = it }, Modifier.fillMaxWidth(), label = { Text("Unidad") })
        Text("Frecuencia", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Estos textos deben coincidir con los que interpreta MainActivity.
            listOf("Cada día", "Cada 12 horas", "Cada 8 horas").forEach {
                FilterChip(selected = frequency == it, onClick = { frequency = it }, label = { Text(it) })
            }
        }
        Text("Primera toma del día", style = MaterialTheme.typography.titleSmall)
        TimeInput(state = time)
        PrimaryButton("Guardar", enabled = name.isNotBlank() && dose.isNotBlank(), onClick = {
            onSave(
                MedicationDraft(
                    name = name.trim(),
                    dose = dose.trim(),
                    unit = unit.trim().ifBlank { "mg" },
                    frequency = frequency,
                    timeMinutes = time.hour * 60 + time.minute,
                ),
            )
        })
    }
}
