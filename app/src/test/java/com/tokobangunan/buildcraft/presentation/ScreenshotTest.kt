package com.tokobangunan.buildcraft.presentation

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.tokobangunan.buildcraft.data.local.SeedData
import com.tokobangunan.buildcraft.data.local.entity.CartItemEntity
import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import com.tokobangunan.buildcraft.data.location.LocationRepository
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.repository.CartRepository
import com.tokobangunan.buildcraft.data.repository.ProductRepository
import com.tokobangunan.buildcraft.data.repository.ProjectRepository
import com.tokobangunan.buildcraft.data.settings.ThemeMode
import com.tokobangunan.buildcraft.data.store.StoreRepository
import com.tokobangunan.buildcraft.domain.design.RoomSummaryBuilder
import com.tokobangunan.buildcraft.domain.store.GeoPoint
import com.tokobangunan.buildcraft.domain.store.NearbyStore
import com.tokobangunan.buildcraft.domain.store.OpenPeriod
import com.tokobangunan.buildcraft.domain.store.StoreChain
import com.tokobangunan.buildcraft.domain.store.StoreKind
import com.tokobangunan.buildcraft.domain.store.StoreStock
import com.tokobangunan.buildcraft.presentation.account.AccountScreen
import com.tokobangunan.buildcraft.presentation.account.AppearanceSettings
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArOnboarding
import com.tokobangunan.buildcraft.presentation.cart.CartScreen
import com.tokobangunan.buildcraft.presentation.cart.CartViewModel
import com.tokobangunan.buildcraft.presentation.catalog.CatalogScreen
import com.tokobangunan.buildcraft.presentation.catalog.CatalogViewModel
import com.tokobangunan.buildcraft.presentation.estimator.EstimatorScreen
import com.tokobangunan.buildcraft.presentation.estimator.EstimatorViewModel
import com.tokobangunan.buildcraft.presentation.home.HomeScreen
import com.tokobangunan.buildcraft.presentation.product_detail.ProductDetailScreen
import com.tokobangunan.buildcraft.presentation.projects.ProjectListScreen
import com.tokobangunan.buildcraft.presentation.projects.ProjectViewModel
import com.tokobangunan.buildcraft.presentation.stores.NearbyStoresScreen
import com.tokobangunan.buildcraft.presentation.stores.NearbyStoresViewModel
import com.tokobangunan.buildcraft.presentation.stores.PurchaseLinksSection
import com.tokobangunan.buildcraft.presentation.stores.StoreFilter
import com.tokobangunan.buildcraft.domain.store.PurchaseLinkBuilder
import com.tokobangunan.buildcraft.presentation.theme.BuildCraftARTheme
import com.tokobangunan.buildcraft.presentation.theme.Canvas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Screenshot layar utama dalam tema terang & gelap (Fase 7), dirender di JVM dengan Robolectric
 * (grafis native) — untuk memeriksa kontras/token warna tanpa emulator. PNG ditulis ke
 * app/build/screenshots/. Data memakai seed produk nyata + repository palsu (tanpa Room/GPS/jaringan).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w400dp-h880dp-xhdpi")
class ScreenshotTest(private val dark: Boolean) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0}")
        fun params() = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }

    @get:Rule
    val compose = createComposeRule()

    private val products = SeedData.initialProducts
    private val paint = products.first { it.category == Category.CAT_INTERIOR }
    private val tile = products.first { it.category == Category.KERAMIK_LANTAI }
    private val furniture = SeedData.initialFurniture

    private fun snap(name: String, content: @Composable () -> Unit) {
        compose.setContent {
            BuildCraftARTheme(darkTheme = dark) {
                Box(Modifier.fillMaxSize().background(Canvas)) { content() }
            }
        }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val file = File("build/screenshots/$name-${if (dark) "dark" else "light"}.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun account() = snap("akun") {
        AccountScreen(
            cartCount = 2, onNavigateToCart = {}, onNavigateToProjects = {}, onNavigateToEstimator = {},
            onNavigateToScanner = {},
            appearance = {
                AppearanceSettings(ThemeMode.SYSTEM, false, {}, {}, {})
            }
        )
    }

    @Test
    fun catalog() = snap("katalog") {
        CatalogScreen(viewModel = CatalogViewModel(FakeProducts(products)), onOpenAR = {}, onOpenEstimator = {}, onBack = {})
    }

    @Test
    fun home() = snap("beranda") {
        HomeScreen(
            catalogViewModel = CatalogViewModel(FakeProducts(products)), favorites = furniture.take(4),
            furnitureCount = furniture.size, cartItemCount = 1, onStartDesign = {}, onOpenFurniture = {},
            onSeeAllFavorites = {}, onOpenCart = {},
        )
    }

    @Test
    fun cart() = snap("keranjang") {
        CartScreen(viewModel = CartViewModel(FakeCart(listOf(cartItem(tile, 4), cartItem(paint, 2)))), onProceedToCheckout = {}, onContinueShopping = {})
    }

    @Test
    fun estimator() = snap("estimator") {
        val vm = EstimatorViewModel(FakeProducts(products), FakeProjects(emptyList()), FakeCart(emptyList()))
        vm.selectProduct(tile)
        EstimatorScreen(viewModel = vm, onNavigateToCart = {}, onOpenARPreview = {})
    }

    @Test
    fun designRoom() = snap("desain-ruangan") {
        val lines = listOf(
            project(paint, 12.0, "Cat Dinding Interior"),
            project(tile, 9.0, "Keramik Lantai"),
        ) + RoomSummaryBuilder.furnitureProjects(furniture.take(2), "Desain AR", "Ruang Tamu", 1L)
        ProjectListScreen(
            viewModel = ProjectViewModel(FakeProjects(lines), FakeProducts(products)),
            onAddToCart = {}, onFindInStore = {}, onStartDesign = {}, onBack = {},
            furnitureCatalog = furniture,
        )
    }

    @Test
    fun productDetail() = snap("detail-produk") {
        ProductDetailScreen(furniture = furniture.first(), onBack = {}, onTryInAR = {}, onOpenStores = {})
    }

    @Test
    fun nearbyStores() = snap("toko-terdekat") {
        NearbyStoresScreen(
            viewModel = NearbyStoresViewModel(FakeLocation, FakeStores),
            initialFilter = StoreFilter.SEMUA, designItems = emptyList(), onBack = {},
        )
    }

    @Test
    fun purchaseLinks() = snap("link-beli") {
        PurchaseLinksSection(
            links = PurchaseLinkBuilder.rank(PurchaseLinkBuilder.forProduct(paint), FakeStores.sample),
            hasNearbyData = true,
        )
    }

    @Test
    fun arOnboarding() = snap("panduan-ar") {
        Box(Modifier.fillMaxSize().background(Color(0xFF55605C))) { ArOnboarding(onStepMode = {}, onDone = {}) }
    }

    // ---------------------------------------------------------------- data & repository palsu

    private fun cartItem(p: Product, qty: Int) = CartItemEntity(
        productId = p.id, productName = p.name, brand = p.brand, category = p.category.displayName,
        unitLabel = p.unitLabel, unitPrice = 125_000.0, quantity = qty, colorHex = p.colorHex, coveragePerUnit = 1.44,
    )

    private fun project(p: Product, area: Double, category: String) = ProjectEntity(
        projectName = "Desain AR", roomName = "Ruang Tamu", roomType = RoomType.RUANG_TAMU.displayName,
        lengthM = 0.0, widthM = 0.0, heightM = 0.0, productId = p.id, productName = p.name, productCategory = category,
        surfaceType = p.surfaceType.displayName, colorHex = p.colorHex, grossAreaM2 = area, unitsRequired = 0,
        unitPrice = 0.0, estimatedTotalCost = 0.0, notes = "${area} m² dari AR", createdAt = 1L,
    )

    private class FakeProducts(private val all: List<Product>) : ProductRepository {
        override fun getAllProducts(): Flow<List<Product>> = flowOf(all)
        override fun getProductsByCategory(category: Category?) = flowOf(all.filter { category == null || it.category == category })
        override fun getProductsByRoom(room: RoomType?) = flowOf(all)
        override fun searchProducts(query: String) = flowOf(all.filter { it.name.contains(query, true) })
        override suspend fun getProductById(id: String) = all.firstOrNull { it.id == id }
        override suspend fun getProductByBarcode(barcode: String) = all.firstOrNull { it.barcode == barcode }
        override suspend fun seedInitialDataIfNeeded() = Unit
    }

    private class FakeProjects(lines: List<ProjectEntity>) : ProjectRepository {
        private val flow = MutableStateFlow(lines)
        override fun getAllProjects(): Flow<List<ProjectEntity>> = flow
        override suspend fun getProjectById(id: Long) = flow.value.firstOrNull { it.id == id }
        override suspend fun saveProject(project: ProjectEntity): Long { flow.value += project; return 0 }
        override suspend fun updateProject(project: ProjectEntity) = Unit
        override suspend fun deleteProject(project: ProjectEntity) { flow.value -= project }
    }

    private class FakeCart(items: List<CartItemEntity>) : CartRepository {
        private val flow = MutableStateFlow(items)
        override fun getAllCartItems(): Flow<List<CartItemEntity>> = flow
        override suspend fun addToCart(product: Product, quantity: Int, notes: String) = Unit
        override suspend fun updateQuantity(productId: String, quantity: Int) = Unit
        override suspend fun removeFromCart(productId: String) = Unit
        override suspend fun clearCart() = Unit
    }

    private object FakeLocation : LocationRepository {
        val here = GeoPoint(-6.2, 106.82)
        override fun hasPermission() = true
        override fun locationUpdates(): Flow<GeoPoint> = flowOf(here)
        override suspend fun addressOf(point: GeoPoint) = "Jl. Contoh Raya, Jakarta"
    }

    private object FakeStores : StoreRepository {
        private val week = (1..6).map { OpenPeriod(it, 9 * 60, it, 21 * 60) }
        private fun store(id: String, name: String, chain: StoreChain?, dLat: Double, dLng: Double, stock: Set<StoreStock>, rating: Double) =
            GeoPoint(FakeLocation.here.latitude + dLat, FakeLocation.here.longitude + dLng).let { p ->
                NearbyStore(
                    id = id, name = name, address = "Alamat contoh", location = p,
                    distanceM = com.tokobangunan.buildcraft.domain.store.GeoMath.distanceMeters(FakeLocation.here, p),
                    rating = rating, ratingCount = 120, phone = "021-000000", websiteUrl = null, mapsUrl = null,
                    openingPeriods = week, utcOffsetMinutes = 420, stock = stock, chain = chain,
                )
            }
        val sample = listOf(
            store("a", "Mitra10 (contoh)", StoreChain.MITRA10, 0.01, 0.012, setOf(StoreStock.CAT, StoreStock.KERAMIK), 4.6),
            store("b", "Toko Bangunan Contoh", null, -0.006, -0.004, setOf(StoreStock.CAT, StoreStock.KERAMIK), 4.3),
            store("c", "IKEA (contoh)", StoreChain.IKEA, 0.04, -0.05, setOf(StoreStock.PERABOTAN), 4.7),
        )
        override val isConfigured = true
        private val recent = MutableStateFlow(sample)
        override val recentStores: StateFlow<List<NearbyStore>> = recent.asStateFlow()
        override suspend fun searchNearby(center: GeoPoint, kind: StoreKind) =
            sample.filter { s -> s.stock.any { it in kind.stock } }
    }
}

@Suppress("unused")
private fun <T> Flow<List<T>>.firstList() = map { it }
