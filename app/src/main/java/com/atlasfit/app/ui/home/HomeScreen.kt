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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.atlasfit.app.R
import com.atlasfit.app.ui.theme.Agua
import com.atlasfit.app.ui.theme.Lavanda
import com.atlasfit.app.ui.theme.Lima
import com.atlasfit.app.ui.theme.Mango
import com.atlasfit.app.ui.theme.Noche
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class Tab(val label: String, @DrawableRes val icon: Int)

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
fun HomeScreen(waterMl: Int = 0, onAddWater: (() -> Unit)? = null) {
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
            0 -> TodayScreen(modifier, waterMl, onAddWater)
            1 -> WorkoutScreen(modifier)
            2 -> FoodScreen(modifier)
            else -> HealthScreen(modifier)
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
private fun TodayScreen(modifier: Modifier, waterMl: Int, onAddWater: (() -> Unit)?) {
    val date = LocalDate.now()
        .format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es")))
        .replaceFirstChar { it.uppercase() }
    Page(modifier, "Hoy") {
        Notice(date)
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
                    Text("$waterMl ml", style = MaterialTheme.typography.headlineMedium)
                }
                if (onAddWater != null) {
                    Button(
                        onClick = onAddWater,
                        colors = ButtonDefaults.buttonColors(containerColor = Noche, contentColor = Color.White),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text("+ 250 ml") }
                }
            }
        }
        InfoCard("Entrenamiento", "Aún no tienes una rutina para hoy.", Lima)
        InfoCard("Comidas", "Aún no hay comidas registradas.", Mango)
        InfoCard("Medicinas", "Aún no hay tomas programadas.", Lavanda)
    }
}

@Composable
private fun WorkoutScreen(modifier: Modifier) {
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
        InfoCard(
            if (place == 0) "Rutina de gym" else "Rutina en casa",
            "Tu plan aparecerá aquí.",
        )
        Notice("Si sientes dolor en el pecho, mareo o falta de aire, detente y busca atención médica.")
    }
}

@Composable
private fun FoodScreen(modifier: Modifier) {
    Page(modifier, "Tu plan de comidas") {
        listOf("Desayuno", "Almuerzo", "Merienda", "Cena").forEach {
            InfoCard(it, "Sin registrar.")
        }
        Notice("Guía general. Confirma tu plan con tu médico o nutricionista.")
    }
}

@Composable
private fun HealthScreen(modifier: Modifier) {
    Page(modifier, "Tus medicinas") {
        InfoCard("Sin medicinas", "Aquí verás tus próximas tomas.", Lavanda)
        Notice("Atlasfit solo te recuerda lo que indicó tu médico. No cambies dosis sin consultarlo.")
    }
}
