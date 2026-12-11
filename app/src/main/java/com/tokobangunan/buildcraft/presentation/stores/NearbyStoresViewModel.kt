package com.tokobangunan.buildcraft.presentation.stores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokobangunan.buildcraft.data.location.LocationRepository
import com.tokobangunan.buildcraft.data.store.StoreRepository
import com.tokobangunan.buildcraft.data.store.StoreSearchException
import com.tokobangunan.buildcraft.domain.store.GeoMath
import com.tokobangunan.buildcraft.domain.store.GeoPoint
import com.tokobangunan.buildcraft.domain.store.NearbyStore
import com.tokobangunan.buildcraft.domain.store.StoreKind
import com.tokobangunan.buildcraft.domain.store.StoreStock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch

/** Filter chip Figma: Semua | Bahan Bangunan | Furnitur → jenis pencarian Places. */
enum class StoreFilter(val label: String, val kinds: List<StoreKind>) {
    SEMUA("Semua", listOf(StoreKind.BAHAN, StoreKind.FURNITUR)),
    BAHAN("Bahan Bangunan", listOf(StoreKind.BAHAN)),
    FURNITUR("Furnitur", listOf(StoreKind.FURNITUR));

    fun matches(store: NearbyStore): Boolean = when (this) {
        SEMUA -> true
        BAHAN -> StoreStock.CAT in store.stock || StoreStock.KERAMIK in store.stock
        FURNITUR -> StoreStock.PERABOTAN in store.stock
    }
}

/** Status lokasi untuk layar Toko Terdekat. */
sealed interface LocationState {
    data object NoPermission : LocationState
    data object Searching : LocationState
    /** Belum ada lokasi setelah beberapa detik (GPS/Lokasi mati, di dalam gedung, dsb.). */
    data object Unavailable : LocationState
    data class Fixed(val point: GeoPoint) : LocationState
}

sealed interface StoreListState {
    data object Idle : StoreListState
    data object Loading : StoreListState
    data class Loaded(val stores: List<NearbyStore>) : StoreListState
    data class Failed(val message: String) : StoreListState
}

data class NearbyStoresUiState(
    val filter: StoreFilter = StoreFilter.SEMUA,
    val sortByRating: Boolean = false,
    val location: LocationState = LocationState.Searching,
    val address: String? = null,
    val placesConfigured: Boolean = false,
    val stores: StoreListState = StoreListState.Idle,
) {
    /** Toko yang ditampilkan: sesuai filter, urut jarak atau rating. */
    val visibleStores: List<NearbyStore>
        get() = (stores as? StoreListState.Loaded)?.stores.orEmpty()
            .filter(filter::matches)
            .let { list -> if (sortByRating) list.sortedByDescending { it.rating ?: 0.0 } else list.sortedBy { it.distanceM } }
}

/**
 * Toko Terdekat (Fase 6): lokasi real-time → Places searchNearby per jenis toko. Lokasi hanya
 * diminta selama layar di-collect (stateIn WhileSubscribed), jadi berhenti saat layar tidak aktif.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NearbyStoresViewModel(
    private val locationRepository: LocationRepository,
    private val storeRepository: StoreRepository,
) : ViewModel() {

    private val permissionGranted = MutableStateFlow(locationRepository.hasPermission())
    private val filter = MutableStateFlow(StoreFilter.SEMUA)
    private val sortByRating = MutableStateFlow(false)
    private val retryCount = MutableStateFlow(0)

    /** Hasil Places terakhir (semua jenis) untuk link beli & kartu produk di layar lain. */
    val recentStores: StateFlow<List<NearbyStore>> = storeRepository.recentStores

    /**
     * Satu langganan FusedLocation untuk semua turunan (status, alamat, pencarian toko). Berhenti
     * segera setelah [uiState] tidak lagi di-collect.
     */
    private val location: Flow<LocationState> = permissionGranted.flatMapLatest { granted ->
        if (!granted) flowOf(LocationState.NoPermission) else locationStates()
    }.shareIn(viewModelScope, SharingStarted.WhileSubscribed(), replay = 1)

    private fun locationStates(): Flow<LocationState> = channelFlow {
        send(LocationState.Searching)
        var fixed = false
        val timeout = launch {
            delay(LOCATION_TIMEOUT_MS)
            if (!fixed) send(LocationState.Unavailable)
        }
        locationRepository.locationUpdates().collect { point ->
            fixed = true
            timeout.cancel()
            send(LocationState.Fixed(point))
        }
    }.catch { emit(LocationState.Unavailable) }

    /** Pindah < 300 m tidak memicu pencarian ulang (hemat kuota Places). */
    private val searchCenter: Flow<GeoPoint?> = location
        .map { (it as? LocationState.Fixed)?.point }
        .distinctUntilChanged { old, new ->
            old != null && new != null && GeoMath.distanceMeters(old, new) < RESEARCH_DISTANCE_M
        }
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(), replay = 1)

    private val address: Flow<String?> = searchCenter.mapLatest { point ->
        point?.let { runCatching { locationRepository.addressOf(it) }.getOrNull() }
    }.onStart { emit(null) }

    private val storeList: Flow<StoreListState> =
        combine(searchCenter, filter.map { it.kinds }.distinctUntilChanged(), retryCount) { center, kinds, _ -> center to kinds }
            .transformLatest { (center, kinds) ->
                if (center == null) {
                    emit(StoreListState.Idle)
                    return@transformLatest
                }
                emit(StoreListState.Loading)
                emit(
                    try {
                        val results = coroutineScope {
                            kinds.map { kind -> async { storeRepository.searchNearby(center, kind) } }.awaitAll()
                        }
                        StoreListState.Loaded(mergeStores(results.flatten()))
                    } catch (e: StoreSearchException) {
                        StoreListState.Failed(e.message ?: "Toko terdekat gagal dimuat.")
                    }
                )
            }

    val uiState: StateFlow<NearbyStoresUiState> = combine(
        combine(filter, sortByRating, ::Pair),
        location,
        address,
        storeList,
    ) { (f, sort), loc, addr, list ->
        NearbyStoresUiState(
            filter = f,
            sortByRating = sort,
            location = loc,
            address = addr,
            placesConfigured = storeRepository.isConfigured,
            stores = list,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        NearbyStoresUiState(placesConfigured = storeRepository.isConfigured),
    )

    fun setFilter(value: StoreFilter) {
        filter.value = value
    }

    fun toggleSort() {
        sortByRating.value = !sortByRating.value
    }

    /** Hasil dialog izin, atau cek ulang saat layar kembali aktif (izin bisa diubah di Pengaturan). */
    fun refreshPermission() {
        permissionGranted.value = locationRepository.hasPermission()
    }

    private var prefetchJob: Job? = null

    /**
     * Cari toko [kind] di latar untuk kartu produk & urutan link beli, tanpa membuka layar Toko
     * Terdekat. Hanya bila izin lokasi sudah ada (tidak memunculkan dialog) dan API key diatur;
     * satu lokasi saja lalu updates berhenti. Hasil di-cache repository.
     */
    fun prefetch(kind: StoreKind) {
        if (!storeRepository.isConfigured || !locationRepository.hasPermission()) return
        if (prefetchJob?.isActive == true) return
        prefetchJob = viewModelScope.launch {
            val point = withTimeoutOrNull(PREFETCH_LOCATION_TIMEOUT_MS) {
                locationRepository.locationUpdates().first()
            } ?: return@launch
            runCatching { storeRepository.searchNearby(point, kind) }
        }
    }

    fun retry() {
        retryCount.value++
    }

    private fun mergeStores(stores: List<NearbyStore>): List<NearbyStore> {
        val merged = LinkedHashMap<String, NearbyStore>()
        stores.forEach { s ->
            val prev = merged[s.id]
            merged[s.id] = if (prev == null) s else s.copy(stock = prev.stock + s.stock)
        }
        return merged.values.sortedBy { it.distanceM }
    }

    private companion object {
        const val LOCATION_TIMEOUT_MS = 15_000L
        const val RESEARCH_DISTANCE_M = 300.0
        const val STOP_TIMEOUT_MS = 5_000L
        const val PREFETCH_LOCATION_TIMEOUT_MS = 10_000L
    }
}
