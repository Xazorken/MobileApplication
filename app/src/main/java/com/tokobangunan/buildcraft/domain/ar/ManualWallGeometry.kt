package com.tokobangunan.buildcraft.domain.ar

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Dinding virtual dari mode "Tentukan dinding manual": pengguna mengetuk dua titik di garis
 * pertemuan lantai–dinding pada plane lantai, lalu dibuat bidang vertikal di atas garis itu.
 * Koordinat dunia ARCore: meter, sumbu Y ke atas.
 *
 * @property centerX titik tengah garis dasar dinding (di lantai), sumbu X.
 * @property centerY ketinggian lantai di titik tengah.
 * @property centerZ titik tengah garis dasar dinding, sumbu Z.
 * @property widthM lebar dinding = jarak horizontal kedua titik.
 * @property heightM tinggi bidang yang digambar.
 * @property yawRad rotasi pada sumbu Y sehingga sumbu X lokal mengarah dari titik pertama ke
 *   titik kedua (konvensi tangan kanan, sama dengan ARCore).
 */
data class ManualWall(
    val centerX: Float,
    val centerY: Float,
    val centerZ: Float,
    val widthM: Float,
    val heightM: Float,
    val yawRad: Float,
) {
    /** Kuaternion (x, y, z, w) untuk `com.google.ar.core.Pose`. */
    fun rotationQuaternion(): FloatArray = ManualWallGeometry.yawQuaternion(yawRad)
}

sealed interface ManualWallResult {
    data class Created(val wall: ManualWall) : ManualWallResult

    /** Kedua titik terlalu dekat — biasanya ketukan ganda atau tidak sengaja. */
    data class TooShort(val widthM: Float) : ManualWallResult

    /** Jauh lebih lebar dari dinding rumah — biasanya salah satu titik meleset jauh. */
    data class TooWide(val widthM: Float) : ManualWallResult
}

object ManualWallGeometry {

    /** Tinggi bidang default; sama dengan asumsi tinggi dinding di Estimator (3 m). */
    const val DEFAULT_HEIGHT_M = 3.0f
    const val MIN_WIDTH_M = 0.30f
    const val MAX_WIDTH_M = 15f

    /** Titik A dan B adalah posisi dunia hasil hit test di plane lantai. */
    fun fromFloorPoints(
        ax: Float, ay: Float, az: Float,
        bx: Float, by: Float, bz: Float,
        heightM: Float = DEFAULT_HEIGHT_M,
    ): ManualWallResult {
        val dx = bx - ax
        val dz = bz - az
        // Hanya jarak horizontal: selisih tinggi kecil di antara dua titik lantai adalah derau.
        val width = hypot(dx, dz)
        if (width < MIN_WIDTH_M) return ManualWallResult.TooShort(width)
        if (width > MAX_WIDTH_M) return ManualWallResult.TooWide(width)
        return ManualWallResult.Created(
            ManualWall(
                centerX = (ax + bx) / 2f,
                centerY = (ay + by) / 2f,
                centerZ = (az + bz) / 2f,
                widthM = width,
                heightM = heightM,
                // Rotasi θ pada sumbu Y memetakan X lokal ke (cos θ, 0, −sin θ);
                // samakan dengan arah (dx, 0, dz) / lebar.
                yawRad = atan2(-dz, dx),
            )
        )
    }

    /** Kuaternion (x, y, z, w) untuk rotasi murni sebesar [yawRad] pada sumbu Y. */
    fun yawQuaternion(yawRad: Float): FloatArray {
        val half = yawRad / 2f
        return floatArrayOf(0f, sin(half), 0f, cos(half))
    }
}
