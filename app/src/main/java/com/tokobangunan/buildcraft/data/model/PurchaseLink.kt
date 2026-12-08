package com.tokobangunan.buildcraft.data.model

/**
 * Tautan pembelian sebuah produk. Link pertama selalu halaman produk resmi (productUrl);
 * link pencarian "produk serupa" di toko lokal ditambahkan di Fase 6.
 */
data class PurchaseLink(
    val storeName: String,
    val url: String
)
