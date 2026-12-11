package com.tokobangunan.buildcraft.domain.store

import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.FurnitureCategory
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.PurchaseLink
import java.net.URI
import java.net.URLEncoder

/**
 * Jaringan toko & marketplace yang punya halaman pencarian resmi. Tidak ada API katalog publik,
 * jadi link "Cari produk serupa" hanya membuka halaman pencarian situs resminya (tanpa scraping).
 *
 * Pola URL dicek manual pada 11 Des 2026 (halaman pencarian menampilkan kata kuncinya):
 * ikea.co.id/in/search?q= · informa.co.id/search?q= · mitra10.com/catalogsearch/result?q= ·
 * depobangunan.co.id/catalogsearch/result/?q= · azko.id/search/{kata} ·
 * tokopedia.com/search?st=product&q= · shopee.co.id/search?keyword=
 *
 * @param namePatterns potongan nama (huruf kecil) untuk mengenali cabangnya di hasil Places.
 */
enum class StoreChain(
    val displayName: String,
    val stock: Set<StoreStock>,
    val namePatterns: List<String>,
    val isMarketplace: Boolean = false,
    private val searchUrl: (String) -> String,
) {
    IKEA("IKEA", setOf(StoreStock.PERABOTAN), listOf("ikea"),
        searchUrl = { "https://www.ikea.co.id/in/search?q=" + it.q() }),
    INFORMA("Informa", setOf(StoreStock.PERABOTAN), listOf("informa"),
        searchUrl = { "https://informa.co.id/search?q=" + it.q() }),
    MITRA10("Mitra10", setOf(StoreStock.CAT, StoreStock.KERAMIK), listOf("mitra10", "mitra 10"),
        searchUrl = { "https://www.mitra10.com/catalogsearch/result?q=" + it.q() }),
    DEPO_BANGUNAN("Depo Bangunan", setOf(StoreStock.CAT, StoreStock.KERAMIK), listOf("depo bangunan"),
        searchUrl = { "https://www.depobangunan.co.id/catalogsearch/result/?q=" + it.q() }),
    // ACE Hardware Indonesia berganti nama menjadi AZKO; cabang lama di Places bisa masih bernama ACE.
    AZKO("AZKO", setOf(StoreStock.CAT), listOf("azko", "ace hardware"),
        searchUrl = { "https://azko.id/search/" + it.pathSegment() }),
    TOKOPEDIA("Tokopedia", StoreStock.entries.toSet(), emptyList(), isMarketplace = true,
        searchUrl = { "https://www.tokopedia.com/search?st=product&q=" + it.q() }),
    SHOPEE("Shopee", StoreStock.entries.toSet(), emptyList(), isMarketplace = true,
        searchUrl = { "https://shopee.co.id/search?keyword=" + it.q() });

    fun searchLink(query: String): PurchaseLink = PurchaseLink(displayName, searchUrl(query.trim()), similar = true)

    companion object {
        /** Cabang jaringan dari nama tempat Places, mis. "Mitra10 Bekasi" → [MITRA10]. */
        fun detect(placeName: String): StoreChain? {
            val name = placeName.lowercase()
            return entries.firstOrNull { chain -> chain.namePatterns.any { name.contains(it) } }
        }

        /** Jaringan untuk nama toko pada sebuah link (cocok persis dengan [displayName]). */
        fun ofLink(link: PurchaseLink): StoreChain? = entries.firstOrNull { it.displayName == link.storeName }
    }
}

private fun String.q(): String = URLEncoder.encode(this, Charsets.UTF_8.name())

/** Segmen path: spasi → %20 (URLEncoder memakai '+', yang hanya berlaku di query string). */
private fun String.pathSegment(): String = q().replace("+", "%20")

/** Link beli + toko terdekat dari jaringannya (null = tidak ada cabang di sekitar / bukan toko fisik). */
data class RankedPurchaseLink(val link: PurchaseLink, val nearestStoreM: Double?)

/**
 * Daftar link beli (Prompt Fase 6 §5a–b): link pertama = halaman produk resmi; sisanya pencarian
 * "produk serupa" di situs resmi toko yang relevan, diurutkan dari cabang terdekat pengguna.
 */
object PurchaseLinkBuilder {

    fun forProduct(product: Product): List<PurchaseLink> {
        val stock = when (product.category) {
            Category.CAT_INTERIOR, Category.CAT_EKSTERIOR -> StoreStock.CAT
            else -> StoreStock.KERAMIK
        }
        // "Jotun Majestic True Beauty Matt — 1001 Egg White" → lini cat; keramik/nat → nama produk.
        val query = product.name.substringBefore(" — ").trim()
        return official(product.purchaseLinks, product.productUrl) + searchLinks(stock) { query }
    }

    fun forFurniture(item: FurnitureItem): List<PurchaseLink> {
        val generic = furnitureTerm(item.category)
        return official(item.purchaseLinks, item.productUrl) + searchLinks(StoreStock.PERABOTAN) { chain ->
            // Produk IKEA dicari dengan namanya di IKEA; produk luar negeri (ABO) → jenis barangnya.
            if (chain == StoreChain.IKEA && item.brand.equals("IKEA", ignoreCase = true)) item.name else generic
        }
    }

    /**
     * Link resmi tetap pertama; link pencarian diurutkan: jaringan dengan cabang terdekat dulu,
     * jaringan tanpa cabang di sekitar, lalu marketplace.
     */
    fun rank(links: List<PurchaseLink>, nearby: List<NearbyStore>): List<RankedPurchaseLink> {
        val nearestByChain = nearby.filter { it.chain != null }
            .groupBy { it.chain!! }
            .mapValues { (_, stores) -> stores.minOf { it.distanceM } }
        val ranked = links.map { link -> RankedPurchaseLink(link, StoreChain.ofLink(link)?.let(nearestByChain::get)) }
        val (official, similar) = ranked.partition { !it.link.similar }
        return official + similar.sortedWith(
            compareBy<RankedPurchaseLink> { StoreChain.ofLink(it.link)?.isMarketplace == true }
                .thenBy { it.nearestStoreM ?: Double.MAX_VALUE }
        )
    }

    private fun official(links: List<PurchaseLink>, productUrl: String?): List<PurchaseLink> {
        val stored = links.filter { !it.similar }
        if (stored.isNotEmpty()) return stored
        val url = productUrl ?: return emptyList()
        val host = runCatching { URI(url).host?.removePrefix("www.") }.getOrNull() ?: return emptyList()
        return listOf(PurchaseLink(host, url))
    }

    private fun searchLinks(stock: StoreStock, query: (StoreChain) -> String): List<PurchaseLink> =
        StoreChain.entries.filter { stock in it.stock }.map { it.searchLink(query(it)) }

    private fun furnitureTerm(category: FurnitureCategory): String = when (category) {
        FurnitureCategory.SOFA -> "sofa"
        FurnitureCategory.CHAIR -> "kursi"
        FurnitureCategory.TABLE_DINING -> "meja makan"
        FurnitureCategory.TABLE_COFFEE -> "meja kopi"
        FurnitureCategory.TABLE_WORK -> "meja kerja"
        FurnitureCategory.CABINET_SHELF -> "rak lemari"
        FurnitureCategory.BED -> "tempat tidur"
        FurnitureCategory.FLOOR_LAMP -> "lampu lantai"
        FurnitureCategory.WALL_DECOR -> "hiasan dinding"
    }
}
