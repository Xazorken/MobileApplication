package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.local.entity.CartItemEntity
import com.tokobangunan.buildcraft.data.model.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun getAllCartItems(): Flow<List<CartItemEntity>>
    suspend fun addToCart(product: Product, quantity: Int, notes: String = "")
    suspend fun updateQuantity(productId: String, quantity: Int)
    suspend fun removeFromCart(productId: String)
    suspend fun clearCart()
}
