package com.rentone.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Premium OneRent palette (Material 3)
val Primary = Color(0xFF0B5D3B)       // Vert Forêt
val Secondary = Color(0xFFC8A24D)     // Or Premium
val Accent = Color(0xFF10B981)          // Succès / CTA
val Background = Color(0xFFFAF9F6)    // Fond clair
val BackgroundDark = Color(0xFF111827)  // Fond sombre
val SurfaceDark = Color(0xFF1F2937)    // Cartes sombres
val Card = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF111827)
val TextSecondary = Color(0xFF6B7280)
val TextOnDark = Color(0xFFF9FAFB)
val Border = Color(0xFFE5E7EB)
val Success = Color(0xFF10B981)
val Error = Color(0xFFEF4444)
val Warning = Color(0xFFF59E0B)
val AlertRedBg = Color(0xFFFEF2F2)
val AlertOrangeBg = Color(0xFFFFFBEB)
val AlertGreenBg = Color(0xFFECFDF5)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = AlertGreenBg,
    onPrimaryContainer = Primary,
    secondary = Secondary,
    onSecondary = Color.White,
    tertiary = Accent,
    background = Background,
    surface = Card,
    surfaceVariant = Color(0xFFF3F4F6),
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    error = Error,
    outline = Border
)

private val DarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Secondary,
    onSecondary = Color(0xFF1F2937),
    tertiary = Accent,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = Color(0xFF374151),
    onBackground = TextOnDark,
    onSurface = TextOnDark,
    onSurfaceVariant = Color(0xFF9CA3AF),
    error = Color(0xFFF87171),
    outline = Color(0xFF374151)
)

@Composable
fun RentOneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = OneRentTypography,
        shapes = OneRentShapes,
        content = content
    )
}
