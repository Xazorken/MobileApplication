package com.tokobangunan.buildcraft.domain.ar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class ManualWallGeometryTest {

    private val eps = 1e-4f

    private fun created(result: ManualWallResult): ManualWall {
        assertTrue("Expected Created, got $result", result is ManualWallResult.Created)
        return (result as ManualWallResult.Created).wall
    }

    /** Memutar vektor v dengan kuaternion q = (x, y, z, w): v' = q · v · q*. */
    private fun rotate(q: FloatArray, v: FloatArray): FloatArray {
        val (qx, qy, qz, qw) = q
        // t = 2 · (q.xyz × v)
        val tx = 2f * (qy * v[2] - qz * v[1])
        val ty = 2f * (qz * v[0] - qx * v[2])
        val tz = 2f * (qx * v[1] - qy * v[0])
        // v' = v + w · t + q.xyz × t
        return floatArrayOf(
            v[0] + qw * tx + (qy * tz - qz * ty),
            v[1] + qw * ty + (qz * tx - qx * tz),
            v[2] + qw * tz + (qx * ty - qy * tx),
        )
    }

    @Test
    fun `width is the horizontal distance between the two floor points`() {
        val wall = created(ManualWallGeometry.fromFloorPoints(0f, 0f, 0f, 3f, 0.02f, 4f))
        assertEquals(5f, wall.widthM, eps)
        assertEquals(ManualWallGeometry.DEFAULT_HEIGHT_M, wall.heightM, eps)
    }

    @Test
    fun `wall stands on the midpoint of the base line`() {
        val wall = created(ManualWallGeometry.fromFloorPoints(1f, -1.4f, 2f, 3f, -1.4f, -2f))
        assertEquals(2f, wall.centerX, eps)
        assertEquals(-1.4f, wall.centerY, eps)
        assertEquals(0f, wall.centerZ, eps)
    }

    @Test
    fun `rotation maps local X onto the direction from first to second point`() {
        val cases = listOf(
            floatArrayOf(0f, 0f, 0f, 2f, 0f, 0f),
            floatArrayOf(0f, 0f, 0f, 0f, 0f, -2f),
            floatArrayOf(1f, 0f, 1f, -2f, 0f, 3f),
            floatArrayOf(0.5f, 0f, -0.5f, -1.5f, 0f, -2.5f),
        )
        for (c in cases) {
            val wall = created(ManualWallGeometry.fromFloorPoints(c[0], c[1], c[2], c[3], c[4], c[5]))
            val dx = c[3] - c[0]
            val dz = c[5] - c[2]
            val len = sqrt(dx * dx + dz * dz)
            val x = rotate(wall.rotationQuaternion(), floatArrayOf(1f, 0f, 0f))
            assertEquals(dx / len, x[0], eps)
            assertEquals(0f, x[1], eps)
            assertEquals(dz / len, x[2], eps)
            // Rotasi murni pada sumbu Y: sumbu atas tetap tegak (dinding vertikal).
            val up = rotate(wall.rotationQuaternion(), floatArrayOf(0f, 1f, 0f))
            assertEquals(1f, up[1], eps)
        }
    }

    @Test
    fun `quaternion is unit length`() {
        val q = ManualWallGeometry.yawQuaternion(1.234f)
        assertEquals(1f, q.sumOf { (it * it).toDouble() }.toFloat(), eps)
    }

    @Test
    fun `points closer than 30 cm are rejected`() {
        val result = ManualWallGeometry.fromFloorPoints(0f, 0f, 0f, 0.2f, 0f, 0.1f)
        assertTrue(result is ManualWallResult.TooShort)
    }

    @Test
    fun `points further than 15 m are rejected`() {
        val result = ManualWallGeometry.fromFloorPoints(0f, 0f, 0f, 16f, 0f, 0f)
        assertTrue(result is ManualWallResult.TooWide)
    }

    @Test
    fun `one-tap wall stands on the tapped point and faces the viewer`() {
        // Ponsel di (1, _, 1), kaki dinding diketuk 2 m di depannya (arah −Z).
        val wall = ManualWallGeometry.facingViewer(1f, -1.3f, -1f, viewerX = 1f, viewerZ = 1f)!!
        assertEquals(1f, wall.centerX, eps)
        assertEquals(-1.3f, wall.centerY, eps)
        assertEquals(-1f, wall.centerZ, eps)
        assertEquals(ManualWallGeometry.ONE_TAP_WIDTH_M, wall.widthM, eps)
        // Sumbu X lokal (sepanjang dinding) tegak lurus garis pandang (0, 0, −2) → sejajar sumbu X dunia.
        val along = rotate(wall.rotationQuaternion(), floatArrayOf(1f, 0f, 0f))
        assertEquals(1f, kotlin.math.abs(along[0]), eps)
        assertEquals(0f, along[2], eps)
    }

    @Test
    fun `one-tap wall is perpendicular to an oblique line of sight`() {
        val wall = ManualWallGeometry.facingViewer(3f, 0f, 4f, viewerX = 0f, viewerZ = 0f)!!
        val along = rotate(wall.rotationQuaternion(), floatArrayOf(1f, 0f, 0f))
        // Garis pandang (3, 4)/5; hasil kali titik dengan arah dinding harus nol.
        assertEquals(0f, along[0] * 0.6f + along[2] * 0.8f, eps)
    }

    @Test
    fun `one-tap wall needs a point that is not right under the phone`() {
        assertEquals(null, ManualWallGeometry.facingViewer(0.1f, 0f, 0.1f, viewerX = 0f, viewerZ = 0f))
    }

    @Test
    fun `height difference between floor points does not change the width`() {
        val wall = created(ManualWallGeometry.fromFloorPoints(0f, 0f, 0f, 2f, 0.5f, 0f))
        assertEquals(2f, wall.widthM, eps)
    }
}
