package com.tokobangunan.buildcraft.data.model

/**
 * Tautan pembelian sebuah produk. Link resmi (halaman produk) disimpan di Room; link pencarian
 * "produk serupa" ([similar] = true) di situs resmi toko dibuat saat ditampilkan
 * (lihat `domain.store.PurchaseLinkBuilder`). JSON lama tanpa [similar] terbaca sebagai false.
 */
data class PurchaseLink(
    val storeName: String,
    val url: String,
    val similar: Boolean = false,
)
