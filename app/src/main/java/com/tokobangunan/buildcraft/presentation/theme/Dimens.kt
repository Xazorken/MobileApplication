package com.tokobangunan.buildcraft.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Radius sudut yang dipakai di Figma. */
object Radius {
    val xs = 8.dp
    val sm = 12.dp     // kotak ikon kategori
    val md = 14.dp     // logo toko, tombol favorit
    val lg = 16.dp     // gambar di dalam kartu
    val xl = 20.dp     // kartu "Mulai Desain"
    val card = 22.dp   // ProductCard, StoreCard
    val sheet = 28.dp  // panel bawah AR
    val pill = 999.dp  // chip, tombol, bottom nav

    val Card = RoundedCornerShape(card)
    val Pill = RoundedCornerShape(50)
}

/** Skala spasi (kelipatan yang muncul di Figma). */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val s = 6.dp
    val sm = 8.dp
    val m = 10.dp
    val md = 12.dp
    val ml = 14.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp

    /** Padding horizontal layar standar (Beranda). */
    val screen = 20.dp

    /** Touch target minimum (aksesibilitas). */
    val minTouch = 48.dp
}

/**
 * Effect style "Shadow/Soft" (#1F3B33 @10%, y=12, blur=32, spread=-6).
 * Didekati dengan elevation shadow berwarna karena Compose tidak punya spread/blur langsung.
 */
fun Modifier.softShadow(shape: Shape, elevation: Dp = 12.dp): Modifier = this.shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    // Bayangan lembut tetap nilai Figma (di tema gelap praktis tak terlihat, sesuai M3).
    ambientColor = LightPalette.shadowSoft,
    spotColor = LightPalette.shadowSoft.copy(alpha = 0.35f)
)
