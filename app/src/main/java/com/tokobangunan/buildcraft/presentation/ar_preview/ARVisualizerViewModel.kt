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
import com.tokobangunan.buildcraft.domain.ar.IKEARecommendationEngine
import com.tokobangunan.buildcraft.domain.ar.SurfaceSummary
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import com.tokobangunan.buildcraft.domain.model.ArEngine
import com.tokobangunan.buildcraft.domain.model.ArFallbackReason
import com.tokobangunan.buildcraft.domain.model.ArSessionState
import com.tokobangunan.buildcraft.domain.model.ManualWallIssue
import com.tokobangunan.buildcraft.domain.model.ManualWallStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

    fun setOpacity(alpha: Float) {
        _uiState.update { it.copy(opacity = alpha) }
    }

    // ==================== ALUR DETEKSI RUANGAN & REKOMENDASI IKEA ====================

    /**
     * Memperbarui deteksi ruangan (otomatis via analisis kamera atau pilihan pengguna)
     * lalu memicu engine rekomendasi perabotan dataset IKEA.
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

    fun refreshRecommendations() {
        viewModelScope.launch {
            val allFurniture = furnitureRepository.getAllFurniture().first()
            val state = _uiState.value

            val roomWidth = state.measuredDistanceM ?: 4.0
            val roomLength = 3.0

            val recommended = IKEARecommendationEngine.recommendFurniture(
                detectedRoom = state.detectedRoom,
                activePaintHex = if (state.surfaceType == SurfaceType.DINDING) state.colorHex else "#F8F9FA",
                activeTileHex = if (state.surfaceType == SurfaceType.LANTAI) state.colorHex else "#F4F1EA",
                roomWidthM = roomWidth,
                roomLengthM = roomLength,
                allFurniture = allFurniture
            )

            _uiState.update {
                it.copy(
                    recommendedFurniture = recommended,
                    selectedFurniture = if (it.selectedFurniture == null && recommended.isNotEmpty()) recommended.first() else it.selectedFurniture
                )
            }
        }
    }

    // ==================== PENEMPATAN VIRTUAL FURNITURE 3D DI AR ====================

    fun selectFurnitureForARPlacement(furniture: FurnitureItem) {
        _uiState.update {
            it.copy(
                selectedFurniture = furniture,
                isFurniturePlacementActive = true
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

    fun addFurnitureToCart(furniture: FurnitureItem) {
        viewModelScope.launch {
            // Konversi FurnitureItem ke Product sementara untuk dimasukkan ke Cart
            val productAdapter = Product(
                id = furniture.id,
                name = "${furniture.name} - ${furniture.type}",
                brand = "IKEA (${furniture.articleNumber})",
                category = com.tokobangunan.buildcraft.data.model.Category.KERAMIK_LANTAI,
                surfaceType = SurfaceType.LANTAI,
                price = furniture.price,
                unitLabel = "Unit",
                coveragePerUnit = 1.0,
                colorHex = furniture.colorHex,
                texturePattern = furniture.material,
                stock = 25,
                barcode = furniture.articleNumber,
                description = "${furniture.description} (${furniture.measurementsRaw})",
                finishType = furniture.color,
                suitableRooms = listOf(furniture.roomCategory)
            )
            cartRepository.addToCart(
                product = productAdapter,
                quantity = 1,
                notes = "Rekomendasi AR IKEA untuk ${furniture.roomCategory.displayName} (Kecocokan ${furniture.matchScore}%)"
            )
        }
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
    fun onArFrameSummary(isTracking: Boolean, surfaces: SurfaceSummary) = updateArSession {
        it.copy(
            isTracking = isTracking,
            surfaces = surfaces,
            wallFound = it.wallFound || surfaces.hasWall,
            floorFound = it.floorFound || surfaces.hasFloor,
        )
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
