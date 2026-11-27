package com.tokobangunan.buildcraft.data.model

/**
 * Kategori material bangunan dalam toko.
 */
enum class Category(val displayName: String) {
    KERAMIK_LANTAI("Keramik Lantai"),
    KERAMIK_DINDING("Keramik Dinding"),
    CAT_INTERIOR("Cat Dinding Interior"),
    CAT_EKSTERIOR("Cat Dinding Eksterior"),
    SEMEN_GROUT("Semen & Perekat Nat");

    companion object {
        fun fromString(value: String): Category = entries.find { it.name.equals(value, ignoreCase = true) } ?: KERAMIK_LANTAI
    }
}
