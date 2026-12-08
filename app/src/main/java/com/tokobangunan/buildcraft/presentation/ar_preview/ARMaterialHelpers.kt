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

/** Keluarga warna cat (chip Putih/Netral/Hangat/Sejuk/Gelap), diturunkan dari colorHex resmi. */
enum class PaintFamily(val label: String) {
    PUTIH("Putih"), NETRAL("Netral"), HANGAT("Hangat"), SEJUK("Sejuk"), GELAP("Gelap")
}

/** HSV (derajat, 0–1, 0–1) dari "#RRGGBB"; null bila format salah. Kotlin murni agar bisa diuji unit. */
internal fun hexToHsv(hex: String): FloatArray? {
    val clean = hex.removePrefix("#")
    if (clean.length != 6) return null
    val rgb = clean.toIntOrNull(16) ?: return null
    val r = ((rgb shr 16) and 0xFF) / 255f
    val g = ((rgb shr 8) and 0xFF) / 255f
    val b = (rgb and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val d = max - min
    val h = when {
        d == 0f -> 0f
        max == r -> 60f * (((g - b) / d) % 6f)
        max == g -> 60f * ((b - r) / d + 2f)
        else -> 60f * ((r - g) / d + 4f)
    }.let { if (it < 0f) it + 360f else it }
    return floatArrayOf(h, if (max == 0f) 0f else d / max, max)
}

/**
 * Putih = sangat terang & hampir tanpa warna; Gelap = redup; warna lembut kebiruan/kehijauan
 * (hue 150–260°) tetap Sejuk walau saturasinya rendah; selebihnya dibagi menurut hue.
 */
internal fun paintFamilyOf(hex: String): PaintFamily {
    val (h, s, v) = hexToHsv(hex) ?: return PaintFamily.NETRAL
    return when {
        v < 0.40f || (v < 0.55f && s >= 0.30f) -> PaintFamily.GELAP
        v >= 0.93f && s <= 0.07f -> PaintFamily.PUTIH
        s < 0.12f -> if (h in 150f..260f && s >= 0.04f) PaintFamily.SEJUK else PaintFamily.NETRAL
        h < 50f || h >= 330f -> PaintFamily.HANGAT
        else -> PaintFamily.SEJUK
    }
}

/** "Jotun Majestic True Beauty Matt — 1001 Egg White" → "Egg White"; produk lain → [shortName]. */
internal fun Product.paintColourName(): String =
    if (colorCode != null && "— " in name) name.substringAfter("— ").removePrefix("$colorCode ").trim() else shortName()

/** Nama lini cat, mis. "Majestic True Beauty Matt". */
internal fun Product.paintLineName(): String =
    if ("— " in name) name.substringBefore(" — ").removePrefix("$brand ").trim() else name

/**
 * Finishing cat (segmented Matte/Satin/Glossy), dibaca dari Product.finishType. Roughness &
 * reflectance PBR dipakai material dinding di AR: makin kilap, makin kecil roughness-nya.
 */
enum class PaintFinish(val label: String, val roughness: Float, val reflectance: Float) {
    MATTE("Matte", 0.92f, 0.30f),
    SATIN("Satin", 0.55f, 0.45f),
    GLOSSY("Glossy", 0.22f, 0.60f),
}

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

/** Harga per m² keramik = harga per dus / cakupan per dus; null bila harga/isi dus belum diverifikasi. */
internal val Product.pricePerM2: Double?
    get() = if (hasVerifiedPrice && coveragePerUnit > 0) price / coveragePerUnit else null

/** Jenis bahan keramik untuk filter (Keramik/Granit), dari nama lini produk resmi. */
enum class TileKind(val label: String) { KERAMIK("Keramik"), GRANIT("Granit") }

internal val Product.tileKind: TileKind
    get() = if ("granit" in name.lowercase()) TileKind.GRANIT else TileKind.KERAMIK

/** "60×60", "120×20". */
internal val Product.tileSizeLabel: String?
    get() {
        val w = tileDimensionWidthCm ?: return null
        val l = tileDimensionLengthCm ?: return null
        return "$w×$l"
    }

/** Permukaan kilap (Polished Glossy, Glossy) memantulkan lingkungan di AR; Matt/Structured tidak. */
internal val Product.isGlossyTile: Boolean
    get() = finishType.lowercase().let { "gloss" in it && "matt" !in it }

/** Roughness & reflectance PBR keramik menurut permukaan resminya. */
internal val Product.tileRoughness: Float
    get() = when {
        isGlossyTile -> 0.12f
        "structured" in finishType.lowercase() -> 0.95f
        else -> 0.75f
    }

internal val Product.tileReflectance: Float
    get() = if (isGlossyTile) 0.65f else 0.4f

/**
 * Pola pasang keramik. Hanya memengaruhi persen cadangan yang dikirim ke
 * MaterialEstimatorEngine (lurus 10%, diagonal/herringbone 15% sesuai catatan engine);
 * overlay Canvas tetap menggambar pola lurus.
 */
enum class TilePattern(val label: String, val wastePercent: Double, val yawDeg: Float = 0f) {
    LURUS("Lurus", 10.0),
    DIAGONAL("Diagonal", 15.0, 45f),
    HERRINGBONE("Herringbone", 15.0),
}
