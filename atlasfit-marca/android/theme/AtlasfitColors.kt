// Ajusta el package al de tu proyecto.
package com.atlasfit.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val Noche = Color(0xFF10201D)
val NocheSuave = Color(0xFF19302B)
val Lima = Color(0xFFC8F04B)
val Pino = Color(0xFF1D5C47)
val Hueso = Color(0xFFF4F5EF)
val Agua = Color(0xFF54C7EC)
val Mango = Color(0xFFFFB547)
val Lavanda = Color(0xFFB7A9FF)
val Coral = Color(0xFFFF7A66) // solo alertas de salud

val AtlasfitLight = lightColorScheme(
    primary = Pino, onPrimary = Color.White,
    background = Hueso, onBackground = Noche,
    surface = Color.White, onSurface = Noche,
)

val AtlasfitDark = darkColorScheme(
    primary = Lima, onPrimary = Noche,
    background = Noche, onBackground = Hueso,
    surface = NocheSuave, onSurface = Hueso,
)
