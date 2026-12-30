package com.atlasfit.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atlasfit.app.R

val Noche = Color(0xFF10201D)
val NocheSuave = Color(0xFF19302B)
val Lima = Color(0xFFC8F04B)
val Pino = Color(0xFF1D5C47)
val Hueso = Color(0xFFF4F5EF)
val Agua = Color(0xFF54C7EC)
val Mango = Color(0xFFFFB547)
val Lavanda = Color(0xFFB7A9FF)
val Coral = Color(0xFFFF7A66) // solo alertas de salud

private val LightColors = lightColorScheme(
    primary = Pino, onPrimary = Color.White,
    secondaryContainer = Lima, onSecondaryContainer = Noche,
    background = Hueso, onBackground = Noche,
    surface = Hueso, onSurface = Noche,
    surfaceVariant = Color.White, onSurfaceVariant = Color(0xFF4D5F5A),
    surfaceContainer = Color.White, surfaceContainerHighest = Color.White,
    outline = Color(0xFF6F827C),
)

private val DarkColors = darkColorScheme(
    primary = Lima, onPrimary = Noche,
    secondaryContainer = Lima, onSecondaryContainer = Noche,
    background = Noche, onBackground = Hueso,
    surface = Noche, onSurface = Hueso,
    surfaceVariant = NocheSuave, onSurfaceVariant = Color(0xFFA8BDB6),
    surfaceContainer = NocheSuave, surfaceContainerHighest = NocheSuave,
    outline = Color(0xFF6F8C83),
)

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private val Base = Typography()
private fun TextStyle.inter() = copy(fontFamily = Inter)
private fun TextStyle.title() = copy(fontFamily = Inter, fontWeight = FontWeight.Bold)

private val AtlasfitTypography = Typography(
    displayLarge = Base.displayLarge.title(),
    displayMedium = Base.displayMedium.title(),
    displaySmall = Base.displaySmall.title(),
    headlineLarge = Base.headlineLarge.title(),
    headlineMedium = Base.headlineMedium.title(),
    headlineSmall = Base.headlineSmall.title(),
    titleLarge = Base.titleLarge.title(),
    titleMedium = Base.titleMedium.title(),
    titleSmall = Base.titleSmall.title(),
    bodyLarge = Base.bodyLarge.inter(),
    bodyMedium = Base.bodyMedium.inter(),
    bodySmall = Base.bodySmall.inter(),
    labelLarge = Base.labelLarge.inter(),
    labelMedium = Base.labelMedium.inter(),
    labelSmall = Base.labelSmall.inter(),
)

private val AtlasfitShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun AtlasfitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AtlasfitTypography,
        shapes = AtlasfitShapes,
        content = content,
    )
}
