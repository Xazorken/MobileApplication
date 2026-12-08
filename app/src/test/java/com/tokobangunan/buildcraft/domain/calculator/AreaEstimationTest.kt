package com.tokobangunan.buildcraft.domain.calculator

import com.tokobangunan.buildcraft.data.local.SurfaceSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Estimasi dari luas AR memakai data resmi saja; data yang belum ada tidak ditebak. */
class AreaEstimationTest {

    private val jotun = SurfaceSeedData.paints.first { it.colorCode == "1001" }
    private val roman60 = SurfaceSeedData.tiles.first { it.sku == "GT609852FR" }   // 60 × 60
    private val romanWood = SurfaceSeedData.tiles.first { it.sku == "GT1222216R" } // 120 × 20

    @Test
    fun `paint litres come from the official spread rate`() {
        // 8,4 m² × 2 lapis ÷ 10,5 m²/l = 1,6 liter.
        val r = MaterialEstimatorEngine.calculatePaintForArea(jotun, 8.4, coats = 2, areaSource = "AR")
        assertEquals(1.6, r.litersRequired!!, 1e-9)
        assertEquals(16.8, r.grossAreaM2, 1e-9)
        // Ukuran kaleng & harga belum diverifikasi → tidak ada kaleng & biaya.
        assertFalse(r.unitsKnown)
        assertEquals(0, r.unitsRequired)
        assertFalse(r.priceVerified)
        assertEquals(0.0, r.estimatedTotalCost, 0.0)
        assertEquals("AR", r.areaSource)
    }

    @Test
    fun `litres round up, cans only with a known pack and price only when verified`() {
        val r = MaterialEstimatorEngine.calculatePaintForArea(jotun, 10.0, coats = 2)
        assertEquals(2.0, r.litersRequired!!, 1e-9) // 20 ÷ 10,5 = 1,905 → dibulatkan KE ATAS per 0,1 l = 2,0
        val packed = jotun.copy(packSizeL = 2.5, price = 300_000.0, priceCheckedAt = 1L)
        val withCans = MaterialEstimatorEngine.calculatePaintForArea(packed, 30.0, coats = 2) // 60/10,5 = 5,8 l
        assertTrue(withCans.unitsKnown)
        assertEquals(3, withCans.unitsRequired)
        assertEquals(900_000.0, withCans.estimatedTotalCost, 0.0)
    }

    @Test
    fun `tile pieces come from the official size plus cutting allowance`() {
        // 4 m² + 10% = 4,4 m² ÷ 0,36 m² = 12,2 → 13 keping; isi dus belum diverifikasi.
        val r = MaterialEstimatorEngine.calculateTileForArea(roman60, 4.0, 10.0)
        assertEquals(13, r.piecesRequired)
        assertFalse(r.unitsKnown)
        assertEquals(0, r.unitsRequired)
        // 120 × 20 = 0,24 m²: 3 m² + 15% = 3,45 ÷ 0,24 = 14,4 → 15 bilah.
        assertEquals(15, MaterialEstimatorEngine.calculateTileForArea(romanWood, 3.0, 15.0).piecesRequired)
    }

    @Test
    fun `boxes once the official box content is known`() {
        val boxed = roman60.copy(piecesPerBox = 4, price = 200_000.0, priceCheckedAt = 1L) // 1,44 m²/dus
        val r = MaterialEstimatorEngine.calculateTileForArea(boxed, 12.0, 10.0) // 13,2 ÷ 1,44 = 9,2 → 10 dus
        assertTrue(r.unitsKnown)
        assertEquals(10, r.unitsRequired)
        assertEquals(40, r.piecesRequired)
        assertEquals(2_000_000.0, r.estimatedTotalCost, 0.0)
    }

    @Test
    fun `room based estimate of a real product does not invent packaging`() {
        val paint = MaterialEstimatorEngine.calculatePaint(jotun, 4.0, 3.0, 3.0)
        assertFalse(paint.unitsKnown)
        assertEquals(8.0, paint.litersRequired!!, 1e-9) // 42 m² × 2 ÷ 10,5
        val tile = MaterialEstimatorEngine.calculateTile(roman60, 4.0, 3.0)
        assertFalse(tile.unitsKnown)
        assertEquals(0, tile.groutOrPrimerUnits)
        assertNull(tile.litersRequired)
    }
}
