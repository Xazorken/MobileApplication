package com.tokobangunan.buildcraft.data.local

import com.tokobangunan.buildcraft.data.model.AssetSources
import com.tokobangunan.buildcraft.data.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Data cat & keramik nyata: lengkap, dari sumber resmi, dan tidak ada angka tebakan. */
class SurfaceSeedDataTest {

    private val products = SeedData.initialProducts

    @Test
    fun `ids are unique and retired synthetic products are gone`() {
        assertEquals(products.size, products.map { it.id }.toSet().size)
        assertTrue(products.none { it.id in SeedData.retiredProductIds })
        assertEquals(38, SurfaceSeedData.paints.size) // 19 warna × (Matt, Sheen)
        assertEquals(10, SurfaceSeedData.tiles.size)
    }

    @Test
    fun `paints carry official colour data`() {
        SurfaceSeedData.paints.forEach { p ->
            assertEquals(Category.CAT_INTERIOR, p.category)
            assertTrue(p.name, p.colorHex.matches(Regex("#[0-9A-F]{6}")))
            assertTrue(p.name, p.colorCode!!.matches(Regex("\\d{4,5}")))
            assertTrue(p.name, p.productUrl!!.startsWith("https://www.jotun.com/id-id/decorative/colours/interior/all-interior-colours/${p.colorCode}-"))
            assertTrue(p.name, p.sku == "59403" || p.sku == "59402")
            assertEquals(10.5, p.spreadRateM2PerL!!, 0.0)
            assertEquals(AssetSources.JOTUN_COLOUR_DATA, p.assetSource)
            assertEquals(AssetSources.jotunInfo.license, p.assetLicense)
            // Belum ada di sumber resmi → tidak diisi.
            assertNull(p.packSizeL)
            assertNull(p.priceCheckedAt)
            assertFalse(p.hasVerifiedPrice)
            assertTrue(p.description.contains("PERLU DIVERIFIKASI"))
        }
    }

    @Test
    fun `tiles carry official specs and no unlicensed texture`() {
        SurfaceSeedData.tiles.forEach { t ->
            assertEquals(Category.KERAMIK_LANTAI, t.category)
            assertTrue(t.name, t.sku!!.isNotBlank())
            assertTrue(t.name, t.productUrl!!.startsWith("https://roman.co.id/en/products/"))
            assertTrue(t.name, (t.tileDimensionWidthCm ?: 0) > 0 && (t.tileDimensionLengthCm ?: 0) > 0)
            assertEquals(AssetSources.ROMAN_PRODUCT_DATA, t.assetSource)
            assertNull(t.piecesPerBox)
            assertEquals(0.0, t.coveragePerUnit, 0.0)
            assertFalse(t.hasVerifiedPrice)
            assertTrue(t.description.contains("ilustrasi – bukan produk asli"))
            // Tekstur hanya boleh merujuk file yang benar-benar dibundel (foto asli berizin/sampel sendiri).
            t.textureAsset?.let { assertTrue(it, File("src/main/assets/$it").isFile) }
        }
        val sizes = SurfaceSeedData.tiles.map { "${it.tileDimensionWidthCm}x${it.tileDimensionLengthCm}" }.toSet()
        assertTrue(sizes.containsAll(listOf("30x30", "40x40", "60x60", "120x60")))
    }
}
