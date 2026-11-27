package com.tokobangunan.buildcraft.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity pesanan dengan opsi Store Pickup / Ambil di Toko.
 */
@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,        // misal: "TB-20261121-8941"
    val storeBranchName: String,            // "Graha Bangunan Sentosa - Cabang Soekarno Hatta"
    val pickupDate: String,                 // "22 Nov 2026, Pukul 10:00 WIB"
    val customerName: String,
    val customerPhone: String,
    val totalItems: Int,
    val totalAmount: Double,
    val orderStatus: String,                // "MENUNGGU_PENGAMBILAN", "SELESAI", "DIBATALKAN"
    val qrCodePayload: String,              // Barcode / QR payload untuk loket kasir toko
    val orderSummaryJson: String,           // JSON rincian barang yang dipesan
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
