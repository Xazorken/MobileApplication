package com.tokobangunan.buildcraft.domain.model

import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType

/**
 * State visualizer preview AR real-time di atas feed kamera.
 * Mendukung deteksi adaptif tembok vs lantai secara real-time (Sensor Fusion + Vision),
 * kunci bidang (Plane Lock), perbandingan Before/After, penggaris 2-sisi (Panjang x Lebar),
 * serta proyeksi perabotan virtual 3D IKEA sesuai kategori.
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
    val isAdaptiveDualMode: Boolean = true, // Otomatis deteksi & render Tembok + Lantai sekaligus
    val opacity: Float = 0.85f,
    val texturePattern: String = "Marble",
    val detectedPlaneConfidence: Float = 0.92f,

    // Parameter Adaptive Tracking Real-Time (Sensor + CameraX Vision)
    val adaptiveHorizonYNorm: Float = 0.44f, // Posisi batas tembok-lantai ternormalisasi (0.0 atas - 1.0 bawah)
    val rollDegrees: Float = 0f,             // Kemiringan horizon kamera (derajat)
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

    // Deteksi Ruangan AR & Rekomendasi Perabotan IKEA
    val detectedRoom: RoomType = RoomType.RUANG_TAMU,
    val detectedRoomConfidence: Float = 0.94f,
    val detectedRoomFeatures: String = "Bidang lantai luas & dinding utama terdeteksi (Ruang Tamu)",
    val recommendedFurniture: List<FurnitureItem> = emptyList(),
    val selectedFurniture: FurnitureItem? = null,

    // Penempatan Virtual Furniture 3D di AR
    val isFurniturePlacementActive: Boolean = false,
    val furniturePlacementOffsetNorm: Pair<Float, Float> = Pair(0.5f, 0.72f),
    val furnitureRotationDegrees: Float = 0f,

    // Penempatan perabot 3D ARCore (Fase 3): banyak perabot, masing-masing dengan anchor sendiri.
    /** Seluruh katalog perabot beserta skor kecocokan untuk ruangan aktif (pemilih perabot). */
    val furnitureCatalog: List<FurnitureItem> = emptyList(),
    /** Perabot yang akan ditaruh pada ketukan berikutnya; null = ketukan tidak menaruh apa pun. */
    val armedFurniture: FurnitureItem? = null,
    val placedFurniture: List<PlacedFurniture> = emptyList(),
    val selectedPlacementId: Long? = null,
    /** Pesan ketukan yang gagal menaruh perabot (mis. bukan lantai); null = tidak ada. */
    val furniturePlacementIssue: String? = null,

    // AR Virtual Ruler 2-Sisi: Sisi 1 (Panjang) & Sisi 2 (Lebar)
    val activeRulerAxis: Int = 1, // 1 = Panjang, 2 = Lebar
    val rulerPointA: Pair<Float, Float>? = null,
    val rulerPointB: Pair<Float, Float>? = null,
    val measuredDistanceM: Double? = null,
    val rulerWidthPointA: Pair<Float, Float>? = null,
    val rulerWidthPointB: Pair<Float, Float>? = null,
    val measuredWidthM: Double? = null,

    // Sesi ARCore / ARSceneView: mesin aktif, plane terdeteksi, Depth API, dinding manual
    val arSession: ArSessionState = ArSessionState()
)
