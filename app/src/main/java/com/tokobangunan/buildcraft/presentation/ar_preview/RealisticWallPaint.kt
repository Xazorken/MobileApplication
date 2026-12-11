package com.tokobangunan.buildcraft.presentation.ar_preview

import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.google.ar.core.Anchor
import com.google.ar.core.Coordinates2d
import com.google.ar.core.Frame
import com.google.ar.core.Pose
import com.google.ar.core.TrackingState
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.domain.ar.CameraModel
import com.tokobangunan.buildcraft.domain.ar.CameraYuv
import com.tokobangunan.buildcraft.domain.ar.ManualWall
import com.tokobangunan.buildcraft.domain.ar.PaintReprojection
import com.tokobangunan.buildcraft.domain.ar.WallBand
import com.tokobangunan.buildcraft.domain.ar.WallPaintEngine
import com.tokobangunan.buildcraft.domain.ar.WallPaintRequest
import com.tokobangunan.buildcraft.domain.ar.WallPaintStatus
import com.tokobangunan.buildcraft.domain.ar.WallTrack
import com.tokobangunan.buildcraft.domain.model.PlacedFurniture
import com.tokobangunan.buildcraft.presentation.components.parseHexColor
import java.nio.ByteBuffer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private const val TAG = "CatRealistis"

/** Tanpa hasil selama ini (gambar kamera tak tersedia / galat) → cat 3D dipakai lagi. */
private const val UNHEALTHY_AFTER_NS = 1_500_000_000L

/** Hasil lebih tua dari ini tidak digambar (kamera sudah bergerak, cat akan meleset). */
private const val STALE_AFTER_NS = 400_000_000L

/** Area dinding tidak ditemukan sekian frame berturut-turut (dinding terlihat) → dinding itu pakai cat 3D. */
private const val FALLBACK_AFTER_FAILS = 8

/** Galat beruntun sebanyak ini → cat realistis berhenti untuk sesi ini, cat 3D dipakai. */
private const val MAX_ERRORS = 5

/** Batas pita tinggi dinding ARCore: sedikit di bawah lantai & di atas tinggi dinding. */
internal const val REALISTIC_BAND_BELOW_FLOOR_M = 0.25f
internal const val REALISTIC_BAND_ABOVE_TOP_M = 0.10f

/**
 * Satu dinding yang dicat, dibangun di thread frame.
 * @param key kunci dinding (sama dengan [SurfaceFinishController.wallPaint]).
 * @param id kunci + anchor: dinding yang dicat ulang dari ketukan baru membaca ulang warna aslinya.
 * @param seedsWorld titik benih dunia (x, y, z, …); titik pertama = titik ketuk.
 */
internal class RealisticWallSpec(
    val key: String,
    val id: String,
    val seedsWorld: FloatArray,
    val paintArgb: Int,
    val band: WallBand?,
)

/**
 * Gambar cat siap gambar: bitmap resolusi keluaran mesin, transformasi bitmap → gambar CPU → layar AR
 * (3×3 baris-utama), plus rotasi & intrinsik kamera saat gambar diambil (untuk kompensasi putaran).
 */
internal class RealisticPaintFrame(
    val bitmap: Bitmap,
    val bitmapToImage: FloatArray,
    val imageToView: FloatArray,
    val captureRotation: FloatArray,
    val camera: CameraModel,
)

private class PaintJob(
    val yuv: CameraYuv,
    val camera: CameraModel,
    val walls: List<RealisticWallSpec>,
    val requests: List<WallPaintRequest>,
    val blocked: List<FloatArray>,
    /** Titik layar dari sudut gambar CPU (0,0), (W,0), (0,H). */
    val imageToView: FloatArray,
    val imageWidth: Int,
    val imageHeight: Int,
)

/**
 * Cat dinding realistis (mode Cat, ARCore): tiap frame gambar kamera disalin, area dinding dicari di
 * thread pekerja ([WallPaintEngine]), lalu hasilnya digambar di atas kamera ([RealisticPaintOverlay]).
 * Frame dilewati selama pekerja sibuk, jadi kamera & UI tidak pernah menunggu.
 *
 * Aman untuk demo: galat atau gambar kamera yang tak tersedia tidak menghentikan AR; cat 3D lama
 * otomatis dipakai lagi ([healthy] = false atau dinding di [fallbackWalls]).
 */
@Stable
internal class RealisticWallPaint {
    /** Hasil terakhir yang digambar di atas kamera; null = tidak ada yang digambar. */
    var frame by mutableStateOf<RealisticPaintFrame?>(null)
        private set

    /** Rotasi kamera frame terakhir (3×3 baris-utama): cat digeser mengikuti putaran ponsel. */
    var cameraRotation by mutableStateOf<FloatArray?>(null)
        private set

    /** false = lapisan tidak menghasilkan gambar → semua dinding memakai cat 3D. */
    var healthy by mutableStateOf(true)
        private set

    /** Dinding (kunci) yang areanya tidak ditemukan di gambar kamera → memakai cat 3D. */
    val fallbackWalls = mutableStateMapOf<String, Boolean>()

    private val executor: ExecutorService = Executors.newSingleThreadExecutor { r ->
        Thread(r, "cat-realistis").apply { priority = Thread.NORM_PRIORITY - 1 }
    }
    private val busy = AtomicBoolean(false)
    private val main = Handler(Looper.getMainLooper())

    @Volatile
    private var released = false

    // ---- Hanya thread pekerja ----
    private val engine = WallPaintEngine()
    private val tracks = HashMap<String, WallTrack>()
    private var pixels = IntArray(0)
    private val bitmaps = arrayOfNulls<Bitmap>(3)
    private var nextBitmap = 0

    // ---- Hanya main thread (frame SceneView) ----
    private var yBuf = ByteArray(0)
    private var uBuf = ByteArray(0)
    private var vBuf = ByteArray(0)
    private val failStreak = HashMap<String, Int>()
    private var active = false
    private var activeSinceNs = 0L
    private var lastResultNs = 0L
    private var errors = 0

    /**
     * Tiap frame saat mode Cat + cat realistis aktif dan kamera melacak. Gambar kamera hanya diambil
     * bila pekerja kosong (frame lain dilewati). [blockedWorld]: 8 sudut kotak (24 float) perabot
     * virtual yang tidak boleh tertutup cat.
     */
    fun onFrame(frame: Frame, walls: List<RealisticWallSpec>, blockedWorld: List<FloatArray>) {
        val now = System.nanoTime()
        if (!active) {
            active = true
            activeSinceNs = now
        }
        val pose = FloatArray(16)
        frame.camera.pose.toMatrix(pose, 0)
        cameraRotation = PaintReprojection.rotationOf(pose)
        updateHealth(now)
        if (released || walls.isEmpty() || errors >= MAX_ERRORS) return
        if (!busy.compareAndSet(false, true)) return
        val job = try {
            capture(frame, walls, blockedWorld)
        } catch (t: Throwable) {
            // NotYetAvailableException di awal sesi, dsb.: lewati frame ini.
            null
        }
        if (job == null) {
            busy.set(false)
            return
        }
        try {
            executor.execute { process(job) }
        } catch (t: Throwable) {
            busy.set(false)
        }
    }

    /** Mode lain, cat realistis mati, "Lihat asli", atau pelacakan hilang: lapisan disembunyikan. */
    fun onInactive() {
        active = false
        if (frame != null) frame = null
    }

    fun release() {
        released = true
        frame = null
        executor.shutdown()
    }

    private fun updateHealth(now: Long) {
        val last = max(activeSinceNs, lastResultNs)
        val ok = errors < MAX_ERRORS && now - last < UNHEALTHY_AFTER_NS
        if (healthy != ok) healthy = ok
        if (frame != null && now - lastResultNs > STALE_AFTER_NS) frame = null
    }

    private fun capture(frame: Frame, walls: List<RealisticWallSpec>, blockedWorld: List<FloatArray>): PaintJob? {
        val camera = frame.camera
        if (camera.trackingState != TrackingState.TRACKING) return null
        return frame.acquireCameraImage().use { image ->
            if (image.format != ImageFormat.YUV_420_888) return@use null
            val planes = image.planes
            if (planes.size < 3 || planes[0].pixelStride != 1) return@use null
            val w = image.width
            val h = image.height
            yBuf = planes[0].buffer.copyInto(yBuf)
            uBuf = planes[1].buffer.copyInto(uBuf)
            vBuf = planes[2].buffer.copyInto(vBuf)
            val yuv = CameraYuv(w, h, yBuf, planes[0].rowStride, uBuf, vBuf, planes[1].rowStride, planes[1].pixelStride)

            val intrinsics = camera.imageIntrinsics
            val dims = intrinsics.imageDimensions
            val focal = intrinsics.focalLength
            val principal = intrinsics.principalPoint
            val sx = w.toFloat() / dims[0]
            val sy = h.toFloat() / dims[1]
            val m = FloatArray(16)
            camera.pose.toMatrix(m, 0)
            val model = CameraModel(m, focal[0] * sx, focal[1] * sy, principal[0] * sx, principal[1] * sy)

            val requests = walls.map { WallPaintRequest(projectAll(it.seedsWorld, model), it.paintArgb, it.band) }
            val blocked = blockedWorld.mapNotNull { projectHull(it, model) }
            val view = FloatArray(6)
            frame.transformCoordinates2d(
                Coordinates2d.IMAGE_PIXELS,
                floatArrayOf(0f, 0f, w.toFloat(), 0f, 0f, h.toFloat()),
                Coordinates2d.VIEW,
                view,
            )
            PaintJob(yuv, model, walls, requests, blocked, view, w, h)
        }
    }

    /** Thread pekerja. */
    private fun process(job: PaintJob) {
        try {
            engine.prepare(job.yuv, job.camera)
            if (job.blocked.isNotEmpty()) engine.setBlockedPolygons(job.blocked)
            val ids = job.walls.map { it.id }
            tracks.keys.retainAll(ids.toSet())
            val trackList = ids.map { tracks.getOrPut(it) { WallTrack() } }
            val statuses = engine.segment(job.requests, trackList)
            val ow = engine.outWidth
            val oh = engine.outHeight
            if (pixels.size != ow * oh) pixels = IntArray(ow * oh)
            engine.render(trackList, 1f, pixels)
            val bitmap = nextBitmap(ow, oh)
            bitmap.setPixels(pixels, 0, ow, 0, 0, ow, oh)
            val result = RealisticPaintFrame(
                bitmap = bitmap,
                bitmapToImage = PaintReprojection.scale(engine.outScale.toFloat()),
                imageToView = PaintReprojection.affineFromCorners(job.imageToView, job.imageWidth.toFloat(), job.imageHeight.toFloat()),
                captureRotation = PaintReprojection.rotationOf(job.camera.cameraToWorld),
                camera = job.camera,
            )
            main.post {
                try {
                    onResult(result, job.walls, statuses)
                } catch (t: Throwable) {
                    Log.w(TAG, "Hasil cat realistis tidak terpasang", t)
                    onError()
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Cat realistis gagal pada satu frame", t)
            main.post { onError() }
        }
    }

    private fun nextBitmap(w: Int, h: Int): Bitmap {
        val i = nextBitmap
        nextBitmap = (nextBitmap + 1) % bitmaps.size
        val existing = bitmaps[i]
        if (existing != null && existing.width == w && existing.height == h) return existing
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bitmaps[i] = it }
    }

    /** Main thread. Pekerja baru boleh mengambil frame berikutnya setelah hasil ini terpasang. */
    private fun onResult(result: RealisticPaintFrame?, walls: List<RealisticWallSpec>, statuses: List<WallPaintStatus>) {
        busy.set(false)
        if (released) return
        errors = 0
        lastResultNs = System.nanoTime()
        if (active && result != null) frame = result
        walls.forEachIndexed { i, wall ->
            when (statuses.getOrNull(i)) {
                WallPaintStatus.OK -> {
                    failStreak[wall.id] = 0
                    if (fallbackWalls.containsKey(wall.key)) fallbackWalls.remove(wall.key)
                }
                WallPaintStatus.FAIL -> {
                    val n = (failStreak[wall.id] ?: 0) + 1
                    failStreak[wall.id] = n
                    if (n >= FALLBACK_AFTER_FAILS && !fallbackWalls.containsKey(wall.key)) fallbackWalls[wall.key] = true
                }
                else -> Unit
            }
        }
        val keys = walls.map { it.key }.toSet()
        fallbackWalls.keys.filter { it !in keys }.forEach { fallbackWalls.remove(it) }
        failStreak.keys.retainAll(walls.map { it.id }.toSet())
    }

    private fun onError() {
        busy.set(false)
        errors++
        if (errors >= MAX_ERRORS) {
            healthy = false
            frame = null
        }
    }
}

/**
 * Gambar cat realistis di atas kamera. Tidak menangkap sentuhan (ketukan tetap sampai ke AR).
 * Tiap frame kamera, gambar digeser sesuai putaran ponsel sejak gambar itu diambil, jadi cat tidak
 * tertinggal di belakang dinding saat ponsel digerakkan.
 */
@Composable
internal fun RealisticPaintOverlay(paint: RealisticWallPaint, visible: Boolean, modifier: Modifier = Modifier) {
    val result = paint.frame
    if (!visible || result == null) return
    val drawPaint = remember { Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG) }
    val matrix = remember { Matrix() }
    Canvas(modifier.fillMaxSize()) {
        val now = paint.cameraRotation
        val toView = if (now != null && rotationDeltaCos(result.captureRotation, now) > MAX_COMPENSATION_COS) {
            val cam = result.camera
            PaintReprojection.multiply(
                result.imageToView,
                PaintReprojection.rotationHomography(result.captureRotation, now, cam.fx, cam.fy, cam.cx, cam.cy),
            )
        } else {
            result.imageToView
        }
        matrix.setValues(PaintReprojection.multiply(toView, result.bitmapToImage))
        drawIntoCanvas { it.nativeCanvas.drawBitmap(result.bitmap, matrix, drawPaint) }
    }
}

/** Putaran lebih dari ±20° sejak gambar diambil: tidak dikompensasi (gambar baru segera datang). */
private const val MAX_COMPENSATION_COS = 0.94f

/** cos sudut putaran antara dua rotasi (trace Rᵀ·R'). */
private fun rotationDeltaCos(a: FloatArray, b: FloatArray): Float {
    var trace = 0f
    for (i in 0 until 3) for (k in 0 until 3) trace += a[k * 3 + i] * b[k * 3 + i]
    return (trace - 1f) / 2f
}

/** Semua dinding bercat yang anchornya sedang dilacak → permintaan cat realistis frame ini. */
internal fun realisticWallSpecs(
    surfaces: SurfaceFinishController,
    paintsById: Map<String, Product>,
    manualAnchor: Anchor?,
    manualWall: ManualWall?,
): List<RealisticWallSpec> = surfaces.wallPaint.mapNotNull { (key, productId) ->
    val argb = paintsById[productId]?.let { parseHexColor(it.colorHex).toArgb() } ?: return@mapNotNull null
    if (key == MANUAL_WALL_KEY) {
        val anchor = manualAnchor ?: return@mapNotNull null
        val wall = manualWall ?: return@mapNotNull null
        val seeds = manualWallSeeds(anchor, wall, surfaces.wallHeightM) ?: return@mapNotNull null
        RealisticWallSpec(key, "$key@${System.identityHashCode(anchor)}", seeds, argb, null)
    } else {
        val (seeds, band) = surfaces.realisticSeeds(key) ?: return@mapNotNull null
        RealisticWallSpec(key, "$key@${System.identityHashCode(surfaces.wallAnchor(key))}", seeds, argb, band)
    }
}

/**
 * Titik benih dinding manual: ±1 m di atas kaki dinding (titik ketuk di garis lantai bukan dinding),
 * lalu titik cadangan ±70 cm ke kiri-kanan pada beberapa ketinggian.
 */
internal fun manualWallSeeds(anchor: Anchor, wall: ManualWall, heightM: Float): FloatArray? {
    if (anchor.trackingState != TrackingState.TRACKING) return null
    val pose = anchor.pose
    val along = pose.xAxis
    val o = pose.translation
    val half = min(0.7f, wall.widthM / 2f)
    val seeds = ArrayList<Float>(30)
    fun add(du: Float, up: Float) {
        seeds += o[0] + along[0] * du
        seeds += o[1] + up
        seeds += o[2] + along[2] * du
    }
    val h1 = min(1.0f, heightM * 0.4f)
    val h2 = min(1.6f, heightM * 0.6f)
    add(0f, h1)
    add(-half, h1); add(half, h1)
    add(0f, h2); add(-half, h2); add(half, h2)
    add(0f, 0.5f); add(-half, 0.5f); add(half, 0.5f)
    return seeds.toFloatArray()
}

/**
 * Kotak perabot virtual (8 sudut dunia) agar cat realistis tidak menutupinya: kotak dari ukuran resmi,
 * sama dengan kotak pengganti model (lantai: alas di anchor; dinding: menonjol dari dinding).
 */
internal fun furnitureBoxes(placed: List<PlacedFurniture>, anchors: Map<Long, FurnitureAnchor>): List<FloatArray> =
    placed.mapNotNull { p ->
        val fa = anchors[p.instanceId] ?: return@mapNotNull null
        if (fa.anchor.trackingState != TrackingState.TRACKING) return@mapNotNull null
        val w = p.item.widthCm / 100f
        val d = p.item.depthCm / 100f
        val h = p.item.heightCm / 100f
        val yaw = if (fa.onWall) 0f else Math.toRadians(p.rotationDeg.toDouble()).toFloat()
        val pose = fa.pose.compose(Pose.makeRotation(0f, sin(yaw / 2f), 0f, cos(yaw / 2f)))
        val xs = floatArrayOf(-w / 2f, w / 2f)
        val ys = if (fa.onWall) floatArrayOf(-h / 2f, h / 2f) else floatArrayOf(0f, h)
        val zs = if (fa.onWall) floatArrayOf(0f, d) else floatArrayOf(-d / 2f, d / 2f)
        val out = FloatArray(24)
        var k = 0
        for (x in xs) for (y in ys) for (z in zs) {
            val wp = pose.transformPoint(floatArrayOf(x, y, z))
            out[k++] = wp[0]
            out[k++] = wp[1]
            out[k++] = wp[2]
        }
        out
    }

/** Titik dunia → piksel gambar CPU. Titik di belakang kamera → (−1, −1) (di luar gambar, urutan tetap). */
private fun projectAll(world: FloatArray, cam: CameraModel): FloatArray {
    val out = FloatArray(world.size / 3 * 2)
    for (k in 0 until world.size / 3) {
        val p = project(world[3 * k], world[3 * k + 1], world[3 * k + 2], cam)
        out[2 * k] = p?.get(0) ?: -1f
        out[2 * k + 1] = p?.get(1) ?: -1f
    }
    return out
}

private fun project(x: Float, y: Float, z: Float, cam: CameraModel): FloatArray? {
    val m = cam.cameraToWorld
    val dx = x - m[12]
    val dy = y - m[13]
    val dz = z - m[14]
    val xc = m[0] * dx + m[1] * dy + m[2] * dz
    val yc = m[4] * dx + m[5] * dy + m[6] * dz
    val zc = m[8] * dx + m[9] * dy + m[10] * dz
    val depth = -zc
    if (depth < 0.1f) return null
    return floatArrayOf(cam.cx + cam.fx * xc / depth, cam.cy - cam.fy * yc / depth)
}

/** Siluet kotak (selubung cembung 8 sudut) dalam piksel gambar CPU; null bila sebagian di belakang kamera. */
private fun projectHull(box: FloatArray, cam: CameraModel): FloatArray? {
    val pts = FloatArray(box.size / 3 * 2)
    for (k in 0 until box.size / 3) {
        val p = project(box[3 * k], box[3 * k + 1], box[3 * k + 2], cam) ?: return null
        pts[2 * k] = p[0]
        pts[2 * k + 1] = p[1]
    }
    return WallPaintEngine.convexHull(pts)
}

private fun ByteBuffer.copyInto(reuse: ByteArray): ByteArray {
    val b = duplicate()
    b.rewind()
    val n = b.remaining()
    val out = if (reuse.size == n) reuse else ByteArray(n)
    b.get(out)
    return out
}
