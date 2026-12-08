package com.tokobangunan.buildcraft.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tokobangunan.buildcraft.data.model.FurnitureCategory
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.PurchaseLink
import com.tokobangunan.buildcraft.data.model.RoomType

/**
 * Entity Room untuk katalog perabotan produk nyata (sejak skema versi 3).
 * Tabel ini hanya berisi data katalog dari SeedData, sehingga MIGRATION_2_3 membuatnya ulang.
 */
@Entity(tableName = "furniture_items")
data class FurnitureEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val brand: String,
    val category: String,
    val roomCategory: String,
    val price: Double?,
    val priceCheckedAt: Long?,
    val widthCm: Int,
    val depthCm: Int,
    val heightCm: Int,
    val measurementsRaw: String,
    val color: String,
    val colorHex: String,
    val material: String,
    val description: String,
    val productUrl: String?,
    val purchaseLinks: List<PurchaseLink>,
    val modelAsset: String?,
    val thumbnailAsset: String?,
    val assetSource: String?,
    val assetLicense: String?,
    val attributionText: String?
) {
    fun toDomainModel(matchScore: Int = 0, matchReason: String = ""): FurnitureItem = FurnitureItem(
        id = id,
        sku = sku,
        name = name,
        brand = brand,
        category = FurnitureCategory.fromString(category),
        roomCategory = RoomType.fromString(roomCategory),
        price = price,
        priceCheckedAt = priceCheckedAt,
        widthCm = widthCm,
        depthCm = depthCm,
        heightCm = heightCm,
        measurementsRaw = measurementsRaw,
        color = color,
        colorHex = colorHex,
        material = material,
        description = description,
        productUrl = productUrl,
        purchaseLinks = purchaseLinks,
        modelAsset = modelAsset,
        thumbnailAsset = thumbnailAsset,
        assetSource = assetSource,
        assetLicense = assetLicense,
        attributionText = attributionText,
        matchScore = matchScore,
        matchReason = matchReason
    )

    companion object {
        fun fromDomainModel(item: FurnitureItem): FurnitureEntity = FurnitureEntity(
            id = item.id,
            sku = item.sku,
            name = item.name,
            brand = item.brand,
            category = item.category.name,
            roomCategory = item.roomCategory.name,
            price = item.price,
            priceCheckedAt = item.priceCheckedAt,
            widthCm = item.widthCm,
            depthCm = item.depthCm,
            heightCm = item.heightCm,
            measurementsRaw = item.measurementsRaw,
            color = item.color,
            colorHex = item.colorHex,
            material = item.material,
            description = item.description,
            productUrl = item.productUrl,
            purchaseLinks = item.purchaseLinks,
            modelAsset = item.modelAsset,
            thumbnailAsset = item.thumbnailAsset,
            assetSource = item.assetSource,
            assetLicense = item.assetLicense,
            attributionText = item.attributionText
        )
    }
}
