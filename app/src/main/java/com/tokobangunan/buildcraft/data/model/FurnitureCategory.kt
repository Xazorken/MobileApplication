package com.tokobangunan.buildcraft.data.model

/**
 * Kategori perabotan untuk pemilih AR dan penempatan 3D.
 * [mountsOnWall] = ditempel di plane VERTICAL (dinding), bukan berdiri di lantai.
 */
enum class FurnitureCategory(val displayName: String, val mountsOnWall: Boolean = false) {
    SOFA("Sofa"),
    CHAIR("Kursi"),
    TABLE_DINING("Meja Makan"),
    TABLE_COFFEE("Meja Kopi & Samping"),
    TABLE_WORK("Meja Kerja"),
    CABINET_SHELF("Lemari & Rak"),
    BED("Tempat Tidur"),
    FLOOR_LAMP("Lampu Lantai"),
    WALL_DECOR("Hiasan Dinding", mountsOnWall = true);

    companion object {
        /** Nilai tak dikenal (mis. data lama) jatuh ke [SOFA] agar aplikasi tidak crash. */
        fun fromString(value: String?): FurnitureCategory =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: SOFA
    }
}
