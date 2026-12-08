package com.tokobangunan.buildcraft.presentation.ar_preview

import com.tokobangunan.buildcraft.data.local.SurfaceSeedData
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaintFamilyTest {

    @Test
    fun `hex to hsv`() {
        assertArrayEquals(floatArrayOf(0f, 1f, 1f), hexToHsv("#FF0000"), 1e-4f)
        assertArrayEquals(floatArrayOf(240f, 1f, 1f), hexToHsv("0000FF"), 1e-4f)
        assertNull(hexToHsv("#12"))
    }

    @Test
    fun `official Jotun colours fall into the five families`() {
        val expected = mapOf(
            "1001" to PaintFamily.PUTIH, "11364" to PaintFamily.PUTIH, "7236" to PaintFamily.PUTIH,
            "1024" to PaintFamily.NETRAL, "1281" to PaintFamily.NETRAL, "1391" to PaintFamily.NETRAL, "10679" to PaintFamily.NETRAL,
            "10005" to PaintFamily.HANGAT, "1987" to PaintFamily.HANGAT, "2087" to PaintFamily.HANGAT, "20118" to PaintFamily.HANGAT,
            "6402" to PaintFamily.SEJUK, "4223" to PaintFamily.SEJUK, "8493" to PaintFamily.SEJUK, "5490" to PaintFamily.SEJUK,
            "4403" to PaintFamily.GELAP, "9938" to PaintFamily.GELAP, "5550" to PaintFamily.GELAP, "10981" to PaintFamily.GELAP,
        )
        val byCode = SurfaceSeedData.paints.associateBy { it.colorCode }
        expected.forEach { (code, family) ->
            assertEquals(code, family, paintFamilyOf(byCode.getValue(code).colorHex))
        }
        // Tiap keluarga punya warna di picker.
        assertEquals(PaintFamily.entries.toSet(), SurfaceSeedData.paints.map { paintFamilyOf(it.colorHex) }.toSet())
    }

    @Test
    fun `paint labels come from the official name`() {
        val chi = SurfaceSeedData.paints.first { it.colorCode == "7236" && it.finishType == "Matt" }
        assertEquals("Chi", chi.paintColourName())
        assertEquals("Majestic True Beauty Matt", chi.paintLineName())
        assertEquals(PaintFinish.MATTE, chi.paintFinish)
        val sheen = SurfaceSeedData.paints.first { it.colorCode == "1001" && it.finishType == "Sheen" }
        assertEquals("Egg White", sheen.paintColourName())
        assertEquals(PaintFinish.SATIN, sheen.paintFinish)
        assertTrue(PaintFinish.GLOSSY.roughness < PaintFinish.SATIN.roughness)
    }

    @Test
    fun `tile helpers read official specs`() {
        val carrara = SurfaceSeedData.tiles.first { it.sku == "GT609852FR" }
        assertTrue(carrara.isGlossyTile)
        assertEquals(TileKind.GRANIT, carrara.tileKind)
        assertEquals(TileFamily.MARMER, carrara.tileFamily)
        assertEquals("60×60", carrara.tileSizeLabel)
        assertNull(carrara.pricePerM2) // harga & isi dus belum diverifikasi
        val adelaide = SurfaceSeedData.tiles.first { it.sku == "G442240" }
        assertEquals(TileKind.KERAMIK, adelaide.tileKind)
        assertTrue(!adelaide.isGlossyTile)
        assertEquals(TileFamily.KAYU, SurfaceSeedData.tiles.first { it.sku == "GT1222215R" }.tileFamily)
    }
}
