package com.tokobangunan.buildcraft.data.model

/**
 * Tipe ruangan untuk filter kesesuaian produk dan manajemen proyek renovasi.
 */
enum class RoomType(val displayName: String) {
    SEMUA("Semua Ruangan"),
    RUANG_TAMU("Ruang Tamu / Keluarga"),
    KAMAR_TIDUR("Kamar Tidur"),
    KAMAR_MANDI("Kamar Mandi & Toilet"),
    DAPUR("Dapur & Ruang Makan"),
    TERAS("Teras & Garasi"),
    FASAD_LUAR("Fasad Dinding Luar");

    companion object {
        fun fromString(value: String): RoomType = entries.find { it.name.equals(value, ignoreCase = true) } ?: SEMUA
    }
}
