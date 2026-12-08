package com.tokobangunan.buildcraft.domain.model

import com.tokobangunan.buildcraft.data.model.Product

/**
 * Hasil kalkulasi Smart Material Estimator secara komprehensif dan transparan.
 */
data class EstimationResult(
    val product: Product,
    val roomLengthM: Double,
    val roomWidthM: Double,
    val roomHeightM: Double,
    val netAreaM2: Double,                  // Luas bersih area yang dihitung
    val wastePercentage: Double,            // Persentase cadangan (default 10%)
    val grossAreaM2: Double,                // Luas total setelah ditambah cadangan
    val unitsRequired: Int,                 // Jumlah dus (keramik) atau jumlah kaleng/pail (cat)
    val totalPiecesOrLiters: Double,        // Total keping keramik atau total liter cat
    val unitPrice: Double,
    val totalMaterialCost: Double,          // Biaya produk utama
    val groutOrPrimerUnits: Int = 0,        // Tambahan semen nat (sak) atau cat dasar primer (kaleng)
    val groutOrPrimerCost: Double = 0.0,    // Biaya tambahan nat / primer
    val estimatedTotalCost: Double,         // Total estimasi transparan
    val coats: Int = 2,                     // Jumlah lapisan cat (khusus cat)
    val breakdownNote: String,
    // Fase 4–5: data yang belum ada di sumber resmi tidak ditebak.
    /** false = isi kemasan (ukuran kaleng / isi per dus) PERLU DIVERIFIKASI; [unitsRequired] = 0. */
    val unitsKnown: Boolean = true,
    /** false = harga belum dicek; semua angka Rupiah di hasil ini tidak boleh ditampilkan. */
    val priceVerified: Boolean = true,
    /** Kebutuhan cat dalam liter dari daya sebar resmi (null = daya sebar tidak diketahui). */
    val litersRequired: Double? = null,
    /** Kebutuhan keping keramik dari ukuran resmi (null = ukuran tidak diketahui). */
    val piecesRequired: Int? = null,
    /** Asal luas, mis. "Bidang AR" (null = dari panjang × lebar × tinggi yang diisi). */
    val areaSource: String? = null
)
