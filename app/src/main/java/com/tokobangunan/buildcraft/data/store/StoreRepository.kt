package com.tokobangunan.buildcraft.data.store

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.model.CircularBounds
import com.google.android.libraries.places.api.model.DayOfWeek
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.libraries.places.api.net.PlacesStatusCodes
import com.google.android.libraries.places.api.net.SearchNearbyRequest
import com.tokobangunan.buildcraft.domain.store.GeoMath
import com.tokobangunan.buildcraft.domain.store.GeoPoint
import com.tokobangunan.buildcraft.domain.store.NearbyStore
import com.tokobangunan.buildcraft.domain.store.OpenPeriod
import com.tokobangunan.buildcraft.domain.store.StoreChain
import com.tokobangunan.buildcraft.domain.store.StoreKind
import com.tokobangunan.buildcraft.domain.store.StoreStock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToLong

/** Pencarian toko gagal; [message] siap tampil (Bahasa Indonesia). */
class StoreSearchException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Toko nyata di sekitar pengguna (Google Places API New, searchNearby). */
interface StoreRepository {
    /** API key Places sudah diisi di secrets.properties. */
    val isConfigured: Boolean

    /** Hasil pencarian terakhir (semua jenis), terurut jarak — untuk link beli & "Tersedia di toko". */
    val recentStores: StateFlow<List<NearbyStore>>

    /** @throws StoreSearchException */
    suspend fun searchNearby(center: GeoPoint, kind: StoreKind): List<NearbyStore>
}

/**
 * [StoreRepository] lewat Places SDK for Android (New). Tiap panggilan searchNearby berbayar, jadi
 * hasil disimpan ±15 menit per jenis toko & petak lokasi ±300 m; pindah sedikit tidak memicu
 * pencarian ulang.
 *
 * @param client null bila API key belum diatur (Places tidak diinisialisasi).
 */
class PlacesStoreRepository(private val client: PlacesClient?) : StoreRepository {

    override val isConfigured: Boolean get() = client != null

    private val recent = MutableStateFlow<List<NearbyStore>>(emptyList())
    override val recentStores: StateFlow<List<NearbyStore>> = recent.asStateFlow()

    private data class CacheKey(val kind: StoreKind, val latCell: Long, val lngCell: Long)
    private class CacheEntry(val center: GeoPoint, val stores: List<NearbyStore>, val atMs: Long)

    private val cache = HashMap<CacheKey, CacheEntry>()
    private val mutex = Mutex()

    override suspend fun searchNearby(center: GeoPoint, kind: StoreKind): List<NearbyStore> {
        val placesClient = client ?: throw StoreSearchException(
            "Kunci API Google Places belum diatur, jadi toko terdekat belum bisa dicari."
        )
        val key = CacheKey(kind, (center.latitude / CELL_DEG).roundToLong(), (center.longitude / CELL_DEG).roundToLong())
        mutex.withLock {
            val hit = cache[key]?.takeIf { System.currentTimeMillis() - it.atMs < CACHE_TTL_MS }
            if (hit != null) return withDistances(hit.stores, center).also(::remember)
        }
        val request = SearchNearbyRequest.builder(
            CircularBounds.newInstance(LatLng(center.latitude, center.longitude), SEARCH_RADIUS_M),
            PLACE_FIELDS,
        )
            .setIncludedTypes(kind.includedTypes)
            .setMaxResultCount(MAX_RESULTS)
            .setRankPreference(SearchNearbyRequest.RankPreference.DISTANCE)
            .setRegionCode("ID")
            .build()
        val places = try {
            placesClient.searchNearby(request).await().places
        } catch (e: ApiException) {
            throw StoreSearchException(messageFor(e), e)
        } catch (e: Exception) {
            throw StoreSearchException("Toko terdekat gagal dimuat. Periksa koneksi internet lalu coba lagi.", e)
        }
        val stores = places.mapNotNull { it.toNearbyStore(center, kind) }
        mutex.withLock { cache[key] = CacheEntry(center, stores, System.currentTimeMillis()) }
        remember(stores)
        return stores
    }

    /** Gabungkan ke [recentStores] (toko sama dari dua jenis pencarian digabung stoknya). */
    private fun remember(stores: List<NearbyStore>) {
        val merged = LinkedHashMap<String, NearbyStore>()
        (recent.value + stores).forEach { s ->
            val prev = merged[s.id]
            merged[s.id] = if (prev == null) s else s.copy(stock = prev.stock + s.stock)
        }
        recent.value = merged.values.sortedBy { it.distanceM }
    }

    private fun withDistances(stores: List<NearbyStore>, center: GeoPoint) =
        stores.map { it.copy(distanceM = GeoMath.distanceMeters(center, it.location)) }.sortedBy { it.distanceM }

    private fun messageFor(e: ApiException): String = when (e.statusCode) {
        CommonStatusCodes.NETWORK_ERROR, CommonStatusCodes.TIMEOUT ->
            "Tidak ada koneksi internet. Coba lagi setelah tersambung."
        PlacesStatusCodes.REQUEST_DENIED, CommonStatusCodes.API_NOT_CONNECTED, CommonStatusCodes.DEVELOPER_ERROR ->
            "Kunci API Places ditolak. Pastikan Places API (New) aktif, penagihan aktif, dan kunci dibatasi untuk aplikasi ini."
        PlacesStatusCodes.OVER_QUERY_LIMIT -> "Kuota pencarian toko habis untuk saat ini. Coba lagi nanti."
        else -> "Toko terdekat gagal dimuat (kode ${e.statusCode}). Coba lagi nanti."
    }

    private fun Place.toNearbyStore(center: GeoPoint, kind: StoreKind): NearbyStore? {
        val id = id ?: return null
        val name = displayName ?: return null
        val latLng = location ?: return null
        if (businessStatus == Place.BusinessStatus.CLOSED_PERMANENTLY) return null
        val point = GeoPoint(latLng.latitude, latLng.longitude)
        val chain = StoreChain.detect(name)
        val types = placeTypes.orEmpty()
        val stock = buildSet {
            if (types.any { it in StoreKind.BAHAN.includedTypes }) addAll(StoreKind.BAHAN.stock)
            if (types.any { it in StoreKind.FURNITUR.includedTypes }) addAll(StoreKind.FURNITUR.stock)
            chain?.let { addAll(it.stock) }
            if (isEmpty()) addAll(kind.stock)
        }
        return NearbyStore(
            id = id,
            name = name,
            address = shortFormattedAddress,
            location = point,
            distanceM = GeoMath.distanceMeters(center, point),
            rating = rating,
            ratingCount = userRatingCount,
            phone = nationalPhoneNumber ?: internationalPhoneNumber,
            websiteUrl = websiteUri?.toString(),
            mapsUrl = googleMapsUri?.toString(),
            openingPeriods = openingHours?.periods?.mapNotNull { p ->
                val open = p.open ?: return@mapNotNull null
                val openTime = open.time ?: return@mapNotNull null
                OpenPeriod(
                    openDay = open.day.index(),
                    openMinute = openTime.hours * 60 + openTime.minutes,
                    closeDay = p.close?.day?.index(),
                    closeMinute = p.close?.time?.let { it.hours * 60 + it.minutes },
                )
            },
            utcOffsetMinutes = utcOffsetMinutes,
            stock = stock,
            chain = chain,
        )
    }

    private fun DayOfWeek.index(): Int = when (this) {
        DayOfWeek.SUNDAY -> 0
        DayOfWeek.MONDAY -> 1
        DayOfWeek.TUESDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.THURSDAY -> 4
        DayOfWeek.FRIDAY -> 5
        DayOfWeek.SATURDAY -> 6
    }

    companion object {
        /** Radius pencarian; IKEA & toko besar sering di luar 5 km. */
        const val SEARCH_RADIUS_M = 10_000.0
        private const val MAX_RESULTS = 20
        private const val CACHE_TTL_MS = 15 * 60_000L
        /** ±300 m per petak cache. */
        private const val CELL_DEG = 0.003

        /** Field yang diminta (field mask). Rating, jam buka, telepon & situs termasuk SKU Enterprise. */
        private val PLACE_FIELDS = listOf(
            Place.Field.ID,
            Place.Field.DISPLAY_NAME,
            Place.Field.SHORT_FORMATTED_ADDRESS,
            Place.Field.LOCATION,
            Place.Field.TYPES,
            Place.Field.BUSINESS_STATUS,
            Place.Field.RATING,
            Place.Field.USER_RATING_COUNT,
            Place.Field.OPENING_HOURS,
            Place.Field.UTC_OFFSET,
            Place.Field.NATIONAL_PHONE_NUMBER,
            Place.Field.INTERNATIONAL_PHONE_NUMBER,
            Place.Field.WEBSITE_URI,
            Place.Field.GOOGLE_MAPS_URI,
        )
    }
}
