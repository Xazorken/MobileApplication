package com.tokobangunan.buildcraft.domain.ar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.round
import kotlin.math.sin
import kotlin.random.Random

class FloorGridDetectorTest {

    private val n = FloorGridDetector.SIZE
    private val cell = FloorGridDetector.CELL_M

    /** Kecerahan lantai berkeramik (nat gelap) di titik dunia (x, z): ukuran [period], sudut [angleDeg]. */
    private fun floorShade(x: Float, z: Float, angleDeg: Double, period: Float, u0: Float, v0: Float, groutM: Float, pixelM: Float): Float {
        val a = Math.toRadians(angleDeg)
        val u = (x * cos(a) + z * sin(a)).toFloat() - u0
        val v = (-x * sin(a) + z * cos(a)).toFloat() - v0
        fun coverage(t: Float): Float {
            val d = abs(t - period * round(t / period))
            return ((groutM / 2f + pixelM / 2f - d) / pixelM).coerceIn(0f, 1f) * (groutM / pixelM).coerceAtMost(1f)
        }
        val cov = maxOf(coverage(u), coverage(v))
        return 205f - 90f * cov
    }

    /** Selisih dua posisi garis modulo periode (−P/2..P/2). */
    private fun modDiff(a: Float, b: Float, period: Float): Float {
        val d = (a - b) % period
        return when {
            d > period / 2 -> d - period
            d < -period / 2 -> d + period
            else -> d
        }
    }

    @Test
    fun `reads a 60 cm grid with lighting, glare, noise and hidden areas`() {
        val rnd = Random(7)
        val angle = 17.0
        val u0 = 0.13f
        val v0 = -0.21f
        val half = (n - 1) / 2f
        val lum = FloatArray(n * n) { idx ->
            val i = idx % n
            val j = idx / n
            val x = (i - half) * cell
            val z = (j - half) * cell
            // Bagian jendela tidak terlihat kamera.
            if (z > 0.7f || x < -1.0f) return@FloatArray Float.NaN
            val glare = 45f * exp(-((x - 0.3f) * (x - 0.3f) + (z + 0.2f) * (z + 0.2f)) / 0.02f)
            floorShade(x, z, angle, 0.6f, u0, v0, 0.003f, cell) + 18f * x + glare + rnd.nextFloat() * 12f - 6f
        }
        val reading = FloorGridDetector.detect(lum)
        assertNotNull(reading)
        val r = reading!!
        assertEquals(angle, Math.toDegrees(r.angleRad.toDouble()), 0.6)
        assertEquals(0.6f, r.periodUM, 0.01f)
        assertEquals(0.6f, r.periodVM, 0.01f)
        assertEquals(0f, modDiff(r.lineUM, u0, 0.6f), 0.008f)
        assertEquals(0f, modDiff(r.lineVM, v0, 0.6f), 0.008f)
        // Garis terdekat ke titik awal.
        assertTrue(abs(r.lineUM) <= 0.3f && abs(r.lineVM) <= 0.3f)
    }

    @Test
    fun `rectangular planks give two different periods`() {
        val half = (n - 1) / 2f
        val angle = 4.0
        val a = Math.toRadians(angle)
        val lum = FloatArray(n * n) { idx ->
            val x = (idx % n - half) * cell
            val z = (idx / n - half) * cell
            val u = (x * cos(a) + z * sin(a)).toFloat()
            val v = (-x * sin(a) + z * cos(a)).toFloat()
            // 20 cm × 40 cm, garis lurus (tanpa selang-seling) agar kedua periode murni.
            val du = abs(u - 0.2f * round(u / 0.2f))
            val dv = abs(v - 0.4f * round(v / 0.4f))
            if (du < 0.003f || dv < 0.003f) 90f else 180f
        }
        val r = FloorGridDetector.detect(lum)!!
        assertEquals(angle, Math.toDegrees(r.angleRad.toDouble()), 0.6)
        assertEquals(0.2f, r.periodUM, 0.01f)
        assertEquals(0.4f, r.periodVM, 0.01f)
    }

    @Test
    fun `plain floor without grout lines is not read as a grid`() {
        val rnd = Random(3)
        val lum = FloatArray(n * n) { 190f + rnd.nextFloat() * 10f }
        assertNull(FloorGridDetector.detect(lum))
        assertNull(FloorGridDetector.detect(FloatArray(n * n) { Float.NaN }))
    }

    /**
     * Ujung ke ujung dengan konvensi ARCore (Camera.getPose + getImageIntrinsics): lantai dirender
     * ke gambar 640×480 dari kamera setinggi 1,4 m yang menunduk 50°, lalu dibaca balik.
     */
    @Test
    fun `projects the camera image onto the floor with ARCore conventions`() {
        val w = 640
        val h = 480
        val f = 500f
        val cx = 320f
        val cy = 240f
        val camY = 1.4f
        val pitch = Math.toRadians(50.0)
        val yaw = Math.toRadians(25.0) // kamera juga menoleh
        // Sumbu kamera di dunia (kolom matriks kamera→dunia).
        val look = floatArrayOf((-sin(yaw) * cos(pitch)).toFloat(), (-sin(pitch)).toFloat(), (-cos(yaw) * cos(pitch)).toFloat())
        val xC = floatArrayOf(cos(yaw).toFloat(), 0f, (-sin(yaw)).toFloat())
        val zC = floatArrayOf(-look[0], -look[1], -look[2])
        val yC = floatArrayOf(
            zC[1] * xC[2] - zC[2] * xC[1],
            zC[2] * xC[0] - zC[0] * xC[2],
            zC[0] * xC[1] - zC[1] * xC[0],
        )
        val t = floatArrayOf(0.4f, camY, -0.3f)
        val angle = 31.0
        val u0 = 0.05f
        val v0 = 0.22f
        val luma = ByteArray(w * h)
        for (py in 0 until h) {
            for (px in 0 until w) {
                var acc = 0f
                for (sy in 0..1) for (sx in 0..1) {
                    val dxC = (px - 0.25f + sx * 0.5f - cx) / f
                    val dyC = -(py - 0.25f + sy * 0.5f - cy) / f
                    val dir = FloatArray(3) { k -> xC[k] * dxC + yC[k] * dyC - zC[k] }
                    if (dir[1] >= -1e-4f) continue
                    val s = -camY / dir[1]
                    acc += floorShade(t[0] + dir[0] * s, t[2] + dir[2] * s, angle, 0.6f, u0, v0, 0.004f, 0.002f)
                }
                luma[py * w + px] = (acc / 4f).toInt().coerceIn(0, 255).toByte()
            }
        }
        val worldToCamera = FloatArray(16)
        for (k in 0..2) {
            worldToCamera[k * 4] = xC[k]
            worldToCamera[k * 4 + 1] = yC[k]
            worldToCamera[k * 4 + 2] = zC[k]
        }
        worldToCamera[12] = -(xC[0] * t[0] + xC[1] * t[1] + xC[2] * t[2])
        worldToCamera[13] = -(yC[0] * t[0] + yC[1] * t[1] + yC[2] * t[2])
        worldToCamera[14] = -(zC[0] * t[0] + zC[1] * t[1] + zC[2] * t[2])
        worldToCamera[15] = 1f
        // Titik awal = titik lantai di tengah layar.
        val s = camY / -look[1]
        val ox = t[0] + look[0] * s
        val oz = t[2] + look[2] * s

        val lum = FloorGridDetector.sampleFloor(luma, w, h, w, f, f, cx, cy, worldToCamera, ox, 0f, oz)
        val r = FloorGridDetector.detect(lum)!!
        assertEquals(angle, Math.toDegrees(r.angleRad.toDouble()), 0.8)
        assertEquals(0.6f, r.periodUM, 0.015f)
        // Posisi garis relatif titik awal = posisi absolut − proyeksi titik awal.
        val a = Math.toRadians(angle)
        val originU = (ox * cos(a) + oz * sin(a)).toFloat()
        val originV = (-ox * sin(a) + oz * cos(a)).toFloat()
        assertEquals(0f, modDiff(r.lineUM + originU, u0, 0.6f), 0.012f)
        assertEquals(0f, modDiff(r.lineVM + originV, v0, 0.6f), 0.012f)
    }

    @Test
    fun `wall extent grows over connected depth points only`() {
        // Titik dinding bersambung 0..3,2 m, celah 20 cm (perabot), lalu tembok lain mulai 5 m.
        val pts = buildList {
            var s = -0.5f
            while (s < 3.2f) {
                if (s !in 1.4f..1.6f) repeat(4) { add(s) }
                s += 0.05f
            }
            var t = 5f
            while (t < 6f) { repeat(4) { add(t) }; t += 0.05f }
        }.toFloatArray()
        val (lo, hi) = WallExtentMath.grow(pts, pts.size, 0f, 1f)
        assertEquals(-0.5f, lo, 0.11f)
        assertEquals(3.2f, hi, 0.11f)
        // Tanpa titik: rentang tetap.
        assertEquals(0f to 1f, WallExtentMath.grow(FloatArray(0), 0, 0f, 1f))
    }
}
