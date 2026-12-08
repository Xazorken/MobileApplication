package com.tokobangunan.buildcraft.domain.model

import com.tokobangunan.buildcraft.data.model.FurnitureItem

/**
 * Satu perabot yang ditaruh di ruangan AR. Anchor ARCore-nya disimpan di lapisan AR (hanya valid
 * selama sesi kamera), sedangkan daftar ini bertahan di ViewModel untuk ringkasan Desain Ruangan.
 *
 * @param instanceId id unik per penempatan; dua salinan produk yang sama punya id berbeda.
 * @param rotationDeg putaran tambahan pengguna pada sumbu tegak (derajat, 0–360). Skala tidak ada:
 *   perabot selalu 1:1 dengan ukuran resmi.
 * @param duplicateOf diisi saat dibuat lewat "Duplikat": lapisan AR menaruhnya di samping perabot ini.
 * @param warning peringatan posisi terbaru (menembus dinding / di luar lantai), null bila aman.
 */
data class PlacedFurniture(
    val instanceId: Long,
    val item: FurnitureItem,
    val rotationDeg: Float = 0f,
    val duplicateOf: Long? = null,
    val warning: PlacementWarning? = null,
)

/** Peringatan ringan posisi perabot; tidak memblokir penempatan. */
enum class PlacementWarning(val message: String) {
    INTO_WALL("Perabot menembus dinding — geser sedikit menjauh"),
    OUTSIDE_FLOOR("Sebagian perabot di luar lantai yang terdeteksi"),
    FLOOR_ESTIMATED("Lantai belum terdeteksi — posisi masih perkiraan"),
    OUTSIDE_WALL("Sebagian hiasan di luar dinding yang terdeteksi"),
}

/** Total harga perabot yang ditaruh. Harga yang belum diverifikasi tidak ikut dijumlahkan. */
data class PlacedFurnitureTotals(
    val itemCount: Int,
    val verifiedTotal: Double,
    val verifiedCount: Int,
    val unverifiedCount: Int,
) {
    companion object {
        fun of(placed: List<PlacedFurniture>): PlacedFurnitureTotals {
            val verified = placed.filter { it.item.hasVerifiedPrice }
            return PlacedFurnitureTotals(
                itemCount = placed.size,
                verifiedTotal = verified.sumOf { it.item.price ?: 0.0 },
                verifiedCount = verified.size,
                unverifiedCount = placed.size - verified.size,
            )
        }
    }
}
