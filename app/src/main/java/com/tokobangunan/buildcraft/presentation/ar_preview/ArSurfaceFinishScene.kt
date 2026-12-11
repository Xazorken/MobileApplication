package com.tokobangunan.buildcraft.presentation.ar_preview

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.google.android.filament.Engine
import com.google.android.filament.Material
import com.google.android.filament.MaterialInstance
import com.google.android.filament.Texture
import com.google.ar.core.Anchor
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.Pose
import com.google.ar.core.Session
import com.google.ar.core.TrackingState
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.domain.ar.FloorGridDetector
import com.tokobangunan.buildcraft.domain.ar.FloorGridReading
import com.tokobangunan.buildcraft.domain.ar.FurniturePlacementMath
import com.tokobangunan.buildcraft.domain.ar.ManualWall
import com.tokobangunan.buildcraft.domain.ar.ManualWallGeometry
import com.tokobangunan.buildcraft.domain.ar.SurfaceFinishMath
import com.tokobangunan.buildcraft.domain.ar.WallBand
import com.tokobangunan.buildcraft.domain.ar.WallExtentMath
import com.tokobangunan.buildcraft.presentation.components.parseHexColor
import io.github.sceneview.ar.ARSceneScope
import io.github.sceneview.geometries.UvScale
import io.github.sceneview.loaders.MaterialLoader
import io.github.sceneview.material.setColor
import io.github.sceneview.material.setReflectance
import io.github.sceneview.material.setRoughness
import io.github.sceneview.math.Position
import io.github.sceneview.math.Position2
import io.github.sceneview.math.Rotation
import io.github.sceneview.safeDestroyTexture
import io.github.sceneview.texture.ImageTexture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Kunci dinding manual (bukan plane ARCore) di peta cat. */
internal const val MANUAL_WALL_KEY = "dinding-manual"

/** Lapisan cat/keramik sedikit di depan plane agar tidak berkedip (z-fighting) dengan visual plane. */
private const val PAINT_OFFSET_M = 0.004f
private const val TILE_OFFSET_M = 0.003f

/** Plane lantai lain yang tingginya beda > 15 cm dari titik awal keramik (mis. meja) tidak dipasangi. */
private const val FLOOR_LEVEL_TOLERANCE_M = 0.15f

/** Alfa maksimum: material transparan selalu dipakai agar slider opasitas bisa naik-turun. */
private const val MAX_PAINT_ALPHA = 0.98f

/** Titik Depth sejauh ≤ 6 cm dari bidang dinding dianggap bagian dinding itu. */
private const val WALL_DEPTH_TOLERANCE_M = 0.06f
/** Batas titik Depth per sampel (4×/detik) agar tetap ringan di main thread. */
private const val MAX_DEPTH_SAMPLES = 12_000
/** Lantai harus ≥ 50 cm di bawah kamera (bukan meja) dan cukup luas. */
private const val FLOOR_BELOW_CAMERA_M = 0.5f
private const val MIN_FLOOR_AREA_M2 = 0.25f

internal const val WALL_HEIGHT_MIN_M = 2.2f
internal const val WALL_HEIGHT_MAX_M = 4.0f

/**
 * Lebar minimal cat pada dinding ARCore, sama dengan dinding manual satu ketukan. Dinding polos sering
 * hanya terdeteksi sepotong kecil; cat tetap tampil selebar satu dinding di sekitar titik ketuk.
 */
private const val MIN_PAINT_WIDTH_M = ManualWallGeometry.ONE_TAP_WIDTH_M

/** Sisi petak keramik pengganti bila lantai di titik awal belum terdeteksi (lantai mengkilap/polos). */
private const val FALLBACK_FLOOR_SIZE_M = 2.0f

private const val GRID_READING = "Membaca garis nat lantai…"
private const val GRID_NOT_FOUND = "Garis nat lantai belum terbaca, jadi kisi mengikuti dinding terdekat. Ketuk lantai " +
    "lagi lebih dekat (±1 m), lantai terlihat lebar & cahaya rata."
private const val GRID_NO_IMAGE = "Gambar kamera belum siap untuk membaca nat. Ketuk lantai sekali lagi."

/**
 * Cat dinding & keramik lantai di ARSceneView (Fase 4–5). Hidup selama layar AR terbuka; anchor
 * & referensi Plane ARCore hanya valid selama sesi ini, jadi tidak disimpan di ViewModel.
 *
 * Cat: tiap dinding (plane VERTICAL atau dinding manual) punya warna sendiri → accent wall. Yang dicat
 * adalah SELURUH dinding, bukan hanya potongan yang dikenali ARCore: dari lantai setinggi
 * [wallHeightM], selebar poligon plane yang diperluas oleh titik Depth API yang menempel di bidang
 * dinding (makin lebar saat kamera menyusuri dinding). Persegi dinding disimpan di ruang anchor
 * ketukan, dihitung ulang 4×/detik (bukan tiap frame).
 *
 * Keramik: satu anchor tetap menjadi titik awal kisi. Poligon lantai diubah ke ruang anchor itu,
 * sehingga nat tidak "berenang" saat ARCore memperluas atau menggeser pusat plane. Setelah ketukan,
 * gambar kamera dibaca ([FloorGridDetector]) untuk menyejajarkan kisi dengan garis nat lantai asli.
 */
@Stable
internal class SurfaceFinishController {

    // ---- Cat dinding ----
    /** Kunci dinding → id produk cat. */
    val wallPaint = mutableStateMapOf<String, String>()
    /** Kunci dinding → jalur ShapeNode (x, −z) di ruang anchor dinding. */
    val wallPaths = mutableStateMapOf<String, List<Position2>>()
    /** Kunci dinding → luas dinding yang dicat (m²). */
    val wallAreas = mutableStateMapOf<String, Float>()
    /** Kunci dinding → (lebar, tinggi) meter, untuk label. */
    val wallSizes = mutableStateMapOf<String, Pair<Float, Float>>()
    /** Tinggi dinding yang dicat dari lantai (plafon jarang terlihat kamera, jadi bisa diatur). */
    var wallHeightM by mutableFloatStateOf(ManualWallGeometry.DEFAULT_HEIGHT_M)

    /**
     * Anchor di titik ketukan + rentang sepanjang dinding (meter, proyeksi dunia pada sumbu dinding).
     * [sTap] = posisi titik ketuk pada sumbu yang sama (pusat lebar minimal cat).
     */
    private class PaintedWall(val anchor: Anchor, var sMin: Float, var sMax: Float, val sTap: Float) {
        /** Tinggi lantai dunia terakhir di bawah dinding ini (NaN = belum dibaca). */
        var floorY = Float.NaN
    }
    private val walls = HashMap<String, PaintedWall>()
    var selectedWall by mutableStateOf<String?>(null)
    /** Tahan tombol "Lihat asli": semua cat & keramik disembunyikan (sebelum/sesudah). */
    var comparing by mutableStateOf(false)

    /**
     * Cat realistis (ala aplikasi visualizer cat): cat mengikuti tepi dinding asli di gambar kamera &
     * mempertahankan bayangannya. false = cat 3D lama (bidang warna di atas dinding).
     */
    var realisticPaint by mutableStateOf(true)

    private val planeKeys = HashMap<Plane, String>()
    private val planesByKey = HashMap<String, Plane>()
    private var nextPlaneId = 1

    // ---- Keramik lantai ----
    /**
     * Titik awal kisi. Putaran pola (diagonal 45°) sudah dipanggang ke pose anchor ini, jadi node
     * tidak perlu diputar lagi dan arah putar hanya bergantung pada matematika Pose ARCore.
     */
    var tileAnchor by mutableStateOf<Anchor?>(null)
        private set

    /** Produk keramik yang terpasang di lantai (untuk ringkasan desain saat pindah mode). */
    var tileProductId by mutableStateOf<String?>(null)
    private var tilePlane: Plane? = null
    /** Putaran pola yang sudah terpasang di [tileAnchor] (derajat). */
    private var anchorPatternYawDeg = 0f
    /** Poligon lantai dalam ruang kisi (= ruang [tileAnchor]), jalur (x, −z). */
    val floorPaths = mutableStateListOf<List<Position2>>()
    var floorAreaM2 by mutableFloatStateOf(0f)
        private set
    var tilePattern by mutableStateOf(TilePattern.LURUS)
    var groutColor by mutableStateOf(GroutColor.ABU_MUDA)
    /** Titik lantai yang diketuk (dunia). */
    private var tileOrigin: FloatArray? = null
    /** Status pembacaan nat lantai asli untuk UI; null = belum ada keramik. */
    var gridMessage by mutableStateOf<String?>(null)
        private set
    /** Ukuran keping lantai asli yang terbaca (cm, sepanjang sumbu x & z kisi). */
    var realTileCm by mutableStateOf<Pair<Int, Int>?>(null)
        private set
    private var gridRequest = 0

    /** Putaran kisi terhadap anchor: 0° lurus/herringbone, 45° diagonal. */
    val patternYawDeg: Float get() = tilePattern.yawDeg

    /**
     * Pratinjau kilap untuk semua dinding. null = ikuti hasil akhir resmi produk (Matt/Sheen). Glossy
     * tidak tersedia di lini cat dinding yang dipakai, jadi hanya pratinjau.
     */
    var finishPreview by mutableStateOf<PaintFinish?>(null)

    fun finishFor(product: Product): PaintFinish = finishPreview ?: product.paintFinish

    fun planeOf(key: String): Plane? = planesByKey[key]

    fun wallAnchor(key: String): Anchor? = walls[key]?.anchor

    private fun keyOf(plane: Plane): String = planeKeys.getOrPut(plane) {
        "bidang-${nextPlaneId++}".also { planesByKey[it] = plane }
    }

    /** Total luas dinding yang dicat, per produk (m²). Dinding manual memakai [manualWallAreaM2]. */
    fun paintedAreaByProduct(manualWallAreaM2: Float): Map<String, Float> {
        val out = LinkedHashMap<String, Float>()
        wallPaint.forEach { (wall, productId) ->
            val area = if (wall == MANUAL_WALL_KEY) manualWallAreaM2 else wallAreas[wall] ?: 0f
            out[productId] = (out[productId] ?: 0f) + area
        }
        return out
    }

    fun assignPaint(wall: String, productId: String) {
        wallPaint[wall] = productId
        selectedWall = wall
    }

    /**
     * Dinding manual yang baru terpasang langsung diberi warna cat terpilih, jadi satu ketukan di kaki
     * dinding sudah menampilkan dinding bercat. Warna yang sudah ada tidak diganti.
     */
    fun paintManualWall(productId: String) {
        if (MANUAL_WALL_KEY !in wallPaint) assignPaint(MANUAL_WALL_KEY, productId)
    }

    fun removePaint(wall: String) {
        wallPaint.remove(wall)
        wallPaths.remove(wall)
        wallAreas.remove(wall)
        wallSizes.remove(wall)
        walls.remove(wall)?.anchor?.detachQuietly()
        if (selectedWall == wall) selectedWall = null
    }

    fun clearPaint() {
        wallPaint.clear()
        wallPaths.clear()
        wallAreas.clear()
        wallSizes.clear()
        walls.values.forEach { it.anchor.detachQuietly() }
        walls.clear()
        selectedWall = null
    }

    /**
     * Ketukan di mode Cat: dinding ARCore di bawah jari, atau dinding manual. Dinding yang sudah dicat
     * dengan warna terpilih hanya dipilih; dinding lain diberi warna [productId]. false = bukan dinding.
     */
    fun paintAt(frame: Frame, tap: Offset, viewSize: IntSize, manualWall: ManualWall?, productId: String): Boolean {
        val hit = frame.hitTest(tap.x, tap.y).firstOrNull { h ->
            val plane = h.trackable as? Plane
            plane != null && plane.type == Plane.Type.VERTICAL && plane.trackingState == TrackingState.TRACKING &&
                plane.subsumedBy == null && plane.isPoseInPolygon(h.hitPose) && h.distance <= MAX_TAP_DISTANCE_M
        }
        val wall = when {
            hit != null -> {
                val plane = hit.trackable as Plane
                val key = keyOf(plane)
                if (key !in walls) {
                    // Anchor di titik ketukan, sumbu-sumbunya mengikuti plane (Y = normal dinding).
                    val pose = Pose(hit.hitPose.translation, plane.centerPose.rotationQuaternion)
                    val anchor = runCatching { plane.createAnchor(pose) }.getOrNull() ?: return false
                    val s = alongWall(plane, hit.hitPose.tx(), hit.hitPose.tz()) ?: 0f
                    walls[key] = PaintedWall(anchor, s - 0.05f, s + 0.05f, s)
                }
                key
            }
            manualWall != null && hitsManualWall(frame, tap, viewSize, manualWall) -> MANUAL_WALL_KEY
            else -> return false
        }
        if (wallPaint[wall] == productId) selectedWall = wall else assignPaint(wall, productId)
        return true
    }

    /**
     * Cat realistis dinding ARCore [key]: titik benih dunia (titik ketuk dulu, lalu cadangan ±70 cm di
     * bidang dinding) & pita tinggi dinding (lantai → [wallHeightM]). null bila belum/tidak dilacak.
     */
    fun realisticSeeds(key: String): Pair<FloatArray, WallBand?>? {
        val state = walls[key] ?: return null
        val plane = planesByKey[key] ?: return null
        if (state.anchor.trackingState != TrackingState.TRACKING) return null
        val axis = wallAxis(plane) ?: return null
        val p = state.anchor.pose
        val px = p.tx()
        val py = p.ty()
        val pz = p.tz()
        val hx = axis[2]
        val hz = axis[3]
        val floorY = state.floorY
        val seeds = ArrayList<Float>(27)
        fun add(du: Float, dv: Float) {
            var y = py + dv
            if (!floorY.isNaN() && dv != 0f) y = y.coerceIn(floorY + 0.15f, floorY + wallHeightM - 0.15f)
            seeds += px + hx * du
            seeds += y
            seeds += pz + hz * du
        }
        add(0f, 0f)
        add(-0.7f, 0f); add(0.7f, 0f)
        for (dv in floatArrayOf(-0.5f, 0.5f)) {
            add(0f, dv); add(-0.7f, dv); add(0.7f, dv)
        }
        val band = if (floorY.isNaN()) null else WallBand(
            px = px, py = py, pz = pz,
            nx = axis[0], nz = axis[1],
            yMin = floorY - REALISTIC_BAND_BELOW_FLOOR_M,
            yMax = floorY + wallHeightM + REALISTIC_BAND_ABOVE_TOP_M,
        )
        return seeds.toFloatArray() to band
    }

    /** Posisi titik (x, z) sepanjang dinding [plane] (meter, sumbu horizontal di bidang dinding). */
    private fun alongWall(plane: Plane, x: Float, z: Float): Float? {
        val axis = wallAxis(plane) ?: return null
        return x * axis[2] + z * axis[3]
    }

    /** (nx, nz, hx, hz): normal horizontal dinding & sumbu horizontal di bidangnya. */
    private fun wallAxis(plane: Plane): FloatArray? {
        val n = plane.centerPose.yAxis
        val len = hypot(n[0], n[2])
        if (len < 0.5f) return null
        val nx = n[0] / len
        val nz = n[2] / len
        return floatArrayOf(nx, nz, nz, -nx)
    }

    private fun hitsManualWall(frame: Frame, tap: Offset, viewSize: IntSize, wall: ManualWall): Boolean {
        val (origin, direction) = cameraRay(frame, tap, viewSize) ?: return false
        val center = floatArrayOf(wall.centerX, wall.centerY, wall.centerZ)
        val normal = floatArrayOf(sin(wall.yawRad), 0f, cos(wall.yawRad))
        val point = FurniturePlacementMath.intersectPlane(origin, direction, center, normal, MAX_TAP_DISTANCE_M)
            ?: FurniturePlacementMath.intersectPlane(origin, direction, center, floatArrayOf(-normal[0], 0f, -normal[2]), MAX_TAP_DISTANCE_M)
            ?: return false
        val along = (point[0] - center[0]) * cos(wall.yawRad) - (point[2] - center[2]) * sin(wall.yawRad)
        val up = point[1] - wall.centerY
        // Tinggi dinding manual mengikuti pengaturan tinggi dinding (sama dengan yang digambar).
        return abs(along) <= wall.widthM / 2f && up >= 0f && up <= wallHeightM
    }

    /**
     * Ketukan di mode Keramik: titik lantai menjadi titik awal kisi. Kisi disejajarkan dengan dinding
     * terdekat yang terdeteksi (nat sejajar tembok, seperti pemasangan nyata), atau menghadap kamera.
     */
    fun placeTileOrigin(frame: Frame, session: Session, tap: Offset, viewSize: IntSize, phoneHeightM: Float): Boolean {
        val floor = floorPointAt(frame, session, tap, viewSize, phoneHeightM) ?: return false
        val point = floor.pose.translation
        val yaw = wallAlignedYaw(session, point)
            ?: FurniturePlacementMath.yawFacing(point[0], point[2], frame.camera.pose.tx(), frame.camera.pose.tz())
            ?: 0f
        val patternYaw = patternYawDeg
        val pose = Pose(point, FurniturePlacementMath.yawQuaternion(yaw)).compose(yawPose(patternYaw))
        val anchor = floor.anchorAt(pose) ?: return false
        tileAnchor?.detachQuietly()
        tileAnchor = anchor
        tilePlane = floor.plane
        anchorPatternYawDeg = patternYaw
        tileOrigin = point.copyOf()
        gridRequest++
        gridMessage = null
        realTileCm = null
        refreshFloor(session)
        return true
    }

    /**
     * Baca garis nat lantai asli di sekitar titik awal dari gambar kamera saat ini, lalu geser &
     * putar kisi agar nat virtual berimpit dengan nat asli. Gambar disalin di sini (thread frame);
     * proyeksi & analisis di Dispatchers.Default. Tidak terbaca → kisi tetap sejajar dinding.
     */
    fun readFloorGrid(frame: Frame, session: Session, scope: CoroutineScope) {
        val origin = tileOrigin ?: return
        val request = ++gridRequest
        realTileCm = null
        val image = captureFloorImage(frame)
        if (image == null) {
            gridMessage = GRID_NO_IMAGE
            return
        }
        gridMessage = GRID_READING
        scope.launch {
            val reading = withContext(Dispatchers.Default) {
                val lum = FloorGridDetector.sampleFloor(
                    luma = image.luma,
                    width = image.width,
                    height = image.height,
                    rowStride = image.rowStride,
                    fx = image.fx,
                    fy = image.fy,
                    cx = image.cx,
                    cy = image.cy,
                    worldToCamera = image.worldToCamera,
                    originX = origin[0],
                    originY = origin[1],
                    originZ = origin[2],
                )
                FloorGridDetector.detect(lum)
            }
            if (request == gridRequest) applyGrid(session, origin, reading)
        }
    }

    private fun applyGrid(session: Session, origin: FloatArray, reading: FloorGridReading?) {
        val anchor = tileAnchor ?: return
        if (reading == null) {
            gridMessage = GRID_NOT_FOUND
            return
        }
        // Perpotongan nat terdekat = awal + u·lineU + v·lineV; u = (cos a, sin a), v = (−sin a, cos a).
        val cu = cos(reading.angleRad)
        val su = sin(reading.angleRad)
        val point = floatArrayOf(
            origin[0] + cu * reading.lineUM - su * reading.lineVM,
            origin[1],
            origin[2] + su * reading.lineUM + cu * reading.lineVM,
        )
        // Yaw −a memutar sumbu x anchor ke u (lihat FurniturePlacementMath.yawQuaternion).
        val patternYaw = patternYawDeg
        val pose = Pose(point, FurniturePlacementMath.yawQuaternion(-reading.angleRad)).compose(yawPose(patternYaw))
        val plane = tilePlane?.takeIf { it.trackingState == TrackingState.TRACKING && it.subsumedBy == null }
        val replacement = runCatching { plane?.createAnchor(pose) ?: session.createAnchor(pose) }.getOrNull()
        if (replacement == null) {
            gridMessage = GRID_NOT_FOUND
            return
        }
        anchor.detachQuietly()
        tileAnchor = replacement
        anchorPatternYawDeg = patternYaw
        val u = (reading.periodUM * 100f).roundToInt()
        val v = (reading.periodVM * 100f).roundToInt()
        realTileCm = u to v
        gridMessage = "Nat lantai asli terbaca (±$u×$v cm). Kisi keramik disejajarkan dengan garis nat."
        refreshFloor(session)
    }

    /** Pola berganti (lurus ↔ diagonal): anchor baru di titik yang sama, diputar selisih sudutnya. */
    private fun syncPatternYaw(session: Session) {
        val anchor = tileAnchor ?: return
        val target = patternYawDeg
        if (target == anchorPatternYawDeg || anchor.trackingState != TrackingState.TRACKING) return
        val pose = anchor.pose.compose(yawPose(target - anchorPatternYawDeg))
        val plane = tilePlane?.takeIf { it.trackingState == TrackingState.TRACKING && it.subsumedBy == null }
        val replacement = runCatching { plane?.createAnchor(pose) ?: session.createAnchor(pose) }.getOrNull() ?: return
        anchor.detachQuietly()
        tileAnchor = replacement
        anchorPatternYawDeg = target
    }

    private fun yawPose(deg: Float): Pose =
        Pose.makeRotation(FurniturePlacementMath.yawQuaternion(Math.toRadians(deg.toDouble()).toFloat()))

    private fun wallAlignedYaw(session: Session, point: FloatArray): Float? {
        val nearest = session.getAllTrackables(Plane::class.java)
            .filter { it.type == Plane.Type.VERTICAL && it.trackingState == TrackingState.TRACKING && it.subsumedBy == null }
            .minByOrNull { p ->
                val c = p.centerPose
                val dx = c.tx() - point[0]
                val dz = c.tz() - point[2]
                dx * dx + dz * dz
            } ?: return null
        val n = nearest.centerPose.yAxis
        return FurniturePlacementMath.yawFromNormal(n[0], n[2])
    }

    fun clearTiles() {
        tileAnchor?.detachQuietly()
        tileAnchor = null
        tilePlane = null
        tileOrigin = null
        gridRequest++
        gridMessage = null
        realTileCm = null
        floorPaths.clear()
        floorAreaM2 = 0f
    }

    /** Sampel 4×/detik dari frame loop: dinding yang dicat & lantai berkeramik. */
    fun refresh(session: Session, frame: Frame, phoneHeightM: Float) {
        followSubsumedWalls()
        val painted = wallPaint.keys.filter { it != MANUAL_WALL_KEY }
        if (painted.isNotEmpty()) {
            val floorY = floorLevel(session, frame, phoneHeightM)
            val depth = sampleDepthWorldPoints(frame)
            painted.forEach { refreshWall(it, floorY, depth) }
        }
        syncPatternYaw(session)
        refreshFloor(session)
    }

    /** Tinggi lantai: plane lantai terendah yang cukup luas di bawah kamera, atau kamera − tinggi HP. */
    private fun floorLevel(session: Session, frame: Frame, phoneHeightM: Float): Float {
        val cameraY = frame.camera.pose.ty()
        return session.getAllTrackables(Plane::class.java)
            .filter {
                it.type == Plane.Type.HORIZONTAL_UPWARD_FACING && it.trackingState == TrackingState.TRACKING &&
                    it.subsumedBy == null && it.centerPose.ty() < cameraY - FLOOR_BELOW_CAMERA_M &&
                    it.extentX * it.extentZ >= MIN_FLOOR_AREA_M2
            }
            .minOfOrNull { it.centerPose.ty() }
            ?: (cameraY - phoneHeightM)
    }

    /** Plane yang digabung ARCore ke plane lain → warnanya pindah ke plane penggabung. */
    private fun followSubsumedWalls() {
        wallPaint.keys.filter { it != MANUAL_WALL_KEY }.forEach { wall ->
            val plane = planesByKey[wall] ?: return@forEach
            var top: Plane = plane
            while (true) top = top.subsumedBy ?: break
            if (top != plane) {
                val productId = wallPaint.getValue(wall)
                val target = keyOf(top)
                val wasSelected = selectedWall == wall
                // Anchor & lebar yang sudah terbaca ikut pindah (anchor tetap dilacak ARCore).
                val state = walls.remove(wall)
                removePaint(wall)
                if (target !in wallPaint) {
                    wallPaint[target] = productId
                    if (state != null && target !in walls) walls[target] = state else state?.anchor?.detachQuietly()
                } else {
                    state?.anchor?.detachQuietly()
                }
                if (wasSelected) selectedWall = target
            }
        }
    }

    /**
     * Persegi dinding: lantai → [wallHeightM], sepanjang dinding dari rentang poligon plane yang
     * diperluas titik Depth yang menempel di bidang dinding (hanya bertambah, tidak menyusut).
     */
    private fun refreshWall(wall: String, floorY: Float, depth: DepthPoints?) {
        val plane = planesByKey[wall] ?: return
        val state = walls[wall] ?: return
        if (plane.trackingState != TrackingState.TRACKING || state.anchor.trackingState != TrackingState.TRACKING) return
        val axis = wallAxis(plane) ?: return
        val nx = axis[0]
        val nz = axis[1]
        val hx = axis[2]
        val hz = axis[3]
        val center = plane.centerPose
        val cx = center.tx()
        val cz = center.tz()
        var lo = state.sMin
        var hi = state.sMax
        val xz = plane.polygon.toFloatArray()
        for (i in 0 until xz.size / 2) {
            val w = center.transformPoint(floatArrayOf(xz[2 * i], 0f, xz[2 * i + 1]))
            val s = w[0] * hx + w[2] * hz
            lo = min(lo, s)
            hi = max(hi, s)
        }
        val height = wallHeightM
        if (depth != null && depth.count > 0) {
            val along = FloatArray(depth.count)
            var c = 0
            val top = floorY + height
            for (k in 0 until depth.count) {
                val px = depth.xyz[3 * k]
                val py = depth.xyz[3 * k + 1]
                val pz = depth.xyz[3 * k + 2]
                if (py < floorY + 0.05f || py > top - 0.05f) continue
                if (abs((px - cx) * nx + (pz - cz) * nz) > WALL_DEPTH_TOLERANCE_M) continue
                along[c++] = px * hx + pz * hz
            }
            val grown = WallExtentMath.grow(along, c, lo, hi)
            lo = grown.first
            hi = grown.second
        }
        val span = SurfaceFinishMath.ensureMinSpan(lo, hi, state.sTap, MIN_PAINT_WIDTH_M)
        lo = span.first
        hi = span.second
        state.sMin = lo
        state.sMax = hi
        state.floorY = floorY

        val sc = cx * hx + cz * hz
        val toLocal = state.anchor.pose.inverse()
        val corners = floatArrayOf(lo, floorY, hi, floorY, hi, floorY + height, lo, floorY + height)
        val local = FloatArray(8)
        for (k in 0 until 4) {
            val s = corners[2 * k]
            val world = floatArrayOf(cx + hx * (s - sc), corners[2 * k + 1], cz + hz * (s - sc))
            val l = toLocal.transformPoint(world)
            local[2 * k] = l[0]
            local[2 * k + 1] = l[2]
        }
        val path = SurfaceFinishMath.toShapePath(local).toPositions()
        if (wallPaths[wall] != path) wallPaths[wall] = path
        val width = hi - lo
        wallAreas[wall] = width * height
        wallSizes[wall] = width to height
    }

    private fun refreshFloor(session: Session) {
        val anchor = tileAnchor ?: return
        if (anchor.trackingState != TrackingState.TRACKING) return
        // Ruang kisi = ruang anchor (putaran pola sudah termasuk di pose anchor).
        val toGrid = anchor.pose.inverse()
        val paths = ArrayList<List<Position2>>()
        var area = 0f
        session.getAllTrackables(Plane::class.java)
            .filter { it.type == Plane.Type.HORIZONTAL_UPWARD_FACING && it.trackingState == TrackingState.TRACKING && it.subsumedBy == null }
            .forEach { plane ->
                val xz = plane.polygon.toFloatArray()
                if (xz.size < 6) return@forEach
                val center = plane.centerPose
                val local = FloatArray(xz.size)
                var levelOk = true
                for (i in 0 until xz.size / 2) {
                    val world = center.transformPoint(floatArrayOf(xz[2 * i], 0f, xz[2 * i + 1]))
                    val g = toGrid.transformPoint(world)
                    if (abs(g[1]) > FLOOR_LEVEL_TOLERANCE_M) levelOk = false
                    local[2 * i] = g[0]
                    local[2 * i + 1] = g[2]
                }
                if (!levelOk) return@forEach
                paths += SurfaceFinishMath.toShapePath(local).toPositions()
                area += SurfaceFinishMath.polygonArea(xz)
            }
        if (paths.isEmpty()) {
            // Lantai di ketinggian titik awal belum terdeteksi: petak pengganti di sekitar titik ketuk agar
            // keramik tetap tampil. Luasnya bukan hasil ukur, jadi tidak ditambahkan ke floorAreaM2.
            paths += SurfaceFinishMath.toShapePath(SurfaceFinishMath.fallbackFloorSquare(FALLBACK_FLOOR_SIZE_M)).toPositions()
        }
        if (paths != floorPaths.toList()) {
            floorPaths.clear()
            floorPaths.addAll(paths)
        }
        floorAreaM2 = area
    }

    /** Sesi AR berakhir: anchor (dinding & keramik) & referensi plane tidak berlaku lagi. */
    fun releaseAll() {
        clearTiles()
        clearPaint()
        planeKeys.clear()
        planesByKey.clear()
    }
}

private fun java.nio.FloatBuffer.toFloatArray(): FloatArray {
    val copy = duplicate()
    copy.rewind()
    return FloatArray(copy.remaining()).also { copy.get(it) }
}

private fun FloatArray.toPositions(): List<Position2> = List(size / 2) { i -> Position2(this[2 * i], this[2 * i + 1]) }

/** Titik dunia dari Depth API: xyz berurutan, [count] titik. */
private class DepthPoints(val xyz: FloatArray, val count: Int)

/**
 * Titik dunia dari gambar Depth ARCore (16-bit, milimeter), dijarangkan ke ±[MAX_DEPTH_SAMPLES].
 * Gambar Depth sejajar tekstur kamera → intrinsik tekstur diskalakan; pose = Camera.getPose().
 * null bila perangkat/sesi tidak punya Depth atau frame belum siap.
 */
private fun sampleDepthWorldPoints(frame: Frame): DepthPoints? = runCatching {
    frame.acquireDepthImage16Bits().use { image ->
        val plane = image.planes[0]
        val buffer = plane.buffer.order(ByteOrder.nativeOrder())
        val w = image.width
        val h = image.height
        val intrinsics = frame.camera.textureIntrinsics
        val dims = intrinsics.imageDimensions
        val focal = intrinsics.focalLength
        val principal = intrinsics.principalPoint
        val sx = w.toFloat() / dims[0]
        val sy = h.toFloat() / dims[1]
        val fx = focal[0] * sx
        val fy = focal[1] * sy
        val cx = principal[0] * sx
        val cy = principal[1] * sy
        val m = FloatArray(16)
        frame.camera.pose.toMatrix(m, 0)
        val step = max(1, sqrt(w * h / MAX_DEPTH_SAMPLES.toFloat()).toInt())
        val out = FloatArray((w / step + 1) * (h / step + 1) * 3)
        var c = 0
        for (y in 0 until h step step) {
            for (x in 0 until w step step) {
                val mm = buffer.getShort(y * plane.rowStride + x * plane.pixelStride).toInt() and 0xFFFF
                if (mm == 0) continue
                val d = mm / 1000f
                if (d < 0.2f || d > 6f) continue
                val xc = (x - cx) * d / fx
                val yc = -(y - cy) * d / fy
                val zc = -d
                out[3 * c] = m[0] * xc + m[4] * yc + m[8] * zc + m[12]
                out[3 * c + 1] = m[1] * xc + m[5] * yc + m[9] * zc + m[13]
                out[3 * c + 2] = m[2] * xc + m[6] * yc + m[10] * zc + m[14]
                c++
            }
        }
        DepthPoints(out, c)
    }
}.getOrNull()

/** Salinan luma gambar CPU kamera + intrinsik + pose, untuk dibaca di luar thread frame. */
private class FloorImage(
    val luma: ByteArray,
    val width: Int,
    val height: Int,
    val rowStride: Int,
    val fx: Float,
    val fy: Float,
    val cx: Float,
    val cy: Float,
    val worldToCamera: FloatArray,
)

private fun captureFloorImage(frame: Frame): FloorImage? = runCatching {
    frame.acquireCameraImage().use { image ->
        val plane = image.planes[0]
        if (plane.pixelStride != 1) return@use null
        val buffer = plane.buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val intrinsics = frame.camera.imageIntrinsics
        val dims = intrinsics.imageDimensions
        val focal = intrinsics.focalLength
        val principal = intrinsics.principalPoint
        val sx = image.width.toFloat() / dims[0]
        val sy = image.height.toFloat() / dims[1]
        val worldToCamera = FloatArray(16)
        frame.camera.pose.inverse().toMatrix(worldToCamera, 0)
        FloorImage(
            luma = bytes,
            width = image.width,
            height = image.height,
            rowStride = plane.rowStride,
            fx = focal[0] * sx,
            fy = focal[1] * sy,
            cx = principal[0] * sx,
            cy = principal[1] * sy,
            worldToCamera = worldToCamera,
        )
    }
}.getOrNull()

/**
 * Material cat per produk (PBR lit + transparan). Cahaya ARCore ENVIRONMENTAL_HDR menerangi
 * material ini, jadi dinding gelap/terang mengikuti ruangan. Blend multiply yang benar-benar
 * mempertahankan bayangan dinding asli butuh material .filamat khusus (PERLU DIVERIFIKASI).
 */
@Stable
internal class PaintMaterials(private val materialLoader: MaterialLoader) {
    private val byProduct = HashMap<String, MaterialInstance>()

    fun forProduct(product: Product, opacity: Float, finish: PaintFinish): MaterialInstance {
        val color = parseHexColor(product.colorHex).copy(alpha = opacity.coerceIn(0.05f, MAX_PAINT_ALPHA))
        val existing = byProduct[product.id]
        if (existing != null) {
            existing.setColor(color)
            existing.setRoughness(finish.roughness)
            existing.setReflectance(finish.reflectance)
            return existing
        }
        return materialLoader.createColorInstance(
            color = color,
            metallic = 0f,
            roughness = finish.roughness,
            reflectance = finish.reflectance,
        ).also {
            it.setCullingMode(Material.CullingMode.NONE)
            byProduct[product.id] = it
        }
    }
}

@Composable
internal fun rememberPaintMaterials(materialLoader: MaterialLoader): PaintMaterials =
    remember(materialLoader) { PaintMaterials(materialLoader) }

/**
 * Material lantai keramik dari [spec]: bitmap dibuat di Dispatchers.Default, tekstur Filament di
 * main thread. Material lama dihancurkan setelah node sempat berganti material (jeda singkat),
 * karena menghancurkan instance yang masih terpasang membuat Filament abort.
 */
@Composable
internal fun rememberTileMaterial(
    context: Context,
    engine: Engine,
    materialLoader: MaterialLoader,
    spec: TileTextureSpec?,
    roughness: Float,
    reflectance: Float,
): MaterialInstance? {
    var current by remember { mutableStateOf<Pair<MaterialInstance, Texture>?>(null) }
    LaunchedEffect(spec, roughness, reflectance) {
        if (spec == null) return@LaunchedEffect
        val bitmap = withContext(Dispatchers.Default) { TileTextureFactory.render(spec, context.assets) }
        val texture = ImageTexture.Builder().bitmap(bitmap).build(engine)
        bitmap.recycle()
        val material = materialLoader.createTextureInstance(
            texture = texture,
            isOpaque = true,
            metallic = 0f,
            roughness = roughness,
            reflectance = reflectance,
        ).apply { setCullingMode(Material.CullingMode.NONE) }
        val old = current
        current = material to texture
        if (old != null) {
            delay(500)
            materialLoader.destroyMaterialInstance(old.first)
            engine.safeDestroyTexture(old.second)
        }
    }
    return current?.first
}

/** Dinding ARCore yang dicat (seluruh dinding). Dinding manual digambar oleh ArCoreScene (kubus yang sama). */
@Composable
internal fun ARSceneScope.PaintedWallNodes(
    controller: SurfaceFinishController,
    materialFor: (productId: String) -> MaterialInstance?,
    /** Dinding yang sedang digambar cat realistis (bidang 3D-nya tidak ditampilkan). */
    hidden: (wall: String) -> Boolean = { false },
) {
    if (controller.comparing) return
    controller.wallPaint.forEach { (wall, productId) ->
        if (wall == MANUAL_WALL_KEY || hidden(wall)) return@forEach
        val anchor = controller.wallAnchor(wall) ?: return@forEach
        val path = controller.wallPaths[wall] ?: return@forEach
        val material = materialFor(productId) ?: return@forEach
        if (path.size < 3) return@forEach
        key(wall, anchor) {
            AnchorNode(anchor = anchor) {
                ShapeNode(
                    polygonPath = path,
                    materialInstance = material,
                    position = Position(y = PAINT_OFFSET_M),
                    rotation = Rotation(x = -90f),
                )
            }
        }
    }
}

/** Lantai berkeramik: poligon lantai di ruang kisi, UV dalam meter (1 ulangan = ukuran fisik). */
@Composable
internal fun ARSceneScope.TiledFloorNodes(
    controller: SurfaceFinishController,
    material: MaterialInstance?,
    uvScale: UvScale,
) {
    val anchor = controller.tileAnchor ?: return
    if (controller.comparing || material == null) return
    key(anchor) {
        AnchorNode(anchor = anchor) {
            controller.floorPaths.forEachIndexed { i, path ->
                if (path.size >= 3) {
                    key(i) {
                        ShapeNode(
                            polygonPath = path,
                            uvScale = uvScale,
                            materialInstance = material,
                            position = Position(y = TILE_OFFSET_M),
                            rotation = Rotation(x = -90f),
                        )
                    }
                }
            }
        }
    }
}

/** Warna nat yang bisa dipilih (pilihan tampilan, bukan produk). */
internal enum class GroutColor(val label: String, val argb: Int) {
    PUTIH("Putih", 0xFFF2F1EC.toInt()),
    ABU_MUDA("Abu muda", 0xFFBDBBB5.toInt()),
    ABU_TUA("Abu tua", 0xFF7A7873.toInt()),
    HITAM("Hitam", 0xFF2E2E2C.toInt()),
}

/** Warna isian ilustrasi keramik (ARGB) dari colorHex produk. */
internal fun Product.illustrationArgb(): Int {
    val c: Color = parseHexColor(colorHex)
    return android.graphics.Color.argb(255, (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
}
