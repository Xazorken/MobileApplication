package com.tokobangunan.buildcraft.presentation.stores

/** Jenis barang yang dijual toko (dipakai untuk filter & pencocokan dengan desain). */
enum class StoreStock { CAT, KERAMIK, PERABOTAN }

/**
 * Toko mitra. DATA DUMMY — aplikasi belum punya sumber data toko/lokasi
 * (lihat Figma "06 · Toko Terdekat"). Ganti dengan repository + lokasi GPS nanti.
 *
 * [mapX]/[mapY] = posisi pin ternormalisasi (0..1) pada peta ilustrasi.
 */
data class Store(
    val id: String,
    val name: String,
    val shortName: String,
    val distanceKm: Double,
    val openUntil: String,
    val rating: Double,
    val phone: String,
    val onlineUrl: String,
    val stock: Set<StoreStock>,
    val mapX: Float,
    val mapY: Float,
)

object StoreData {
    const val currentAddress = "Jl. KH. Noer Ali, Bekasi"
    const val radiusKm = 5

    val stores: List<Store> = listOf(
        Store(
            id = "depo-kalimalang", name = "Depo Bangunan Kalimalang", shortName = "Depo",
            distanceKm = 1.2, openUntil = "21.00", rating = 4.6, phone = "+622188888001",
            onlineUrl = "https://www.depobangunan.co.id",
            stock = setOf(StoreStock.CAT, StoreStock.KERAMIK),
            mapX = 0.74f, mapY = 0.68f
        ),
        Store(
            id = "mitra10-bekasi", name = "Mitra10 Bekasi", shortName = "Mitra10",
            distanceKm = 2.4, openUntil = "22.00", rating = 4.5, phone = "+622188888002",
            onlineUrl = "https://www.mitra10.com",
            stock = setOf(StoreStock.CAT, StoreStock.KERAMIK, StoreStock.PERABOTAN),
            mapX = 0.31f, mapY = 0.28f
        ),
        Store(
            id = "informa-bekasi", name = "Informa Bekasi", shortName = "Informa",
            distanceKm = 3.1, openUntil = "22.00", rating = 4.7, phone = "+622188888003",
            onlineUrl = "https://www.informa.co.id",
            stock = setOf(StoreStock.PERABOTAN),
            mapX = 0.84f, mapY = 0.28f
        ),
        Store(
            id = "ikea-garden-city", name = "IKEA Garden City", shortName = "IKEA",
            distanceKm = 7.8, openUntil = "22.00", rating = 4.8, phone = "+622188888004",
            onlineUrl = "https://www.ikea.co.id",
            stock = setOf(StoreStock.PERABOTAN),
            mapX = 0.12f, mapY = 0.84f
        ),
    )

    fun storesSelling(kind: StoreStock): List<Store> =
        stores.filter { kind in it.stock }.sortedBy { it.distanceKm }
}
