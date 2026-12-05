package com.tokobangunan.buildcraft.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BuildCraftColorScheme = lightColorScheme(
    primary = Forest,
    onPrimary = TextOnDark,
    primaryContainer = Sage50,
    onPrimaryContainer = Sage800,
    secondary = Sage600,
    onSecondary = TextOnDark,
    secondaryContainer = Sage50,
    onSecondaryContainer = Sage800,
    tertiary = Sand,
    onTertiary = TextOnDark,
    background = Canvas,
    onBackground = TextPrimaryDs,
    surface = Surface,
    onSurface = TextPrimaryDs,
    surfaceVariant = Sage50,
    onSurfaceVariant = TextSecondaryDs,
    surfaceContainer = Surface,
    surfaceContainerHigh = Surface,
    surfaceContainerLow = Canvas,
    outline = Border,
    outlineVariant = Border,
    error = Color(0xFFB3261E),
)

private val BuildCraftShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.sm),
    small = RoundedCornerShape(Radius.md),
    medium = RoundedCornerShape(Radius.lg),
    large = RoundedCornerShape(Radius.xl),
    extraLarge = RoundedCornerShape(Radius.xl),
)

/**
 * Tema BuildCraft AR (Figma): latar canvas sage terang, aksi hijau "forest".
 * Parameter [darkTheme] dipertahankan untuk kompatibilitas pemanggil lama, tetapi desain
 * Figma hanya mendefinisikan mode terang.
 */
@Composable
fun BuildCraftARTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BuildCraftColorScheme,
        typography = Typography,
        shapes = BuildCraftShapes,
        content = content
    )
}
