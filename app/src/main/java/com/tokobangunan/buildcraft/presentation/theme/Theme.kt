package com.tokobangunan.buildcraft.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.tokobangunan.buildcraft.data.settings.ThemeMode

/** Color scheme Material 3 dari palet desain, agar komponen M3 bawaan ikut gaya BuildCraft. */
private fun DsPalette.toColorScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = forest,
        onPrimary = textOnDark,
        primaryContainer = sage50,
        onPrimaryContainer = sage800,
        secondary = sage600,
        onSecondary = textOnDark,
        secondaryContainer = sage50,
        onSecondaryContainer = sage800,
        tertiary = sand,
        onTertiary = textOnDark,
        background = canvas,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = sage50,
        onSurfaceVariant = textSecondary,
        surfaceContainerLowest = surface,
        surfaceContainerLow = canvas,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = sage50,
        outline = border,
        outlineVariant = border,
        error = danger,
    )
}

private val BuildCraftShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.sm),
    small = RoundedCornerShape(Radius.md),
    medium = RoundedCornerShape(Radius.lg),
    large = RoundedCornerShape(Radius.xl),
    extraLarge = RoundedCornerShape(Radius.xl),
)

/** Tema gelap aktif untuk pengaturan [mode]. */
@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

/**
 * Tema BuildCraft AR (Figma): canvas sage, aksi hijau "forest". Fase 7: mode gelap & warna
 * dinamis (Android 12+, opsional di Akun › Tampilan); default mengikuti sistem dengan palet merek.
 */
@Composable
fun BuildCraftARTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val palette = remember(darkTheme, useDynamic) {
        if (useDynamic) {
            val scheme = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            dynamicPalette(scheme, darkTheme)
        } else if (darkTheme) DarkPalette else LightPalette
    }
    CompositionLocalProvider(LocalDsPalette provides palette) {
        MaterialTheme(
            colorScheme = remember(palette) { palette.toColorScheme() },
            typography = Typography,
            shapes = BuildCraftShapes,
            content = content
        )
    }
}
