package com.tokobangunan.buildcraft.domain.calculator

import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.SurfaceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MaterialEstimatorEngineTest {

    private lateinit var sampleTileProduct: Product
    private lateinit var samplePaintProduct: Product

    @Before
    fun setUp() {
        sampleTileProduct = Product(
            id = "TEST-TILE-01",
            name = "Granit Tile 60x60",
            brand = "Roman",
            category = Category.KERAMIK_LANTAI,
            surfaceType = SurfaceType.LANTAI,
            price = 195000.0,
            unitLabel = "Dus",
            coveragePerUnit = 1.44, // 4 keping x 0.36m²
            tileDimensionWidthCm = 60,
            tileDimensionLengthCm = 60,
            piecesPerBox = 4,
            colorHex = "#F4F1EA",
            texturePattern = "Marble",
            stock = 100,
            barcode = "899275301011",
            description = "Test Tile",
            finishType = "Glossy"
        )

        samplePaintProduct = Product(
            id = "TEST-PAINT-01",
            name = "Cat Interior Putih 2.5L",
            brand = "Dulux",
            category = Category.CAT_INTERIOR,
            surfaceType = SurfaceType.DINDING,
            price = 210000.0,
            unitLabel = "Galon 2.5L",
            coveragePerUnit = 25.0, // 25 m² per kaleng
            colorHex = "#FFFFFF",
            texturePattern = "Matte",
            stock = 50,
            barcode = "899275302018",
            description = "Test Paint",
            finishType = "Matt"
        )
    }

    @Test
    fun testTileEstimationWith10PercentWaste() {
        // Ruangan 4m x 3m = 12.0 m² net area
        // Ditambah cadangan 10% = 13.2 m² gross area
        // Luas per dus = 1.44 m² -> 13.2 / 1.44 = 9.167 -> dibulatkan ke atas menjadi 10 dus
        val result = MaterialEstimatorEngine.calculateTile(
            product = sampleTileProduct,
            lengthM = 4.0,
            widthM = 3.0,
            wastePercentage = 10.0
        )

        assertEquals(12.0, result.netAreaM2, 0.001)
        assertEquals(13.2, result.grossAreaM2, 0.001)
        assertEquals(10, result.unitsRequired)
        assertEquals(40.0, result.totalPiecesOrLiters, 0.001) // 10 dus x 4 keping = 40 keping
        assertEquals(1950000.0, result.totalMaterialCost, 0.001) // 10 x 195.000
        assertTrue(result.estimatedTotalCost > result.totalMaterialCost) // Termasuk semen nat
    }

    @Test
    fun testTileEstimationWith0PercentWaste() {
        // Ruangan 3m x 2m = 6.0 m² net area
        // Tanpa cadangan (0%) -> 6.0 / 1.44 = 4.167 -> dibulatkan ke atas menjadi 5 dus
        val result = MaterialEstimatorEngine.calculateTile(
            product = sampleTileProduct,
            lengthM = 3.0,
            widthM = 2.0,
            wastePercentage = 0.0
        )

        assertEquals(6.0, result.netAreaM2, 0.001)
        assertEquals(6.0, result.grossAreaM2, 0.001)
        assertEquals(5, result.unitsRequired)
        assertEquals(20.0, result.totalPiecesOrLiters, 0.001)
    }

    @Test
    fun testPaintEstimationWithTwoCoatsAndDoorDeduction() {
        // Ruangan 4m x 3m, tinggi 3m
        // Keliling = 2 * (4 + 3) = 14m
        // Luas kotor dinding = 14 * 3 = 42.0 m²
        // Dikurangi pintu/jendela = 4.0 m² -> Luas bersih = 38.0 m²
        // 2 Lapisan cat -> Total coated area = 38.0 * 2 = 76.0 m²
        // Daya sebar 25 m² per kaleng -> 76.0 / 25.0 = 3.04 -> dibulatkan ke atas menjadi 4 kaleng
        val result = MaterialEstimatorEngine.calculatePaint(
            product = samplePaintProduct,
            lengthM = 4.0,
            widthM = 3.0,
            heightM = 3.0,
            coats = 2,
            doorWindowAreaM2 = 4.0
        )

        assertEquals(38.0, result.netAreaM2, 0.001)
        assertEquals(76.0, result.grossAreaM2, 0.001)
        assertEquals(4, result.unitsRequired)
        assertEquals(4 * 210000.0, result.totalMaterialCost, 0.001)
        assertTrue(result.groutOrPrimerUnits >= 1) // Membutuhkan cat dasar primer
    }

    @Test
    fun testCostTransparencyCalculation() {
        val result = MaterialEstimatorEngine.calculateTile(
            product = sampleTileProduct,
            lengthM = 5.0,
            widthM = 4.0,
            wastePercentage = 15.0 // Diagonal pattern
        )

        val expectedMaterial = result.unitsRequired * sampleTileProduct.price
        val expectedNat = result.groutOrPrimerUnits * 18000.0

        assertEquals(expectedMaterial, result.totalMaterialCost, 0.001)
        assertEquals(expectedNat, result.groutOrPrimerCost, 0.001)
        assertEquals(expectedMaterial + expectedNat, result.estimatedTotalCost, 0.001)
    }
}
