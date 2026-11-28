package com.tokobangunan.buildcraft.presentation.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tokobangunan.buildcraft.presentation.account.AccountScreen
import com.tokobangunan.buildcraft.presentation.ar_preview.ARVisualizerScreen
import com.tokobangunan.buildcraft.presentation.ar_preview.ARVisualizerViewModel
import com.tokobangunan.buildcraft.presentation.cart.CartScreen
import com.tokobangunan.buildcraft.presentation.cart.CartViewModel
import com.tokobangunan.buildcraft.presentation.catalog.CatalogScreen
import com.tokobangunan.buildcraft.presentation.catalog.CatalogViewModel
import com.tokobangunan.buildcraft.presentation.checkout.CheckoutScreen
import com.tokobangunan.buildcraft.presentation.checkout.CheckoutViewModel
import com.tokobangunan.buildcraft.presentation.checkout.OrderSuccessScreen
import com.tokobangunan.buildcraft.presentation.estimator.EstimatorScreen
import com.tokobangunan.buildcraft.presentation.estimator.EstimatorViewModel
import com.tokobangunan.buildcraft.presentation.home.HomeScreen
import com.tokobangunan.buildcraft.presentation.projects.ProjectListScreen
import com.tokobangunan.buildcraft.presentation.projects.ProjectViewModel
import com.tokobangunan.buildcraft.presentation.scanner.ScannerScreen
import com.tokobangunan.buildcraft.presentation.scanner.ScannerViewModel

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    catalogViewModel: CatalogViewModel,
    estimatorViewModel: EstimatorViewModel,
    arViewModel: ARVisualizerViewModel,
    scannerViewModel: ScannerViewModel,
    projectViewModel: ProjectViewModel,
    cartViewModel: CartViewModel,
    checkoutViewModel: CheckoutViewModel
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val cartCount by cartViewModel.totalItemCount.collectAsState()

    val accentOrange = Color(0xFFFA5A2A)

    Scaffold(
        bottomBar = {
            // Tampilkan floating blur bottom bar pada halaman utama
            val showBottomBar = currentRoute in Screen.bottomNavItems.map { it.route }
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Floating Frosted Glassmorphism Navigation Bar
                    Surface(
                        modifier = Modifier.wrapContentWidth(),
                        shape = RoundedCornerShape(50.dp),
                        color = Color(0xEE181D26), // Translucent frosted dark charcoal (blur-friendly)
                        border = BorderStroke(1.2.dp, Color(0x40FFFFFF)), // Thin luminous frosted rim
                        shadowElevation = 16.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Screen.bottomNavItems.forEach { screen ->
                                val selected = currentRoute == screen.route

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (selected) accentOrange else Color.Transparent)
                                        .clickable {
                                            if (currentRoute != screen.route) {
                                                if (screen.route == Screen.Home.route) {
                                                    // Kembali ke Beranda: pop back stack langsung ke Home
                                                    val popped = navController.popBackStack(Screen.Home.route, inclusive = false)
                                                    if (!popped) {
                                                        navController.navigate(Screen.Home.route) {
                                                            popUpTo(Screen.Home.route) { inclusive = false }
                                                            launchSingleTop = true
                                                        }
                                                    }
                                                } else {
                                                    navController.navigate(screen.route) {
                                                        popUpTo(Screen.Home.route) {
                                                            saveState = true
                                                        }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                }
                                            }
                                        }
                                        .padding(
                                            horizontal = if (selected) 14.dp else 11.dp,
                                            vertical = 8.dp
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val iconTint = if (selected) Color.White else Color(0xFFCBD5E1)
                                        screen.icon?.let { icon ->
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = screen.title,
                                                tint = iconTint,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        if (selected) {
                                            Text(
                                                text = screen.title,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Beranda (Home) sesuai mock-up
            composable(Screen.Home.route) {
                HomeScreen(
                    catalogViewModel = catalogViewModel,
                    cartItemCount = cartCount,
                    onOpenAR = { product ->
                        if (product != null) {
                            arViewModel.selectProduct(product)
                        }
                        navController.navigate(Screen.ARVisualizer.route)
                    },
                    onOpenEstimator = { product ->
                        if (product != null) {
                            estimatorViewModel.selectProduct(product)
                        }
                        navController.navigate(Screen.Estimator.route)
                    },
                    onOpenScanner = {
                        navController.navigate(Screen.Scanner.route)
                    },
                    onOpenCart = {
                        navController.navigate(Screen.Cart.route)
                    },
                    onOpenAccount = {
                        navController.navigate(Screen.Account.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onSearchSubmit = { query ->
                        catalogViewModel.onSearchQueryChanged(query)
                        navController.navigate(Screen.Catalog.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onCategorySelected = { category ->
                        catalogViewModel.onCategorySelected(category)
                        navController.navigate(Screen.Catalog.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            // 2. Katalog
            composable(Screen.Catalog.route) {
                CatalogScreen(
                    viewModel = catalogViewModel,
                    onOpenAR = { product ->
                        arViewModel.selectProduct(product)
                        navController.navigate(Screen.ARVisualizer.route)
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
                    onTransferToEstimator = { product, width, length ->
                        estimatorViewModel.selectProduct(product)
                        estimatorViewModel.setDimensions(length, width)
                        navController.navigate(Screen.Estimator.route)
                    }
                )
            }

            // 4. Proyekku (Daftar Proyek)
            composable(Screen.Projects.route) {
                ProjectListScreen(
                    viewModel = projectViewModel,
                    onAddProjectToCart = { project, product ->
                        cartViewModel.addToCart(product, project.unitsRequired, "Proyek: ${project.projectName} - ${project.roomName}")
                        navController.navigate(Screen.Cart.route)
                    },
                    onBack = {
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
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
                    onBack = {
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
                )
            }

            // Utilitas Tambahan: Estimator
            composable(Screen.Estimator.route) {
                EstimatorScreen(
                    viewModel = estimatorViewModel,
                    onNavigateToCart = {
                        navController.navigate(Screen.Cart.route)
                    },
                    onOpenARPreview = { product ->
                        arViewModel.selectProduct(product)
                        navController.navigate(Screen.ARVisualizer.route)
                    }
                )
            }

            // Utilitas Tambahan: Scanner Barcode / OCR
            composable(Screen.Scanner.route) {
                ScannerScreen(
                    viewModel = scannerViewModel,
                    onProductFoundInAR = { product ->
                        arViewModel.selectProduct(product)
                        navController.navigate(Screen.ARVisualizer.route)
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
    }
}
