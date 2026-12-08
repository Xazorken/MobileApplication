package com.tokobangunan.buildcraft.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.tokobangunan.buildcraft.data.model.PurchaseLink

/** TypeConverter Room berbasis Gson (dependency yang sudah ada) untuk daftar tautan pembelian. */
class Converters {
    private val gson = Gson()
    private val purchaseLinkListType = object : TypeToken<List<PurchaseLink>>() {}.type

    @TypeConverter
    fun purchaseLinksToJson(links: List<PurchaseLink>): String = gson.toJson(links)

    @TypeConverter
    fun jsonToPurchaseLinks(json: String?): List<PurchaseLink> {
        if (json.isNullOrBlank()) return emptyList()
        val parsed = runCatching { gson.fromJson<List<PurchaseLink>?>(json, purchaseLinkListType) }.getOrNull()
            ?: return emptyList()
        // Gson tidak mengenal non-null Kotlin: field yang hilang di JSON menjadi null. Buang entri rusak.
        @Suppress("SENSELESS_COMPARISON")
        return parsed.filter { it != null && it.storeName != null && it.url != null && it.url.isNotBlank() }
    }
}
