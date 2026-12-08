package com.tokobangunan.buildcraft.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tokobangunan.buildcraft.data.local.entity.FurnitureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FurnitureDao {
    @Query("SELECT * FROM furniture_items ORDER BY category ASC, brand ASC, name ASC")
    fun getAllFurniture(): Flow<List<FurnitureEntity>>

    @Query("SELECT * FROM furniture_items WHERE roomCategory = :category ORDER BY category ASC, name ASC")
    fun getFurnitureByRoom(category: String): Flow<List<FurnitureEntity>>

    @Query("SELECT * FROM furniture_items WHERE id = :id LIMIT 1")
    suspend fun getFurnitureById(id: String): FurnitureEntity?

    @Query("""
        SELECT * FROM furniture_items 
        WHERE name LIKE '%' || :query || '%'
           OR brand LIKE '%' || :query || '%'
           OR color LIKE '%' || :query || '%'
           OR sku LIKE '%' || :query || '%'
        ORDER BY name ASC
    """)
    fun searchFurniture(query: String): Flow<List<FurnitureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFurnitureList(items: List<FurnitureEntity>)

    @Query("SELECT COUNT(*) FROM furniture_items")
    suspend fun getCount(): Int
}
