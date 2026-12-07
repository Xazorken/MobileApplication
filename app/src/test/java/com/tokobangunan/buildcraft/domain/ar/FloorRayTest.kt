package com.tokobangunan.buildcraft.domain.ar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.tan

class FloorRayTest {

    private val eps = 1e-4f

    /** Matriks perspektif column-major gaya OpenGL (seperti Matrix.perspectiveM / frustumM). */
    private fun perspective(fovYDeg: Float, aspect: Float, near: Float = 0.1f, far: Float = 100f): FloatArray {
        val f = 1f / tan(Math.toRadians(fovYDeg / 2.0)).toFloat()
        return FloatArray(16).apply {
            this[0] = f / aspect
            this[5] = f
            this[10] = -(far + near) / (far - near)
            this[11] = -1f
            this[14] = -2f * far * near / (far - near)
        }
    }

    /** Proyeksikan titik ruang kamera ke NDC dengan matriks column-major. */
    private fun project(m: FloatArray, x: Float, y: Float, z: Float): FloatArray {
        val cx = m[0] * x + m[4] * y + m[8] * z + m[12]
        val cy = m[1] * x + m[5] * y + m[9] * z + m[13]
        val cw = m[3] * x + m[7] * y + m[11] * z + m[15]
        return floatArrayOf(cx / cw, cy / cw)
    }

    @Test
    fun `view pixels map to OpenGL NDC with y up`() {
        val center = FloorRay.toNdc(540f, 1200f, 1080, 2400)!!
        assertEquals(0f, center[0], eps)
        assertEquals(0f, center[1], eps)
        val topLeft = FloorRay.toNdc(0f, 0f, 1080, 2400)!!
        assertEquals(-1f, topLeft[0], eps)
        assertEquals(1f, topLeft[1], eps)
        val bottomRight = FloorRay.toNdc(1080f, 2400f, 1080, 2400)!!
        assertEquals(1f, bottomRight[0], eps)
        assertEquals(-1f, bottomRight[1], eps)
        assertNull(FloorRay.toNdc(10f, 10f, 0, 2400))
    }

    @Test
    fun `screen centre looks straight ahead`() {
        val dir = FloorRay.cameraDirection(0f, 0f, perspective(60f, 0.45f))!!
        assertEquals(0f, dir[0], eps)
        assertEquals(0f, dir[1], eps)
        assertEquals(-1f, dir[2], eps)
    }

    @Test
    fun `direction projects back onto the tapped point`() {
        // Proyeksi simetris, titik utama bergeser (khas kamera ponsel), dan yang berotasi 90°.
        val offCentre = perspective(55f, 0.5f).also { it[8] = 0.03f; it[9] = -0.02f }
        val rotated = perspective(65f, 2.1f).let { p ->
            // Rotasi 90° di bidang layar: (x, y) → (−y, x) sebelum pembagian perspektif.
            FloatArray(16).also { r ->
                r[0] = -p[1]; r[4] = -p[5]; r[8] = -p[9]
                r[1] = p[0]; r[5] = p[4]; r[9] = p[8]
                r[10] = p[10]; r[11] = p[11]; r[14] = p[14]
            }
        }
        for (m in listOf(perspective(60f, 0.45f), offCentre, rotated)) {
            for ((nx, ny) in listOf(0.4f to -0.7f, -0.9f to 0.2f, 0f to -1f)) {
                val dir = FloorRay.cameraDirection(nx, ny, m)!!
                val back = project(m, dir[0], dir[1], dir[2])
                assertEquals(nx, back[0], eps)
                assertEquals(ny, back[1], eps)
            }
        }
    }

    @Test
    fun `non-perspective or degenerate matrices are rejected`() {
        val orthographic = FloatArray(16).apply { this[0] = 1f; this[5] = 1f; this[10] = -1f; this[15] = 1f }
        // Kolom x dan y sejajar → determinan 0, sistem 2×2 tidak punya jawaban tunggal.
        val degenerate = perspective(60f, 0.5f).also { it[0] = 0f; it[4] = 0f }
        assertNull(FloorRay.cameraDirection(0f, 0f, orthographic))
        assertNull(FloorRay.cameraDirection(0f, 0f, degenerate))
        assertNull(FloorRay.cameraDirection(0f, 0f, FloatArray(16)))
    }

    @Test
    fun `ray at 45 degrees down from 1,5 m meets the floor 1,5 m ahead`() {
        val hit = FloorRay.intersectHorizontal(
            origin = floatArrayOf(0.2f, 1.5f, -0.3f),
            direction = floatArrayOf(0f, -1f, -1f),
            planeY = 0f,
            maxDistanceM = 8f,
        )!!
        assertEquals(0.2f, hit[0], eps)
        assertEquals(0f, hit[1], eps)
        assertEquals(-1.8f, hit[2], eps)
    }

    @Test
    fun `floor below the origin works with negative heights`() {
        // ARCore sering menaruh asal dunia di posisi awal ponsel, jadi lantai bernilai y negatif.
        val hit = FloorRay.intersectHorizontal(
            origin = floatArrayOf(0f, 0f, 0f),
            direction = floatArrayOf(1f, -1f, 0f),
            planeY = -1.3f,
            maxDistanceM = 8f,
        )!!
        assertEquals(1.3f, hit[0], eps)
        assertEquals(-1.3f, hit[1], eps)
    }

    @Test
    fun `level, upward or too distant rays do not hit the floor`() {
        val origin = floatArrayOf(0f, 1.5f, 0f)
        assertNull(FloorRay.intersectHorizontal(origin, floatArrayOf(0f, 0f, -1f), 0f, 8f))
        assertNull(FloorRay.intersectHorizontal(origin, floatArrayOf(0f, 0.3f, -1f), 0f, 8f))
        // Turun 0,1 per 1 m maju → menyentuh lantai ±15 m jauhnya, melebihi batas 8 m.
        assertNull(FloorRay.intersectHorizontal(origin, floatArrayOf(0f, -0.1f, -1f), 0f, 8f))
        val nearlyLevel = FloorRay.intersectHorizontal(origin, floatArrayOf(0f, -0.1f, -1f), 0f, 20f)!!
        assertEquals(15f, -nearlyLevel[2], 0.01f)
    }

    @Test
    fun `points just past the floor edge are accepted, far ones are not`() {
        // Lantai terdeteksi 2 m × 1 m; tepi X di ±1 m, tepi Z di ±0,5 m.
        assertTrue(FloorRay.isNearExtents(0.9f, 0.4f, 2f, 1f, 0.75f))
        // Kaki dinding 60 cm di luar tepi poligon lantai: masih diterima.
        assertTrue(FloorRay.isNearExtents(0.3f, -1.1f, 2f, 1f, 0.75f))
        assertTrue(FloorRay.isNearExtents(-1.75f, 0f, 2f, 1f, 0.75f))
        // Ketukan di badan dinding → sinar menyentuh bidang lantai jauh di belakangnya: ditolak.
        assertFalse(FloorRay.isNearExtents(0f, 1.4f, 2f, 1f, 0.75f))
        assertFalse(FloorRay.isNearExtents(-1.8f, 0f, 2f, 1f, 0.75f))
    }

    @Test
    fun `plane above the camera is never returned`() {
        assertNull(FloorRay.intersectHorizontal(floatArrayOf(0f, 0f, 0f), floatArrayOf(0f, -1f, 0f), 0.5f, 8f))
    }
}
