package com.tokobangunan.buildcraft.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.PurchaseLink
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val brand: String,
    val category: String,
    val surfaceType: String,
    val price: Double,
    val unitLabel: String,
    val coveragePerUnit: Double,
    val tileDimensionWidthCm: Int?,
    val tileDimensionLengthCm: Int?,
    val piecesPerBox: Int?,
    val colorHex: String,
    val texturePattern: String,
    val stock: Int,
    val barcode: String,
    val description: String,
    val finishType: String,
    val suitableRoomsRaw: String,           // Comma-separated RoomType names
    // Ditambahkan di skema versi 3 (MIGRATION_2_3)
    val textureAsset: String? = null,
    val sku: String? = null,
    val productUrl: String? = null,
    val assetSource: String? = null,
    val assetLicense: String? = null,
    @ColumnInfo(defaultValue = "[]") val purchaseLinks: List<PurchaseLink> = emptyList(),
    // Ditambahkan di skema versi 4 (MIGRATION_3_4)
    val priceCheckedAt: Long? = null,
    val spreadRateM2PerL: Double? = null,
    val packSizeL: Double? = null,
    val colorCode: String? = null
) {
    fun toDomainModel(): Product = Product(
        id = id,
        name = name,
        brand = brand,
        category = Category.fromString(category),
        surfaceType = SurfaceType.valueOf(surfaceType),
        price = price,
        unitLabel = unitLabel,
        coveragePerUnit = coveragePerUnit,
        tileDimensionWidthCm = tileDimensionWidthCm,
        tileDimensionLengthCm = tileDimensionLengthCm,
        piecesPerBox = piecesPerBox,
        colorHex = colorHex,
        texturePattern = texturePattern,
        stock = stock,
        barcode = barcode,
        description = description,
        finishType = finishType,
        suitableRooms = suitableRoomsRaw.split(",").mapNotNull { raw ->
            try { RoomType.valueOf(raw.trim()) } catch (_: Exception) { null }
        },
        textureAsset = textureAsset,
        sku = sku,
        productUrl = productUrl,
        assetSource = assetSource,
        assetLicense = assetLicense,
        purchaseLinks = purchaseLinks,
        priceCheckedAt = priceCheckedAt,
        spreadRateM2PerL = spreadRateM2PerL,
        packSizeL = packSizeL,
        colorCode = colorCode
    )

    companion object {
        fun fromDomainModel(p: Product): ProductEntity = ProductEntity(
            id = p.id,
            name = p.name,
            brand = p.brand,
            category = p.category.name,
            surfaceType = p.surfaceType.name,
            price = p.price,
            unitLabel = p.unitLabel,
            coveragePerUnit = p.coveragePerUnit,
            tileDimensionWidthCm = p.tileDimensionWidthCm,
            tileDimensionLengthCm = p.tileDimensionLengthCm,
            piecesPerBox = p.piecesPerBox,
            colorHex = p.colorHex,
            texturePattern = p.texturePattern,
            stock = p.stock,
            barcode = p.barcode,
            description = p.description,
            finishType = p.finishType,
            suitableRoomsRaw = p.suitableRooms.joinToString(",") { it.name },
            textureAsset = p.textureAsset,
            sku = p.sku,
            productUrl = p.productUrl,
            assetSource = p.assetSource,
            assetLicense = p.assetLicense,
            purchaseLinks = p.purchaseLinks,
            priceCheckedAt = p.priceCheckedAt,
            spreadRateM2PerL = p.spreadRateM2PerL,
            packSizeL = p.packSizeL,
            colorCode = p.colorCode
        )
    }
}
