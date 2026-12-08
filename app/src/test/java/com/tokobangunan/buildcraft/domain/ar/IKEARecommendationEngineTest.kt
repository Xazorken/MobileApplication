package com.tokobangunan.buildcraft.domain.ar

import com.tokobangunan.buildcraft.data.local.SeedData
import com.tokobangunan.buildcraft.data.model.FurnitureCategory
import com.tokobangunan.buildcraft.data.model.RoomType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IKEARecommendationEngineTest {

    @Test
    fun testLivingRoomRecommendationsFiltering() {
        val allFurniture = SeedData.initialFurniture
        val recommended = IKEARecommendationEngine.recommendFurniture(
            detectedRoom = RoomType.RUANG_TAMU,
            activePaintHex = "#1D3557", // Dark Navy
            activeTileHex = "#F4F1EA",  // Carrara Marble
            roomWidthM = 4.5,
            roomLengthM = 4.0,
            allFurniture = allFurniture
        )

        assertTrue(recommended.isNotEmpty())
        // Seluruh item rekomendasi harus sesuai dengan Ruang Tamu
        recommended.forEach { item ->
            assertEquals(RoomType.RUANG_TAMU, item.roomCategory)
        }

        // Item teratas harus memiliki skor kecocokan tinggi (>= 80%)
        val topItem = recommended.first()
        assertTrue(topItem.matchScore >= 80)
        assertTrue(topItem.isRecommended)
        assertTrue(topItem.matchReason.isNotBlank())
    }

    @Test
    fun testBedroomRecommendationsWithOakFurnitureHarmony() {
        val allFurniture = SeedData.initialFurniture
        val recommended = IKEARecommendationEngine.recommendFurniture(
            detectedRoom = RoomType.KAMAR_TIDUR,
            activePaintHex = "#8A9A86", // Sage Green
            activeTileHex = "#8B5A2B",  // Wood Parquet
            roomWidthM = 3.5,
            roomLengthM = 3.5,
            allFurniture = allFurniture
        )

        assertTrue(recommended.isNotEmpty())
        val fisherBed = recommended.find { it.sku == "B07B51H7B1" }   // Rivet Fisher, kayu rustic
        assertNotNull(fisherBed)
        assertTrue(fisherBed!!.matchScore >= 75)
    }

    @Test
    fun testHomeOfficeDeskAndChairRecommendations() {
        val allFurniture = SeedData.initialFurniture
        val recommended = IKEARecommendationEngine.recommendFurniture(
            detectedRoom = RoomType.RUANG_KERJA,
            activePaintHex = "#F8F9FA", // Bright White
            activeTileHex = "#7D8285",  // Slate Grey
            roomWidthM = 3.0,
            roomLengthM = 3.0,
            allFurniture = allFurniture
        )

        assertTrue(recommended.isNotEmpty())
        val desks = recommended.filter { it.category == FurnitureCategory.TABLE_WORK }
        val bookcase = recommended.find { it.sku == "B075Z6YS1Z" }   // Stone & Beam Larson
        assertEquals(2, desks.size)
        assertNotNull(bookcase)
    }

    @Test
    fun testRoomDetectorHeuristicClassification() {
        val livingRoomResult = ARRoomDetector.detectRoomContext(surfaceRatio = 0.65f, averageBrightness = 0.55f)
        assertEquals(RoomType.RUANG_TAMU, livingRoomResult.detectedRoom)
        assertTrue(livingRoomResult.confidence >= 0.85f)

        val kitchenResult = ARRoomDetector.detectRoomContext(averageBrightness = 0.75f)
        assertEquals(RoomType.DAPUR, kitchenResult.detectedRoom)

        val bedroomResult = ARRoomDetector.detectRoomContext(averageBrightness = 0.35f)
        assertEquals(RoomType.KAMAR_TIDUR, bedroomResult.detectedRoom)

        val manualOverride = ARRoomDetector.detectRoomContext(manualOverride = RoomType.KAMAR_MANDI)
        assertEquals(RoomType.KAMAR_MANDI, manualOverride.detectedRoom)
        assertEquals(0.98f, manualOverride.confidence, 0.01f)
    }
}
