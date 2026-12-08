package com.tokobangunan.buildcraft.data.model

/**
 * Model produk utama untuk katalog toko bangunan.
 * Mencakup data spesifikasi teknis untuk simulasi AR dan Smart Material Estimator.
 */
data class Product(
    val id: String,
    val name: String,
    val brand: String,
    val category: Category,
    val surfaceType: SurfaceType,
    val price: Double,
    val unitLabel: String,                  // "Dus", "Pail 20L", "Galon 2.5L", "Sak 25kg"
    val coveragePerUnit: Double,            // m² per dus (keramik) atau m² per kaleng (cat)
    val tileDimensionWidthCm: Int? = null,  // contoh: 60 cm
    val tileDimensionLengthCm: Int? = null, // contoh: 60 cm
    val piecesPerBox: Int? = null,          // contoh: 4 keping per dus
    val colorHex: String,                   // Warna representasi hex misal: "#F5F5DC", "#2B4C7E"
    val texturePattern: String,             // "Marble", "Granit Speckles", "Matte", "Glossy", "Wood Grain"
    val stock: Int,
    val barcode: String,                    // Barcode EAN-13 / Code-128 untuk ML Kit scan
    val description: String,
    val finishType: String,                 // "Matte", "Glossy", "Satin", "Textured"
    val suitableRooms: List<RoomType> = listOf(RoomType.SEMUA),
    // Aset & sumber produk nyata (diisi Fase 4–5; null = belum ada / PERLU DIVERIFIKASI)
    val textureAsset: String? = null,       // path tekstur di assets/textures/
    val sku: String? = null,                // kode produk resmi merek
    val productUrl: String? = null,         // halaman produk resmi
    val assetSource: String? = null,        // sumber tekstur/foto
    val assetLicense: String? = null,
    val purchaseLinks: List<PurchaseLink> = emptyList(),
    // Skema v4 (Fase 4–5): data resmi produsen. null = belum ada di sumber resmi → PERLU DIVERIFIKASI.
    /** Waktu (epoch ms) harga dicek ke toko/produsen. null = harga belum diverifikasi; [price] diabaikan. */
    val priceCheckedAt: Long? = null,
    /** Daya sebar cat per lapis (m²/liter) dari halaman produk / TDS resmi. */
    val spreadRateM2PerL: Double? = null,
    /** Isi kemasan cat (liter) yang dijual. */
    val packSizeL: Double? = null,
    /** Kode warna resmi pada kartu warna merek (cat), mis. "1001" untuk Jotun Egg White. */
    val colorCode: String? = null
) {
    /** Harga boleh ditampilkan & dijumlahkan hanya bila sudah dicek dan bernilai. */
    val hasVerifiedPrice: Boolean get() = priceCheckedAt != null && price > 0.0
}
