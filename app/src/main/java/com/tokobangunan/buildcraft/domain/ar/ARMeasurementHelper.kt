package com.tokobangunan.buildcraft.domain.ar

import kotlin.math.hypot

/**
 * Helper pengukur dimensi ruangan virtual menggunakan 2 titik acuan kamera (AR Virtual Ruler).
 */
object ARMeasurementHelper {

    /**
     * Mengestimasi jarak fisik (meter) dari 2 titik persentase layar [0..1]
     * berdasarkan estimasi sudut pandang kamera (FOV) dan jarak rata-rata pengguna ke bidang (2.2 meter).
     */
    fun estimatePhysicalDistance(
        pAX: Float, pAY: Float,
        pBX: Float, pBY: Float,
        estimatedPlaneDistanceM: Double = 2.2
    ): Double {
        val deltaNormX = (pBX - pAX)
        val deltaNormY = (pBY - pAY)
        val pixelDistNormalized = hypot(deltaNormX.toDouble(), deltaNormY.toDouble())

        // Horizontal Field of View smartphone rata-rata ~65 derajat -> 1.25x faktor skala pada 2.2m
        val physicalWidthAtDistance = estimatedPlaneDistanceM * 1.25
        val calculatedDistance = pixelDistNormalized * physicalWidthAtDistance

        return String.format("%.2f", calculatedDistance).replace(",", ".").toDoubleOrNull() ?: 2.50
    }
}
