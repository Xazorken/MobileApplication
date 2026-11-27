package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getAllProducts(): Flow<List<Product>>
    fun getProductsByCategory(category: Category?): Flow<List<Product>>
    fun getProductsByRoom(room: RoomType?): Flow<List<Product>>
    fun searchProducts(query: String): Flow<List<Product>>
    suspend fun getProductById(id: String): Product?
    suspend fun getProductByBarcode(barcode: String): Product?
    suspend fun seedInitialDataIfNeeded()
}
