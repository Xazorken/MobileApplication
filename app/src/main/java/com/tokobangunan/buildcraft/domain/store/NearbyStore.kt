package com.tokobangunan.buildcraft.domain.store

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Titik lokasi (derajat WGS84) + akurasi (meter) bila dari GPS. */
data class GeoPoint(val latitude: Double, val longitude: Double, val accuracyM: Float? = null)

/** Jenis barang yang dijual toko (dipakai untuk filter & pencocokan dengan desain). */
enum class StoreStock { CAT, KERAMIK, PERABOTAN }

/**
 * Kelompok pencarian Places (New) per aset (lihat Prompt Fase 6):
 * cat & keramik → toko bahan bangunan; perabotan → toko furnitur/perlengkapan rumah.
 */
enum class StoreKind(val includedTypes: List<String>, val stock: Set<StoreStock>) {
    BAHAN(listOf("home_improvement_store", "hardware_store"), setOf(StoreStock.CAT, StoreStock.KERAMIK)),
    FURNITUR(listOf("furniture_store", "home_goods_store"), setOf(StoreStock.PERABOTAN)),
}

/**
 * Toko nyata dari Google Places (New). Field yang tidak dikirim Places bernilai null dan tidak
 * pernah diisi tebakan.
 */
data class NearbyStore(
    val id: String,
    val name: String,
    val address: String?,
    val location: GeoPoint,
    val distanceM: Double,
    val rating: Double?,
    val ratingCount: Int?,
    val phone: String?,
    val websiteUrl: String?,
    val mapsUrl: String?,
    val openingPeriods: List<OpenPeriod>?,
    val utcOffsetMinutes: Int?,
    val stock: Set<StoreStock>,
    val chain: StoreChain?,
)

object GeoMath {
    private const val EARTH_RADIUS_M = 6_371_008.8

    /** Jarak lingkaran besar (haversine), meter. */
    fun distanceMeters(a: GeoPoint, b: GeoPoint): Double {
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val dLat = lat2 - lat1
        val dLng = Math.toRadians(b.longitude - a.longitude)
        val h = sin(dLat / 2) * sin(dLat / 2) + cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * EARTH_RADIUS_M * asin(sqrt(h.coerceIn(0.0, 1.0)))
    }

    /** Selisih (timur, utara) dalam meter dari [from] ke [to]; cukup akurat untuk radius puluhan km. */
    fun offsetMeters(from: GeoPoint, to: GeoPoint): Pair<Double, Double> {
        val lat0 = Math.toRadians(from.latitude)
        val east = Math.toRadians(to.longitude - from.longitude) * EARTH_RADIUS_M * cos(lat0)
        val north = Math.toRadians(to.latitude - from.latitude) * EARTH_RADIUS_M
        return east to north
    }
}
