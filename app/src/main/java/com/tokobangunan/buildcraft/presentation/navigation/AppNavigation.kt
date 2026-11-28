package com.tokobangunan.buildcraft.presentation.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import com.tokobangunan.buildcraft.presentation.projects.ProjectListScreen
import com.tokobangunan.buildcraft.presentation.projects.ProjectViewModel
import com.tokobangunan.buildcraft.presentation.scanner.ScannerScreen
import com.tokobangunan.buildcraft.presentation.scanner.ScannerViewModel
import com.tokobangunan.buildcraft.presentation.theme.AmberDark
import com.tokobangunan.buildcraft.presentation.theme.AmberPrimary
import com.tokobangunan.buildcraft.presentation.theme.NavyBackground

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

    Scaffold(
        bottomBar = {
            // Sembunyikan bottom bar di layar checkout dan order success
            val showBottomBar = currentRoute in Screen.bottomNavItems.map { it.route }
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Frosted Glassmorphism Floating Bottom Bar
                    Surface(
                        modifier = Modifier.wrapContentWidth(),
                        shape = RoundedCornerShape(50.dp),
                        color = Color(0xEE0F172A), // Translucent frosted dark navy (blur-friendly)
                        border = BorderStroke(1.dp, Color(0x40FFFFFF)), // Thin luminous frosted rim
                        shadowElevation = 12.dp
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
                                        .background(if (selected) AmberPrimary else Color.Transparent)
                                        .clickable {
                                            if (currentRoute != screen.route) {
                                                navController.navigate(screen.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val tint = if (selected) NavyBackground else Color(0xFFCBD5E1)
                                    if (screen == Screen.Cart && cartCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = AmberDark) {
                                                    Text(cartCount.toString(), fontSize = 10.sp, color = Color.White)
                                                }
                                            }
                                        ) {
                                            screen.icon?.let { Icon(it, contentDescription = screen.title, tint = tint) }
                                        }
                                    } else {
                                        screen.icon?.let { Icon(it, contentDescription = screen.title, tint = tint) }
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
            startDestination = Screen.Catalog.route,
            modifier = Modifier.fillMaxSize()
        ) {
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
                    }
                )
            }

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

            composable(Screen.Projects.route) {
                ProjectListScreen(
                    viewModel = projectViewModel,
                    onAddProjectToCart = { project, product ->
                        cartViewModel.addToCart(product, project.unitsRequired, "Proyek: ${project.projectName} - ${project.roomName}")
                        navController.navigate(Screen.Cart.route)
                    }
                )
            }

            composable(Screen.Cart.route) {
                CartScreen(
                    viewModel = cartViewModel,
                    onProceedToCheckout = {
                        navController.navigate(Screen.Checkout.route)
                    },
                    onContinueShopping = {
                        navController.navigate(Screen.Catalog.route)
                    }
                )
            }

            composable(Screen.Checkout.route) {
                CheckoutScreen(
                    checkoutViewModel = checkoutViewModel,
                    cartViewModel = cartViewModel,
                    onOrderCompleted = { orderId ->
                        navController.navigate(Screen.OrderSuccess.createRoute(orderId)) {
                            popUpTo(Screen.Catalog.route)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.OrderSuccess.route,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                OrderSuccessScreen(
                    orderId = orderId,
                    checkoutViewModel = checkoutViewModel,
                    onBackToCatalog = {
                        navController.navigate(Screen.Catalog.route) {
                            popUpTo(Screen.Catalog.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
