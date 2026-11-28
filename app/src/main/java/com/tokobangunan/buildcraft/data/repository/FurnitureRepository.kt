package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.RoomType
import kotlinx.coroutines.flow.Flow

interface FurnitureRepository {
    fun getAllFurniture(): Flow<List<FurnitureItem>>
    fun getFurnitureByRoom(room: RoomType): Flow<List<FurnitureItem>>
    fun searchFurniture(query: String): Flow<List<FurnitureItem>>
    suspend fun getFurnitureById(id: String): FurnitureItem?
    suspend fun seedInitialDataIfNeeded()
}
