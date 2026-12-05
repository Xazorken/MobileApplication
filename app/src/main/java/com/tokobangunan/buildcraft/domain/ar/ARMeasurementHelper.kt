package com.tokobangunan.buildcraft.domain.ar

import java.util.Locale
import kotlin.math.atan
import kotlin.math.hypot
import kotlin.math.tan

/**
 * Helper pengukur dimensi ruangan virtual menggunakan 2 titik acuan kamera (AR Virtual Ruler).
 * Menggunakan proyeksi 3D Ray-Plane Intersection berbasis garis horizon adaptif (pitch kamera)
 * dan sudut pandang lensa (FOV), sehingga jarak di lantai dekat maupun jauh tetap akurat secara perspektif.
 */
object ARMeasurementHelper {

    private const val DEFAULT_CAMERA_HEIGHT_M = 1.35 // Rata-rata tinggi pegangan HP saat berdiri (meter)
    private const val HALF_VFOV_RAD = 0.5061455      // ~29 deg (Vertical FOV ~58 deg)
    private const val HALF_HFOV_RAD = 0.3665191      // ~21 deg (Portrait Horizontal FOV ~42 deg)

    /**
     * Memproyeksikan koordinat layar ternormalisasi (x, y in [0..1]) ke koordinat fisik 2D pada bidang lantai (meter)
     * menggunakan garis horizon adaptif real-time.
     */
    fun projectScreenPointToPlane(
        normX: Float,
        normY: Float,
        horizonYNorm: Float,
        cameraHeightM: Double = DEFAULT_CAMERA_HEIGHT_M
    ): Pair<Double, Double> {
        val tanHalfV = tan(HALF_VFOV_RAD)
        val tanHalfH = tan(HALF_HFOV_RAD)

        val dxNorm = (normX - 0.5f) / 0.5f
        val tanAlphaX = dxNorm * tanHalfH

        val dyFromHorizon = normY - horizonYNorm

        return if (dyFromHorizon > 0.03f) {
            // Titik berada di bidang LANTAI (di bawah garis horizon)
            val tanAlphaY = (dyFromHorizon / 0.5f) * tanHalfV
            // Jarak horizontal ke depan (Z) dari proyeksi tinggi kamera ke sudut pandang bawah
            val zForwardM = (cameraHeightM / tanAlphaY).coerceIn(0.45, 9.5)
            val xLateralM = zForwardM * tanAlphaX
            Pair(xLateralM, zForwardM)
        } else {
            // Titik berada di bidang TEMBOK (di atas atau tepat di garis horizon)
            val wallDistanceM = 2.6
            val xLateralM = wallDistanceM * tanAlphaX
            val yVerticalM = wallDistanceM * ((-dyFromHorizon / 0.5f) * tanHalfV)
            Pair(xLateralM, yVerticalM)
        }
    }

    /**
     * Mengestimasi jarak fisik (meter) antara 2 titik layar [0..1]
     * dengan memperhitungkan garis horizon adaptif untuk perspektif lantai vs tembok.
     */
    fun estimatePhysicalDistance(
        pAX: Float, pAY: Float,
        pBX: Float, pBY: Float,
        horizonYNorm: Float = 0.44f,
        cameraHeightM: Double = DEFAULT_CAMERA_HEIGHT_M
    ): Double {
        val posA = projectScreenPointToPlane(pAX, pAY, horizonYNorm, cameraHeightM)
        val posB = projectScreenPointToPlane(pBX, pBY, horizonYNorm, cameraHeightM)

        val distM = hypot(posB.first - posA.first, posB.second - posA.second)
            .coerceIn(0.05, 15.0)

        return String.format(Locale.US, "%.2f", distM).toDoubleOrNull() ?: 1.00
    }
}
