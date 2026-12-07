package com.tokobangunan.buildcraft.domain.ar

import com.tokobangunan.buildcraft.data.model.SurfaceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArSurfaceClassifierTest {

    @Test
    fun `wall needs at least 40 x 20 cm, like SceneView plane renderer`() {
        assertTrue(ArSurfaceClassifier.isLargeEnough(PlaneSample(SurfaceType.DINDING, 0.40f, 0.20f)))
        assertTrue(ArSurfaceClassifier.isLargeEnough(PlaneSample(SurfaceType.DINDING, 0.20f, 0.40f)))
        // Serpihan vertikal (tepi pintu, sisi lemari) tidak dihitung sebagai dinding.
        assertFalse(ArSurfaceClassifier.isLargeEnough(PlaneSample(SurfaceType.DINDING, 1.50f, 0.15f)))
        assertFalse(ArSurfaceClassifier.isLargeEnough(PlaneSample(SurfaceType.DINDING, 0.35f, 0.30f)))
    }

    @Test
    fun `floor threshold is lower than wall threshold`() {
        assertTrue(ArSurfaceClassifier.isLargeEnough(PlaneSample(SurfaceType.LANTAI, 0.20f, 0.10f)))
        // Sisi terpanjang < 20 cm, atau sisi terpendek < 10 cm → belum dihitung lantai.
        assertFalse(ArSurfaceClassifier.isLargeEnough(PlaneSample(SurfaceType.LANTAI, 0.19f, 0.15f)))
        assertFalse(ArSurfaceClassifier.isLargeEnough(PlaneSample(SurfaceType.LANTAI, 0.60f, 0.09f)))
        // Ukuran yang cukup untuk lantai belum cukup untuk dinding.
        assertFalse(ArSurfaceClassifier.isLargeEnough(PlaneSample(SurfaceType.DINDING, 0.20f, 0.10f)))
    }

    @Test
    fun `summary counts only planes that are large enough`() {
        val summary = ArSurfaceClassifier.summarize(
            listOf(
                PlaneSample(SurfaceType.LANTAI, 2.0f, 1.5f),
                PlaneSample(SurfaceType.LANTAI, 0.05f, 0.05f),
                PlaneSample(SurfaceType.DINDING, 1.2f, 0.9f),
                PlaneSample(SurfaceType.DINDING, 0.30f, 0.10f),
            ),
            inView = SurfaceType.DINDING,
        )
        assertEquals(1, summary.floorCount)
        assertEquals(1, summary.wallCount)
        assertTrue(summary.hasFloor)
        assertTrue(summary.hasWall)
        assertEquals(SurfaceType.DINDING, summary.inView)
    }

    @Test
    fun `empty session has nothing detected`() {
        val summary = ArSurfaceClassifier.summarize(emptyList())
        assertFalse(summary.hasWall)
        assertFalse(summary.hasFloor)
        assertNull(summary.inView)
    }

    @Test
    fun `stable reading switches only after required repeats`() {
        val reading = StableReading<SurfaceType?>(initial = null, required = 3)
        assertNull(reading.offer(SurfaceType.LANTAI))
        assertNull(reading.offer(SurfaceType.LANTAI))
        assertEquals(SurfaceType.LANTAI, reading.offer(SurfaceType.LANTAI))
    }

    @Test
    fun `stable reading ignores a single flicker`() {
        val reading = StableReading<SurfaceType?>(initial = SurfaceType.LANTAI, required = 3)
        assertEquals(SurfaceType.LANTAI, reading.offer(SurfaceType.DINDING))
        assertEquals(SurfaceType.LANTAI, reading.offer(SurfaceType.LANTAI))
        // Hitungan mulai dari awal setelah kembali ke nilai lama.
        assertEquals(SurfaceType.LANTAI, reading.offer(SurfaceType.DINDING))
        assertEquals(SurfaceType.LANTAI, reading.offer(SurfaceType.DINDING))
        assertEquals(SurfaceType.DINDING, reading.offer(SurfaceType.DINDING))
    }

    @Test
    fun `stable reading restarts count when candidate changes`() {
        val reading = StableReading<SurfaceType?>(initial = null, required = 2)
        assertNull(reading.offer(SurfaceType.DINDING))
        assertNull(reading.offer(SurfaceType.LANTAI))
        assertEquals(SurfaceType.LANTAI, reading.offer(SurfaceType.LANTAI))
    }
}
