package com.tokobangunan.buildcraft.domain.ar

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SurfaceFinishMathTest {

    @Test
    fun `polygon area uses shoelace and ignores winding`() {
        val square = floatArrayOf(-1f, -1f, 1f, -1f, 1f, 1f, -1f, 1f) // 2 × 2 m
        assertEquals(4f, SurfaceFinishMath.polygonArea(square), 1e-5f)
        assertEquals(4f, SurfaceFinishMath.polygonArea(square.reversedPairs()), 1e-5f)
        assertEquals(0f, SurfaceFinishMath.polygonArea(floatArrayOf(0f, 0f, 1f, 1f)), 0f)
    }

    @Test
    fun `shape path flips z so the rotated ShapeNode lands on the plane`() {
        assertArrayEquals(floatArrayOf(0.5f, -2f, -1f, 3f), SurfaceFinishMath.toShapePath(floatArrayOf(0.5f, 2f, -1f, -3f)), 0f)
    }

    @Test
    fun `texture period equals the physical tile size in metres`() {
        assertEquals(0.6f to 0.6f, SurfaceFinishMath.texturePeriodM(60, 60, herringbone = false))
        assertEquals(1.2f to 0.6f, SurfaceFinishMath.texturePeriodM(120, 60, herringbone = false))
        // Herringbone 120 × 20: persegi 2L = 2,4 m.
        assertEquals(2.4f to 2.4f, SurfaceFinishMath.texturePeriodM(120, 20, herringbone = true))
    }

    @Test
    fun `herringbone only for long planks`() {
        assertTrue(SurfaceFinishMath.supportsHerringbone(120, 20))
        assertTrue(SurfaceFinishMath.supportsHerringbone(20, 120))
        assertFalse(SurfaceFinishMath.supportsHerringbone(60, 60))
        assertTrue(SurfaceFinishMath.supportsHerringbone(120, 60))
        assertFalse(SurfaceFinishMath.supportsHerringbone(90, 40))
    }

    @Test
    fun `herringbone planks tile the period square exactly once`() {
        for ((l, w) in listOf(120f to 20f, 60f to 30f, 90f to 15f)) {
            val planks = SurfaceFinishMath.herringbonePlanks(l, w)
            val p = 2f * l
            // Titik uji di grid tak sejajar tepi bilah: tiap titik tertutup tepat satu bilah (tanpa celah/tumpang).
            var y = 0.37f
            while (y < p) {
                var x = 0.53f
                while (x < p) {
                    val hits = planks.count { it.contains(x, y) }
                    assertEquals("($x, $y) untuk $l×$w", 1, hits)
                    x += p / 23f
                }
                y += p / 19f
            }
            planks.forEach { assertTrue((it.w == l && it.h == w) || (it.w == w && it.h == l)) }
        }
    }

    private fun FloatArray.reversedPairs(): FloatArray {
        val n = size / 2
        return FloatArray(size) { i -> this[2 * (n - 1 - i / 2) + i % 2] }
    }
}
