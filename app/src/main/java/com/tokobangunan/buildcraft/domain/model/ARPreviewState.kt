package com.tokobangunan.buildcraft.domain.model

import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.SurfaceType

/**
 * State visualizer preview AR real-time di atas feed kamera.
 */
data class ARPreviewState(
    val selectedProduct: Product? = null,
    val surfaceType: SurfaceType = SurfaceType.LANTAI,
    val colorHex: String = "#E2D9C8",
    val tileWidthCm: Int = 60,
    val tileLengthCm: Int = 60,
    val groutWidthMm: Float = 2.5f,
    val isSimulationActive: Boolean = true,
    val opacity: Float = 0.85f,
    val texturePattern: String = "Marble",
    val detectedPlaneConfidence: Float = 0.92f,
    // AR Virtual Ruler coordinates (persentase layar x, y)
    val rulerPointA: Pair<Float, Float>? = null,
    val rulerPointB: Pair<Float, Float>? = null,
    val measuredDistanceM: Double? = null
)
