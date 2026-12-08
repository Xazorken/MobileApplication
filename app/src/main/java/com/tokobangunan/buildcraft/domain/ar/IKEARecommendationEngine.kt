package com.tokobangunan.buildcraft.domain.ar

import android.graphics.Color as AndroidColor
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.RoomType
import kotlin.math.abs

/**
 * Engine rekomendasi perabotan (nama kelas dipertahankan dari versi awal; katalog kini berisi
 * produk nyata berbagai merek, bukan hanya IKEA).
 * Menganalisis keserasian estetika warna cat/lantai AR dan proporsi dimensi fisik ruangan.
 */
object IKEARecommendationEngine {

    /** Kata warna kayu/tanah (Inggris dari data resmi + Indonesia dari terjemahan katalog). */
    private val WOOD_OR_EARTH_WORDS = listOf("walnut", "espresso", "natural", "kayu", "cokelat")

    /**
     * Merekomendasikan perabotan berdasarkan tipe ruangan yang terdeteksi di AR,
     * warna cat dinding & keramik lantai aktif, serta dimensi ruangan.
     */
    fun recommendFurniture(
        detectedRoom: RoomType,
        activePaintHex: String,
        activeTileHex: String,
        roomWidthM: Double = 4.0,
        roomLengthM: Double = 3.0,
        allFurniture: List<FurnitureItem>,
        /** true = semua produk dinilai (pemilih perabot); false = hanya produk ruangan ini. */
        includeOtherRooms: Boolean = false
    ): List<FurnitureItem> {
        val roomAreaM2 = roomWidthM * roomLengthM

        return allFurniture
            .filter { includeOtherRooms || it.roomCategory == detectedRoom || detectedRoom == RoomType.SEMUA }
            .map { item ->
                val (score, reason) = evaluateSuitability(
                    item = item,
                    detectedRoom = detectedRoom,
                    paintHex = activePaintHex,
                    tileHex = activeTileHex,
                    roomAreaM2 = roomAreaM2,
                    roomWidthM = roomWidthM,
                    roomLengthM = roomLengthM
                )
                item.copy(
                    matchScore = score,
                    matchReason = reason,
                    isRecommended = score >= 80
                )
            }
            .sortedWith(compareByDescending<FurnitureItem> { it.matchScore }.thenBy { it.name })
    }

    private fun evaluateSuitability(
        item: FurnitureItem,
        detectedRoom: RoomType,
        paintHex: String,
        tileHex: String,
        roomAreaM2: Double,
        roomWidthM: Double,
        roomLengthM: Double
    ): Pair<Int, String> {
        var score = 0
        val reasons = mutableListOf<String>()

        // 1. Kesesuaian Kategori Ruangan (Maks 40 Poin)
        if (item.roomCategory == detectedRoom) {
            score += 40
            reasons.add("Kategori ${detectedRoom.displayName} pas")
        } else {
            score += 20
        }

        // 2. Analisis Keselarasan Palet Warna (Color Harmony - Maks 35 Poin)
        val paintLuminance = calculateLuminance(paintHex)
        val furnitureLuminance = calculateLuminance(item.colorHex)

        // Kontras Estetis: Dinding Gelap (Navy, Terracotta, Charcoal) sangat cocok dengan perabotan Terang (White, Light Oak)
        val isPaintDark = paintLuminance < 0.45f
        val isFurnitureLight = furnitureLuminance > 0.65f
        val isFurnitureWoodOrEarth = WOOD_OR_EARTH_WORDS.any { item.color.contains(it, ignoreCase = true) } ||
                item.color.contains("oak", ignoreCase = true) ||
                item.color.contains("bamboo", ignoreCase = true) ||
                item.color.contains("wood", ignoreCase = true) ||
                item.color.contains("brown", ignoreCase = true)

        if (isPaintDark && isFurnitureLight) {
            score += 35
            reasons.add("Kontras cerah estetik dengan cat dinding bold")
        } else if (!isPaintDark && (isFurnitureWoodOrEarth || furnitureLuminance < 0.40f)) {
            score += 34
            reasons.add("Aksen hangat alami serasi dengan dinding netral")
        } else if (abs(paintLuminance - furnitureLuminance) > 0.25f) {
            score += 30
            reasons.add("Gradasi warna seimbang")
        } else {
            score += 24
            reasons.add("Palet warna monokromatik")
        }

        // 3. Proporsi Dimensi Fisik terhadap Ruangan (Maks 25 Poin)
        val itemAreaM2 = (item.widthCm.toDouble() / 100.0) * (item.depthCm.toDouble() / 100.0)
        val itemWidthM = item.widthCm.toDouble() / 100.0
        val itemDepthM = item.depthCm.toDouble() / 100.0

        val maxAllowedDimension = maxOf(roomWidthM, roomLengthM) * 0.75

        if (itemWidthM <= maxAllowedDimension && itemDepthM <= minOf(roomWidthM, roomLengthM) * 0.8) {
            val occupancyRatio = itemAreaM2 / roomAreaM2
            if (occupancyRatio in 0.03..0.25) {
                score += 25
                reasons.add("Ukuran proporsional (${item.measurementsRaw}) menyisakan ruang jalan leluasa")
            } else if (occupancyRatio <= 0.35) {
                score += 20
                reasons.add("Ukuran pas untuk ruangan sedang")
            } else {
                score += 15
                reasons.add("Membutuhkan penataan sudut agar tidak padat")
            }
        } else {
            score += 10
            reasons.add("Dimensi agak besar untuk ruangan ini")
        }

        val finalScore = score.coerceIn(10, 99)
        val fullReason = reasons.joinToString(" • ")

        return Pair(finalScore, fullReason)
    }

    private fun calculateLuminance(hex: String): Float {
        return try {
            val color = AndroidColor.parseColor(hex)
            val r = AndroidColor.red(color) / 255f
            val g = AndroidColor.green(color) / 255f
            val b = AndroidColor.blue(color) / 255f
            (0.299f * r + 0.587f * g + 0.114f * b)
        } catch (_: Exception) {
            0.5f
        }
    }
}
