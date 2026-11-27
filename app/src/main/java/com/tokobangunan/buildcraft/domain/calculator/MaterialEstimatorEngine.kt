package com.tokobangunan.buildcraft.domain.calculator

import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.model.EstimationResult
import kotlin.math.ceil
import kotlin.math.max

/**
 * Engine kalkulasi cerdas kebutuhan material bangunan (Keramik, Cat, dan Semen Nat).
 * Menerapkan rumus teknik sipil & arsitektur transparan untuk toko bangunan.
 */
object MaterialEstimatorEngine {

    /**
     * Hitung kebutuhan keramik lantai / dinding.
     *
     * @param product Produk keramik yang dipilih
     * @param lengthM Panjang ruangan (meter)
     * @param widthM Lebar ruangan (meter)
     * @param heightM Tinggi ruangan (meter) - relevan untuk dinding
     * @param wastePercentage Persentase cadangan pecahan & potongan pinggir (default 10%, diagonal 15%)
     * @param doorWindowAreaM2 Luas pengurangan pintu & jendela (meter persegi)
     */
    fun calculateTile(
        product: Product,
        lengthM: Double,
        widthM: Double,
        heightM: Double = 0.0,
        wastePercentage: Double = 10.0,
        doorWindowAreaM2: Double = 0.0
    ): EstimationResult {
        val netAreaM2: Double = if (product.surfaceType == SurfaceType.LANTAI) {
            lengthM * widthM
        } else {
            // Keramik dinding keliling
            val perimeter = 2 * (lengthM + widthM)
            max(0.0, (perimeter * heightM) - doorWindowAreaM2)
        }

        val tileW = (product.tileDimensionWidthCm ?: 60) / 100.0
        val tileL = (product.tileDimensionLengthCm ?: 60) / 100.0
        val piecesPerBox = product.piecesPerBox ?: 4

        val oneTileAreaM2 = tileW * tileL
        val coveragePerBoxM2 = if (product.coveragePerUnit > 0) product.coveragePerUnit else (piecesPerBox * oneTileAreaM2)

        val grossAreaM2 = netAreaM2 * (1.0 + (wastePercentage / 100.0))
        val boxesRequired = max(1, ceil(grossAreaM2 / coveragePerBoxM2).toInt())
        val totalPieces = boxesRequired * piecesPerBox
        val totalMaterialCost = boxesRequired * product.price

        // Estimasi semen pengisi nat (grout): rata-rata 0.25 - 0.35 kg/m2
        // Kemasan semen nat standar = 1 kg (Rp 18.000 / kg)
        val groutKg = ceil(grossAreaM2 * 0.28).toInt()
        val groutUnits = max(1, groutKg)
        val groutCost = groutUnits * 18000.0

        val totalCost = totalMaterialCost + groutCost

        val note = "Luas bersih: %.2f m² | Cadangan %.0f%% (%.2f m²) | Total luas: %.2f m² | Butuh %d dus (%d keping) + %d kg semen nat"
            .format(netAreaM2, wastePercentage, (grossAreaM2 - netAreaM2), grossAreaM2, boxesRequired, totalPieces, groutUnits)

        return EstimationResult(
            product = product,
            roomLengthM = lengthM,
            roomWidthM = widthM,
            roomHeightM = heightM,
            netAreaM2 = netAreaM2,
            wastePercentage = wastePercentage,
            grossAreaM2 = grossAreaM2,
            unitsRequired = boxesRequired,
            totalPiecesOrLiters = totalPieces.toDouble(),
            unitPrice = product.price,
            totalMaterialCost = totalMaterialCost,
            groutOrPrimerUnits = groutUnits,
            groutOrPrimerCost = groutCost,
            estimatedTotalCost = totalCost,
            coats = 1,
            breakdownNote = note
        )
    }

    /**
     * Hitung kebutuhan cat tembok (interior / eksterior).
     *
     * @param product Produk cat yang dipilih
     * @param lengthM Panjang ruangan (meter)
     * @param widthM Lebar ruangan (meter)
     * @param heightM Tinggi dinding (meter)
     * @param coats Jumlah lapisan cat (standar rekomendasi pabrikan 2 lapis)
     * @param doorWindowAreaM2 Luas bidang kosong pintu & jendela yang tidak dicat
     */
    fun calculatePaint(
        product: Product,
        lengthM: Double,
        widthM: Double,
        heightM: Double,
        coats: Int = 2,
        doorWindowAreaM2: Double = 0.0
    ): EstimationResult {
        val perimeter = 2 * (lengthM + widthM)
        val grossWallArea = perimeter * heightM
        val netWallArea = max(0.0, grossWallArea - doorWindowAreaM2)
        val totalCoatedArea = netWallArea * coats

        // Daya sebar produk per kemasan (m² / kaleng)
        val coveragePerCan = if (product.coveragePerUnit > 0) product.coveragePerUnit else 25.0
        val cansRequired = max(1, ceil(totalCoatedArea / coveragePerCan).toInt())
        val totalMaterialCost = cansRequired * product.price

        // Rekomendasi cat dasar (primer / alkali sealer) 1 lapis: butuh 1 galon per 25 m2
        val primerCans = max(1, ceil(netWallArea / 25.0).toInt())
        val primerCost = primerCans * 95000.0 // Rata-rata cat dasar primer Rp 95.000 / 2.5L

        val totalCost = totalMaterialCost + primerCost

        val note = "Luas dinding bersih: %.2f m² x %d lapis = %.2f m² total lapis | Butuh %d kaleng (%s) + %d kaleng cat dasar alkali primer"
            .format(netWallArea, coats, totalCoatedArea, cansRequired, product.unitLabel, primerCans)

        return EstimationResult(
            product = product,
            roomLengthM = lengthM,
            roomWidthM = widthM,
            roomHeightM = heightM,
            netAreaM2 = netWallArea,
            wastePercentage = 0.0,
            grossAreaM2 = totalCoatedArea,
            unitsRequired = cansRequired,
            totalPiecesOrLiters = cansRequired * (if (product.unitLabel.contains("20L")) 20.0 else 2.5),
            unitPrice = product.price,
            totalMaterialCost = totalMaterialCost,
            groutOrPrimerUnits = primerCans,
            groutOrPrimerCost = primerCost,
            estimatedTotalCost = totalCost,
            coats = coats,
            breakdownNote = note
        )
    }
}
