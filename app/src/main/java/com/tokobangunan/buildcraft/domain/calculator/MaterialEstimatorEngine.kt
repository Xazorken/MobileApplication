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

        // Isi dus belum diketahui (produk nyata, PERLU DIVERIFIKASI) → jangan pakai angka cadangan tebakan.
        if (product.coveragePerUnit <= 0 && product.piecesPerBox == null) {
            return calculateTileForArea(product, netAreaM2, wastePercentage, lengthM, widthM, heightM)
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
            breakdownNote = note,
            priceVerified = product.hasVerifiedPrice,
            piecesRequired = totalPieces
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

        // Ukuran kaleng belum diketahui (produk nyata, PERLU DIVERIFIKASI) → hitung liter dari daya sebar.
        if (product.coveragePerUnit <= 0) {
            return calculatePaintForArea(product, netWallArea, coats, lengthM, widthM, heightM)
        }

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
            breakdownNote = note,
            priceVerified = product.hasVerifiedPrice
        )
    }

    /**
     * Kebutuhan cat untuk luas dinding yang sudah diketahui (mis. bidang ARCore yang dicat).
     * Liter = luas × lapis ÷ daya sebar resmi (m²/l per lapis). Jumlah kaleng hanya dihitung bila
     * ukuran kaleng diketahui; biaya hanya bila harga sudah diverifikasi. Tanpa angka cadangan tebakan.
     */
    fun calculatePaintForArea(
        product: Product,
        wallAreaM2: Double,
        coats: Int = 2,
        lengthM: Double = 0.0,
        widthM: Double = 0.0,
        heightM: Double = 0.0,
        areaSource: String? = null
    ): EstimationResult {
        val area = max(0.0, wallAreaM2)
        val coated = area * coats
        val spread = product.spreadRateM2PerL?.takeIf { it > 0 }
            ?: product.packSizeL?.takeIf { it > 0 && product.coveragePerUnit > 0 }?.let { product.coveragePerUnit / it }
        val liters = spread?.let { roundUp1(coated / it) }
        val pack = product.packSizeL?.takeIf { it > 0 }
        val cans = if (liters != null && pack != null) max(1, ceil(liters / pack - 1e-9).toInt()) else null
        val verified = product.hasVerifiedPrice
        val cost = if (cans != null && verified) cans * product.price else 0.0

        val note = buildString {
            append("Luas dinding %.2f m² × %d lapis = %.2f m²".format(area, coats, coated))
            if (spread != null) append(" | Daya sebar %.1f m²/l per lapis → %.1f liter".format(spread, liters))
            else append(" | Daya sebar PERLU DIVERIFIKASI")
            append(if (cans != null) " | %d kaleng × %.1f l".format(cans, pack) else " | Ukuran kaleng PERLU DIVERIFIKASI")
            append(" | Cat dasar (primer) dihitung terpisah sesuai TDS produk")
        }
        return EstimationResult(
            product = product,
            roomLengthM = lengthM,
            roomWidthM = widthM,
            roomHeightM = heightM,
            netAreaM2 = area,
            wastePercentage = 0.0,
            grossAreaM2 = coated,
            unitsRequired = cans ?: 0,
            totalPiecesOrLiters = liters ?: 0.0,
            unitPrice = product.price,
            totalMaterialCost = cost,
            estimatedTotalCost = cost,
            coats = coats,
            breakdownNote = note,
            unitsKnown = cans != null,
            priceVerified = verified,
            litersRequired = liters,
            areaSource = areaSource
        )
    }

    /**
     * Kebutuhan keramik untuk luas lantai yang sudah diketahui (mis. bidang lantai ARCore).
     * Keping = luas + cadangan potong ÷ luas satu keping (ukuran resmi). Dus hanya bila isi per dus
     * (m² atau keping) diketahui; biaya hanya bila harga sudah diverifikasi.
     */
    fun calculateTileForArea(
        product: Product,
        floorAreaM2: Double,
        wastePercentage: Double = 10.0,
        lengthM: Double = 0.0,
        widthM: Double = 0.0,
        heightM: Double = 0.0,
        areaSource: String? = null
    ): EstimationResult {
        val area = max(0.0, floorAreaM2)
        val gross = area * (1.0 + wastePercentage / 100.0)
        val w = product.tileDimensionWidthCm
        val l = product.tileDimensionLengthCm
        val oneTile = if (w != null && l != null && w > 0 && l > 0) (w / 100.0) * (l / 100.0) else null
        val perBox = when {
            product.coveragePerUnit > 0 -> product.coveragePerUnit
            product.piecesPerBox != null && oneTile != null -> product.piecesPerBox * oneTile
            else -> null
        }
        val boxes = perBox?.let { if (area > 0) max(1, ceil(gross / it - 1e-9).toInt()) else 0 }
        val pieces = when {
            boxes != null && product.piecesPerBox != null -> boxes * product.piecesPerBox
            oneTile != null -> ceil(gross / oneTile - 1e-9).toInt()
            else -> null
        }
        val verified = product.hasVerifiedPrice
        val cost = if (boxes != null && verified) boxes * product.price else 0.0

        val note = buildString {
            append("Luas %.2f m² + cadangan %.0f%% = %.2f m²".format(area, wastePercentage, gross))
            if (pieces != null && oneTile != null) append(" | ±%d keping %d×%d cm".format(pieces, w, l))
            append(if (boxes != null) " | %d dus".format(boxes) else " | Isi per dus PERLU DIVERIFIKASI")
        }
        return EstimationResult(
            product = product,
            roomLengthM = lengthM,
            roomWidthM = widthM,
            roomHeightM = heightM,
            netAreaM2 = area,
            wastePercentage = wastePercentage,
            grossAreaM2 = gross,
            unitsRequired = boxes ?: 0,
            totalPiecesOrLiters = (pieces ?: 0).toDouble(),
            unitPrice = product.price,
            totalMaterialCost = cost,
            estimatedTotalCost = cost,
            coats = 1,
            breakdownNote = note,
            unitsKnown = boxes != null,
            priceVerified = verified,
            piecesRequired = pieces,
            areaSource = areaSource
        )
    }

    /** Bulatkan ke atas ke 0,1 (liter cat tidak dibulatkan ke bawah). */
    private fun roundUp1(value: Double): Double = ceil(value * 10.0 - 1e-9) / 10.0
}
