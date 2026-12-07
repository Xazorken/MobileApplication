package com.tokobangunan.buildcraft.domain.ar

import com.tokobangunan.buildcraft.domain.model.ARCameraPose
import com.tokobangunan.buildcraft.domain.model.ARWorldPoint
import java.util.Locale
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Helper pengukur & proyektor ruang 3D AR (Ray-Plane Unprojection & Re-Projection).
 * Mengonversi koordinat sentuhan layar ke titik 3D dunia nyata (meter) dan memproyeksikannya
 * kembali ke layar setiap frame ketika kamera bergerak/berputar, sehingga titik, garis penggaris,
 * dan furnitur tetap menempel pada posisi & jarak fisiknya.
 */
object ARMeasurementHelper {

    private const val DEFAULT_CAMERA_HEIGHT_M = 1.40
    const val HALF_VFOV_RAD = 0.5061455      // ~29 deg (Vertical FOV ~58 deg)
    const val HALF_HFOV_RAD = 0.3665191      // ~21 deg (Portrait Horizontal FOV ~42 deg)

    data class ProjectedScreenPoint(
        val normX: Float,
        val normY: Float,
        val distanceFromCameraM: Float,
        val isVisible: Boolean
    )

    /**
     * Memproyeksikan titik layar ternormalisasi (normX, normY in [0..1]) menjadi koordinat 3D dunia (meter)
     * menggunakan pose orientasi kamera saat ini (yaw, pitch, roll, cameraHeightM).
     */
    fun unprojectScreenToWorld(
        normX: Float,
        normY: Float,
        pose: ARCameraPose
    ): ARWorldPoint {
        val tanHalfV = tan(HALF_VFOV_RAD).toFloat()
        val tanHalfH = tan(HALF_HFOV_RAD).toFloat()

        // Koordinat layar relatif pusat (-1..+1), +Y ke atas
        val rawDx = (normX - 0.5f) / 0.5f
        val rawDy = (0.5f - normY) / 0.5f

        // Koreksi kemiringan roll kamera
        val cosR = cos(-pose.rollRad.toDouble()).toFloat()
        val sinR = sin(-pose.rollRad.toDouble()).toFloat()
        val dx = rawDx * cosR - rawDy * sinR
        val dy = rawDx * sinR + rawDy * cosR

        val cx = dx * tanHalfH
        val cy = dy * tanHalfV
        val cz = 1.0f

        // Rotasi pitch (sekitar sumbu +X) -> kamera menunduk jika pitchRad < 0
        val cosP = cos(pose.pitchRad.toDouble()).toFloat()
        val sinP = sin(pose.pitchRad.toDouble()).toFloat()
        val x1 = cx
        val y1 = cy * cosP + cz * sinP
        val z1 = -cy * sinP + cz * cosP

        // Rotasi yaw (sekitar sumbu vertikal dunia +Y)
        val cosY = cos(pose.yawRad.toDouble()).toFloat()
        val sinY = sin(pose.yawRad.toDouble()).toFloat()
        val wx = x1 * cosY + z1 * sinY
        val wy = y1
        val wz = -x1 * sinY + z1 * cosY

        val camH = pose.cameraHeightM.toFloat().coerceIn(0.6f, 2.4f)

        return if (wy < -0.025f) {
            // Perpotongan sinar kamera dengan bidang LANTAI (y = -cameraHeightM)
            var t = (-camH) / wy
            val horizDist = t * hypot(wx.toDouble(), wz.toDouble()).toFloat()
            val clampedHoriz = horizDist.coerceIn(0.45f, 12.0f)
            if (horizDist > 0.001f) {
                t *= (clampedHoriz / horizDist)
            }
            ARWorldPoint(
                xM = t * wx,
                yM = -camH,
                zM = t * wz
            )
        } else {
            // Titik di atas horizon (bidang TEMBOK) pada jarak acuan ~2.6 meter
            val rayLen = sqrt((wx * wx + wy * wy + wz * wz).toDouble()).toFloat().coerceAtLeast(0.01f)
            val wallDist = 2.6f
            ARWorldPoint(
                xM = (wx / rayLen) * wallDist,
                yM = (wy / rayLen) * wallDist,
                zM = (wz / rayLen) * wallDist
            )
        }
    }

    /**
     * Memproyeksikan titik 3D dunia kembali ke koordinat layar [0..1] sesuai pose kamera terbaru.
     */
    fun projectWorldToScreen(
        worldPoint: ARWorldPoint,
        pose: ARCameraPose
    ): ProjectedScreenPoint {
        val tanHalfV = tan(HALF_VFOV_RAD).toFloat()
        val tanHalfH = tan(HALF_HFOV_RAD).toFloat()

        // Inverse yaw
        val cosY = cos(pose.yawRad.toDouble()).toFloat()
        val sinY = sin(pose.yawRad.toDouble()).toFloat()
        val x1 = worldPoint.xM * cosY - worldPoint.zM * sinY
        val y1 = worldPoint.yM
        val z1 = worldPoint.xM * sinY + worldPoint.zM * cosY

        // Inverse pitch
        val cosP = cos(pose.pitchRad.toDouble()).toFloat()
        val sinP = sin(pose.pitchRad.toDouble()).toFloat()
        val cx = x1
        val cy = y1 * cosP - z1 * sinP
        val cz = y1 * sinP + z1 * cosP

        val distFromCam = sqrt(
            (worldPoint.xM * worldPoint.xM +
                worldPoint.yM * worldPoint.yM +
                worldPoint.zM * worldPoint.zM).toDouble()
        ).toFloat().coerceAtLeast(0.25f)

        if (cz <= 0.15f) {
            return ProjectedScreenPoint(
                normX = if (cx >= 0f) 1.2f else -0.2f,
                normY = 1.2f,
                distanceFromCameraM = distFromCam,
                isVisible = false
            )
        }

        val dx = (cx / cz) / tanHalfH
        val dy = (cy / cz) / tanHalfV

        // Terapkan roll kamera
        val cosR = cos(pose.rollRad.toDouble()).toFloat()
        val sinR = sin(pose.rollRad.toDouble()).toFloat()
        val screenDx = dx * cosR - dy * sinR
        val screenDy = dx * sinR + dy * cosR

        val normX = 0.5f + screenDx * 0.5f
        val normY = 0.5f - screenDy * 0.5f
        val visible = normX in -0.25f..1.25f && normY in -0.25f..1.25f

        return ProjectedScreenPoint(
            normX = normX,
            normY = normY,
            distanceFromCameraM = distFromCam,
            isVisible = visible
        )
    }

    /**
     * Mengonversi horizonYNorm menjadi estimasi pitchRad saat frame kamera berubah.
     */
    fun pitchFromHorizonY(horizonYNorm: Float): Float {
        val tanHalfV = tan(HALF_VFOV_RAD).toFloat()
        val offset = ((horizonYNorm.coerceIn(0.10f, 0.90f)) - 0.5f) / 0.5f
        return atan((offset * tanHalfV).toDouble()).toFloat()
    }

    /**
     * Menghitung jarak fisik 3D nyata (meter) antara 2 titik dunia.
     */
    fun distance3D(a: ARWorldPoint, b: ARWorldPoint): Double {
        val dx = (b.xM - a.xM).toDouble()
        val dy = (b.yM - a.yM).toDouble()
        val dz = (b.zM - a.zM).toDouble()
        val d = sqrt(dx * dx + dy * dy + dz * dz).coerceIn(0.02, 20.0)
        return String.format(Locale.US, "%.2f", d).toDoubleOrNull() ?: 1.00
    }

    /**
     * Fallback proyeksi 2D kompatibel untuk panggilan berbasis horizonYNorm.
     */
    fun projectScreenPointToPlane(
        normX: Float,
        normY: Float,
        horizonYNorm: Float,
        cameraHeightM: Double = DEFAULT_CAMERA_HEIGHT_M
    ): Pair<Double, Double> {
        val pose = ARCameraPose(
            yawRad = 0f,
            pitchRad = pitchFromHorizonY(horizonYNorm),
            rollRad = 0f,
            horizonYNorm = horizonYNorm,
            cameraHeightM = cameraHeightM
        )
        val wp = unprojectScreenPointToWorld(normX, normY, pose)
        return Pair(wp.xM.toDouble(), wp.zM.toDouble())
    }

    private fun unprojectScreenPointToWorld(
        normX: Float,
        normY: Float,
        pose: ARCameraPose
    ): ARWorldPoint = unprojectScreenToWorld(normX, normY, pose)

    fun estimatePhysicalDistance(
        pAX: Float, pAY: Float,
        pBX: Float, pBY: Float,
        horizonYNorm: Float = 0.44f,
        cameraHeightM: Double = DEFAULT_CAMERA_HEIGHT_M
    ): Double {
        val pose = ARCameraPose(
            yawRad = 0f,
            pitchRad = pitchFromHorizonY(horizonYNorm),
            rollRad = 0f,
            horizonYNorm = horizonYNorm,
            cameraHeightM = cameraHeightM
        )
        val worldA = unprojectScreenToWorld(pAX, pAY, pose)
        val worldB = unprojectScreenToWorld(pBX, pBY, pose)
        return distance3D(worldA, worldB)
    }
}
