package com.tokobangunan.buildcraft.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = NavyBackground,
    primaryContainer = AmberDark,
    onPrimaryContainer = Color.White,
    secondary = AccentTeal,
    onSecondary = Color.Black,
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = SlateCard,
    onSurface = TextPrimary,
    surfaceVariant = SlateBorder,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder
)

private val LightColorScheme = lightColorScheme(
    primary = AmberDark,
    onPrimary = Color.White,
    primaryContainer = AmberPrimary,
    onPrimaryContainer = NavyBackground,
    secondary = AccentTeal,
    onSecondary = Color.White,
    background = SurfaceLight,
    onBackground = TextLightPrimary,
    surface = CardLight,
    onSurface = TextLightPrimary,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = TextLightSecondary,
    outline = Color(0xFFCBD5E1)
)

@Composable
fun BuildCraftARTheme(
    darkTheme: Boolean = true, // Default industrial dark theme untuk toko bangunan
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
