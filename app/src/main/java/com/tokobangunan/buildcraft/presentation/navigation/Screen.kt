package com.tokobangunan.buildcraft.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Definisi rute navigasi aplikasi BuildCraft AR / BuildAR.
 */
sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    data object Home : Screen("home", "Beranda", Icons.Default.Home)
    data object Catalog : Screen("catalog", "Katalog", Icons.Default.GridView)
    data object ARVisualizer : Screen("ar_visualizer", "AR", Icons.Default.ViewInAr)
    data object Projects : Screen("projects", "Proyekku", Icons.Default.FolderOpen)
    data object Account : Screen("account", "Akun", Icons.Default.PersonOutline)

    // Fitur Utilitas & Alur Belanja Tambahan
    data object Estimator : Screen("estimator", "Estimasi", Icons.Default.Calculate)
    data object Scanner : Screen("scanner", "Scan", Icons.Default.QrCodeScanner)
    data object Cart : Screen("cart", "Keranjang", Icons.Default.ShoppingCart)
    data object Checkout : Screen("checkout", "Ambil Toko")
    data object Licenses : Screen("licenses", "Tentang & Lisensi")
    data object FurnitureDetail : Screen("furniture_detail/{furnitureId}", "Detail Produk") {
        fun createRoute(furnitureId: String) = "furniture_detail/$furnitureId"
    }
    data object Stores : Screen("stores?filter={filter}", "Toko Terdekat") {
        fun createRoute(filter: String) = "stores?filter=$filter"
    }
    data object OrderSuccess : Screen("order_success/{orderId}", "Tiket Pickup") {
        fun createRoute(orderId: String) = "order_success/$orderId"
    }

    companion object {
        /** Urutan FloatingBottomNav sesuai Figma (Beranda, Katalog, AR, Akun). */
        val bottomNavItems = listOf(
            Home,
            Catalog,
            ARVisualizer,
            Account
        )
    }
}
