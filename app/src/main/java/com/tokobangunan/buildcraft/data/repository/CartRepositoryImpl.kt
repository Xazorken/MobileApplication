package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.local.dao.CartDao
import com.tokobangunan.buildcraft.data.local.entity.CartItemEntity
import com.tokobangunan.buildcraft.data.model.Product
import kotlinx.coroutines.flow.Flow

class CartRepositoryImpl(
    private val cartDao: CartDao
) : CartRepository {

    override fun getAllCartItems(): Flow<List<CartItemEntity>> = cartDao.getAllCartItems()

    override suspend fun addToCart(product: Product, quantity: Int, notes: String) {
        val existing = cartDao.getCartItem(product.id)
        if (existing != null) {
            val updated = existing.copy(
                quantity = existing.quantity + quantity,
                notes = if (notes.isNotBlank()) notes else existing.notes
            )
            cartDao.updateCartItem(updated)
        } else {
            val newItem = CartItemEntity(
                productId = product.id,
                productName = product.name,
                brand = product.brand,
                category = product.category.displayName,
                unitLabel = product.unitLabel,
                unitPrice = product.price,
                quantity = quantity,
                colorHex = product.colorHex,
                coveragePerUnit = product.coveragePerUnit,
                notes = notes
            )
            cartDao.insertOrUpdateItem(newItem)
        }
    }

    override suspend fun updateQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteById(productId)
        } else {
            val existing = cartDao.getCartItem(productId)
            if (existing != null) {
                cartDao.updateCartItem(existing.copy(quantity = quantity))
            }
        }
    }

    override suspend fun removeFromCart(productId: String) {
        cartDao.deleteById(productId)
    }

    override suspend fun clearCart() {
        cartDao.clearCart()
    }
}
