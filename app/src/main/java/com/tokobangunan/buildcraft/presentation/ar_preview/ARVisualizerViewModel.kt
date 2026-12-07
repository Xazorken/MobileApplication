package com.tokobangunan.buildcraft.presentation.ar_preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.data.repository.CartRepository
import com.tokobangunan.buildcraft.data.repository.FurnitureRepository
import com.tokobangunan.buildcraft.domain.ar.ARMeasurementHelper
import com.tokobangunan.buildcraft.domain.ar.ARRoomDetector
import com.tokobangunan.buildcraft.domain.ar.IKEARecommendationEngine
import com.tokobangunan.buildcraft.domain.model.ARCameraPose
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import com.tokobangunan.buildcraft.domain.model.ARWorldPoint
import com.tokobangunan.buildcraft.domain.model.PlacedARFurniture
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.hypot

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
            val newPose = current.cameraPose.copy(cameraHeightM = nextHeight)
            val ratio = (nextHeight / current.cameraHeightM).toFloat()

            val wA1 = current.rulerWorldPointA?.let { it.copy(xM = it.xM * ratio, yM = it.yM * ratio, zM = it.zM * ratio) }
            val wB1 = current.rulerWorldPointB?.let { it.copy(xM = it.xM * ratio, yM = it.yM * ratio, zM = it.zM * ratio) }
            val wA2 = current.rulerWidthWorldPointA?.let { it.copy(xM = it.xM * ratio, yM = it.yM * ratio, zM = it.zM * ratio) }
            val wB2 = current.rulerWidthWorldPointB?.let { it.copy(xM = it.xM * ratio, yM = it.yM * ratio, zM = it.zM * ratio) }

            val newLen = if (wA1 != null && wB1 != null) ARMeasurementHelper.distance3D(wA1, wB1) else current.measuredDistanceM
            val newWid = if (wA2 != null && wB2 != null) ARMeasurementHelper.distance3D(wA2, wB2) else current.measuredWidthM

            reprojectWorldAnchors(
                current.copy(
                    cameraHeightM = nextHeight,
                    cameraPose = newPose,
                    rulerWorldPointA = wA1,
                    rulerWorldPointB = wB1,
                    rulerWidthWorldPointA = wA2,
                    rulerWidthWorldPointB = wB2,
                    measuredDistanceM = newLen,
                    measuredWidthM = newWid
                )
            )
        }
    }

    fun toggleSplitCompare() {
        _uiState.update { it.copy(isSplitCompareActive = !it.isSplitCompareActive) }
    }

    fun setActiveRulerAxis(axis: Int) {
        _uiState.update { state ->
            reprojectWorldAnchors(state.copy(activeRulerAxis = axis.coerceIn(1, 2)))
        }
    }

    /**
     * Dipanggil real-time oleh sensor orientasi 3-DOF (Core / Game Rotation Vector)
     * agar titik, garis penggaris, dan furnitur tetap terkunci di dunia nyata pada 60 FPS.
     */
    fun onOrientationPoseChanged(
        horizonYNorm: Float,
        rollDegrees: Float,
        yawRad: Float,
        pitchRad: Float
    ) {
        _uiState.update { current ->
            if (current.isPlaneLocked) {
                return@update current
            }
            val newPose = ARCameraPose(
                yawRad = yawRad,
                pitchRad = pitchRad,
                rollRad = Math.toRadians(rollDegrees.toDouble()).toFloat(),
                horizonYNorm = horizonYNorm,
                cameraHeightM = current.cameraHeightM
            )
            reprojectWorldAnchors(
                current.copy(
                    adaptiveHorizonYNorm = horizonYNorm,
                    rollDegrees = rollDegrees,
                    yawRad = yawRad,
                    pitchRad = pitchRad,
                    cameraPose = newPose,
                    isTrackingLive = true
                )
            )
        }
    }

    fun updateAdaptiveTracking(
        horizonYNorm: Float,
        rollDegrees: Float,
        yawRad: Float,
        pitchRad: Float,
        wallBrightness: Float,
        floorBrightness: Float,
        dominantSurface: SurfaceType,
        planeConfidence: Float
    ) {
        _uiState.update { current ->
            if (current.isPlaneLocked) {
                current.copy(
                    wallBrightness = wallBrightness,
                    floorBrightness = floorBrightness,
                    isTrackingLive = true
                )
            } else {
                val newPose = ARCameraPose(
                    yawRad = yawRad,
                    pitchRad = pitchRad,
                    rollRad = Math.toRadians(rollDegrees.toDouble()).toFloat(),
                    horizonYNorm = horizonYNorm,
                    cameraHeightM = current.cameraHeightM
                )
                reprojectWorldAnchors(
                    current.copy(
                        adaptiveHorizonYNorm = horizonYNorm,
                        rollDegrees = rollDegrees,
                        yawRad = yawRad,
                        pitchRad = pitchRad,
                        cameraPose = newPose,
                        wallBrightness = wallBrightness,
                        floorBrightness = floorBrightness,
                        detectedDominantSurface = dominantSurface,
                        detectedPlaneConfidence = planeConfidence,
                        isTrackingLive = true
                    )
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

    // ==================== ALUR DETEKSI RUANGAN & KATALOG DATASET NYATA IKEA ====================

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

    fun refreshRecommendations() {
        viewModelScope.launch {
            val allFurniture = furnitureRepository.getAllFurniture().first()
            val state = _uiState.value

            val roomWidth = state.measuredDistanceM ?: 4.0
            val roomLength = state.measuredWidthM ?: 3.0

            val recommended = IKEARecommendationEngine.recommendFurniture(
                detectedRoom = state.detectedRoom,
                activePaintHex = if (state.surfaceType == SurfaceType.DINDING) state.colorHex else "#F8F9FA",
                activeTileHex = if (state.surfaceType == SurfaceType.LANTAI) state.colorHex else "#F4F1EA",
                roomWidthM = roomWidth,
                roomLengthM = roomLength,
                allFurniture = allFurniture
            )

            // Hitung skor kesesuaian untuk seluruh dataset nyata IKEA agar katalog "Tambah Furnitur" juga informatif
            val scoredCatalog = IKEARecommendationEngine.recommendFurniture(
                detectedRoom = RoomType.SEMUA,
                activePaintHex = if (state.surfaceType == SurfaceType.DINDING) state.colorHex else "#F8F9FA",
                activeTileHex = if (state.surfaceType == SurfaceType.LANTAI) state.colorHex else "#F4F1EA",
                roomWidthM = roomWidth,
                roomLengthM = roomLength,
                allFurniture = allFurniture
            )

            _uiState.update {
                it.copy(
                    recommendedFurniture = recommended,
                    allFurnitureCatalog = scoredCatalog,
                    selectedFurniture = if (it.selectedFurniture == null && recommended.isNotEmpty()) recommended.first() else it.selectedFurniture
                )
            }
        }
    }

    // ==================== PENEMPATAN VIRTUAL FURNITURE 3D WORLD-ANCHORED ====================

    fun selectFurnitureForARPlacement(furniture: FurnitureItem) {
        placeRealFurnitureInAR(furniture)
    }

    /**
     * Menempatkan furnitur nyata dari dataset IKEA pada koordinat dunia 3D di lantai AR.
     * Jika item belum ada di adegan, ditambahkan sebagai objek baru pada titik bidik lantai;
     * jika sudah dipilih, memfokuskan kontrol rotasi/geser ke item tersebut.
     */
    fun placeRealFurnitureInAR(
        furniture: FurnitureItem,
        screenNormX: Float = 0.5f,
        screenNormY: Float = 0.72f
    ) {
        _uiState.update { current ->
            val targetY = screenNormY.coerceAtLeast(current.adaptiveHorizonYNorm + 0.08f).coerceIn(0.45f, 0.88f)
            val worldPt = ARMeasurementHelper.unprojectScreenToWorld(screenNormX, targetY, current.cameraPose)
                .copy(yM = -current.cameraHeightM.toFloat())

            // Offset sedikit jika sudah ada item agar tidak menumpuk di titik persis sama
            val offsetIndex = current.placedFurnitureList.size
            val placedWorld = if (offsetIndex > 0) {
                worldPt.copy(xM = worldPt.xM + ((offsetIndex % 3) - 1) * 0.45f)
            } else {
                worldPt
            }

            val instanceId = "${furniture.id}-${UUID.randomUUID().toString().take(6)}"
            val newPlaced = PlacedARFurniture(
                instanceId = instanceId,
                item = furniture,
                worldPosition = placedWorld,
                rotationDegrees = 0f
            )

            reprojectWorldAnchors(
                current.copy(
                    selectedFurniture = furniture,
                    isFurniturePlacementActive = true,
                    furnitureWorldPosition = placedWorld,
                    furnitureRotationDegrees = 0f,
                    placedFurnitureList = current.placedFurnitureList + newPlaced,
                    selectedPlacedFurnitureId = instanceId
                )
            )
        }
    }

    fun selectPlacedFurniture(instanceId: String) {
        _uiState.update { current ->
            val found = current.placedFurnitureList.find { it.instanceId == instanceId } ?: return@update current
            reprojectWorldAnchors(
                current.copy(
                    selectedPlacedFurnitureId = instanceId,
                    selectedFurniture = found.item,
                    furnitureWorldPosition = found.worldPosition,
                    furnitureRotationDegrees = found.rotationDegrees,
                    isFurniturePlacementActive = true
                )
            )
        }
    }

    fun removePlacedFurniture(instanceId: String) {
        _uiState.update { current ->
            val remaining = current.placedFurnitureList.filterNot { it.instanceId == instanceId }
            val nextActive = remaining.lastOrNull()
            reprojectWorldAnchors(
                current.copy(
                    placedFurnitureList = remaining,
                    selectedPlacedFurnitureId = nextActive?.instanceId,
                    selectedFurniture = nextActive?.item ?: current.selectedFurniture,
                    furnitureWorldPosition = nextActive?.worldPosition,
                    furnitureRotationDegrees = nextActive?.rotationDegrees ?: 0f,
                    isFurniturePlacementActive = remaining.isNotEmpty()
                )
            )
        }
    }

    fun moveVirtualFurniture(normX: Float, normY: Float) {
        _uiState.update { current ->
            val clampedX = normX.coerceIn(0.08f, 0.92f)
            val clampedY = normY.coerceAtLeast(current.adaptiveHorizonYNorm + 0.04f).coerceIn(0.40f, 0.92f)
            val worldPt = ARMeasurementHelper.unprojectScreenToWorld(clampedX, clampedY, current.cameraPose)
                .copy(yM = -current.cameraHeightM.toFloat())

            val activeId = current.selectedPlacedFurnitureId
            val updatedList = if (activeId != null) {
                current.placedFurnitureList.map {
                    if (it.instanceId == activeId) it.copy(worldPosition = worldPt) else it
                }
            } else {
                current.placedFurnitureList
            }

            reprojectWorldAnchors(
                current.copy(
                    furniturePlacementOffsetNorm = Pair(clampedX, clampedY),
                    furnitureWorldPosition = worldPt,
                    placedFurnitureList = updatedList
                )
            )
        }
    }

    fun rotateVirtualFurniture(deltaDegrees: Float) {
        _uiState.update { current ->
            val newRot = (current.furnitureRotationDegrees + deltaDegrees) % 360f
            val activeId = current.selectedPlacedFurnitureId
            val updatedList = if (activeId != null) {
                current.placedFurnitureList.map {
                    if (it.instanceId == activeId) it.copy(rotationDegrees = newRot) else it
                }
            } else {
                current.placedFurnitureList
            }
            current.copy(
                furnitureRotationDegrees = newRot,
                placedFurnitureList = updatedList
            )
        }
    }

    fun clearFurniturePlacement() {
        _uiState.update { current ->
            val activeId = current.selectedPlacedFurnitureId
            if (activeId != null && current.placedFurnitureList.size > 1) {
                val remaining = current.placedFurnitureList.filterNot { it.instanceId == activeId }
                val nextActive = remaining.lastOrNull()
                reprojectWorldAnchors(
                    current.copy(
                        placedFurnitureList = remaining,
                        selectedPlacedFurnitureId = nextActive?.instanceId,
                        selectedFurniture = nextActive?.item,
                        furnitureWorldPosition = nextActive?.worldPosition,
                        furnitureRotationDegrees = nextActive?.rotationDegrees ?: 0f,
                        isFurniturePlacementActive = remaining.isNotEmpty()
                    )
                )
            } else {
                current.copy(
                    isFurniturePlacementActive = false,
                    placedFurnitureList = emptyList(),
                    selectedPlacedFurnitureId = null,
                    furnitureWorldPosition = null
                )
            }
        }
    }

    fun addFurnitureToCart(furniture: FurnitureItem) {
        viewModelScope.launch {
            val productAdapter = Product(
                id = furniture.id,
                name = "${furniture.name} - ${furniture.type}",
                brand = "IKEA (${furniture.articleNumber})",
                category = Category.KERAMIK_LANTAI,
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
                notes = "IKEA Art. ${furniture.articleNumber} untuk ${furniture.roomCategory.displayName} (Kecocokan ${furniture.matchScore}%)"
            )
        }
    }

    // ==================== AR VIRTUAL RULER 2-SISI WORLD-ANCHORED & GESTURE ====================

    private var activeDragTarget: String? = null // "SPLIT", "A1", "B1", "A2", "B2", "FURNITURE"

    /**
     * Menandai titik penggaris tepat pada posisi reticle bidik kamera di tengah layar.
     * Memudahkan pengguna mengukur dengan mengarahkan kamera dari titik A ke titik B.
     */
    fun markPointAtReticle() {
        val reticle = _uiState.value.aimReticleNorm
        onScreenTappedForRuler(reticle.first, reticle.second)
    }

    fun onScreenTapped(normalizedX: Float, normalizedY: Float) {
        val state = _uiState.value
        val x = normalizedX.coerceIn(0.03f, 0.97f)
        val y = normalizedY.coerceIn(0.10f, 0.90f)
        if (state.isFurniturePlacementActive) {
            // Cek apakah menyentuh salah satu furnitur yang sudah ditempatkan
            val tappedItem = state.placedFurnitureList.minByOrNull { placed ->
                val proj = ARMeasurementHelper.projectWorldToScreen(placed.worldPosition, state.cameraPose)
                hypot((x - proj.normX).toDouble(), (y - proj.normY).toDouble())
            }
            val hitDist = tappedItem?.let {
                val proj = ARMeasurementHelper.projectWorldToScreen(it.worldPosition, state.cameraPose)
                hypot((x - proj.normX).toDouble(), (y - proj.normY).toDouble())
            } ?: 999.0

            if (tappedItem != null && hitDist < 0.08 && tappedItem.instanceId != state.selectedPlacedFurnitureId) {
                selectPlacedFurniture(tappedItem.instanceId)
            } else {
                moveVirtualFurniture(x, y)
            }
        } else {
            onScreenTappedForRuler(x, y)
        }
    }

    fun onDragStart(normalizedX: Float, normalizedY: Float) {
        val state = _uiState.value
        val x = normalizedX.coerceIn(0.03f, 0.97f)
        val y = normalizedY.coerceIn(0.10f, 0.90f)

        if (state.isSplitCompareActive && kotlin.math.abs(x - state.splitPositionNorm) <= 0.085f) {
            activeDragTarget = "SPLIT"
            _uiState.update { it.copy(splitPositionNorm = x.coerceIn(0.08f, 0.92f)) }
            return
        }

        if (state.isFurniturePlacementActive) {
            // Jika drag dekat salah satu furnitur lain, pilih dulu furnitur itu
            val nearestFurn = state.placedFurnitureList.minByOrNull { placed ->
                val proj = ARMeasurementHelper.projectWorldToScreen(placed.worldPosition, state.cameraPose)
                hypot((x - proj.normX).toDouble(), (y - proj.normY).toDouble())
            }
            if (nearestFurn != null) {
                val proj = ARMeasurementHelper.projectWorldToScreen(nearestFurn.worldPosition, state.cameraPose)
                if (hypot((x - proj.normX).toDouble(), (y - proj.normY).toDouble()) <= 0.14) {
                    selectPlacedFurniture(nearestFurn.instanceId)
                }
            }
            activeDragTarget = "FURNITURE"
            moveVirtualFurniture(x, y)
            return
        }

        val hitRadius = 0.095
        val candidates = listOfNotNull(
            state.rulerPointA?.let { "A1" to hypot((x - it.first).toDouble(), (y - it.second).toDouble()) },
            state.rulerPointB?.let { "B1" to hypot((x - it.first).toDouble(), (y - it.second).toDouble()) },
            state.rulerWidthPointA?.let { "A2" to hypot((x - it.first).toDouble(), (y - it.second).toDouble()) },
            state.rulerWidthPointB?.let { "B2" to hypot((x - it.first).toDouble(), (y - it.second).toDouble()) }
        )
        val nearest = candidates.minByOrNull { it.second }

        if (nearest != null && nearest.second <= hitRadius) {
            activeDragTarget = nearest.first
            updateRulerPinWorld(nearest.first, x, y)
        } else {
            val worldStart = ARMeasurementHelper.unprojectScreenToWorld(x, y, state.cameraPose)
            if (state.activeRulerAxis == 1) {
                activeDragTarget = "B1"
                _uiState.update { s ->
                    reprojectWorldAnchors(
                        s.copy(
                            rulerWorldPointA = worldStart,
                            rulerWorldPointB = worldStart,
                            measuredDistanceM = 0.0
                        )
                    )
                }
            } else {
                activeDragTarget = "B2"
                _uiState.update { s ->
                    reprojectWorldAnchors(
                        s.copy(
                            rulerWidthWorldPointA = worldStart,
                            rulerWidthWorldPointB = worldStart,
                            measuredWidthM = 0.0
                        )
                    )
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
            "A1", "B1", "A2", "B2" -> updateRulerPinWorld(activeDragTarget!!, x, y)
        }
    }

    fun onDragEnd() {
        if (activeDragTarget != null) {
            activeDragTarget = null
            refreshRecommendations()
        }
    }

    private fun updateRulerPinWorld(pin: String, x: Float, y: Float) {
        _uiState.update { state ->
            val worldPt = ARMeasurementHelper.unprojectScreenToWorld(x, y, state.cameraPose)
            when (pin) {
                "A1", "B1" -> {
                    val newWA = if (pin == "A1") worldPt else state.rulerWorldPointA
                    val newWB = if (pin == "B1") worldPt else state.rulerWorldPointB
                    val dist = if (newWA != null && newWB != null) ARMeasurementHelper.distance3D(newWA, newWB) else null
                    reprojectWorldAnchors(
                        state.copy(
                            rulerWorldPointA = newWA,
                            rulerWorldPointB = newWB,
                            measuredDistanceM = dist
                        )
                    )
                }
                else -> {
                    val newWA = if (pin == "A2") worldPt else state.rulerWidthWorldPointA
                    val newWB = if (pin == "B2") worldPt else state.rulerWidthWorldPointB
                    val dist = if (newWA != null && newWB != null) ARMeasurementHelper.distance3D(newWA, newWB) else null
                    reprojectWorldAnchors(
                        state.copy(
                            rulerWidthWorldPointA = newWA,
                            rulerWidthWorldPointB = newWB,
                            measuredWidthM = dist
                        )
                    )
                }
            }
        }
    }

    private fun onScreenTappedForRuler(normalizedX: Float, normalizedY: Float) {
        _uiState.update { state ->
            val tappedWorld = ARMeasurementHelper.unprojectScreenToWorld(normalizedX, normalizedY, state.cameraPose)
            val updated = if (state.activeRulerAxis == 1) {
                if (state.rulerWorldPointA == null) {
                    state.copy(rulerWorldPointA = tappedWorld, rulerWorldPointB = null, measuredDistanceM = null)
                } else if (state.rulerWorldPointB == null) {
                    val wA = state.rulerWorldPointA
                    val distance = ARMeasurementHelper.distance3D(wA, tappedWorld)
                    state.copy(rulerWorldPointB = tappedWorld, measuredDistanceM = distance)
                } else {
                    val pA = state.rulerPointA
                    val pB = state.rulerPointB
                    val hitRadius = 0.095
                    val distA = pA?.let { hypot((normalizedX - it.first).toDouble(), (normalizedY - it.second).toDouble()) } ?: 99.0
                    val distB = pB?.let { hypot((normalizedX - it.first).toDouble(), (normalizedY - it.second).toDouble()) } ?: 99.0
                    when {
                        distA <= hitRadius && distA <= distB -> {
                            val d = ARMeasurementHelper.distance3D(tappedWorld, state.rulerWorldPointB)
                            state.copy(rulerWorldPointA = tappedWorld, measuredDistanceM = d)
                        }
                        distB <= hitRadius -> {
                            val d = ARMeasurementHelper.distance3D(state.rulerWorldPointA, tappedWorld)
                            state.copy(rulerWorldPointB = tappedWorld, measuredDistanceM = d)
                        }
                        else -> state.copy(rulerWorldPointA = tappedWorld, rulerWorldPointB = null, measuredDistanceM = null)
                    }
                }
            } else {
                if (state.rulerWidthWorldPointA == null) {
                    state.copy(rulerWidthWorldPointA = tappedWorld, rulerWidthWorldPointB = null, measuredWidthM = null)
                } else if (state.rulerWidthWorldPointB == null) {
                    val wA = state.rulerWidthWorldPointA
                    val distance = ARMeasurementHelper.distance3D(wA, tappedWorld)
                    state.copy(rulerWidthWorldPointB = tappedWorld, measuredWidthM = distance)
                } else {
                    val pA = state.rulerWidthPointA
                    val pB = state.rulerWidthPointB
                    val hitRadius = 0.095
                    val distA = pA?.let { hypot((normalizedX - it.first).toDouble(), (normalizedY - it.second).toDouble()) } ?: 99.0
                    val distB = pB?.let { hypot((normalizedX - it.first).toDouble(), (normalizedY - it.second).toDouble()) } ?: 99.0
                    when {
                        distA <= hitRadius && distA <= distB -> {
                            val d = ARMeasurementHelper.distance3D(tappedWorld, state.rulerWidthWorldPointB)
                            state.copy(rulerWidthWorldPointA = tappedWorld, measuredWidthM = d)
                        }
                        distB <= hitRadius -> {
                            val d = ARMeasurementHelper.distance3D(state.rulerWidthWorldPointA, tappedWorld)
                            state.copy(rulerWidthWorldPointB = tappedWorld, measuredWidthM = d)
                        }
                        else -> state.copy(rulerWidthWorldPointA = tappedWorld, rulerWidthWorldPointB = null, measuredWidthM = null)
                    }
                }
            }
            reprojectWorldAnchors(updated)
        }
        refreshRecommendations()
    }

    /**
     * Memproyeksikan ulang seluruh jangkar 3D dunia (titik A/B, furnitur, & titik bidik tengah)
     * ke koordinat layar 2D sesuai pose kamera terbaru.
     */
    private fun reprojectWorldAnchors(state: ARPreviewState): ARPreviewState {
        val pose = state.cameraPose

        val pA1 = state.rulerWorldPointA?.let {
            val p = ARMeasurementHelper.projectWorldToScreen(it, pose)
            Pair(p.normX, p.normY)
        }
        val pB1 = state.rulerWorldPointB?.let {
            val p = ARMeasurementHelper.projectWorldToScreen(it, pose)
            Pair(p.normX, p.normY)
        }
        val pA2 = state.rulerWidthWorldPointA?.let {
            val p = ARMeasurementHelper.projectWorldToScreen(it, pose)
            Pair(p.normX, p.normY)
        }
        val pB2 = state.rulerWidthWorldPointB?.let {
            val p = ARMeasurementHelper.projectWorldToScreen(it, pose)
            Pair(p.normX, p.normY)
        }

        val activeFurnNorm = state.furnitureWorldPosition?.let {
            val p = ARMeasurementHelper.projectWorldToScreen(it, pose)
            Pair(p.normX, p.normY)
        } ?: state.furniturePlacementOffsetNorm

        val aimWorld = ARMeasurementHelper.unprojectScreenToWorld(
            state.aimReticleNorm.first,
            state.aimReticleNorm.second,
            pose
        )

        val liveDist: Double? = when {
            state.activeRulerAxis == 1 && state.rulerWorldPointA != null && state.rulerWorldPointB == null ->
                ARMeasurementHelper.distance3D(state.rulerWorldPointA, aimWorld)
            state.activeRulerAxis == 2 && state.rulerWidthWorldPointA != null && state.rulerWidthWorldPointB == null ->
                ARMeasurementHelper.distance3D(state.rulerWidthWorldPointA, aimWorld)
            else -> null
        }

        return state.copy(
            rulerPointA = pA1,
            rulerPointB = pB1,
            rulerWidthPointA = pA2,
            rulerWidthPointB = pB2,
            furniturePlacementOffsetNorm = activeFurnNorm,
            aimTargetWorldPoint = aimWorld,
            liveAimDistanceM = liveDist
        )
    }

    fun resetRuler() {
        _uiState.update { state ->
            reprojectWorldAnchors(
                state.copy(
                    activeRulerAxis = 1,
                    rulerPointA = null,
                    rulerPointB = null,
                    rulerWorldPointA = null,
                    rulerWorldPointB = null,
                    measuredDistanceM = null,
                    rulerWidthPointA = null,
                    rulerWidthPointB = null,
                    rulerWidthWorldPointA = null,
                    rulerWidthWorldPointB = null,
                    measuredWidthM = null,
                    liveAimDistanceM = null
                )
            )
        }
        refreshRecommendations()
    }
}
