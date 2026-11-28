package com.tokobangunan.buildcraft.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.RoomType

/**
 * Entity Room Database untuk penyimpanan katalog perabotan dataset IKEA.
 */
@Entity(tableName = "furniture_items")
data class FurnitureEntity(
    @PrimaryKey val id: String,
    val articleNumber: String,
    val name: String,
    val type: String,
    val roomCategory: String,
    val price: Double,
    val widthCm: Int,
    val depthCm: Int,
    val heightCm: Int,
    val measurementsRaw: String,
    val color: String,
    val colorHex: String,
    val material: String,
    val rating: Double,
    val reviewCount: Int,
    val description: String
) {
    fun toDomainModel(matchScore: Int = 0, matchReason: String = ""): FurnitureItem = FurnitureItem(
        id = id,
        articleNumber = articleNumber,
        name = name,
        type = type,
        roomCategory = RoomType.fromString(roomCategory),
        price = price,
        widthCm = widthCm,
        depthCm = depthCm,
        heightCm = heightCm,
        measurementsRaw = measurementsRaw,
        color = color,
        colorHex = colorHex,
        material = material,
        rating = rating,
        reviewCount = reviewCount,
        description = description,
        matchScore = matchScore,
        matchReason = matchReason
    )

    companion object {
        fun fromDomainModel(item: FurnitureItem): FurnitureEntity = FurnitureEntity(
            id = item.id,
            articleNumber = item.articleNumber,
            name = item.name,
            type = item.type,
            roomCategory = item.roomCategory.name,
            price = item.price,
            widthCm = item.widthCm,
            depthCm = item.depthCm,
            heightCm = item.heightCm,
            measurementsRaw = item.measurementsRaw,
            color = item.color,
            colorHex = item.colorHex,
            material = item.material,
            rating = item.rating,
            reviewCount = item.reviewCount,
            description = item.description
        )
    }
}
