package com.tokobangunan.buildcraft

import com.tokobangunan.buildcraft.presentation.theme.isDark
import com.tokobangunan.buildcraft.presentation.settings.SettingsViewModel
import com.tokobangunan.buildcraft.data.settings.ThemeMode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.tokobangunan.buildcraft.presentation.stores.NearbyStoresViewModel
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tokobangunan.buildcraft.presentation.ar_preview.ARVisualizerViewModel
import com.tokobangunan.buildcraft.presentation.cart.CartViewModel
import com.tokobangunan.buildcraft.presentation.catalog.CatalogViewModel
import com.tokobangunan.buildcraft.presentation.checkout.CheckoutViewModel
import com.tokobangunan.buildcraft.presentation.estimator.EstimatorViewModel
import com.tokobangunan.buildcraft.presentation.navigation.AppNavigation
import com.tokobangunan.buildcraft.presentation.projects.ProjectViewModel
import com.tokobangunan.buildcraft.presentation.scanner.ScannerViewModel
import com.tokobangunan.buildcraft.presentation.theme.BuildCraftARTheme
import com.tokobangunan.buildcraft.presentation.theme.Canvas

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Handle camera permission
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // targetSdk 37: Android 15+ memaksa edge-to-edge, jadi diaktifkan eksplisit agar tampilan sama
        // di semua versi Android. Ikon status bar terang/gelap diatur AppNavigation sesuai tema
        // (Fase 7: mode gelap) dan layar kamera.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))
        super.onCreate(savedInstanceState)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        val app = application as BuildCraftApplication

        val catalogViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CatalogViewModel(app.productRepository) as T
        })[CatalogViewModel::class.java]

        val estimatorViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                EstimatorViewModel(app.productRepository, app.projectRepository, app.cartRepository) as T
        })[EstimatorViewModel::class.java]

        val arViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ARVisualizerViewModel(app.furnitureRepository, app.cartRepository) as T
        })[ARVisualizerViewModel::class.java]

        val scannerViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ScannerViewModel(app.productRepository, app.cartRepository) as T
        })[ScannerViewModel::class.java]

        val projectViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProjectViewModel(app.projectRepository, app.productRepository) as T
        })[ProjectViewModel::class.java]

        val cartViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CartViewModel(app.cartRepository) as T
        })[CartViewModel::class.java]

        val storesViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                NearbyStoresViewModel(app.locationRepository, app.storeRepository) as T
        })[NearbyStoresViewModel::class.java]

        val settingsViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SettingsViewModel(app.userPreferencesRepository) as T
        })[SettingsViewModel::class.java]

        val checkoutViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CheckoutViewModel(app.orderRepository, app.cartRepository) as T
        })[CheckoutViewModel::class.java]

        setContent {
            val prefs by settingsViewModel.preferences.collectAsStateWithLifecycle()
            // Sebelum DataStore terbaca: ikuti sistem dengan palet merek (tanpa kedip).
            val themeMode = prefs?.themeMode ?: ThemeMode.SYSTEM
            BuildCraftARTheme(
                darkTheme = themeMode.isDark(),
                dynamicColor = prefs?.dynamicColor == true,
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Canvas
                ) {
                    AppNavigation(
                        catalogViewModel = catalogViewModel,
                        estimatorViewModel = estimatorViewModel,
                        arViewModel = arViewModel,
                        scannerViewModel = scannerViewModel,
                        projectViewModel = projectViewModel,
                        cartViewModel = cartViewModel,
                        checkoutViewModel = checkoutViewModel,
                        storesViewModel = storesViewModel,
                        settingsViewModel = settingsViewModel
                    )
                }
            }
        }
    }
}
