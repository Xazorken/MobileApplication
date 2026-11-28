package com.tokobangunan.buildcraft

import android.app.Application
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

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            productRepository.seedInitialDataIfNeeded()
            furnitureRepository.seedInitialDataIfNeeded()
        }
    }
}
