package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.local.SeedData
import com.tokobangunan.buildcraft.data.local.dao.FurnitureDao
import com.tokobangunan.buildcraft.data.local.entity.FurnitureEntity
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.RoomType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FurnitureRepositoryImpl(
    private val furnitureDao: FurnitureDao
) : FurnitureRepository {

    override fun getAllFurniture(): Flow<List<FurnitureItem>> =
        furnitureDao.getAllFurniture().map { list -> list.map { it.toDomainModel() } }

    override fun getFurnitureByRoom(room: RoomType): Flow<List<FurnitureItem>> {
        return if (room == RoomType.SEMUA) {
            getAllFurniture()
        } else {
            furnitureDao.getFurnitureByRoom(room.name).map { list -> list.map { it.toDomainModel() } }
        }
    }

    override fun searchFurniture(query: String): Flow<List<FurnitureItem>> {
        val q = query.trim()
        return if (q.isEmpty()) {
            getAllFurniture()
        } else {
            furnitureDao.searchFurniture(q).map { list -> list.map { it.toDomainModel() } }
        }
    }

    override suspend fun getFurnitureById(id: String): FurnitureItem? =
        furnitureDao.getFurnitureById(id)?.toDomainModel()

    override suspend fun seedInitialDataIfNeeded() {
        val count = furnitureDao.getCount()
        if (count == 0) {
            val entities = SeedData.initialFurniture.map { FurnitureEntity.fromDomainModel(it) }
            furnitureDao.insertFurnitureList(entities)
        }
    }
}
