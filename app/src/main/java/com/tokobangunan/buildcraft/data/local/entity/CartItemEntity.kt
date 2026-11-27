package com.tokobangunan.buildcraft.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity keranjang belanja toko bangunan.
 */
@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val productName: String,
    val brand: String,
    val category: String,
    val unitLabel: String,
    val unitPrice: Double,
    val quantity: Int,
    val colorHex: String,
    val coveragePerUnit: Double,
    val notes: String = "",                 // Catatan proyek, misal "Untuk Kamar Mandi Lt. 1"
    val addedAt: Long = System.currentTimeMillis()
)
