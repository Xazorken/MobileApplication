package com.tokobangunan.buildcraft.domain.model

import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType

/**
 * Titik koordinat fisik 3D dalam ruang dunia (satuan meter) relatif terhadap posisi kamera awal.
 * - xM: lateral (+ kanan, - kiri)
 * - yM: vertikal (+ atas, - bawah; bidang lantai berada pada yM = -cameraHeightM)
 * - zM: kedalaman (+ depan arah kamera)
 */
data class ARWorldPoint(
    val xM: Float,
    val yM: Float,
    val zM: Float
)

/**
 * Pose orientasi kamera 3D real-time dari Sensor Fusion (Yaw, Pitch, Roll, Horizon, Tinggi HP).
 */
data class ARCameraPose(
    val yawRad: Float = 0f,
    val pitchRad: Float = -0.15f,
    val rollRad: Float = 0f,
    val horizonYNorm: Float = 0.44f,
    val cameraHeightM: Double = 1.40
)

/**
 * Item furnitur nyata IKEA yang ditempatkan di koordinat 3D lantai AR.
 */
data class PlacedARFurniture(
    val instanceId: String,
    val item: FurnitureItem,
    val worldPosition: ARWorldPoint,
    val rotationDegrees: Float = 0f
)

/**
 * State visualizer preview AR real-time di atas feed kamera.
 * Mendukung:
 * - World-space 3D anchoring agar titik penggaris, garis ukur, dan furnitur mengikuti pergerakan & jarak kamera
 * - Deteksi adaptif tembok vs lantai secara real-time (Sensor Fusion + Vision)
 * - Kunci bidang (Plane Lock), Before/After Split Compare, penggaris 2-sisi (Panjang x Lebar)
 * - Penempatan multi-furnitur dari dataset IKEA nyata
 */
data class ARPreviewState(
    val selectedProduct: Product? = null,
    val surfaceType: SurfaceType = SurfaceType.LANTAI,
    val colorHex: String = "#E2D9C8",
    val wallColorHex: String = "#E8EEF2",
    val floorColorHex: String = "#E2D9C8",
    val tileWidthCm: Int = 60,
    val tileLengthCm: Int = 60,
    val groutWidthMm: Float = 2.5f,
    val isSimulationActive: Boolean = true,
    val isAdaptiveDualMode: Boolean = true,
    val opacity: Float = 0.85f,
    val texturePattern: String = "Marble",
    val detectedPlaneConfidence: Float = 0.92f,

    // Parameter Adaptive Tracking Real-Time (Sensor 3-DOF + CameraX Vision)
    val adaptiveHorizonYNorm: Float = 0.44f,
    val rollDegrees: Float = 0f,
    val yawRad: Float = 0f,
    val pitchRad: Float = -0.15f,
    val cameraPose: ARCameraPose = ARCameraPose(),
    val detectedDominantSurface: SurfaceType = SurfaceType.LANTAI,
    val wallBrightness: Float = 0.55f,
    val floorBrightness: Float = 0.55f,
    val isTrackingLive: Boolean = false,

    // Plane Lock & Kalibrasi Tinggi Kamera
    val isPlaneLocked: Boolean = false,
    val cameraHeightM: Double = 1.40,

    // Mode Perbandingan Before / After (Tirai Geser Live)
    val isSplitCompareActive: Boolean = false,
    val splitPositionNorm: Float = 0.5f,

    // Deteksi Ruangan AR & Rekomendasi + Katalog Lengkap Dataset IKEA Nyata
    val detectedRoom: RoomType = RoomType.RUANG_TAMU,
    val detectedRoomConfidence: Float = 0.94f,
    val detectedRoomFeatures: String = "Bidang lantai luas & dinding utama terdeteksi (Ruang Tamu)",
    val recommendedFurniture: List<FurnitureItem> = emptyList(),
    val allFurnitureCatalog: List<FurnitureItem> = emptyList(),
    val selectedFurniture: FurnitureItem? = null,

    // Penempatan Virtual Furniture 3D World-Anchored di AR (Mendukung Multi-Furnitur)
    val isFurniturePlacementActive: Boolean = false,
    val furniturePlacementOffsetNorm: Pair<Float, Float> = Pair(0.5f, 0.72f),
    val furnitureWorldPosition: ARWorldPoint? = null,
    val furnitureRotationDegrees: Float = 0f,
    val placedFurnitureList: List<PlacedARFurniture> = emptyList(),
    val selectedPlacedFurnitureId: String? = null,

    // AR Virtual Ruler 2-Sisi World-Anchored (Panjang & Lebar + Live Aim Preview)
    val activeRulerAxis: Int = 1, // 1 = Panjang, 2 = Lebar
    val rulerPointA: Pair<Float, Float>? = null,
    val rulerPointB: Pair<Float, Float>? = null,
    val rulerWorldPointA: ARWorldPoint? = null,
    val rulerWorldPointB: ARWorldPoint? = null,
    val measuredDistanceM: Double? = null,
    val rulerWidthPointA: Pair<Float, Float>? = null,
    val rulerWidthPointB: Pair<Float, Float>? = null,
    val rulerWidthWorldPointA: ARWorldPoint? = null,
    val rulerWidthWorldPointB: ARWorldPoint? = null,
    val measuredWidthM: Double? = null,
    val aimReticleNorm: Pair<Float, Float> = Pair(0.5f, 0.62f),
    val aimTargetWorldPoint: ARWorldPoint? = null,
    val liveAimDistanceM: Double? = null
)
