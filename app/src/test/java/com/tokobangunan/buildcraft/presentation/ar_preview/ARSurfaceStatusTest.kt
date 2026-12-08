package com.tokobangunan.buildcraft.presentation.ar_preview

import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.ar.SurfaceSummary
import com.tokobangunan.buildcraft.domain.model.ArEngine
import com.tokobangunan.buildcraft.domain.model.ArSessionState
import com.tokobangunan.buildcraft.domain.model.ManualWallStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ARSurfaceStatusTest {

    private val tracking = ArSessionState(isTracking = true)

    @Test
    fun `wall in view suggests Cat from the other modes`() {
        assertEquals(listOf(ARMode.CAT), suggestedModes(ARMode.KERAMIK, SurfaceType.DINDING))
        assertEquals(listOf(ARMode.CAT), suggestedModes(ARMode.PERABOTAN, SurfaceType.DINDING))
        assertTrue(suggestedModes(ARMode.CAT, SurfaceType.DINDING).isEmpty())
    }

    @Test
    fun `floor in view suggests Keramik or Perabotan from Cat`() {
        assertEquals(listOf(ARMode.KERAMIK, ARMode.PERABOTAN), suggestedModes(ARMode.CAT, SurfaceType.LANTAI))
        assertTrue(suggestedModes(ARMode.KERAMIK, SurfaceType.LANTAI).isEmpty())
        assertTrue(suggestedModes(ARMode.PERABOTAN, SurfaceType.LANTAI).isEmpty())
    }

    @Test
    fun `no surface in view means no suggestion`() {
        ARMode.entries.forEach { assertTrue(suggestedModes(it, null).isEmpty()) }
    }

    @Test
    fun `pill reports the surface in the middle of the screen first`() {
        val session = tracking.copy(
            surfaces = SurfaceSummary(wallCount = 1, floorCount = 1, inView = SurfaceType.LANTAI)
        )
        assertEquals("Lantai terdeteksi", arDetectionText(session, ARMode.KERAMIK))
    }

    @Test
    fun `pill summarises tracked planes when nothing is in the middle`() {
        assertEquals(
            "Dinding & lantai terdeteksi",
            arDetectionText(tracking.copy(surfaces = SurfaceSummary(wallCount = 2, floorCount = 1)), ARMode.CAT)
        )
        assertEquals(
            "Dinding terdeteksi",
            arDetectionText(tracking.copy(surfaces = SurfaceSummary(wallCount = 1)), ARMode.CAT)
        )
        assertEquals("Mencari dinding…", arDetectionText(tracking, ARMode.CAT))
        assertEquals("Mencari lantai…", arDetectionText(tracking, ARMode.KERAMIK))
    }

    @Test
    fun `pill mentions depth only when supported, room replaces it in Perabotan`() {
        val withDepth = tracking.copy(isDepthSupported = true, surfaces = SurfaceSummary(floorCount = 1))
        assertEquals("Lantai terdeteksi • Depth aktif", arDetectionText(withDepth, ARMode.KERAMIK))
        assertEquals(
            "Lantai terdeteksi • Ruang Tamu",
            arDetectionText(withDepth, ARMode.PERABOTAN, roomName = "Ruang Tamu")
        )
        val noDepth = withDepth.copy(isDepthSupported = false)
        assertEquals("Lantai terdeteksi", arDetectionText(noDepth, ARMode.KERAMIK))
    }

    @Test
    fun `manual wall shows its width in Cat mode`() {
        val session = tracking.copy(
            manualWallStep = ManualWallStep.DONE,
            manualWallWidthM = 2.4f,
            manualWallMeasured = true,
        )
        assertEquals("Dinding manual • lebar 2,40 m", arDetectionText(session, ARMode.CAT))
        assertTrue(arDetectionLive(session))
        // Dinding satu ketukan: lebarnya perkiraan, bukan hasil ukur.
        val oneTap = session.copy(manualWallWidthM = 3f, manualWallMeasured = false)
        assertEquals("Dinding manual • perkiraan 3,00 m", arDetectionText(oneTap, ARMode.CAT))
    }

    @Test
    fun `pill waits for tracking before claiming anything`() {
        val session = ArSessionState(isTracking = false, surfaces = SurfaceSummary(wallCount = 1))
        assertEquals("Menyiapkan pelacakan AR…", arDetectionText(session, ARMode.CAT))
        assertFalse(arDetectionLive(session))
    }

    @Test
    fun `manual wall is offered once the wall scan stalls in Cat`() {
        val stalled = ArSessionState(engine = ArEngine.ARCORE, isTracking = true, wallScanStalled = true)
        assertTrue(shouldOfferManualWall(stalled, ARMode.CAT))
        assertFalse(shouldOfferManualWall(stalled.copy(wallScanStalled = false), ARMode.CAT))
        assertFalse(shouldOfferManualWall(stalled, ARMode.KERAMIK))
        assertFalse(shouldOfferManualWall(stalled, ARMode.PERABOTAN))
        assertFalse(shouldOfferManualWall(stalled.copy(engine = ArEngine.KLASIK), ARMode.CAT))
        // Dinding ditemukan belakangan, sedang memilih titik, atau dinding manual sudah ada.
        assertFalse(shouldOfferManualWall(stalled.copy(wallFound = true), ARMode.CAT))
        assertFalse(shouldOfferManualWall(stalled.copy(manualWallStep = ManualWallStep.PICK_FIRST), ARMode.CAT))
        assertFalse(shouldOfferManualWall(stalled.copy(manualWallStep = ManualWallStep.DONE), ARMode.CAT))
    }

    @Test
    fun `picking steps are the two tap steps only`() {
        assertTrue(ManualWallStep.PICK_FIRST.isPicking)
        assertTrue(ManualWallStep.PICK_SECOND.isPicking)
        assertFalse(ManualWallStep.OFF.isPicking)
        assertFalse(ManualWallStep.DONE.isPicking)
    }
}
