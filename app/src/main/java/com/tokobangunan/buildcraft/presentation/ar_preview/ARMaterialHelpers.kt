package com.tokobangunan.buildcraft.presentation.ar_preview

import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import java.util.Locale

/*
 * Helper tampilan untuk panel AR (Figma 03/04/05). Hanya mengelompokkan & memformat
 * data Product yang sudah ada — tidak ada logika kalkulasi di sini.
 */

internal val idLocale: Locale = Locale("id", "ID")

internal fun Double.fmt1(): String = String.format(idLocale, "%.1f", this)

internal val Product.isPaint: Boolean
    get() = category == Category.CAT_INTERIOR || category == Category.CAT_EKSTERIOR

internal val Product.isTile: Boolean
    get() = category == Category.KERAMIK_LANTAI || category == Category.KERAMIK_DINDING

private val sizeToken = Regex("""^\d+([.,]\d+)?(kg|l)?$|^\d+x\d+$""", RegexOption.IGNORE_CASE)

/** "Dulux Catylac Interior Putih Salju 5kg" → "Putih Salju" (dua kata terakhir tanpa ukuran). */
internal fun Product.shortName(words: Int = 2): String =
    name.split(" ").filterNot { it.isBlank() || sizeToken.matches(it) }
        .takeLast(words).joinToString(" ")

/** Keluarga warna cat (chip Netral/Hangat/Sejuk/Gelap), diturunkan dari colorHex. */
enum class PaintFamily(val label: String) { NETRAL("Netral"), HANGAT("Hangat"), SEJUK("Sejuk"), GELAP("Gelap") }

internal fun paintFamilyOf(hex: String): PaintFamily {
    val argb = try {
        android.graphics.Color.parseColor(hex)
    } catch (_: IllegalArgumentException) {
        return PaintFamily.NETRAL
    }
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(argb, hsv)
    val (h, s, v) = Triple(hsv[0], hsv[1], hsv[2])
    return when {
        v < 0.4f -> PaintFamily.GELAP
        s < 0.12f -> PaintFamily.NETRAL
        h < 60f || h >= 330f -> PaintFamily.HANGAT
        else -> PaintFamily.SEJUK
    }
}

/** Finishing cat (segmented Matte/Satin/Glossy), dibaca dari Product.finishType. */
enum class PaintFinish(val label: String) { MATTE("Matte"), SATIN("Satin"), GLOSSY("Glossy") }

internal val Product.paintFinish: PaintFinish
    get() {
        val f = finishType.lowercase()
        return when {
            "gloss" in f -> PaintFinish.GLOSSY
            "satin" in f || "sheen" in f -> PaintFinish.SATIN
            else -> PaintFinish.MATTE
        }
    }

/** Motif keramik (chip Marmer/Kayu/Polos/Teraso), dibaca dari Product.texturePattern. */
enum class TileFamily(val label: String) { MARMER("Marmer"), KAYU("Kayu"), POLOS("Polos"), TERASO("Teraso") }

internal val Product.tileFamily: TileFamily
    get() {
        val p = texturePattern.lowercase()
        return when {
            "marble" in p || "marmer" in p -> TileFamily.MARMER
            "wood" in p || "kayu" in p -> TileFamily.KAYU
            "speckle" in p || "terrazzo" in p || "teraso" in p -> TileFamily.TERASO
            else -> TileFamily.POLOS
        }
    }

/** Harga per m² keramik = harga per dus / cakupan per dus. */
internal val Product.pricePerM2: Double
    get() = if (coveragePerUnit > 0) price / coveragePerUnit else price

/**
 * Pola pasang keramik. Hanya memengaruhi persen cadangan yang dikirim ke
 * MaterialEstimatorEngine (lurus 10%, diagonal/herringbone 15% sesuai catatan engine);
 * overlay Canvas tetap menggambar pola lurus.
 */
enum class TilePattern(val label: String, val wastePercent: Double) {
    LURUS("Lurus", 10.0),
    DIAGONAL("Diagonal", 15.0),
    HERRINGBONE("Herringbone", 15.0),
}
