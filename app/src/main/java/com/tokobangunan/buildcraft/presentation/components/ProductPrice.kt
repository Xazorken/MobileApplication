package com.tokobangunan.buildcraft.presentation.components

import com.tokobangunan.buildcraft.data.model.Product

/** Harga material untuk UI; harga yang belum diverifikasi tidak pernah tampil sebagai angka. */
fun Product.priceLabel(short: Boolean = false): String = when {
    !hasVerifiedPrice -> if (short) "Cek harga" else "Harga perlu diverifikasi"
    short -> formatRupiahShort(price, withPrefix = false)
    else -> formatRupiah(price)
}
