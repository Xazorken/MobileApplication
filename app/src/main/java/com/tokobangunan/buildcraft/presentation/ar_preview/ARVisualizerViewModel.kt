package com.tokobangunan.buildcraft.presentation.ar_preview

import androidx.lifecycle.ViewModel
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.ar.ARMeasurementHelper
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ARVisualizerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ARPreviewState())
    val uiState: StateFlow<ARPreviewState> = _uiState.asStateFlow()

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
    }

    fun toggleSurfaceType(surfaceType: SurfaceType) {
        _uiState.update { it.copy(surfaceType = surfaceType) }
    }

    fun updateColor(hex: String) {
        _uiState.update { it.copy(colorHex = hex) }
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

    // Penempatan titik AR Virtual Ruler saat user menyentuh layar kamera
    fun onScreenTappedForRuler(normalizedX: Float, normalizedY: Float) {
        _uiState.update { state ->
            if (state.rulerPointA == null) {
                state.copy(rulerPointA = Pair(normalizedX, normalizedY), rulerPointB = null, measuredDistanceM = null)
            } else if (state.rulerPointB == null) {
                val pA = state.rulerPointA
                val distance = ARMeasurementHelper.estimatePhysicalDistance(pA.first, pA.second, normalizedX, normalizedY)
                state.copy(rulerPointB = Pair(normalizedX, normalizedY), measuredDistanceM = distance)
            } else {
                // Reset dan pasang titik baru
                state.copy(rulerPointA = Pair(normalizedX, normalizedY), rulerPointB = null, measuredDistanceM = null)
            }
        }
    }

    fun resetRuler() {
        _uiState.update { it.copy(rulerPointA = null, rulerPointB = null, measuredDistanceM = null) }
    }
}
