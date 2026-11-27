package com.tokobangunan.buildcraft.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Definisi rute navigasi aplikasi BuildCraft AR.
 */
sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    data object Catalog : Screen("catalog", "Katalog", Icons.Default.ShoppingBag)
    data object ARVisualizer : Screen("ar_visualizer", "AR", Icons.Default.Visibility)
    data object Estimator : Screen("estimator", "Estimasi", Icons.Default.Calculate)
    data object Scanner : Screen("scanner", "Scan", Icons.Default.QrCodeScanner)
    data object Projects : Screen("projects", "Proyek", Icons.Default.Folder)
    data object Cart : Screen("cart", "Keranjang", Icons.Default.ShoppingCart)
    data object Checkout : Screen("checkout", "Ambil Toko")
    data object OrderSuccess : Screen("order_success/{orderId}", "Tiket Pickup") {
        fun createRoute(orderId: String) = "order_success/$orderId"
    }

    companion object {
        val bottomNavItems = listOf(
            Catalog,
            ARVisualizer,
            Estimator,
            Scanner,
            Projects,
            Cart
        )
    }
}
