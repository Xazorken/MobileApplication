package com.tokobangunan.buildcraft.presentation.navigation

import com.tokobangunan.buildcraft.data.settings.UserPreferences
import com.tokobangunan.buildcraft.presentation.account.AppearanceSettings
import com.tokobangunan.buildcraft.presentation.settings.SettingsViewModel
import com.tokobangunan.buildcraft.domain.store.StoreKind
import com.tokobangunan.buildcraft.presentation.stores.NearbyStoresViewModel
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.tokobangunan.buildcraft.presentation.theme.LocalDsPalette
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.presentation.account.AccountScreen
import com.tokobangunan.buildcraft.presentation.account.LicensesScreen
import com.tokobangunan.buildcraft.presentation.ar_preview.ARMode
import com.tokobangunan.buildcraft.presentation.ar_preview.ARVisualizerScreen
import com.tokobangunan.buildcraft.presentation.ar_preview.ARVisualizerViewModel
import com.tokobangunan.buildcraft.presentation.cart.CartScreen
import com.tokobangunan.buildcraft.presentation.cart.CartViewModel
import com.tokobangunan.buildcraft.presentation.catalog.CatalogScreen
import com.tokobangunan.buildcraft.presentation.catalog.CatalogViewModel
import com.tokobangunan.buildcraft.presentation.checkout.CheckoutScreen
import com.tokobangunan.buildcraft.presentation.checkout.CheckoutViewModel
import com.tokobangunan.buildcraft.presentation.checkout.OrderSuccessScreen
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.BottomNavItem
import com.tokobangunan.buildcraft.presentation.components.FloatingBottomNav
import com.tokobangunan.buildcraft.presentation.estimator.EstimatorScreen
import com.tokobangunan.buildcraft.presentation.estimator.EstimatorViewModel
import com.tokobangunan.buildcraft.presentation.home.HomeScreen
import com.tokobangunan.buildcraft.presentation.product_detail.ProductDetailScreen
import com.tokobangunan.buildcraft.presentation.projects.ProjectListScreen
import com.tokobangunan.buildcraft.presentation.projects.ProjectViewModel
import com.tokobangunan.buildcraft.presentation.scanner.ScannerScreen
import com.tokobangunan.buildcraft.presentation.scanner.ScannerViewModel
import com.tokobangunan.buildcraft.presentation.components.displayName
import com.tokobangunan.buildcraft.presentation.stores.DesignItem
import com.tokobangunan.buildcraft.presentation.stores.NearbyStoresScreen
import com.tokobangunan.buildcraft.presentation.stores.StoreFilter

/** Ikon Figma untuk tiap tab FloatingBottomNav. */
private fun Screen.navIcon() = when (this) {
    Screen.Home -> AppIcons.Home
    Screen.Catalog -> AppIcons.Grid
    Screen.ARVisualizer -> AppIcons.Scan
    Screen.Account -> AppIcons.User
    else -> icon ?: AppIcons.Home
}

private val bottomNavEntries = Screen.bottomNavItems.map { BottomNavItem(it.route, it.title, it.navIcon()) }

/**
 * Layar berlatar gelap atau kamera penuh. Karena aplikasi kini edge-to-edge (targetSdk 37), ikon
 * status bar & navigation bar di layar-layar ini dibuat terang agar tetap terbaca; layar lain
 * (Figma terang) memakai ikon gelap.
 */
// Fase 7: layar lama kini bertema terang seperti desain Figma; hanya layar kamera yang gelap.
/** Nama proyek untuk desain yang disimpan dari layar AR (sama dengan alur "Tambah ke Desain"). */
private const val AR_DESIGN_NAME = "Desain AR"

private val darkSystemBarRoutes = setOf(
    Screen.ARVisualizer.route,
    Screen.Scanner.route,
)

/** Navigasi tab: kembali ke Beranda dengan pop, tab lain dengan save/restore state. */
private fun NavHostController.navigateToTab(route: String) {
    if (route == Screen.Home.route) {
        if (!popBackStack(Screen.Home.route, inclusive = false)) {
            navigate(Screen.Home.route) { launchSingleTop = true }
        }
    } else {
        navigate(route) {
            popUpTo(Screen.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    catalogViewModel: CatalogViewModel,
    estimatorViewModel: EstimatorViewModel,
    arViewModel: ARVisualizerViewModel,
    scannerViewModel: ScannerViewModel,
    projectViewModel: ProjectViewModel,
    cartViewModel: CartViewModel,
    checkoutViewModel: CheckoutViewModel,
    storesViewModel: NearbyStoresViewModel,
    settingsViewModel: SettingsViewModel,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val cartCount by cartViewModel.totalItemCount.collectAsState()
    val catalogProducts by catalogViewModel.products.collectAsState()
    val arState by arViewModel.uiState.collectAsState()
    val projects by projectViewModel.projects.collectAsState()
    val nearbyStores by storesViewModel.recentStores.collectAsState()
    val settingsPrefs by settingsViewModel.preferences.collectAsState()
    val context = LocalContext.current

    // Warna ikon status bar & navigation bar mengikuti layar aktif (lihat darkSystemBarRoutes).
    val activity = LocalActivity.current
    val lightSystemBars = currentRoute !in darkSystemBarRoutes && !LocalDsPalette.current.isDark
    LaunchedEffect(activity, lightSystemBars) {
        val window = activity?.window ?: return@LaunchedEffect
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = lightSystemBars
            isAppearanceLightNavigationBars = lightSystemBars
        }
    }

    // Mode layar AR (Cat | Keramik | Perabotan), di-hoist agar layar lain bisa membuka mode tertentu.
    var arMode by rememberSaveable { mutableStateOf(ARMode.CAT) }

    /** Buka layar AR dengan material/perabotan awal sesuai mode. */
    fun openAR(mode: ARMode) {
        when (mode) {
            ARMode.CAT -> catalogProducts.firstOrNull { it.category == Category.CAT_INTERIOR }
                ?.let(arViewModel::selectProduct)
            ARMode.KERAMIK -> catalogProducts.firstOrNull { it.category == Category.KERAMIK_LANTAI }
                ?.let(arViewModel::selectProduct)
            ARMode.PERABOTAN -> (arState.selectedFurniture ?: arState.recommendedFurniture.firstOrNull())
                ?.let(arViewModel::selectFurnitureForARPlacement)
        }
        arMode = mode
        navController.navigateToTab(Screen.ARVisualizer.route)
    }

    /** Buka produk katalog (cat/keramik) di AR dengan mode yang sesuai. */
    fun openProductInAR(product: Product) {
        arViewModel.selectProduct(product)
        arMode = when (product.category) {
            Category.CAT_INTERIOR, Category.CAT_EKSTERIOR -> ARMode.CAT
            else -> ARMode.KERAMIK
        }
        navController.navigateToTab(Screen.ARVisualizer.route)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Beranda — Figma 01 · Beranda
            composable(Screen.Home.route) {
                HomeScreen(
                    catalogViewModel = catalogViewModel,
                    favorites = arState.recommendedFurniture.take(4),
                    furnitureCount = arState.recommendedFurniture.size,
                    cartItemCount = cartCount,
                    onStartDesign = ::openAR,
                    onOpenFurniture = { furniture ->
                        navController.navigate(Screen.FurnitureDetail.createRoute(furniture.id))
                    },
                    onSeeAllFavorites = { openAR(ARMode.PERABOTAN) },
                    onOpenCart = { navController.navigate(Screen.Cart.route) }
                )
            }

            // Detail Produk — Figma 02 · Detail Produk (perabotan produk nyata)
            composable(
                route = Screen.FurnitureDetail.route,
                arguments = listOf(navArgument("furnitureId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("furnitureId")
                val furniture = arState.recommendedFurniture.firstOrNull { it.id == id }
                    ?: arState.selectedFurniture?.takeIf { it.id == id }
                if (furniture == null) {
                    LaunchedEffect(id) { navController.popBackStack() }
                } else {
                    ProductDetailScreen(
                        furniture = furniture,
                        onBack = { navController.popBackStack() },
                        onTryInAR = {
                            arViewModel.selectFurnitureForARPlacement(it)
                            arMode = ARMode.PERABOTAN
                            navController.navigateToTab(Screen.ARVisualizer.route)
                        },
                        onOpenStores = { navController.navigate(Screen.Stores.createRoute(StoreFilter.FURNITUR.name)) },
                        nearbyStores = nearbyStores,
                        onNeedStores = { storesViewModel.prefetch(StoreKind.FURNITUR) }
                    )
                }
            }

            // 2. Katalog
            composable(Screen.Catalog.route) {
                CatalogScreen(
                    viewModel = catalogViewModel,
                    nearbyStores = nearbyStores,
                    onNeedStores = storesViewModel::prefetch,
                    onOpenStores = { navController.navigate(Screen.Stores.createRoute(StoreFilter.BAHAN.name)) },
                    onOpenAR = { product ->
                        openProductInAR(product)
                    },
                    onOpenEstimator = { product ->
                        estimatorViewModel.selectProduct(product)
                        navController.navigate(Screen.Estimator.route)
                    },
                    onBack = {
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
                )
            }

            // 3. AR Camera Visualizer
            composable(Screen.ARVisualizer.route) {
                ARVisualizerScreen(
                    viewModel = arViewModel,
                    nearbyStores = nearbyStores,
                    onNeedStores = storesViewModel::prefetch,
                    onOpenStores = { filter -> navController.navigate(Screen.Stores.createRoute(filter.name)) },
                    // Fase 7: panduan 3 langkah sekali saja (null = DataStore belum terbaca → jangan tampil).
                    showOnboarding = settingsPrefs?.arOnboardingDone == false,
                    onOnboardingDone = { settingsViewModel.setArOnboardingDone(true) },
                    onSaveSummary = { paint, floor, waste, furniture ->
                        val room = arState.detectedRoom.displayName
                        paint.forEach { (product, area) ->
                            estimatorViewModel.setArArea(product, area, "dinding dicat di AR", null)
                            estimatorViewModel.saveAsProject(AR_DESIGN_NAME, room)
                        }
                        floor?.let { (product, area) ->
                            estimatorViewModel.setArArea(product, area, "lantai terdeteksi AR", waste)
                            estimatorViewModel.saveAsProject(AR_DESIGN_NAME, room)
                        }
                        projectViewModel.saveFurniture(furniture, AR_DESIGN_NAME, room)
                        Toast.makeText(context, "Disimpan ke Desain Ruangan", Toast.LENGTH_SHORT).show()
                        navController.navigate(Screen.Projects.route)
                    },
                    onOpenDesign = { navController.navigate(Screen.Projects.route) },
                    products = catalogProducts,
                    mode = arMode,
                    onModeChange = { arMode = it },
                    onBack = { navController.navigateToTab(Screen.Home.route) },
                    onOpenCatalog = { navController.navigateToTab(Screen.Catalog.route) },
                    onOpenFurniture = { furniture ->
                        navController.navigate(Screen.FurnitureDetail.createRoute(furniture.id))
                    },
                    onAddToDesign = { product, length, width, waste ->
                        // Simpan lewat alur Estimator yang sudah ada (kalkulasi + Room tidak diubah)
                        estimatorViewModel.selectProduct(product)
                        estimatorViewModel.setDimensions(length, width)
                        if (product.category != Category.CAT_INTERIOR && product.category != Category.CAT_EKSTERIOR) {
                            estimatorViewModel.onWastePercentageChanged(waste)
                        }
                        estimatorViewModel.saveAsProject(AR_DESIGN_NAME, arState.detectedRoom.displayName)
                        Toast.makeText(context, "Ditambahkan ke Desain Ruangan", Toast.LENGTH_SHORT).show()
                        navController.navigate(Screen.Projects.route)
                    },
                    onTransferToEstimator = { product, width, length ->
                        estimatorViewModel.selectProduct(product)
                        estimatorViewModel.setDimensions(length, width)
                        navController.navigate(Screen.Estimator.route)
                    },
                    // Luas bidang ARCore (dinding dicat / lantai berkeramik) dipakai langsung oleh Estimator.
                    onTransferArArea = { product, area, label, waste ->
                        estimatorViewModel.setArArea(product, area, label, waste)
                        navController.navigate(Screen.Estimator.route)
                    },
                    onAddArDesign = { lines, waste, label ->
                        // Satu baris Desain Ruangan per produk (accent wall = beberapa warna).
                        lines.forEach { (product, area) ->
                            estimatorViewModel.setArArea(product, area, label, waste)
                            estimatorViewModel.saveAsProject(AR_DESIGN_NAME, arState.detectedRoom.displayName)
                        }
                        Toast.makeText(context, "Ditambahkan ke Desain Ruangan", Toast.LENGTH_SHORT).show()
                        navController.navigate(Screen.Projects.route)
                    }
                )
            }

            // 4. Proyekku (Daftar Proyek)
            composable(Screen.Projects.route) {
                ProjectListScreen(
                    viewModel = projectViewModel,
                    onAddToCart = { lines ->
                        lines.forEach { (project, product) ->
                            cartViewModel.addToCart(
                                product, project.unitsRequired,
                                "Proyek: ${project.projectName} - ${project.roomName}"
                            )
                        }
                        navController.navigate(Screen.Cart.route)
                    },
                    onFindInStore = { navController.navigate(Screen.Stores.createRoute(StoreFilter.BAHAN.name)) },
                    onStartDesign = { openAR(ARMode.CAT) },
                    onBack = { navController.popBackStack() },
                    placedFurniture = arState.placedFurniture,
                    onOpenArFurniture = { openAR(ARMode.PERABOTAN) },
                    // Fase 7: perabot AR bisa disimpan; tiap baris punya link beli & toko terdekat.
                    onSaveArFurniture = {
                        projectViewModel.saveFurniture(
                            arState.placedFurniture.map { it.item }, AR_DESIGN_NAME, arState.detectedRoom.displayName
                        )
                        Toast.makeText(context, "Perabot disimpan ke Desain Ruangan", Toast.LENGTH_SHORT).show()
                    },
                    furnitureCatalog = arState.recommendedFurniture,
                    nearbyStores = nearbyStores,
                    onNeedStores = storesViewModel::prefetch,
                    onOpenStores = { filter -> navController.navigate(Screen.Stores.createRoute(filter.name)) },
                )
            }

            // 5. Akun (Profil & Info)
            composable(Screen.Account.route) {
                AccountScreen(
                    cartCount = cartCount,
                    onNavigateToCart = { navController.navigate(Screen.Cart.route) },
                    onNavigateToProjects = { navController.navigate(Screen.Projects.route) },
                    onNavigateToEstimator = { navController.navigate(Screen.Estimator.route) },
                    onNavigateToScanner = { navController.navigate(Screen.Scanner.route) },
                    onNavigateToLicenses = { navController.navigate(Screen.Licenses.route) },
                    onBack = {
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    },
                    appearance = {
                        val prefs = settingsPrefs ?: UserPreferences()
                        AppearanceSettings(
                            themeMode = prefs.themeMode,
                            dynamicColor = prefs.dynamicColor,
                            onThemeModeChange = settingsViewModel::setThemeMode,
                            onDynamicColorChange = settingsViewModel::setDynamicColor,
                            onReplayArGuide = {
                                settingsViewModel.setArOnboardingDone(false)
                                Toast.makeText(context, "Panduan AR akan tampil saat membuka AR", Toast.LENGTH_SHORT).show()
                            },
                        )
                    }
                )
            }

            // Akun › Tentang & Lisensi (atribusi aset 3D & foto produk)
            composable(Screen.Licenses.route) {
                LicensesScreen(onBack = { navController.popBackStack() })
            }

            // Utilitas Tambahan: Estimator
            composable(Screen.Estimator.route) {
                EstimatorScreen(
                    viewModel = estimatorViewModel,
                    onNavigateToCart = {
                        navController.navigate(Screen.Cart.route)
                    },
                    onOpenARPreview = { product ->
                        openProductInAR(product)
                    }
                )
            }

            // Utilitas Tambahan: Scanner Barcode / OCR
            composable(Screen.Scanner.route) {
                ScannerScreen(
                    viewModel = scannerViewModel,
                    onProductFoundInAR = { product ->
                        openProductInAR(product)
                    },
                    onProductFoundInEstimator = { product ->
                        estimatorViewModel.selectProduct(product)
                        navController.navigate(Screen.Estimator.route)
                    }
                )
            }

            // Keranjang Belanja
            composable(Screen.Cart.route) {
                CartScreen(
                    viewModel = cartViewModel,
                    onProceedToCheckout = {
                        navController.navigate(Screen.Checkout.route)
                    },
                    onContinueShopping = {
                        navController.navigate(Screen.Home.route)
                    }
                )
            }

            // Checkout
            composable(Screen.Checkout.route) {
                CheckoutScreen(
                    checkoutViewModel = checkoutViewModel,
                    cartViewModel = cartViewModel,
                    onOrderCompleted = { orderId ->
                        navController.navigate(Screen.OrderSuccess.createRoute(orderId)) {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // Toko Terdekat — Figma 06 · Toko Terdekat (data toko contoh)
            composable(
                route = Screen.Stores.route,
                arguments = listOf(navArgument("filter") {
                    type = NavType.StringType
                    defaultValue = StoreFilter.SEMUA.name
                })
            ) { entry ->
                val filter = entry.arguments?.getString("filter")
                    ?.let { name -> StoreFilter.entries.firstOrNull { it.name == name } } ?: StoreFilter.SEMUA
                val designItems = buildList {
                    // Perabot yang ditaruh di AR lebih dulu, lalu perabot terpilih terakhir.
                    arState.placedFurniture.forEach { add(DesignItem(it.item.displayName(), it.item.colorHex)) }
                    arState.selectedFurniture?.let { add(DesignItem(it.displayName(), it.colorHex)) }
                    projects.distinctBy { it.productId }.forEach { add(DesignItem(it.productCategory, it.colorHex)) }
                }.distinctBy { it.label }
                NearbyStoresScreen(
                    viewModel = storesViewModel,
                    initialFilter = filter,
                    designItems = designItems,
                    onBack = { navController.popBackStack() }
                )
            }

            // Order Success / Tiket Pickup
            composable(
                route = Screen.OrderSuccess.route,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                OrderSuccessScreen(
                    orderId = orderId,
                    checkoutViewModel = checkoutViewModel,
                    onBackToCatalog = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        // FloatingBottomNav (Figma BottomNav) hanya di tab utama
        // Layar AR imersif (Figma 03–05) tanpa bottom nav; kembali lewat tombol ←
        if (currentRoute in Screen.bottomNavItems.map { it.route } && currentRoute != Screen.ARVisualizer.route) {
            FloatingBottomNav(
                items = bottomNavEntries,
                selectedKey = currentRoute,
                onSelect = { item -> if (item.key != currentRoute) navController.navigateToTab(item.key) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp)
            )
        }
    }
}
