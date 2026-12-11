package com.tokobangunan.buildcraft.domain.design

import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.FurnitureCategory
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomSummaryTest {
    private val paint = Product(
        id = "JOTUN-1001", name = "Jotun Majestic True Beauty Matt — 1001 Egg White", brand = "Jotun",
        category = Category.CAT_INTERIOR, surfaceType = SurfaceType.DINDING, price = 0.0, unitLabel = "Kaleng",
        coveragePerUnit = 0.0, colorHex = "#F3EEDF", texturePattern = "Matte", stock = 0, barcode = "",
        description = "", finishType = "Matte", spreadRateM2PerL = 10.5,
    )
    private val tile = Product(
        id = "ROMAN-1", name = "Roman dGranit 60×60", brand = "Roman",
        category = Category.KERAMIK_LANTAI, surfaceType = SurfaceType.LANTAI, price = 0.0, unitLabel = "Dus",
        coveragePerUnit = 0.0, tileDimensionWidthCm = 60, tileDimensionLengthCm = 60, colorHex = "#DDDDDD",
        texturePattern = "Polos", stock = 0, barcode = "", description = "", finishType = "Glossy",
    )
    private fun sofa(price: Double?, checked: Long?) = FurnitureItem(
        id = "IKEA-1", sku = "1", name = "LACK", brand = "IKEA", category = FurnitureCategory.TABLE_COFFEE,
        roomCategory = RoomType.RUANG_TAMU, price = price, priceCheckedAt = checked, widthCm = 90, depthCm = 55,
        heightCm = 45, measurementsRaw = "", color = "Hitam", colorHex = "#222222", material = "", description = "",
    )

    @Test
    fun arSessionGroupsAllThreeAssetsAndOnlySumsVerifiedPrices() {
        val s = RoomSummaryBuilder.fromArSession(
            paint = listOf(paint to 12.0),
            floor = tile to 9.0,
            tileWastePercent = 10.0,
            furniture = listOf(sofa(499_000.0, 1L), sofa(499_000.0, 1L)),
        )
        assertEquals(listOf(DesignKind.CAT, DesignKind.KERAMIK, DesignKind.PERABOTAN), s.lines.map { it.kind })
        // Harga cat & keramik belum diverifikasi → tidak dijumlahkan, bukan Rp 0.
        assertNull(s.of(DesignKind.CAT).single().cost)
        assertNull(s.of(DesignKind.KERAMIK).single().cost)
        val furniture = s.of(DesignKind.PERABOTAN).single()
        assertEquals(998_000.0, furniture.cost!!, 0.0)
        assertTrue(furniture.detail.startsWith("2 × "))
        assertEquals(998_000.0, s.total, 0.0)
        assertEquals(2, s.unpricedCount)
        // Liter dari daya sebar resmi: 12 m² × 2 lapis ÷ 10,5 ≈ 2,3 l.
        assertTrue(s.of(DesignKind.CAT).single().detail, s.of(DesignKind.CAT).single().detail.contains("2,3 liter"))
    }

    @Test
    fun unverifiedFurniturePriceIsNotCounted() {
        val s = RoomSummaryBuilder.fromArSession(emptyList(), null, 10.0, listOf(sofa(499_000.0, null)))
        assertNull(s.lines.single().cost)
        assertEquals(0.0, s.total, 0.0)
    }

    @Test
    fun furnitureProjectsRoundTripAsPerabotan() {
        val rows = RoomSummaryBuilder.furnitureProjects(listOf(sofa(499_000.0, 1L), sofa(499_000.0, 1L)), "Desain AR", "Ruang Tamu", 5L)
        val row = rows.single()
        assertEquals(DesignKind.PERABOTAN, DesignKind.ofCategory(row.productCategory))
        assertEquals(2, row.unitsRequired)
        assertEquals(998_000.0, row.estimatedTotalCost, 0.0)
        val back = RoomSummaryBuilder.fromProjects(rows)
        assertEquals(998_000.0, back.total, 0.0)
        // Harga belum diverifikasi → 0 di Room, terbaca kembali sebagai "belum berharga".
        val unpriced = RoomSummaryBuilder.furnitureProjects(listOf(sofa(null, null)), "D", "R", 5L)
        assertNull(RoomSummaryBuilder.fromProjects(unpriced).lines.single().cost)
    }

    @Test
    fun categoryMapping() {
        assertEquals(DesignKind.CAT, DesignKind.ofCategory("Cat Dinding Interior"))
        assertEquals(DesignKind.KERAMIK, DesignKind.ofCategory("Keramik Lantai"))
        assertEquals(DesignKind.PERABOTAN, DesignKind.ofCategory("Perabotan"))
        assertEquals(DesignKind.LAINNYA, DesignKind.ofCategory("Semen & Perekat Nat"))
    }

    @Test
    fun shareTextListsSectionsAndTotal() {
        val s = RoomSummaryBuilder.fromProjects(
            listOf(
                ProjectEntity(
                    projectName = "Desain AR", roomName = "Ruang Tamu", roomType = "", lengthM = 0.0, widthM = 0.0,
                    heightM = 0.0, productId = "x", productName = "Nat", productCategory = "Semen & Perekat Nat",
                    surfaceType = "", colorHex = "#FFFFFF", grossAreaM2 = 1.0, unitsRequired = 1, unitPrice = 50_000.0,
                    estimatedTotalCost = 50_000.0,
                )
            )
        )
        val text = RoomSummaryBuilder.shareText("Desain Ruang Tamu", s) { "Rp ${it.toLong()}" }
        assertTrue(text, text.contains("MATERIAL LAIN"))
        assertTrue(text, text.endsWith("Total estimasi: Rp 50000"))
    }
}
