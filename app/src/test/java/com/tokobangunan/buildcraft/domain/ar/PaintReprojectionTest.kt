package com.tokobangunan.buildcraft.domain.ar

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class PaintReprojectionTest {

    private val fx = 500f
    private val fy = 505f
    private val cx = 322f
    private val cy = 238f

    /** Rotasi kamera→dunia (baris-utama): yaw di sumbu Y lalu pitch di sumbu X. */
    private fun rotation(yawDeg: Double, pitchDeg: Double): FloatArray {
        val y = Math.toRadians(yawDeg)
        val p = Math.toRadians(pitchDeg)
        val ry = floatArrayOf(cos(y).toFloat(), 0f, sin(y).toFloat(), 0f, 1f, 0f, -sin(y).toFloat(), 0f, cos(y).toFloat())
        val rx = floatArrayOf(1f, 0f, 0f, 0f, cos(p).toFloat(), -sin(p).toFloat(), 0f, sin(p).toFloat(), cos(p).toFloat())
        return PaintReprojection.multiply(ry, rx)
    }

    /** Arah dunia → piksel kamera dengan rotasi [r] (kamera di titik asal). */
    private fun project(r: FloatArray, dx: Float, dy: Float, dz: Float): FloatArray {
        val rt = PaintReprojection.transpose(r)
        val xc = rt[0] * dx + rt[1] * dy + rt[2] * dz
        val yc = rt[3] * dx + rt[4] * dy + rt[5] * dz
        val zc = rt[6] * dx + rt[7] * dy + rt[8] * dz
        val d = -zc
        return floatArrayOf(cx + fx * xc / d, cy - fy * yc / d)
    }

    @Test
    fun `paint computed on an older frame lands where the wall is after the phone turns`() {
        val capture = rotation(10.0, -5.0)
        val current = rotation(14.0, -3.0)
        val h = PaintReprojection.rotationHomography(capture, current, fx, fy, cx, cy)
        for ((dx, dy, dz) in listOf(Triple(0.3f, 0.1f, -3f), Triple(-0.8f, -0.4f, -2.5f), Triple(0.9f, 0.6f, -4f))) {
            val before = project(capture, dx, dy, dz)
            val after = project(current, dx, dy, dz)
            val mapped = PaintReprojection.apply(h, before[0], before[1])
            assertEquals(after[0], mapped[0], 0.05f)
            assertEquals(after[1], mapped[1], 0.05f)
        }
    }

    @Test
    fun `no rotation means no shift`() {
        val r = rotation(30.0, 12.0)
        val h = PaintReprojection.rotationHomography(r, r, fx, fy, cx, cy)
        val p = PaintReprojection.apply(h, 100f, 400f)
        assertEquals(100f, p[0], 1e-3f)
        assertEquals(400f, p[1], 1e-3f)
    }

    @Test
    fun `pose matrix rotation is read column-major`() {
        // ARCore toMatrix: kolom 0 = sumbu x kamera di dunia.
        val m = FloatArray(16)
        m[0] = 0f; m[1] = 0f; m[2] = -1f
        m[4] = 0f; m[5] = 1f; m[6] = 0f
        m[8] = 1f; m[9] = 0f; m[10] = 0f
        m[15] = 1f
        val r = PaintReprojection.rotationOf(m)
        // Baris-utama: kolom 0 = (0, 0, −1).
        assertEquals(0f, r[0], 0f)
        assertEquals(0f, r[3], 0f)
        assertEquals(-1f, r[6], 0f)
        assertEquals(1f, r[2], 0f)
    }

    @Test
    fun `affine from three view corners maps the image corners`() {
        val view = floatArrayOf(1080f, -100f, 1080f, 2440f, -360f, -100f) // potret: diputar 90°
        val a = PaintReprojection.affineFromCorners(view, 640f, 480f)
        val c = PaintReprojection.apply(a, 640f, 0f)
        assertEquals(1080f, c[0], 1e-3f)
        assertEquals(2440f, c[1], 1e-3f)
        val d = PaintReprojection.apply(a, 0f, 480f)
        assertEquals(-360f, d[0], 1e-3f)
        assertEquals(-100f, d[1], 1e-3f)
    }
}
