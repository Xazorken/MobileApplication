package com.tokobangunan.buildcraft.domain.ar

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Geometri penempatan perabot 3D, tanpa objek ARCore supaya bisa diuji unit.
 *
 * Konvensi model (lihat tools/asset-pipeline): +Y ke atas, +Z = sisi depan. Perabot lantai berdiri
 * di Y = 0 dengan pusat alas di titik asal; hiasan dinding punya sisi belakang di Z = 0.
 * Rotasi yaw θ pada sumbu Y memetakan (x, z) lokal ke (x·cosθ + z·sinθ, −x·sinθ + z·cosθ).
 */
object FurniturePlacementMath {

    /** Langkah tombol putar. */
    const val ROTATION_STEP_DEG = 15f

    /** Toleransi tembus dinding: noise plane ARCore ±1–2 cm, jadi < 3 cm tidak dianggap tembus. */
    const val WALL_TOLERANCE_M = 0.03f

    /** Toleransi "di luar lantai": sudut perabot boleh menjorok sedikit dari tepi poligon lantai. */
    const val FLOOR_EDGE_TOLERANCE_M = 0.10f

    /** Celah antara perabot asli dan salinannya. */
    const val DUPLICATE_GAP_M = 0.10f

    fun normalizeDeg(deg: Float): Float {
        val r = deg % 360f
        return if (r < 0f) r + 360f else r
    }

    /**
     * Yaw (radian) agar sisi depan model (+Z) menghadap dari titik (fromX, fromZ) ke (toX, toZ).
     * Null bila kedua titik hampir berimpit (arah tidak bisa ditentukan).
     */
    fun yawFacing(fromX: Float, fromZ: Float, toX: Float, toZ: Float): Float? {
        val dx = toX - fromX
        val dz = toZ - fromZ
        if (hypot(dx, dz) < 0.01f) return null
        return atan2(dx, dz)
    }

    /** Yaw (radian) agar +Z model searah normal horizontal (nx, nz); dipakai hiasan dinding. */
    fun yawFromNormal(nx: Float, nz: Float): Float? {
        if (hypot(nx, nz) < 1e-4f) return null
        return atan2(nx, nz)
    }

    /** Kuaternion (x, y, z, w) rotasi murni [yawRad] pada sumbu Y, untuk `com.google.ar.core.Pose`. */
    fun yawQuaternion(yawRad: Float): FloatArray =
        floatArrayOf(0f, sin(yawRad / 2f), 0f, cos(yawRad / 2f))

    /** Yaw (radian) dari kuaternion yang hanya berputar pada sumbu Y. */
    fun yawOf(qx: Float, qy: Float, qz: Float, qw: Float): Float =
        // Arah +Z setelah rotasi: x = 2(xz + wy), z = 1 − 2(x² + y²).
        atan2(2f * (qx * qz + qw * qy), 1f - 2f * (qx * qx + qy * qy))

    /**
     * Empat sudut alas perabot di bidang lantai (x, z dunia), searah jarum jam dari kiri-belakang.
     * [yawRad] adalah yaw total (anchor + putaran pengguna).
     */
    fun footprintCorners(
        centerX: Float,
        centerZ: Float,
        yawRad: Float,
        widthM: Float,
        depthM: Float,
    ): List<FloatArray> {
        val c = cos(yawRad)
        val s = sin(yawRad)
        val hw = widthM / 2f
        val hd = depthM / 2f
        return listOf(-hw to -hd, hw to -hd, hw to hd, -hw to hd).map { (x, z) ->
            floatArrayOf(centerX + x * c + z * s, centerZ - x * s + z * c)
        }
    }

    /** Titik [local] (x, y, z) di ruang anchor beryaw [yawRad] dan bertitik asal [origin] → dunia. */
    fun localToWorld(origin: FloatArray, yawRad: Float, local: FloatArray): FloatArray {
        val c = cos(yawRad)
        val s = sin(yawRad)
        return floatArrayOf(
            origin[0] + local[0] * c + local[2] * s,
            origin[1] + local[1],
            origin[2] - local[0] * s + local[2] * c,
        )
    }

    /** Kebalikan [localToWorld]: titik dunia → ruang anchor. */
    fun worldToLocal(origin: FloatArray, yawRad: Float, world: FloatArray): FloatArray {
        val c = cos(yawRad)
        val s = sin(yawRad)
        val dx = world[0] - origin[0]
        val dz = world[2] - origin[2]
        return floatArrayOf(dx * c - dz * s, world[1] - origin[1], dx * s + dz * c)
    }

    /** Jarak bertanda [point] ke bidang (titik [planePoint], normal [normal]); positif = sisi normal. */
    fun signedDistance(point: FloatArray, planePoint: FloatArray, normal: FloatArray): Float {
        val len = sqrt(normal[0] * normal[0] + normal[1] * normal[1] + normal[2] * normal[2])
        if (len < 1e-6f) return 0f
        return ((point[0] - planePoint[0]) * normal[0] +
            (point[1] - planePoint[1]) * normal[1] +
            (point[2] - planePoint[2]) * normal[2]) / len
    }

    /**
     * Perpotongan sinar dengan bidang. Null bila sejajar, di belakang kamera, atau lebih jauh dari
     * [maxDistanceM].
     */
    fun intersectPlane(
        origin: FloatArray,
        direction: FloatArray,
        planePoint: FloatArray,
        normal: FloatArray,
        maxDistanceM: Float,
    ): FloatArray? {
        val denom = direction[0] * normal[0] + direction[1] * normal[1] + direction[2] * normal[2]
        if (kotlin.math.abs(denom) < 1e-5f) return null
        val t = ((planePoint[0] - origin[0]) * normal[0] +
            (planePoint[1] - origin[1]) * normal[1] +
            (planePoint[2] - origin[2]) * normal[2]) / denom
        if (t <= 0f) return null
        val len = sqrt(direction[0] * direction[0] + direction[1] * direction[1] + direction[2] * direction[2])
        if (t * len > maxDistanceM) return null
        return floatArrayOf(origin[0] + direction[0] * t, origin[1] + direction[1] * t, origin[2] + direction[2] * t)
    }

    /**
     * Apakah alas perabot menembus dinding: pusatnya di depan dinding, tetapi ada sudut yang
     * lebih dari [WALL_TOLERANCE_M] di belakangnya. [wallContains] memeriksa apakah titik tembus
     * itu memang berada dalam bentang dinding (bukan di samping ujung dinding).
     */
    fun penetratesWall(
        center: FloatArray,
        corners: List<FloatArray>,
        wallPoint: FloatArray,
        wallNormal: FloatArray,
        wallContains: (FloatArray) -> Boolean,
    ): Boolean {
        if (signedDistance(center, wallPoint, wallNormal) <= 0f) return false
        return corners.any { corner ->
            signedDistance(corner, wallPoint, wallNormal) < -WALL_TOLERANCE_M && wallContains(corner)
        }
    }

    /**
     * Posisi salinan: digeser selebar perabot + [DUPLICATE_GAP_M] ke kanan perabot asli
     * (sumbu X lokal), dalam ruang anchor perabot asli.
     */
    fun duplicateOffset(widthM: Float, rotationDeg: Float): FloatArray {
        val shift = widthM + DUPLICATE_GAP_M
        val r = Math.toRadians(rotationDeg.toDouble()).toFloat()
        return floatArrayOf(shift * cos(r), 0f, -shift * sin(r))
    }
}
