package com.tokobangunan.buildcraft.domain.ar

import com.tokobangunan.buildcraft.data.local.SeedData
import com.tokobangunan.buildcraft.domain.model.PlacedFurniture
import com.tokobangunan.buildcraft.domain.model.PlacedFurnitureTotals
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class FurniturePlacementMathTest {

    private val eps = 1e-4f

    @Test
    fun `rotation is normalised to 0-360`() {
        assertEquals(345f, FurniturePlacementMath.normalizeDeg(-15f), eps)
        assertEquals(15f, FurniturePlacementMath.normalizeDeg(375f), eps)
        assertEquals(0f, FurniturePlacementMath.normalizeDeg(360f), eps)
    }

    @Test
    fun `yaw facing turns model front toward the viewer`() {
        // Pengguna di +X: depan model (+Z) harus diputar 90° ke +X.
        assertEquals((PI / 2).toFloat(), FurniturePlacementMath.yawFacing(0f, 0f, 2f, 0f)!!, eps)
        assertEquals(0f, FurniturePlacementMath.yawFacing(0f, 0f, 0f, 3f)!!, eps)
        assertNull(FurniturePlacementMath.yawFacing(1f, 1f, 1f, 1.001f))
    }

    @Test
    fun `yaw quaternion round trips`() {
        val yaw = 1.2f
        val q = FurniturePlacementMath.yawQuaternion(yaw)
        assertEquals(yaw, FurniturePlacementMath.yawOf(q[0], q[1], q[2], q[3]), eps)
    }

    @Test
    fun `local and world transforms are inverses`() {
        val origin = floatArrayOf(1f, 0.2f, -3f)
        val local = floatArrayOf(0.4f, 0.1f, -0.7f)
        val world = FurniturePlacementMath.localToWorld(origin, 0.8f, local)
        assertArrayEquals(local, FurniturePlacementMath.worldToLocal(origin, 0.8f, world), eps)
    }

    @Test
    fun `footprint corners follow width, depth and yaw`() {
        val straight = FurniturePlacementMath.footprintCorners(0f, 0f, 0f, 2f, 1f)
        assertArrayEquals(floatArrayOf(-1f, -0.5f), straight[0], eps)
        assertArrayEquals(floatArrayOf(1f, 0.5f), straight[2], eps)
        // Diputar 90°: lebar (2 m) kini membentang di sumbu Z.
        val turned = FurniturePlacementMath.footprintCorners(0f, 0f, (PI / 2).toFloat(), 2f, 1f)
        val xs = turned.map { it[0] }
        val zs = turned.map { it[1] }
        assertEquals(1f, xs.max() - xs.min(), eps)
        assertEquals(2f, zs.max() - zs.min(), eps)
    }

    @Test
    fun `ray hits a vertical wall plane`() {
        val hit = FurniturePlacementMath.intersectPlane(
            origin = floatArrayOf(0f, 1.4f, 0f),
            direction = floatArrayOf(0f, 0f, -1f),
            planePoint = floatArrayOf(0f, 0f, -2.5f),
            normal = floatArrayOf(0f, 0f, 1f),
            maxDistanceM = 8f,
        )
        assertNotNull(hit)
        assertArrayEquals(floatArrayOf(0f, 1.4f, -2.5f), hit, eps)
        // Bidang di belakang kamera / terlalu jauh / sejajar → tidak ada titik.
        assertNull(FurniturePlacementMath.intersectPlane(floatArrayOf(0f, 0f, 0f), floatArrayOf(0f, 0f, 1f), floatArrayOf(0f, 0f, -2f), floatArrayOf(0f, 0f, 1f), 8f))
        assertNull(FurniturePlacementMath.intersectPlane(floatArrayOf(0f, 0f, 0f), floatArrayOf(0f, 0f, -1f), floatArrayOf(0f, 0f, -9f), floatArrayOf(0f, 0f, 1f), 8f))
        assertNull(FurniturePlacementMath.intersectPlane(floatArrayOf(0f, 0f, 0f), floatArrayOf(1f, 0f, 0f), floatArrayOf(0f, 0f, -2f), floatArrayOf(0f, 0f, 1f), 8f))
    }

    @Test
    fun `sofa pushed into a wall is flagged, sofa in front of it is not`() {
        // Dinding di z = −2 menghadap +Z (ke ruangan); sofa 2 × 1 m.
        val wallPoint = floatArrayOf(0f, 1f, -2f)
        val normal = floatArrayOf(0f, 0f, 1f)
        fun check(centerZ: Float): Boolean {
            val corners = FurniturePlacementMath.footprintCorners(0f, centerZ, 0f, 2f, 1f)
                .map { floatArrayOf(it[0], 0f, it[1]) }
            return FurniturePlacementMath.penetratesWall(floatArrayOf(0f, 0f, centerZ), corners, wallPoint, normal) { true }
        }
        assertFalse(check(-1.4f))      // belakang sofa di z = −1,9: 10 cm dari dinding
        assertFalse(check(-1.52f))     // tembus 2 cm: masih dalam toleransi noise plane
        assertTrue(check(-1.7f))       // tembus 20 cm
        // Tembus di luar bentang dinding (lewat ujung dinding) tidak dihitung.
        val corners = FurniturePlacementMath.footprintCorners(0f, -1.7f, 0f, 2f, 1f).map { floatArrayOf(it[0], 0f, it[1]) }
        assertFalse(FurniturePlacementMath.penetratesWall(floatArrayOf(0f, 0f, -1.7f), corners, wallPoint, normal) { false })
    }

    @Test
    fun `duplicate sits one width plus gap to the right`() {
        assertArrayEquals(floatArrayOf(2.1f, 0f, 0f), FurniturePlacementMath.duplicateOffset(2f, 0f), eps)
        assertArrayEquals(floatArrayOf(0f, 0f, -2.1f), FurniturePlacementMath.duplicateOffset(2f, 90f), eps)
    }

    @Test
    fun `totals never add unverified prices`() {
        val items = SeedData.initialFurniture.take(3)
        val placed = items.mapIndexed { i, item -> PlacedFurniture(i.toLong(), item) }
        val totals = PlacedFurnitureTotals.of(placed)
        assertEquals(3, totals.itemCount)
        assertEquals(0, totals.verifiedCount)
        assertEquals(3, totals.unverifiedCount)
        assertEquals(0.0, totals.verifiedTotal, 0.0)

        val verified = items[0].copy(price = 1_500_000.0, priceCheckedAt = 1L)
        val mixed = PlacedFurnitureTotals.of(placed + PlacedFurniture(9, verified) + PlacedFurniture(10, verified))
        assertEquals(2, mixed.verifiedCount)
        assertEquals(3_000_000.0, mixed.verifiedTotal, 0.0)
        assertEquals(3, mixed.unverifiedCount)
    }
}
