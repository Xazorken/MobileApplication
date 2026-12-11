package com.tokobangunan.buildcraft

import com.tokobangunan.buildcraft.data.settings.UserPreferencesRepository
import com.tokobangunan.buildcraft.data.settings.DataStoreUserPreferencesRepository
import android.app.Application
import com.google.android.libraries.places.api.Places
import com.tokobangunan.buildcraft.data.location.FusedLocationRepository
import com.tokobangunan.buildcraft.data.location.LocationRepository
import com.tokobangunan.buildcraft.data.local.AppDatabase
import com.tokobangunan.buildcraft.data.repository.CartRepository
import com.tokobangunan.buildcraft.data.repository.CartRepositoryImpl
import com.tokobangunan.buildcraft.data.repository.FurnitureRepository
import com.tokobangunan.buildcraft.data.repository.FurnitureRepositoryImpl
import com.tokobangunan.buildcraft.data.repository.OrderRepository
import com.tokobangunan.buildcraft.data.repository.OrderRepositoryImpl
import com.tokobangunan.buildcraft.data.repository.ProductRepository
import com.tokobangunan.buildcraft.data.repository.ProductRepositoryImpl
import com.tokobangunan.buildcraft.data.repository.ProjectRepository
import com.tokobangunan.buildcraft.data.repository.ProjectRepositoryImpl
import com.tokobangunan.buildcraft.data.store.PlacesStoreRepository
import com.tokobangunan.buildcraft.data.store.StoreRepository
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application class untuk inisialisasi dependency container lokal dan seeding Room Database.
 */
class BuildCraftApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }

    val productRepository: ProductRepository by lazy {
        ProductRepositoryImpl(database.productDao())
    }

    val projectRepository: ProjectRepository by lazy {
        ProjectRepositoryImpl(database.projectDao())
    }

    val cartRepository: CartRepository by lazy {
        CartRepositoryImpl(database.cartDao())
    }

    val orderRepository: OrderRepository by lazy {
        OrderRepositoryImpl(database.orderDao())
    }

    val furnitureRepository: FurnitureRepository by lazy {
        FurnitureRepositoryImpl(database.furnitureDao())
    }

    val locationRepository: LocationRepository by lazy { FusedLocationRepository(this) }

    /** Fase 7: tema & flag panduan AR (DataStore). */
    val userPreferencesRepository: UserPreferencesRepository by lazy { DataStoreUserPreferencesRepository(this) }

    /** Places (New) hanya diinisialisasi bila API key asli diisi di secrets.properties. */
    val storeRepository: StoreRepository by lazy {
        val key = BuildConfig.PLACES_API_KEY
        val client = if (key.isNotBlank() && key != PLACEHOLDER_API_KEY) {
            runCatching {
                if (!Places.isInitialized()) {
                    Places.initializeWithNewPlacesApiEnabled(this, key, Locale.forLanguageTag("id-ID"))
                }
                Places.createClient(this)
            }.getOrNull()
        } else null
        PlacesStoreRepository(client)
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            productRepository.seedInitialDataIfNeeded()
            furnitureRepository.seedInitialDataIfNeeded()
        }
    }

    private companion object {
        /** Nilai pengganti di local.defaults.properties (bukan key asli). */
        const val PLACEHOLDER_API_KEY = "DEFAULT_API_KEY"
    }
}
