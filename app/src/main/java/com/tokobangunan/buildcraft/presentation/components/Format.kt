package com.tokobangunan.buildcraft.presentation.components

import java.text.NumberFormat
import java.util.Locale

private val idLocale = Locale("in", "ID")

/** "Rp1.250.000" */
fun formatRupiah(value: Double): String {
    val f = NumberFormat.getCurrencyInstance(idLocale)
    f.maximumFractionDigits = 0
    return f.format(value).replace("Rp ", "Rp").replace(" ", "")
}

/**
 * Format ringkas gaya Figma: 1_200_000 → "1,2 jt", 578_000 → "578rb".
 * [withPrefix] menambahkan "Rp" ("Rp1,2 jt").
 */
fun formatRupiahShort(value: Double, withPrefix: Boolean = true): String {
    val prefix = if (withPrefix) "Rp" else ""
    val nf = NumberFormat.getNumberInstance(idLocale).apply { maximumFractionDigits = 2 }
    return when {
        value >= 1_000_000_000 -> "$prefix${nf.format(value / 1_000_000_000)} M"
        value >= 1_000_000 -> "$prefix${nf.format(value / 1_000_000)} jt"
        value >= 1_000 -> "$prefix${NumberFormat.getNumberInstance(idLocale).apply { maximumFractionDigits = 0 }.format(value / 1_000)}rb"
        else -> "$prefix${nf.format(value)}"
    }
}

/** "#1E3B34" → ARGB Long, aman terhadap input tidak valid. */
fun parseHexColor(hex: String, fallback: Long = 0xFFE2E9E7): androidx.compose.ui.graphics.Color =
    try {
        androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(hex))
    } catch (_: IllegalArgumentException) {
        androidx.compose.ui.graphics.Color(fallback)
    }
