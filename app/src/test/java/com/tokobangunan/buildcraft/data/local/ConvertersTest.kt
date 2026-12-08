package com.tokobangunan.buildcraft.data.local

import com.tokobangunan.buildcraft.data.model.PurchaseLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `purchase links survive a round trip`() {
        val links = listOf(
            PurchaseLink("Amazon.com", "https://www.amazon.com/dp/B07B4M4HDS"),
            PurchaseLink("IKEA Belanda (ikea.com/nl)", "https://www.ikea.com/nl/en/p/lack-side-table-white-30449908/")
        )
        assertEquals(links, converters.jsonToPurchaseLinks(converters.purchaseLinksToJson(links)))
    }

    @Test
    fun `empty, null and malformed values become an empty list`() {
        assertEquals("[]", converters.purchaseLinksToJson(emptyList()))
        assertTrue(converters.jsonToPurchaseLinks(null).isEmpty())
        assertTrue(converters.jsonToPurchaseLinks("").isEmpty())
        assertTrue(converters.jsonToPurchaseLinks("{bukan json").isEmpty())
        assertTrue(converters.jsonToPurchaseLinks("null").isEmpty())
    }

    @Test
    fun `entries without a url are dropped instead of crashing`() {
        val parsed = converters.jsonToPurchaseLinks("""[{"storeName":"A"},{"storeName":"B","url":"https://b.example"}]""")
        assertEquals(listOf(PurchaseLink("B", "https://b.example")), parsed)
    }
}
