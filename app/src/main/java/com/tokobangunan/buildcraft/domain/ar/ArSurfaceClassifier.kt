package com.tokobangunan.buildcraft.domain.ar

import com.tokobangunan.buildcraft.data.model.SurfaceType
import kotlin.math.max
import kotlin.math.min

/**
 * Satu plane ARCore yang sudah diterjemahkan ke istilah aplikasi. Data murni (tanpa objek
 * ARCore) supaya aturan klasifikasinya bisa diuji unit.
 *
 * @param surface [SurfaceType.DINDING] untuk `Plane.Type.VERTICAL`,
 *   [SurfaceType.LANTAI] untuk `Plane.Type.HORIZONTAL_UPWARD_FACING`.
 * @param extentXM lebar plane pada sumbu X lokalnya, meter (`Plane.getExtentX()`).
 * @param extentZM lebar plane pada sumbu Z lokalnya, meter (`Plane.getExtentZ()`).
 */
data class PlaneSample(
    val surface: SurfaceType,
    val extentXM: Float,
    val extentZM: Float,
) {
    /** Luas persegi pembatas plane; ARCore tidak memberi luas poligon, jadi ini batas atasnya. */
    val areaM2: Float get() = extentXM * extentZM
}

/** Ringkasan permukaan yang sedang dilacak ARCore dalam satu sesi AR. */
data class SurfaceSummary(
    val wallCount: Int = 0,
    val floorCount: Int = 0,
    /** Permukaan di tengah layar (hit test dari titik tengah), sudah distabilkan. */
    val inView: SurfaceType? = null,
    /** Bentang plane lantai terbesar (m², `extentX × extentZ`); 0 bila belum ada lantai. */
    val largestFloorAreaM2: Float = 0f,
    val largestFloorExtentXM: Float = 0f,
    val largestFloorExtentZM: Float = 0f,
) {
    val hasWall: Boolean get() = wallCount > 0
    val hasFloor: Boolean get() = floorCount > 0
}

/**
 * Klasifikasi dinding vs lantai dari plane ARCore:
 * `VERTICAL` = dinding, `HORIZONTAL_UPWARD_FACING` = lantai (plafon diabaikan).
 */
object ArSurfaceClassifier {

    /*
     * Ambang ukuran ini sama dengan yang dipakai PlaneRenderer SceneView 4.79.0
     * (isPlaneLargeEnough) untuk memutuskan plane mana yang digambar. Dengan ambang yang
     * sama, indikator "Dinding terdeteksi" tidak muncul untuk serpihan yang tidak terlihat di
     * layar (tepi pintu, sisi lemari, tas). Ambang dinding lebih besar karena serpihan
     * hampir selalu vertikal.
     */
    const val MIN_WALL_LONGEST_M = 0.40f
    const val MIN_WALL_SHORTEST_M = 0.20f
    const val MIN_FLOOR_LONGEST_M = 0.20f
    const val MIN_FLOOR_SHORTEST_M = 0.10f

    fun isLargeEnough(sample: PlaneSample): Boolean {
        val longest = max(sample.extentXM, sample.extentZM)
        val shortest = min(sample.extentXM, sample.extentZM)
        return when (sample.surface) {
            SurfaceType.DINDING -> longest >= MIN_WALL_LONGEST_M && shortest >= MIN_WALL_SHORTEST_M
            SurfaceType.LANTAI -> longest >= MIN_FLOOR_LONGEST_M && shortest >= MIN_FLOOR_SHORTEST_M
        }
    }

    fun summarize(samples: List<PlaneSample>, inView: SurfaceType? = null): SurfaceSummary {
        var walls = 0
        var floors = 0
        var largestFloor: PlaneSample? = null
        for (sample in samples) {
            if (!isLargeEnough(sample)) continue
            when (sample.surface) {
                SurfaceType.DINDING -> walls++
                SurfaceType.LANTAI -> {
                    floors++
                    if (largestFloor == null || sample.areaM2 > largestFloor.areaM2) largestFloor = sample
                }
            }
        }
        return SurfaceSummary(
            wallCount = walls,
            floorCount = floors,
            inView = inView,
            largestFloorAreaM2 = largestFloor?.areaM2 ?: 0f,
            largestFloorExtentXM = largestFloor?.extentXM ?: 0f,
            largestFloorExtentZM = largestFloor?.extentZM ?: 0f,
        )
    }
}

/**
 * Menahan pergantian nilai sampai nilai baru muncul [required] kali berturut-turut, agar
 * label "Dinding/Lantai terdeteksi" tidak berkedip saat kamera melintas di batas dinding
 * dan lantai.
 */
class StableReading<T>(initial: T, private val required: Int) {

    init {
        require(required >= 1) { "required minimal 1" }
    }

    var value: T = initial
        private set

    private var candidate: T = initial
    private var streak = 0

    fun offer(next: T): T {
        when (next) {
            value -> {
                candidate = value
                streak = 0
            }
            candidate -> streak++
            else -> {
                candidate = next
                streak = 1
            }
        }
        if (streak >= required) {
            value = candidate
            streak = 0
        }
        return value
    }
}
