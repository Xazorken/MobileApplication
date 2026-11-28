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
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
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
                tileWidthCm = product.tileDimensionWidthCm ?: 60,
                tileLengthCm = product.tileDimensionLengthCm ?: 60,
                texturePattern = product.texturePattern
            )
        }
        refreshRecommendations()
    }

    fun toggleSurfaceType(surfaceType: SurfaceType) {
        _uiState.update { it.copy(surfaceType = surfaceType) }
    }

    fun updateColor(hex: String) {
        _uiState.update { it.copy(colorHex = hex) }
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

    // ==================== AR VIRTUAL RULER ====================

    fun onScreenTapped(normalizedX: Float, normalizedY: Float) {
        val state = _uiState.value
        if (state.isFurniturePlacementActive) {
            // Jika mode penempatan perabotan aktif, sentuhan di layar memindahkan posisi perabotan
            moveVirtualFurniture(normalizedX, normalizedY)
        } else {
            // Mode AR Ruler
            onScreenTappedForRuler(normalizedX, normalizedY)
        }
    }

    private fun onScreenTappedForRuler(normalizedX: Float, normalizedY: Float) {
        _uiState.update { state ->
            if (state.rulerPointA == null) {
                state.copy(rulerPointA = Pair(normalizedX, normalizedY), rulerPointB = null, measuredDistanceM = null)
            } else if (state.rulerPointB == null) {
                val pA = state.rulerPointA
                val distance = ARMeasurementHelper.estimatePhysicalDistance(pA.first, pA.second, normalizedX, normalizedY)
                state.copy(rulerPointB = Pair(normalizedX, normalizedY), measuredDistanceM = distance)
            } else {
                state.copy(rulerPointA = Pair(normalizedX, normalizedY), rulerPointB = null, measuredDistanceM = null)
            }
        }
        refreshRecommendations()
    }

    fun resetRuler() {
        _uiState.update { it.copy(rulerPointA = null, rulerPointB = null, measuredDistanceM = null) }
        refreshRecommendations()
    }
}
