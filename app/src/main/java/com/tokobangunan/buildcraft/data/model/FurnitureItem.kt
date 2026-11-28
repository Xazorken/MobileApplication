package com.tokobangunan.buildcraft.data.model

/**
 * Model perabotan yang diadopsi dari IKEA Products Sample Dataset (votiakov/ikea-products-sample).
 * Menyimpan metadata produk, dimensi fisik (cm), warna, skor keserasian AR, dan kategori ruangan.
 */
data class FurnitureItem(
    val id: String,                         // contoh: "IKEA-101"
    val articleNumber: String,              // contoh: "802.758.87"
    val name: String,                       // contoh: "KALLAX", "STRANDMON", "MALM", "LACK"
    val type: String,                       // contoh: "Shelving unit", "Wing chair", "Coffee table"
    val roomCategory: RoomType,             // Ruangan yang sesuai
    val price: Double,                      // Harga dalam Rupiah (konversi dari dataset)
    val widthCm: Int,                       // Lebar dalam cm
    val depthCm: Int,                       // Kedalaman / panjang dalam cm
    val heightCm: Int,                      // Tinggi dalam cm
    val measurementsRaw: String,            // Teks ukuran asli di dataset, misal: "77x39x147 cm"
    val color: String,                      // Nama warna, misal: "White", "Dark grey", "Oak veneer"
    val colorHex: String,                   // Kode HEX untuk simulasi visual AR
    val material: String,                   // Material produk
    val rating: Double = 4.5,               // Rating pelanggan (1.0 - 5.0)
    val reviewCount: Int = 120,             // Jumlah ulasan
    val description: String,
    val isRecommended: Boolean = false,
    val matchScore: Int = 0,                // Persentase kesesuaian dengan ruangan & warna AR (0 - 100%)
    val matchReason: String = ""            // Penjelasan kenapa perabotan ini direkomendasikan
)
