package com.tokobangunan.buildcraft.domain.ar

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Sinar dari kamera melalui titik ketukan di layar, dan perpotongannya dengan bidang lantai.
 *
 * Poligon lantai ARCore biasanya berhenti beberapa sentimeter sebelum dinding, sehingga ketukan
 * tepat di garis pertemuan lantai–dinding bisa luput dari hit test. Bidang lantai sendiri datar
 * dan horizontal, jadi titiknya tetap bisa dihitung: potongkan sinar kamera dengan bidang
 * y = tinggi lantai. Semua koordinat dalam meter, ruang dunia ARCore (Y ke atas).
 */
object FloorRay {

    /** Piksel view → koordinat NDC OpenGL (x ke kanan, y ke atas, rentang −1…1); null bila ukuran 0. */
    fun toNdc(xPx: Float, yPx: Float, widthPx: Int, heightPx: Int): FloatArray? {
        if (widthPx <= 0 || heightPx <= 0) return null
        return floatArrayOf(2f * xPx / widthPx - 1f, 1f - 2f * yPx / heightPx)
    }

    /**
     * Arah sinar di ruang kamera OpenGL (−Z ke depan) untuk titik NDC, dari matriks proyeksi
     * perspektif column-major 4×4 seperti hasil `Camera.getProjectionMatrix` ARCore.
     *
     * Titik di kedalaman z = −1 diproyeksikan menjadi
     * `x_ndc·w = m0·x + m4·y − m8 + m12` dan `y_ndc·w = m1·x + m5·y − m9 + m13` dengan `w = m15 − m11`,
     * lalu sistem 2×2 itu diselesaikan untuk (x, y). Null bila matriks bukan perspektif yang valid.
     */
    fun cameraDirection(ndcX: Float, ndcY: Float, projection: FloatArray): FloatArray? {
        require(projection.size >= 16) { "Matriks proyeksi harus 4×4" }
        // Hanya proyeksi perspektif (w = −z) yang punya satu titik asal sinar di kamera.
        if (projection[11] > -EPSILON) return null
        val w = projection[15] - projection[11]
        if (w <= EPSILON) return null
        val m0 = projection[0]
        val m1 = projection[1]
        val m4 = projection[4]
        val m5 = projection[5]
        val bx = ndcX * w + projection[8] - projection[12]
        val by = ndcY * w + projection[9] - projection[13]
        val det = m0 * m5 - m4 * m1
        if (abs(det) < EPSILON) return null
        return floatArrayOf((bx * m5 - m4 * by) / det, (m0 * by - m1 * bx) / det, -1f)
    }

    /**
     * Titik tempat sinar dari [origin] searah [direction] menembus bidang horizontal y = [planeY].
     * Null bila sinar mendatar atau naik, bidangnya di belakang/atas kamera, atau jaraknya
     * melebihi [maxDistanceM].
     */
    fun intersectHorizontal(
        origin: FloatArray,
        direction: FloatArray,
        planeY: Float,
        maxDistanceM: Float,
    ): FloatArray? {
        val length = sqrt(direction[0] * direction[0] + direction[1] * direction[1] + direction[2] * direction[2])
        if (length < EPSILON) return null
        val dx = direction[0] / length
        val dy = direction[1] / length
        val dz = direction[2] / length
        // Sinar harus menurun; sinar mendatar baru menyentuh lantai di jarak tak hingga.
        if (dy > -MIN_DOWNWARD) return null
        val distance = (planeY - origin[1]) / dy
        if (distance <= 0f || distance > maxDistanceM) return null
        return floatArrayOf(origin[0] + dx * distance, planeY, origin[2] + dz * distance)
    }

    /**
     * Titik dalam koordinat lokal plane (sumbu X & Z sebidang lantai) berada di dalam persegi
     * batas plane ([extentXM] × [extentZM], berpusat di pusat plane) yang diperlebar [marginM]
     * di setiap sisi.
     */
    fun isNearExtents(localX: Float, localZ: Float, extentXM: Float, extentZM: Float, marginM: Float): Boolean =
        abs(localX) <= extentXM / 2f + marginM && abs(localZ) <= extentZM / 2f + marginM

    private const val EPSILON = 1e-6f

    /** Sinar harus menurun minimal ±0,6° agar titiknya tidak meloncat jauh karena getaran kecil. */
    private const val MIN_DOWNWARD = 0.01f
}
