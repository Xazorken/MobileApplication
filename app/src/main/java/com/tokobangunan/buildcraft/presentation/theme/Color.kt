package com.tokobangunan.buildcraft.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// =====================================================================
// Design token warna — Figma "BuildCraft AR – UI Design" (Components 2:2).
// Fase 7: token kini mengikuti tema (terang / gelap / warna dinamis Android 12+). Nama token
// tetap sama, jadi layar cukup memakai `Forest`, `Surface`, dst. di dalam composable.
// =====================================================================

/** Palet semantik desain. Light = nilai Figma; Dark = turunan dengan kontras ≥ 4.5:1 untuk teks. */
@Immutable
data class DsPalette(
    val forest: Color,        // aksi utama (isi tombol, chip aktif) — teks di atasnya: textOnDark
    val forestSoft: Color,
    val forestInk: Color,     // aksen sebagai warna TEKS/ikon di atas surface/canvas
    val sage50: Color,        // latar ikon / tombol sekunder
    val sage300: Color,
    val sage600: Color,       // tautan
    val sage800: Color,       // teks tombol sekunder
    val sand: Color,
    val success: Color,
    val danger: Color,
    val canvas: Color,        // latar layar
    val surface: Color,       // kartu
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnDark: Color,    // teks di atas forest, foto, kamera
    val heroGradientTop: Color,
    val shadowSoft: Color,
    val isDark: Boolean,
)

val LightPalette = DsPalette(
    forest = Color(0xFF1E3B34),
    forestSoft = Color(0xFF2C4E46),
    forestInk = Color(0xFF1E3B34),
    sage50 = Color(0xFFEAF2F1),
    sage300 = Color(0xFFA9C2BF),
    sage600 = Color(0xFF62807B),
    sage800 = Color(0xFF3E5853),
    sand = Color(0xFFC9A27E),
    success = Color(0xFF2F8F5B),
    danger = Color(0xFFB3261E),
    canvas = Color(0xFFF3F6F5),
    surface = Color(0xFFFFFFFF),
    border = Color(0xFFE2E9E7),
    textPrimary = Color(0xFF18201E),
    textSecondary = Color(0xFF6A7673),
    textOnDark = Color(0xFFFFFFFF),
    heroGradientTop = Color(0xFFD7E6E5),
    shadowSoft = Color(0x1A1F3B33),
    isDark = false,
)

val DarkPalette = DsPalette(
    forest = Color(0xFF2F6B5C),      // putih di atasnya ≈ 6:1
    forestSoft = Color(0xFF3B7A6A),
    forestInk = Color(0xFF9FD0C1),
    sage50 = Color(0xFF22302D),
    sage300 = Color(0xFF4F6662),
    sage600 = Color(0xFF8FB3AD),
    sage800 = Color(0xFFC4D9D5),
    sand = Color(0xFFC9A27E),
    success = Color(0xFF5CC08A),
    danger = Color(0xFFF2B8B5),
    canvas = Color(0xFF0F1513),
    surface = Color(0xFF19211F),
    border = Color(0xFF2C3734),
    textPrimary = Color(0xFFE6EDEB),
    textSecondary = Color(0xFFA3B1AD),
    textOnDark = Color(0xFFFFFFFF),
    heroGradientTop = Color(0xFF1C2A27),
    shadowSoft = Color(0x66000000),
    isDark = true,
)

/**
 * Warna dinamis (Material You, Android 12+) dipetakan ke peran token desain. [forest] tetap gelap
 * cukup agar teks putih di atasnya terbaca (primary versi terang/gelap sesuai mode).
 */
fun dynamicPalette(scheme: ColorScheme, dark: Boolean): DsPalette {
    val base = if (dark) DarkPalette else LightPalette
    return base.copy(
        forest = if (dark) scheme.primaryContainer else scheme.primary,
        forestSoft = if (dark) scheme.secondaryContainer else scheme.secondary,
        forestInk = scheme.primary,
        sage50 = scheme.secondaryContainer,
        sage300 = scheme.outline,
        sage600 = scheme.secondary,
        sage800 = scheme.onSecondaryContainer,
        canvas = scheme.surfaceContainerLow,
        surface = scheme.surfaceContainerLowest.takeIf { !dark } ?: scheme.surfaceContainer,
        border = scheme.outlineVariant,
        textPrimary = scheme.onSurface,
        textSecondary = scheme.onSurfaceVariant,
        textOnDark = if (dark) scheme.onPrimaryContainer else scheme.onPrimary,
        heroGradientTop = scheme.secondaryContainer,
    )
}

val LocalDsPalette = staticCompositionLocalOf { LightPalette }

val Forest: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.forest
val ForestSoft: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.forestSoft
val ForestInk: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.forestInk
val Sage50: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.sage50
val Sage300: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.sage300
val Sage600: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.sage600
val Sage800: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.sage800
val Sand: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.sand
val Success: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.success
val Danger: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.danger
val Canvas: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.canvas
val Surface: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.surface
val Border: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.border
val TextPrimaryDs: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.textPrimary
val TextSecondaryDs: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.textSecondary
val TextOnDark: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.textOnDark
val HeroGradientTop: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.heroGradientTop
val ShadowSoft: Color @Composable @ReadOnlyComposable get() = LocalDsPalette.current.shadowSoft

// Gaya "Glass" (IconButton di atas kamera / foto) — sama di semua tema karena di atas gambar.
val GlassFill = Color(0x61141F1C)       // rgba(20,31,28,0.38)
val GlassBorder = Color(0x40FFFFFF)     // rgba(255,255,255,0.25)

/** Putih tetap — teks/ikon di atas kamera AR dan foto (tidak ikut warna dinamis). */
val OnCamera = Color(0xFFFFFFFF)
