package com.atlasfit.app.ui.home

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.atlasfit.app.data.ai.AiPlan
import com.atlasfit.app.data.local.entity.GroceryItemEntity
import com.atlasfit.app.ui.components.FormSheet
import com.atlasfit.app.ui.components.ModuleCard
import com.atlasfit.app.ui.components.Notice
import com.atlasfit.app.ui.components.Page
import com.atlasfit.app.ui.components.PrimaryButton
import com.atlasfit.app.ui.components.SkeletonCard
import com.atlasfit.app.ui.components.appear
import com.atlasfit.app.ui.theme.Coral
import com.atlasfit.app.ui.theme.Mango

@Composable
internal fun FoodScreen(
    modifier: Modifier,
    aiPlan: AiPlan?,
    aiError: String?,
    generating: Boolean,
    onGeneratePlan: (() -> Unit)?,
    groceryItems: List<GroceryItemEntity>,
    onAddGrocery: ((GroceryDraft) -> Unit)?,
    onToggleGrocery: ((GroceryItemEntity) -> Unit)?,
) {
    var showMarket by rememberSaveable { mutableStateOf(false) }
    Page(modifier, "Tu plan de comidas") {
        val available = groceryItems.count { it.available }
        ModuleCard(color = Mango) {
            Text("Mercado de 15 días", style = MaterialTheme.typography.titleMedium)
            Text(
                if (groceryItems.isEmpty()) "Anota lo que tienes para que la IA lo use en tus comidas."
                else "$available de ${groceryItems.size} artículos disponibles",
            )
            PrimaryButton("Ver mi mercado", { showMarket = true })
        }
        val meals = aiPlan?.diet.orEmpty()
        when {
            generating -> repeat(3) { SkeletonCard() }
            aiError != null -> ModuleCard(color = Coral) {
                Text("No se pudo generar la dieta", style = MaterialTheme.typography.titleMedium)
                Text(aiError)
            }
        }
        if (!generating) {
            if (meals.isEmpty()) {
                ModuleCard {
                    Text("Aún no tienes plan de comidas", style = MaterialTheme.typography.titleMedium)
                    Text("Genera tu plan para verlo aquí.")
                }
            } else {
                meals.forEachIndexed { index, meal ->
                    ModuleCard(Modifier.appear(index)) {
                        Text(meal.mealType, style = MaterialTheme.typography.labelLarge)
                        Text(meal.name, style = MaterialTheme.typography.titleMedium)
                        Text(meal.notes, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (onGeneratePlan != null) {
                OutlinedButton(onClick = onGeneratePlan) {
                    Text(if (meals.isEmpty()) "Generar mi dieta" else "Generar otra dieta")
                }
            }
        }
        Notice("Guía general. Confirma tu plan con tu médico o nutricionista.")
    }
    if (showMarket) {
        MarketSheet(groceryItems, { showMarket = false }, onAddGrocery, onToggleGrocery)
    }
}

/** Lista y formulario viven en la misma hoja para no apilar ventanas. */
@Composable
private fun MarketSheet(
    items: List<GroceryItemEntity>,
    onDismiss: () -> Unit,
    onAdd: ((GroceryDraft) -> Unit)?,
    onToggle: ((GroceryItemEntity) -> Unit)?,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("unidades") }
    val parsed = quantity.replace(',', '.').toFloatOrNull()
    val valid = name.isNotBlank() && parsed != null && parsed > 0f
    FormSheet("Mi mercado", onDismiss) {
        if (items.isEmpty()) {
            Text("Tu lista está vacía. Añade el primer artículo.")
        } else {
            LinearProgressIndicator(
                progress = { items.count { it.available }.toFloat() / items.size },
                modifier = Modifier.fillMaxWidth(),
            )
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .toggleable(
                            value = item.available,
                            role = Role.Checkbox,
                            onValueChange = { onToggle?.invoke(item) },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = item.available, onCheckedChange = null)
                    Text("  ${item.name}: ${item.quantity} ${item.unit}")
                }
            }
        }
        if (onAdd != null) {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Artículo") })
            OutlinedTextField(
                quantity, { quantity = it }, Modifier.fillMaxWidth(),
                label = { Text("Cantidad") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OutlinedTextField(unit, { unit = it }, Modifier.fillMaxWidth(), label = { Text("Unidad") })
            PrimaryButton("Añadir a la lista", enabled = valid, onClick = {
                onAdd(GroceryDraft(name.trim(), parsed!!, unit.trim().ifBlank { "unidades" }, true))
                name = ""
                quantity = ""
            })
        }
    }
}
