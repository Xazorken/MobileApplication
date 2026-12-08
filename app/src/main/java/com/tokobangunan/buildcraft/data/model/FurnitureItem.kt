package com.tokobangunan.buildcraft.data.model

/**
 * Perabotan produk nyata beserta aset 3D-nya.
 *
 * Sumber data: Amazon Berkeley Objects (CC BY 4.0) dan IKEA 3D Assembly Dataset (CC BY-NC-SA 4.0),
 * lihat [AssetSources]. Dimensi dalam cm mengikuti data resmi produk: lebar = sumbu X model
 * (kiri–kanan saat dilihat dari depan), kedalaman = sumbu Z, tinggi = sumbu Y.
 */
data class FurnitureItem(
    val id: String,                          // contoh: "ABO-B07B4M4HDS"
    val sku: String,                         // ASIN Amazon atau nomor artikel IKEA
    val name: String,                        // nama produk tanpa merek, mis. "Andover Modern Sofa"
    val brand: String,                       // mis. "Stone & Beam", "IKEA"
    val category: FurnitureCategory,
    val roomCategory: RoomType,              // ruangan yang disarankan
    val price: Double?,                      // Rupiah; null = harga PERLU DIVERIFIKASI
    val priceCheckedAt: Long? = null,        // epoch millis saat harga terakhir dicek; null = belum
    val widthCm: Int,
    val depthCm: Int,
    val heightCm: Int,
    val measurementsRaw: String,             // teks ukuran resmi apa adanya + konversi cm
    val color: String,
    val colorHex: String,                    // rata-rata warna tekstur model 3D (untuk skor keserasian)
    val material: String,
    val description: String,
    val productUrl: String? = null,          // halaman produk resmi
    val purchaseLinks: List<PurchaseLink> = emptyList(),
    val modelAsset: String? = null,          // path .glb di assets/, mis. "models/sofa_andover.glb"
    val thumbnailAsset: String? = null,      // path foto di assets/, mis. "thumbnails/sofa_andover.jpg"
    val assetSource: String? = null,         // kunci di AssetSources
    val assetLicense: String? = null,        // mis. "CC BY 4.0"
    val attributionText: String? = null,
    val isRecommended: Boolean = false,
    val matchScore: Int = 0,                 // kesesuaian dengan ruangan & warna AR (0–100%)
    val matchReason: String = ""
) {
    /** Harga baru boleh ditampilkan/dibeli bila sudah dicek di sumber resmi. */
    val hasVerifiedPrice: Boolean get() = price != null && priceCheckedAt != null

    /** Label dimensi resmi, mis. "198 × 97 × 89 cm". */
    val dimensionLabel: String get() = "$widthCm × $depthCm × $heightCm cm"
}
