package com.tokobangunan.buildcraft.data.model

/**
 * Tipe ruangan untuk filter kesesuaian produk, deteksi ruangan AR, dan rekomendasi perabotan.
 */
enum class RoomType(val displayName: String) {
    SEMUA("Semua Ruangan"),
    RUANG_TAMU("Ruang Tamu / Keluarga"),
    KAMAR_TIDUR("Kamar Tidur"),
    DAPUR("Dapur & Ruang Makan"),
    RUANG_KERJA("Ruang Kerja / Kantor"),
    KAMAR_MANDI("Kamar Mandi & Toilet"),
    TERAS("Teras & Outdoor"),
    FASAD_LUAR("Fasad Dinding Luar");

    companion object {
        fun fromString(value: String): RoomType = entries.find { it.name.equals(value, ignoreCase = true) } ?: SEMUA
    }
}
