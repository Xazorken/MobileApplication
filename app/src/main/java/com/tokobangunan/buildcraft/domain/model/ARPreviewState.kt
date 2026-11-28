package com.tokobangunan.buildcraft.domain.model

import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType

/**
 * State visualizer preview AR real-time di atas feed kamera.
 * Mendukung simulasi warna cat, pola keramik, AR ruler, dan penempatan perabotan virtual 3D dari dataset IKEA.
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

    // Deteksi Ruangan AR & Rekomendasi Perabotan IKEA
    val detectedRoom: RoomType = RoomType.RUANG_TAMU,
    val detectedRoomConfidence: Float = 0.94f,
    val detectedRoomFeatures: String = "Bidang lantai luas & dinding utama terdeteksi (Ruang Tamu)",
    val recommendedFurniture: List<FurnitureItem> = emptyList(),
    val selectedFurniture: FurnitureItem? = null,

    // Penempatan Virtual Furniture 3D di AR
    val isFurniturePlacementActive: Boolean = false,
    val furniturePlacementOffsetNorm: Pair<Float, Float> = Pair(0.5f, 0.68f), // Posisi normalisasi (x, y) di layar
    val furnitureRotationDegrees: Float = 0f,

    // AR Virtual Ruler coordinates (persentase layar x, y)
    val rulerPointA: Pair<Float, Float>? = null,
    val rulerPointB: Pair<Float, Float>? = null,
    val measuredDistanceM: Double? = null
)
