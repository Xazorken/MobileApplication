package com.tokobangunan.buildcraft.domain.ar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WallPaintEngineTest {

    private val w = 640
    private val h = 480
    private val paint = 0xFF2E4A62.toInt()

    /** Gambar CPU sintetis: luma dari [luma] (x, y piksel CPU), kroma netral. */
    private fun image(luma: (Int, Int) -> Int): CameraYuv {
        val y = ByteArray(w * h) { i -> luma(i % w, i / w).coerceIn(0, 255).toByte() }
        val u = ByteArray((w / 2) * (h / 2)) { 128.toByte() }
        val v = ByteArray((w / 2) * (h / 2)) { 128.toByte() }
        return CameraYuv(w, h, y, w, u, v, w / 2, 1)
    }

    private fun paintOnce(
        yuv: CameraYuv,
        seedX: Float,
        seedY: Float,
        band: WallBand? = null,
        camera: CameraModel? = null,
        blocked: List<FloatArray> = emptyList(),
    ): Pair<WallPaintEngine, WallPaintStatus> {
        val engine = WallPaintEngine()
        engine.prepare(yuv, camera)
        if (blocked.isNotEmpty()) engine.setBlockedPolygons(blocked)
        val status = engine.segment(listOf(WallPaintRequest(floatArrayOf(seedX, seedY), paint, band)), listOf(WallTrack()))
        return engine to status.single()
    }

    @Test
    fun `paint fills the wall and stops at a dark object, reaching its real edge`() {
        // Dinding terang dengan kotak gelap (bingkai/perabot) di CPU x 200..399, y 150..299.
        val yuv = image { x, y -> if (x in 200..399 && y in 150..299) 60 else 180 }
        val (engine, status) = paintOnce(yuv, 60f, 60f)
        assertEquals(WallPaintStatus.OK, status)
        assertEquals("dinding jauh dari benda", 1, engine.labelAt(20, 20))
        assertEquals("di dalam benda", 0, engine.labelAt(150, 110))
        // Piksel kerja 99 = CPU 198..199: dinding tepat di samping benda tetap dicat (tanpa sisa garis).
        assertEquals("tepat di tepi benda", 1, engine.labelAt(99, 110))
        assertEquals("tepat di tepi benda (bawah)", 1, engine.labelAt(150, 150))
    }

    @Test
    fun `paint stops at a corner where the next wall is clearly darker`() {
        val yuv = image { x, _ -> if (x < 320) 180 else 115 }
        val (engine, status) = paintOnce(yuv, 100f, 240f)
        assertEquals(WallPaintStatus.OK, status)
        assertEquals(1, engine.labelAt(40, 120))
        assertEquals(1, engine.labelAt(158, 120))
        assertEquals(0, engine.labelAt(165, 120))
        assertEquals(0, engine.labelAt(300, 120))
    }

    @Test
    fun `soft lighting gradient across the wall is still one wall`() {
        // Cahaya jendela: dinding makin gelap ke kanan (220 → 130), tanpa tepi.
        val yuv = image { x, _ -> 220 - x * 90 / w }
        val (engine, status) = paintOnce(yuv, 320f, 240f)
        assertEquals(WallPaintStatus.OK, status)
        assertEquals(engine.workWidth * engine.workHeight, engine.regionSize(1))
    }

    @Test
    fun `seed that lands on an edge moves to the wall next to it`() {
        val yuv = image { x, y -> if (x in 200..399 && y in 150..299) 60 else 180 }
        // Di zona tepi (gradien hasil blur) sisi dinding, 6 px dari benda: benih pindah ke dinding polos.
        val (engine, status) = paintOnce(yuv, 194f, 220f)
        assertEquals(WallPaintStatus.OK, status)
        assertEquals(1, engine.labelAt(20, 20))
        assertEquals(0, engine.labelAt(150, 110))
    }

    @Test
    fun `seed outside the image reports out of view`() {
        val yuv = image { _, _ -> 180 }
        val (_, status) = paintOnce(yuv, -1f, -1f)
        assertEquals(WallPaintStatus.OUT_OF_VIEW, status)
    }

    @Test
    fun `wall band keeps paint between floor and wall height`() {
        // Kamera di titik asal menghadap −z; dinding di z = −3. Pita tinggi dunia −1,5 … 0,5 m.
        val identity = FloatArray(16).also { it[0] = 1f; it[5] = 1f; it[10] = 1f; it[15] = 1f }
        val camera = CameraModel(identity, fx = 500f, fy = 500f, cx = 320f, cy = 240f)
        val band = WallBand(px = 0f, py = 0f, pz = -3f, nx = 0f, nz = 1f, yMin = -1.5f, yMax = 0.5f)
        val yuv = image { _, _ -> 180 }
        val (engine, status) = paintOnce(yuv, 320f, 300f, band, camera)
        assertEquals(WallPaintStatus.OK, status)
        // Tinggi dunia = 3 × −(v − 240)/500: v < ±157 berada di atas 0,5 m.
        assertEquals("di atas tinggi dinding", 0, engine.labelAt(160, 40))
        assertEquals("di dalam pita", 1, engine.labelAt(160, 120))
        assertEquals("bawah layar masih di atas lantai", 1, engine.labelAt(160, 235))
    }

    @Test
    fun `virtual furniture silhouette is never painted`() {
        val yuv = image { _, _ -> 180 }
        val sofa = floatArrayOf(300f, 200f, 500f, 200f, 500f, 400f, 300f, 400f)
        val (engine, status) = paintOnce(yuv, 60f, 60f, blocked = listOf(sofa))
        assertEquals(WallPaintStatus.OK, status)
        assertEquals(0, engine.labelAt(200, 150))
        assertEquals(1, engine.labelAt(100, 150))
        val out = IntArray(engine.outWidth * engine.outHeight)
        engine.render(listOf(WallTrack().apply { shadeY = 180f }), 1f, out)
        assertEquals(0, out[300 * engine.outWidth + 400] ushr 24)
        assertEquals(255, out[100 * engine.outWidth + 100] ushr 24)
    }

    @Test
    fun `render keeps the wall's shading under the paint colour`() {
        // Dinding dengan bayangan lembut: kiri terang, kanan lebih gelap.
        val yuv = image { x, _ -> 200 - x * 60 / w }
        val engine = WallPaintEngine()
        engine.prepare(yuv, null)
        val track = WallTrack()
        engine.segment(listOf(WallPaintRequest(floatArrayOf(320f, 240f), paint, null)), listOf(track))
        val out = IntArray(engine.outWidth * engine.outHeight)
        engine.render(listOf(track), 1f, out)
        val bright = out[240 * w + 20]
        val dark = out[240 * w + 620]
        assertEquals(255, bright ushr 24)
        assertEquals(255, dark ushr 24)
        assertTrue("sisi terang lebih terang", (bright and 0xFF) > (dark and 0xFF))
        assertTrue("warna tetap biru cat", (dark and 0xFF) > ((dark shr 16) and 0xFF))
    }

    @Test
    fun `shade table maps the wall's median brightness to the exact paint colour`() {
        val lut = WallPaintEngine.shadeLut(0xFFC8643C.toInt(), 150f)
        val mid = lut[150]
        assertEquals(0xC8, (mid shr 16) and 0xFF, 1)
        assertEquals(0x64, (mid shr 8) and 0xFF, 1)
        assertEquals(0x3C, mid and 0xFF, 1)
        for (y in 1 until 256) {
            assertTrue((lut[y] shr 8 and 0xFF) >= (lut[y - 1] shr 8 and 0xFF))
        }
        assertEquals(0, lut[0] and 0xFFFFFF)
    }

    @Test
    fun `convex hull of a projected box keeps only the outline`() {
        val pts = floatArrayOf(0f, 0f, 10f, 0f, 10f, 10f, 0f, 10f, 5f, 5f, 2f, 8f)
        val hull = WallPaintEngine.convexHull(pts)
        assertEquals(8, hull.size)
        val corners = (0 until 4).map { hull[2 * it] to hull[2 * it + 1] }.toSet()
        assertEquals(setOf(0f to 0f, 10f to 0f, 10f to 10f, 0f to 10f), corners)
    }

    private fun assertEquals(expected: Int, actual: Int, tolerance: Int) {
        assertTrue("expected $expected ± $tolerance but was $actual", kotlin.math.abs(expected - actual) <= tolerance)
    }
}
