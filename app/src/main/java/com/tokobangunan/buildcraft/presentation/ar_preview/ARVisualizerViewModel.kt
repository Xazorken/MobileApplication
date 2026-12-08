package com.tokobangunan.buildcraft.presentation.ar_preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.data.repository.CartRepository
import com.tokobangunan.buildcraft.data.repository.FurnitureRepository
import com.tokobangunan.buildcraft.domain.ar.ARMeasurementHelper
import com.tokobangunan.buildcraft.domain.ar.ARRoomDetector
import com.tokobangunan.buildcraft.domain.ar.FurniturePlacementMath
import com.tokobangunan.buildcraft.domain.ar.IKEARecommendationEngine
import com.tokobangunan.buildcraft.domain.ar.SurfaceSummary
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import com.tokobangunan.buildcraft.domain.model.ArEngine
import com.tokobangunan.buildcraft.domain.model.ArFallbackReason
import com.tokobangunan.buildcraft.domain.model.ArSessionState
import com.tokobangunan.buildcraft.domain.model.ManualWallIssue
import com.tokobangunan.buildcraft.domain.model.ManualWallStep
import com.tokobangunan.buildcraft.domain.model.PlacedFurniture
import com.tokobangunan.buildcraft.domain.model.PlacementWarning
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Ukuran ruangan default bila penggaris & lantai AR belum ada (sama dengan versi awal: 4 × 3 m). */
private const val DEFAULT_ROOM_WIDTH_M = 4.0
private const val DEFAULT_ROOM_LENGTH_M = 3.0
/** Lantai AR lebih kecil dari ini belum mewakili ruangan (baru sepetak yang terpindai). */
private const val MIN_AR_FLOOR_AREA_M2 = 1f
/** Rekomendasi dihitung ulang setiap luas lantai AR bertambah/berkurang sebesar ini. */
private const val FLOOR_AREA_REFRESH_M2 = 0.5f

class ARVisualizerViewModel(
    private val furnitureRepository: FurnitureRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ARPreviewState())
    val uiState: StateFlow<ARPreviewState> = _uiState.asStateFlow()

    init {
        refreshRecommendations()
    }

    fun selectProduct(product: Product) {
        _uiState.update { current ->
            current.copy(
                selectedProduct = product,
                surfaceType = product.surfaceType,
                colorHex = product.colorHex,
                wallColorHex = if (product.surfaceType == SurfaceType.DINDING) product.colorHex else current.wallColorHex,
                floorColorHex = if (product.surfaceType == SurfaceType.LANTAI) product.colorHex else current.floorColorHex,
                tileWidthCm = product.tileDimensionWidthCm ?: current.tileWidthCm,
                tileLengthCm = product.tileDimensionLengthCm ?: current.tileLengthCm,
                texturePattern = product.texturePattern
            )
        }
        refreshRecommendations()
    }

    fun toggleSurfaceType(surfaceType: SurfaceType) {
        _uiState.update { current ->
            current.copy(
                surfaceType = surfaceType,
                colorHex = if (surfaceType == SurfaceType.DINDING) current.wallColorHex else current.floorColorHex
            )
        }
    }

    /**
     * Berganti mode permukaan AR:
     * 1. Auto Adaptif (Tembok + Lantai sekaligus)
     * 2. Fokus Lantai Keramik
     * 3. Fokus Cat Tembok
     */
    fun cycleSurfaceMode() {
        _uiState.update { current ->
            when {
                current.isAdaptiveDualMode -> current.copy(
                    isAdaptiveDualMode = false,
                    surfaceType = SurfaceType.LANTAI,
                    colorHex = current.floorColorHex
                )
                current.surfaceType == SurfaceType.LANTAI -> current.copy(
                    isAdaptiveDualMode = false,
                    surfaceType = SurfaceType.DINDING,
                    colorHex = current.wallColorHex
                )
                else -> current.copy(
                    isAdaptiveDualMode = true
                )
            }
        }
    }

    fun setAdaptiveDualMode(enabled: Boolean) {
        _uiState.update { it.copy(isAdaptiveDualMode = enabled) }
    }

    fun togglePlaneLock() {
        _uiState.update { it.copy(isPlaneLocked = !it.isPlaneLocked) }
    }

    fun cycleCameraHeight() {
        _uiState.update { current ->
            val nextHeight = when (current.cameraHeightM) {
                1.40 -> 1.60
                1.60 -> 1.00
                else -> 1.40
            }
            val newLen = if (current.rulerPointA != null && current.rulerPointB != null) {
                ARMeasurementHelper.estimatePhysicalDistance(
                    current.rulerPointA.first, current.rulerPointA.second,
                    current.rulerPointB.first, current.rulerPointB.second,
                    current.adaptiveHorizonYNorm, nextHeight
                )
            } else current.measuredDistanceM

            val newWid = if (current.rulerWidthPointA != null && current.rulerWidthPointB != null) {
                ARMeasurementHelper.estimatePhysicalDistance(
                    current.rulerWidthPointA.first, current.rulerWidthPointA.second,
                    current.rulerWidthPointB.first, current.rulerWidthPointB.second,
                    current.adaptiveHorizonYNorm, nextHeight
                )
            } else current.measuredWidthM

            current.copy(
                cameraHeightM = nextHeight,
                measuredDistanceM = newLen,
                measuredWidthM = newWid
            )
        }
    }

    fun toggleSplitCompare() {
        _uiState.update { it.copy(isSplitCompareActive = !it.isSplitCompareActive) }
    }

    fun setActiveRulerAxis(axis: Int) {
        _uiState.update { it.copy(activeRulerAxis = axis.coerceIn(1, 2)) }
    }

    fun updateAdaptiveTracking(
        horizonYNorm: Float,
        rollDegrees: Float,
        wallBrightness: Float,
        floorBrightness: Float,
        dominantSurface: SurfaceType,
        planeConfidence: Float
    ) {
        _uiState.update { current ->
            if (current.isPlaneLocked) {
                // Jika bidang dikunci, pertahankan horizon & roll tetap stabil; hanya update kecerahan
                current.copy(
                    wallBrightness = wallBrightness,
                    floorBrightness = floorBrightness,
                    isTrackingLive = true
                )
            } else {
                current.copy(
                    adaptiveHorizonYNorm = horizonYNorm,
                    rollDegrees = rollDegrees,
                    wallBrightness = wallBrightness,
                    floorBrightness = floorBrightness,
                    detectedDominantSurface = dominantSurface,
                    detectedPlaneConfidence = planeConfidence,
                    isTrackingLive = true
                )
            }
        }
    }

    fun updateColor(hex: String) {
        _uiState.update { current ->
            current.copy(
                colorHex = hex,
                wallColorHex = if (current.surfaceType == SurfaceType.DINDING) hex else current.wallColorHex,
                floorColorHex = if (current.surfaceType == SurfaceType.LANTAI) hex else current.floorColorHex
            )
        }
        refreshRecommendations()
    }

    fun updateTileDimensions(widthCm: Int, lengthCm: Int) {
        _uiState.update { it.copy(tileWidthCm = widthCm, tileLengthCm = lengthCm) }
    }

    fun setSimulationActive(active: Boolean) {
        _uiState.update { it.copy(isSimulationActive = active) }
    }

    /** Tebal nat keramik di AR (mm), 1–10 mm. */
    fun setGroutWidth(mm: Float) {
        _uiState.update { it.copy(groutWidthMm = mm.coerceIn(1f, 10f)) }
    }

    fun setOpacity(alpha: Float) {
        _uiState.update { it.copy(opacity = alpha) }
    }

    // ==================== ALUR DETEKSI RUANGAN & REKOMENDASI PERABOTAN ====================

    /**
     * Memperbarui deteksi ruangan (otomatis via analisis kamera atau pilihan pengguna)
     * lalu memicu engine rekomendasi perabotan produk nyata.
     */
    fun setDetectedRoom(room: RoomType) {
        val detection = ARRoomDetector.detectRoomContext(manualOverride = room)
        _uiState.update {
            it.copy(
                detectedRoom = detection.detectedRoom,
                detectedRoomConfidence = detection.confidence,
                detectedRoomFeatures = detection.detectedFeatures
            )
        }
        refreshRecommendations()
    }

    /**
     * Simulasi deteksi ruangan otomatis berbasis AI saat kamera diarahkan ke ruangan.
     */
    fun triggerAutoRoomDetection() {
        // Berganti secara cerdas sesuai kondisi pencahayaan dan bidang
        val current = _uiState.value.detectedRoom
        val nextRoom = when (current) {
            RoomType.RUANG_TAMU -> RoomType.KAMAR_TIDUR
            RoomType.KAMAR_TIDUR -> RoomType.DAPUR
            RoomType.DAPUR -> RoomType.RUANG_KERJA
            RoomType.RUANG_KERJA -> RoomType.KAMAR_MANDI
            else -> RoomType.RUANG_TAMU
        }
        setDetectedRoom(nextRoom)
    }

    /** Luas lantai AR terakhir yang dipakai rekomendasi; rekomendasi dihitung ulang bila berubah jauh. */
    private var recommendationFloorAreaM2 = 0f

    fun refreshRecommendations() {
        viewModelScope.launch {
            val allFurniture = furnitureRepository.getAllFurniture().first()
            val state = _uiState.value
            val (roomWidth, roomLength) = recommendationRoomSize(state)
            recommendationFloorAreaM2 = state.arSession.surfaces.largestFloorAreaM2

            // Warna dinding & lantai aktif = cat dan keramik terakhir yang dipilih di layar AR.
            fun score(includeOtherRooms: Boolean) = IKEARecommendationEngine.recommendFurniture(
                detectedRoom = state.detectedRoom,
                activePaintHex = state.wallColorHex,
                activeTileHex = state.floorColorHex,
                roomWidthM = roomWidth,
                roomLengthM = roomLength,
                allFurniture = allFurniture,
                includeOtherRooms = includeOtherRooms
            )
            val recommended = score(includeOtherRooms = false)
            val catalog = score(includeOtherRooms = true)

            _uiState.update {
                it.copy(
                    recommendedFurniture = recommended,
                    furnitureCatalog = catalog,
                    selectedFurniture = if (it.selectedFurniture == null && recommended.isNotEmpty()) recommended.first() else it.selectedFurniture
                )
            }
        }
    }

    /**
     * Ukuran ruangan untuk skor proporsi: penggaris (bila dipakai) → bentang lantai terbesar yang
     * terdeteksi ARCore (bila ≥ 1 m²) → default 4 × 3 m.
     */
    private fun recommendationRoomSize(state: ARPreviewState): Pair<Double, Double> {
        state.measuredDistanceM?.takeIf { it > 0 }?.let { length ->
            return length to (state.measuredWidthM?.takeIf { it > 0 } ?: DEFAULT_ROOM_LENGTH_M)
        }
        val floor = state.arSession.surfaces
        if (floor.largestFloorAreaM2 >= MIN_AR_FLOOR_AREA_M2) {
            return floor.largestFloorExtentXM.toDouble() to floor.largestFloorExtentZM.toDouble()
        }
        return DEFAULT_ROOM_WIDTH_M to DEFAULT_ROOM_LENGTH_M
    }

    /**
     * Pilih perabot untuk dicoba di AR (Beranda, Detail Produk, deretan mode klasik). Mode klasik
     * langsung menampilkannya; mode ARCore menaruhnya pada ketukan berikutnya di lantai.
     */
    fun selectFurnitureForARPlacement(furniture: FurnitureItem) {
        _uiState.update {
            it.copy(
                selectedFurniture = furniture,
                isFurniturePlacementActive = true,
                armedFurniture = furniture,
                selectedPlacementId = null,
                furniturePlacementIssue = null
            )
        }
    }

    fun moveVirtualFurniture(normX: Float, normY: Float) {
        _uiState.update {
            it.copy(
                furniturePlacementOffsetNorm = Pair(normX.coerceIn(0.1f, 0.9f), normY.coerceIn(0.45f, 0.92f))
            )
        }
    }

    fun rotateVirtualFurniture(deltaDegrees: Float) {
        _uiState.update {
            val newRot = (it.furnitureRotationDegrees + deltaDegrees) % 360f
            it.copy(furnitureRotationDegrees = newRot)
        }
    }

    fun clearFurniturePlacement() {
        _uiState.update { it.copy(isFurniturePlacementActive = false) }
    }

    // ==================== PENEMPATAN PERABOT 3D (ARCore, Fase 3) ====================

    private var nextPlacementId = 1L

    /** Pilih perabot dari pemilih: ketukan berikutnya di lantai/dinding menaruhnya. */
    fun armFurniture(item: FurnitureItem) {
        _uiState.update {
            it.copy(armedFurniture = item, selectedFurniture = item, selectedPlacementId = null, furniturePlacementIssue = null)
        }
    }

    fun disarmFurniture() {
        _uiState.update { it.copy(armedFurniture = null) }
    }

    fun onPlacementIssue(message: String?) {
        if (_uiState.value.furniturePlacementIssue != message) _uiState.update { it.copy(furniturePlacementIssue = message) }
    }

    /** Menambah perabot yang sedang dipilih ke ruangan; anchor-nya dibuat lapisan AR. */
    fun placeArmedFurniture(): PlacedFurniture? {
        val item = _uiState.value.armedFurniture ?: return null
        val placed = PlacedFurniture(instanceId = nextPlacementId++, item = item)
        _uiState.update {
            it.copy(
                placedFurniture = it.placedFurniture + placed,
                selectedPlacementId = placed.instanceId,
                armedFurniture = null,
            )
        }
        return placed
    }

    fun selectPlacement(instanceId: Long?) {
        _uiState.update { state ->
            val placed = state.placedFurniture.firstOrNull { it.instanceId == instanceId }
            state.copy(
                selectedPlacementId = placed?.instanceId,
                selectedFurniture = placed?.item ?: state.selectedFurniture,
                armedFurniture = if (placed != null) null else state.armedFurniture,
            )
        }
    }

    fun rotatePlacement(instanceId: Long, deltaDegrees: Float) = updatePlacement(instanceId) {
        it.copy(rotationDeg = FurniturePlacementMath.normalizeDeg(it.rotationDeg + deltaDegrees))
    }

    /** Salinan produk yang sama di samping aslinya; mengembalikan id salinan. */
    fun duplicatePlacement(instanceId: Long): Long? {
        val source = _uiState.value.placedFurniture.firstOrNull { it.instanceId == instanceId } ?: return null
        val copy = source.copy(instanceId = nextPlacementId++, duplicateOf = source.instanceId, warning = null)
        _uiState.update { it.copy(placedFurniture = it.placedFurniture + copy, selectedPlacementId = copy.instanceId) }
        return copy.instanceId
    }

    /** Lapisan AR sudah membuat anchor salinan (atau gagal: salinan dihapus). */
    fun onDuplicateResolved(instanceId: Long, anchored: Boolean) {
        if (anchored) updatePlacement(instanceId) { it.copy(duplicateOf = null) } else removePlacement(instanceId)
    }

    fun removePlacement(instanceId: Long) {
        _uiState.update { state ->
            state.copy(
                placedFurniture = state.placedFurniture.filterNot { it.instanceId == instanceId },
                selectedPlacementId = state.selectedPlacementId.takeUnless { it == instanceId },
            )
        }
    }

    fun clearPlacements() {
        _uiState.update { it.copy(placedFurniture = emptyList(), selectedPlacementId = null) }
    }

    /** Peringatan posisi dari lapisan AR (±4×/detik); state hanya diperbarui bila ada yang berubah. */
    fun onPlacementWarnings(warnings: Map<Long, PlacementWarning?>) {
        val current = _uiState.value.placedFurniture
        if (current.none { p -> p.instanceId in warnings && warnings[p.instanceId] != p.warning }) return
        _uiState.update { state ->
            state.copy(placedFurniture = state.placedFurniture.map { p ->
                if (p.instanceId in warnings) p.copy(warning = warnings[p.instanceId]) else p
            })
        }
    }

    private fun updatePlacement(instanceId: Long, transform: (PlacedFurniture) -> PlacedFurniture) {
        _uiState.update { state ->
            state.copy(placedFurniture = state.placedFurniture.map { if (it.instanceId == instanceId) transform(it) else it })
        }
    }

    /**
     * Masukkan perabot ke keranjang. Mengembalikan false (tanpa menambah apa pun) bila harga
     * belum diverifikasi, agar keranjang tidak pernah berisi harga karangan.
     */
    fun addFurnitureToCart(furniture: FurnitureItem): Boolean {
        val verifiedPrice = furniture.price?.takeIf { furniture.hasVerifiedPrice } ?: return false
        viewModelScope.launch {
            // Konversi FurnitureItem ke Product sementara untuk dimasukkan ke Cart
            val productAdapter = Product(
                id = furniture.id,
                name = "${furniture.name} - ${furniture.category.displayName}",
                brand = "${furniture.brand} (${furniture.sku})",
                category = com.tokobangunan.buildcraft.data.model.Category.KERAMIK_LANTAI,
                surfaceType = SurfaceType.LANTAI,
                price = verifiedPrice,
                unitLabel = "Unit",
                coveragePerUnit = 1.0,
                colorHex = furniture.colorHex,
                texturePattern = furniture.material,
                stock = 25,
                barcode = furniture.sku,
                description = "${furniture.description} (${furniture.measurementsRaw})",
                finishType = furniture.color,
                suitableRooms = listOf(furniture.roomCategory)
            )
            cartRepository.addToCart(
                product = productAdapter,
                quantity = 1,
                notes = "Rekomendasi AR untuk ${furniture.roomCategory.displayName} (Kecocokan ${furniture.matchScore}%)"
            )
        }
        return true
    }

    // ==================== AR VIRTUAL RULER 2-SISI & GESTURE PRESISI ====================

    private var activeDragTarget: String? = null // "SPLIT", "A1", "B1", "A2", "B2", atau "FURNITURE"

    fun onScreenTapped(normalizedX: Float, normalizedY: Float) {
        val state = _uiState.value
        val x = normalizedX.coerceIn(0.03f, 0.97f)
        val y = normalizedY.coerceIn(0.10f, 0.90f)
        if (state.isFurniturePlacementActive) {
            moveVirtualFurniture(x, y)
        } else {
            onScreenTappedForRuler(x, y)
        }
    }

    fun onDragStart(normalizedX: Float, normalizedY: Float) {
        val state = _uiState.value
        val x = normalizedX.coerceIn(0.03f, 0.97f)
        val y = normalizedY.coerceIn(0.10f, 0.90f)

        // Prioritas 1: Geser tirai Before/After jika aktif dan sentuhan dekat garis pemisah
        if (state.isSplitCompareActive && kotlin.math.abs(x - state.splitPositionNorm) <= 0.085f) {
            activeDragTarget = "SPLIT"
            _uiState.update { it.copy(splitPositionNorm = x.coerceIn(0.08f, 0.92f)) }
            return
        }

        // Prioritas 2: Pindahkan perabotan 3D jika mode furniture aktif
        if (state.isFurniturePlacementActive) {
            activeDragTarget = "FURNITURE"
            moveVirtualFurniture(x, y)
            return
        }

        val hitRadius = 0.095f

        // Cek apakah sentuhan dekat salah satu pin penggaris yang sudah ada (Panjang / Lebar)
        val candidates = listOfNotNull(
            state.rulerPointA?.let { "A1" to kotlin.math.hypot((x - it.first).toDouble(), (y - it.second).toDouble()) },
            state.rulerPointB?.let { "B1" to kotlin.math.hypot((x - it.first).toDouble(), (y - it.second).toDouble()) },
            state.rulerWidthPointA?.let { "A2" to kotlin.math.hypot((x - it.first).toDouble(), (y - it.second).toDouble()) },
            state.rulerWidthPointB?.let { "B2" to kotlin.math.hypot((x - it.first).toDouble(), (y - it.second).toDouble()) }
        )
        val nearest = candidates.minByOrNull { it.second }

        if (nearest != null && nearest.second <= hitRadius) {
            activeDragTarget = nearest.first
            updateRulerPin(nearest.first, x, y)
        } else {
            // Mulai pengukuran baru pada sumbu aktif (1 = Panjang, 2 = Lebar) dengan swipe
            if (state.activeRulerAxis == 1) {
                activeDragTarget = "B1"
                _uiState.update { s ->
                    s.copy(rulerPointA = Pair(x, y), rulerPointB = Pair(x, y), measuredDistanceM = 0.0)
                }
            } else {
                activeDragTarget = "B2"
                _uiState.update { s ->
                    s.copy(rulerWidthPointA = Pair(x, y), rulerWidthPointB = Pair(x, y), measuredWidthM = 0.0)
                }
            }
        }
    }

    fun onDragMove(normalizedX: Float, normalizedY: Float) {
        val x = normalizedX.coerceIn(0.03f, 0.97f)
        val y = normalizedY.coerceIn(0.10f, 0.90f)

        when (activeDragTarget) {
            "SPLIT" -> _uiState.update { it.copy(splitPositionNorm = x.coerceIn(0.08f, 0.92f)) }
            "FURNITURE" -> moveVirtualFurniture(x, y)
            "A1", "B1", "A2", "B2" -> updateRulerPin(activeDragTarget!!, x, y)
        }
    }

    fun onDragEnd() {
        if (activeDragTarget != null) {
            activeDragTarget = null
            refreshRecommendations()
        }
    }

    private fun updateRulerPin(pin: String, x: Float, y: Float) {
        _uiState.update { state ->
            when (pin) {
                "A1", "B1" -> {
                    val newA = if (pin == "A1") Pair(x, y) else state.rulerPointA
                    val newB = if (pin == "B1") Pair(x, y) else state.rulerPointB
                    val dist = if (newA != null && newB != null) {
                        ARMeasurementHelper.estimatePhysicalDistance(
                            newA.first, newA.second, newB.first, newB.second,
                            state.adaptiveHorizonYNorm, state.cameraHeightM
                        )
                    } else null
                    state.copy(rulerPointA = newA, rulerPointB = newB, measuredDistanceM = dist)
                }
                else -> {
                    val newA = if (pin == "A2") Pair(x, y) else state.rulerWidthPointA
                    val newB = if (pin == "B2") Pair(x, y) else state.rulerWidthPointB
                    val dist = if (newA != null && newB != null) {
                        ARMeasurementHelper.estimatePhysicalDistance(
                            newA.first, newA.second, newB.first, newB.second,
                            state.adaptiveHorizonYNorm, state.cameraHeightM
                        )
                    } else null
                    state.copy(rulerWidthPointA = newA, rulerWidthPointB = newB, measuredWidthM = dist)
                }
            }
        }
    }

    private fun onScreenTappedForRuler(normalizedX: Float, normalizedY: Float) {
        _uiState.update { state ->
            if (state.activeRulerAxis == 1) {
                if (state.rulerPointA == null) {
                    state.copy(rulerPointA = Pair(normalizedX, normalizedY), rulerPointB = null, measuredDistanceM = null)
                } else if (state.rulerPointB == null) {
                    val pA = state.rulerPointA
                    val distance = ARMeasurementHelper.estimatePhysicalDistance(
                        pA.first, pA.second, normalizedX, normalizedY,
                        state.adaptiveHorizonYNorm, state.cameraHeightM
                    )
                    state.copy(rulerPointB = Pair(normalizedX, normalizedY), measuredDistanceM = distance)
                } else {
                    val pA = state.rulerPointA
                    val pB = state.rulerPointB
                    val hitRadius = 0.095
                    val distA = kotlin.math.hypot((normalizedX - pA.first).toDouble(), (normalizedY - pA.second).toDouble())
                    val distB = kotlin.math.hypot((normalizedX - pB.first).toDouble(), (normalizedY - pB.second).toDouble())
                    when {
                        distA <= hitRadius && distA <= distB -> {
                            val d = ARMeasurementHelper.estimatePhysicalDistance(
                                normalizedX, normalizedY, pB.first, pB.second, state.adaptiveHorizonYNorm, state.cameraHeightM
                            )
                            state.copy(rulerPointA = Pair(normalizedX, normalizedY), measuredDistanceM = d)
                        }
                        distB <= hitRadius -> {
                            val d = ARMeasurementHelper.estimatePhysicalDistance(
                                pA.first, pA.second, normalizedX, normalizedY, state.adaptiveHorizonYNorm, state.cameraHeightM
                            )
                            state.copy(rulerPointB = Pair(normalizedX, normalizedY), measuredDistanceM = d)
                        }
                        else -> state.copy(rulerPointA = Pair(normalizedX, normalizedY), rulerPointB = null, measuredDistanceM = null)
                    }
                }
            } else {
                // Sumbu 2: Lebar
                if (state.rulerWidthPointA == null) {
                    state.copy(rulerWidthPointA = Pair(normalizedX, normalizedY), rulerWidthPointB = null, measuredWidthM = null)
                } else if (state.rulerWidthPointB == null) {
                    val pA = state.rulerWidthPointA
                    val distance = ARMeasurementHelper.estimatePhysicalDistance(
                        pA.first, pA.second, normalizedX, normalizedY,
                        state.adaptiveHorizonYNorm, state.cameraHeightM
                    )
                    state.copy(rulerWidthPointB = Pair(normalizedX, normalizedY), measuredWidthM = distance)
                } else {
                    val pA = state.rulerWidthPointA
                    val pB = state.rulerWidthPointB
                    val hitRadius = 0.095
                    val distA = kotlin.math.hypot((normalizedX - pA.first).toDouble(), (normalizedY - pA.second).toDouble())
                    val distB = kotlin.math.hypot((normalizedX - pB.first).toDouble(), (normalizedY - pB.second).toDouble())
                    when {
                        distA <= hitRadius && distA <= distB -> {
                            val d = ARMeasurementHelper.estimatePhysicalDistance(
                                normalizedX, normalizedY, pB.first, pB.second, state.adaptiveHorizonYNorm, state.cameraHeightM
                            )
                            state.copy(rulerWidthPointA = Pair(normalizedX, normalizedY), measuredWidthM = d)
                        }
                        distB <= hitRadius -> {
                            val d = ARMeasurementHelper.estimatePhysicalDistance(
                                pA.first, pA.second, normalizedX, normalizedY, state.adaptiveHorizonYNorm, state.cameraHeightM
                            )
                            state.copy(rulerWidthPointB = Pair(normalizedX, normalizedY), measuredWidthM = d)
                        }
                        else -> state.copy(rulerWidthPointA = Pair(normalizedX, normalizedY), rulerWidthPointB = null, measuredWidthM = null)
                    }
                }
            }
        }
        refreshRecommendations()
    }

    fun resetRuler() {
        _uiState.update {
            it.copy(
                activeRulerAxis = 1,
                rulerPointA = null,
                rulerPointB = null,
                measuredDistanceM = null,
                rulerWidthPointA = null,
                rulerWidthPointB = null,
                measuredWidthM = null
            )
        }
        refreshRecommendations()
    }

    // ── Sesi ARCore / ARSceneView ────────────────────────────────────────────
    // Hanya data biasa yang disimpan di sini; Session, Anchor, dan Plane ARCore tetap di
    // composable ARSceneView karena hanya valid selama sesinya hidup.

    private fun updateArSession(transform: (ArSessionState) -> ArSessionState) {
        _uiState.update { it.copy(arSession = transform(it.arSession)) }
    }

    /**
     * Hasil ArCoreApk.checkAvailabilityAsync / requestInstall, atau status yang dilaporkan
     * ARSceneView. [reason] = NONE berarti ARCore siap dipakai.
     */
    fun onArCoreAvailability(reason: ArFallbackReason) = updateArSession { session ->
        when {
            reason != ArFallbackReason.NONE ->
                session.copy(engine = ArEngine.KLASIK, fallbackReason = reason, isArCoreReady = false)
            // ARCore siap, tetapi pengguna sengaja memilih mode klasik: hormati pilihannya.
            session.fallbackReason == ArFallbackReason.USER_CHOICE ->
                session.copy(engine = ArEngine.KLASIK, isArCoreReady = true)
            else ->
                session.copy(engine = ArEngine.ARCORE, fallbackReason = ArFallbackReason.NONE, isArCoreReady = true)
        }
    }

    /** Pengguna memilih mode klasik (CameraX + Canvas) walau ARCore tersedia. */
    fun useClassicArMode() = updateArSession {
        it.copy(engine = ArEngine.KLASIK, fallbackReason = ArFallbackReason.USER_CHOICE)
    }

    /** Kembali ke ARSceneView; diabaikan bila ARCore belum siap. */
    fun useArCoreMode() = updateArSession {
        if (it.isArCoreReady) it.copy(engine = ArEngine.ARCORE, fallbackReason = ArFallbackReason.NONE) else it
    }

    /** Sesi ARSceneView baru dimulai / selesai: data plane & dinding manual sesi lama tidak berlaku. */
    fun resetArSessionData() = updateArSession {
        it.copy(
            isDepthSupported = null,
            isTracking = false,
            surfaces = SurfaceSummary(),
            wallFound = false,
            floorFound = false,
            wallScanStalled = false,
            manualWallStep = ManualWallStep.OFF,
            manualWallWidthM = null,
            manualWallMeasured = false,
            manualWallIssue = null,
        )
    }

    fun onArDepthSupport(supported: Boolean) = updateArSession { it.copy(isDepthSupported = supported) }

    /** Ringkasan plane dari onSessionUpdated (sudah dibatasi beberapa kali per detik). */
    fun onArFrameSummary(isTracking: Boolean, surfaces: SurfaceSummary) {
        updateArSession {
            it.copy(
                isTracking = isTracking,
                surfaces = surfaces,
                wallFound = it.wallFound || surfaces.hasWall,
                floorFound = it.floorFound || surfaces.hasFloor,
            )
        }
        // Luas lantai AR ikut menentukan skor proporsi; hitung ulang hanya bila berubah berarti.
        if (kotlin.math.abs(surfaces.largestFloorAreaM2 - recommendationFloorAreaM2) >= FLOOR_AREA_REFRESH_M2) {
            recommendationFloorAreaM2 = surfaces.largestFloorAreaM2
            refreshRecommendations()
        }
    }

    /** Coaching SceneView menandai pencarian dinding berlarut; diabaikan bila dinding sudah ketemu. */
    fun onWallScanStalled() = updateArSession { if (it.wallFound) it else it.copy(wallScanStalled = true) }

    fun startManualWall() = updateArSession {
        it.copy(
            manualWallStep = ManualWallStep.PICK_FIRST,
            manualWallWidthM = null,
            manualWallMeasured = false,
            manualWallIssue = null,
        )
    }

    /** Titik pertama dipasang; [provisionalWidthM] = lebar dinding satu ketukan yang sudah tampil. */
    fun onManualWallFirstPoint(provisionalWidthM: Float? = null) = updateArSession {
        it.copy(
            manualWallStep = ManualWallStep.PICK_SECOND,
            manualWallWidthM = provisionalWidthM,
            manualWallMeasured = false,
            manualWallIssue = null,
        )
    }

    /** "Selesai" setelah satu ketukan: dinding perkiraan yang sudah tampil dipakai apa adanya. */
    fun finishManualWall() = updateArSession {
        if (it.manualWallStep == ManualWallStep.PICK_SECOND && it.manualWallWidthM != null) {
            it.copy(manualWallStep = ManualWallStep.DONE, manualWallMeasured = false, manualWallIssue = null)
        } else {
            it
        }
    }

    fun onManualWallCreated(widthM: Float) = updateArSession {
        it.copy(
            manualWallStep = ManualWallStep.DONE,
            manualWallWidthM = widthM,
            manualWallMeasured = true,
            manualWallIssue = null,
        )
    }

    fun onManualWallIssue(issue: ManualWallIssue) = updateArSession { it.copy(manualWallIssue = issue) }

    fun cancelManualWall() = updateArSession {
        it.copy(
            manualWallStep = ManualWallStep.OFF,
            manualWallWidthM = null,
            manualWallMeasured = false,
            manualWallIssue = null,
        )
    }
}
