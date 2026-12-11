package com.tokobangunan.buildcraft.domain.store

import com.tokobangunan.buildcraft.data.local.Converters
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.FurnitureCategory
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.PurchaseLink
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreHoursMathTest {
    // Sen–Sab 09.00–21.00, Minggu tutup.
    private val weekdays = (1..6).map { OpenPeriod(it, 9 * 60, it, 21 * 60) }

    @Test
    fun openNowShowsClosingTimeToday() {
        val s = StoreHoursMath.status(weekdays, day = 2, minute = 14 * 60)
        assertEquals(OpenStatus.OpenUntil(2, 21 * 60, closesToday = true), s)
        assertEquals("Buka hingga 21.00", StoreHoursMath.label(s))
    }

    @Test
    fun closedBeforeOpeningSameDay() {
        val s = StoreHoursMath.status(weekdays, day = 3, minute = 7 * 60 + 30)
        assertEquals("Tutup • buka 09.00", StoreHoursMath.label(s))
    }

    @Test
    fun closedOnSundayOpensMonday() {
        val s = StoreHoursMath.status(weekdays, day = 0, minute = 12 * 60)
        assertEquals("Tutup • buka Sen 09.00", StoreHoursMath.label(s))
        // Sabtu malam setelah tutup → Senin (melewati batas minggu).
        assertEquals("Tutup • buka Sen 09.00", StoreHoursMath.label(StoreHoursMath.status(weekdays, 6, 22 * 60)))
    }

    @Test
    fun overnightPeriodAcrossWeekBoundary() {
        // Sabtu 20.00 – Minggu 02.00.
        val periods = listOf(OpenPeriod(6, 20 * 60, 0, 2 * 60))
        assertEquals("Buka hingga Min 02.00", StoreHoursMath.label(StoreHoursMath.status(periods, 6, 23 * 60)))
        val sundayEarly = StoreHoursMath.status(periods, 0, 60)
        assertEquals(OpenStatus.OpenUntil(0, 120, closesToday = true), sundayEarly)
    }

    @Test
    fun alwaysOpenAndUnknown() {
        assertEquals(OpenStatus.Always, StoreHoursMath.status(listOf(OpenPeriod(0, 0, null, null)), 3, 100))
        assertEquals(OpenStatus.Unknown, StoreHoursMath.status(null, 3, 100))
        assertNull(StoreHoursMath.label(OpenStatus.Unknown))
    }

    @Test
    fun localDayMinuteUsesUtcOffset() {
        // 1 Jan 1970 00:00 UTC = Kamis; WIB (+7) → Kamis 07.00.
        assertEquals(4 to 7 * 60, StoreHoursMath.localDayMinute(0L, 7 * 60))
        // 11 Des 2026 17:30 UTC (Jumat) → Sabtu 00.30 WIB.
        val t = java.time.Instant.parse("2026-12-11T17:30:00Z").toEpochMilli()
        assertEquals(6 to 30, StoreHoursMath.localDayMinute(t, 7 * 60))
    }
}

class StoreChainTest {
    @Test
    fun detectsChainsFromPlaceNames() {
        assertEquals(StoreChain.MITRA10, StoreChain.detect("Mitra10 Cibubur"))
        assertEquals(StoreChain.MITRA10, StoreChain.detect("MITRA 10 Bekasi"))
        assertEquals(StoreChain.IKEA, StoreChain.detect("IKEA Alam Sutera"))
        assertEquals(StoreChain.INFORMA, StoreChain.detect("INFORMA - Mall Kelapa Gading"))
        assertEquals(StoreChain.DEPO_BANGUNAN, StoreChain.detect("Depo Bangunan Kalimalang"))
        assertEquals(StoreChain.AZKO, StoreChain.detect("ACE Hardware Living World"))
        assertEquals(StoreChain.AZKO, StoreChain.detect("AZKO Grand Indonesia"))
        assertNull(StoreChain.detect("TB Sumber Rejeki"))
    }

    @Test
    fun searchUrlsUseVerifiedPatternsAndEncoding() {
        assertEquals(
            "https://www.mitra10.com/catalogsearch/result?q=Jotun+Majestic",
            StoreChain.MITRA10.searchLink("Jotun Majestic").url
        )
        assertEquals("https://azko.id/search/Jotun%20Majestic", StoreChain.AZKO.searchLink("Jotun Majestic").url)
        assertEquals("https://shopee.co.id/search?keyword=meja+kopi", StoreChain.SHOPEE.searchLink("meja kopi").url)
        assertTrue(StoreChain.IKEA.searchLink("x").similar)
    }
}

class PurchaseLinkBuilderTest {
    private val paint = Product(
        id = "JOTUN-1001", name = "Jotun Majestic True Beauty Matt — 1001 Egg White", brand = "Jotun",
        category = Category.CAT_INTERIOR, surfaceType = SurfaceType.DINDING, price = 0.0, unitLabel = "Kaleng",
        coveragePerUnit = 0.0, colorHex = "#F3EEDF", texturePattern = "Matte", stock = 0, barcode = "",
        description = "", finishType = "Matte", productUrl = "https://www.jotun.com/id-id/decorative/x",
    )
    private val sofa = FurnitureItem(
        id = "ABO-1", sku = "B0", name = "Andover Modern Sofa", brand = "Stone & Beam",
        category = FurnitureCategory.SOFA, roomCategory = RoomType.RUANG_TAMU, price = null,
        widthCm = 200, depthCm = 90, heightCm = 80, measurementsRaw = "", color = "Abu", colorHex = "#888888",
        material = "", description = "",
        purchaseLinks = listOf(PurchaseLink("Amazon.com", "https://www.amazon.com/dp/B0")),
    )

    private fun store(chain: StoreChain, km: Double) = NearbyStore(
        id = chain.name + km, name = chain.displayName, address = null, location = GeoPoint(0.0, 0.0),
        distanceM = km * 1000, rating = null, ratingCount = null, phone = null, websiteUrl = null, mapsUrl = null,
        openingPeriods = null, utcOffsetMinutes = null, stock = chain.stock, chain = chain,
    )

    @Test
    fun paintLinksOfficialFirstThenRelevantStores() {
        val links = PurchaseLinkBuilder.forProduct(paint)
        assertEquals("https://www.jotun.com/id-id/decorative/x", links.first().url)
        assertFalse(links.first().similar)
        val names = links.drop(1).map { it.storeName }
        assertEquals(listOf("Mitra10", "Depo Bangunan", "AZKO", "Tokopedia", "Shopee"), names)
        // Kata kunci = lini cat tanpa nama warna.
        assertTrue(links[1].url.endsWith("q=Jotun+Majestic+True+Beauty+Matt"))
    }

    @Test
    fun furnitureKeepsStoredLinkAndUsesGenericTermForNonIkea() {
        val links = PurchaseLinkBuilder.forFurniture(sofa)
        assertEquals("Amazon.com", links.first().storeName)
        assertEquals("https://www.ikea.co.id/in/search?q=sofa", links.first { it.storeName == "IKEA" }.url)
        assertFalse(links.any { it.storeName == "Mitra10" })
    }

    @Test
    fun rankPutsNearestChainFirstAndMarketplacesLast() {
        val nearby = listOf(store(StoreChain.DEPO_BANGUNAN, 1.2), store(StoreChain.MITRA10, 4.0), store(StoreChain.MITRA10, 2.5))
        val ranked = PurchaseLinkBuilder.rank(PurchaseLinkBuilder.forProduct(paint), nearby)
        assertEquals(
            listOf("jotun.com", "Depo Bangunan", "Mitra10", "AZKO", "Tokopedia", "Shopee"),
            ranked.map { it.link.storeName }
        )
        assertEquals(2500.0, ranked[2].nearestStoreM!!, 0.0)
        assertNull(ranked[3].nearestStoreM)
    }

    @Test
    fun legacyJsonWithoutSimilarFlagIsOfficial() {
        val links = Converters().jsonToPurchaseLinks("""[{"storeName":"IKEA","url":"https://www.ikea.co.id/x"}]""")
        assertFalse(links.single().similar)
    }

    @Test
    fun distanceIsHaversine() {
        // Monas → Bundaran HI ≈ 2,1 km.
        val d = GeoMath.distanceMeters(GeoPoint(-6.175392, 106.827153), GeoPoint(-6.194951, 106.823048))
        assertTrue("d=$d", d in 2100.0..2300.0)
    }
}
