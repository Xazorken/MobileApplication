package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.local.SeedData
import com.tokobangunan.buildcraft.data.local.dao.ProductDao
import com.tokobangunan.buildcraft.data.local.entity.ProductEntity
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepositoryImpl(
    private val productDao: ProductDao
) : ProductRepository {

    override fun getAllProducts(): Flow<List<Product>> =
        productDao.getAllProducts().map { list -> list.map { it.toDomainModel() } }

    override fun getProductsByCategory(category: Category?): Flow<List<Product>> {
        return if (category == null) {
            getAllProducts()
        } else {
            productDao.getProductsByCategory(category.name).map { list -> list.map { it.toDomainModel() } }
        }
    }

    override fun getProductsByRoom(room: RoomType?): Flow<List<Product>> {
        return getAllProducts().map { list ->
            if (room == null || room == RoomType.SEMUA) {
                list
            } else {
                list.filter { it.suitableRooms.contains(room) || it.suitableRooms.contains(RoomType.SEMUA) }
            }
        }
    }

    override fun searchProducts(query: String): Flow<List<Product>> {
        val cleanQuery = query.trim()
        return if (cleanQuery.isEmpty()) {
            getAllProducts()
        } else {
            productDao.searchProducts(cleanQuery).map { list -> list.map { it.toDomainModel() } }
        }
    }

    override suspend fun getProductById(id: String): Product? =
        productDao.getProductById(id)?.toDomainModel()

    override suspend fun getProductByBarcode(barcode: String): Product? =
        productDao.getProductByBarcode(barcode.trim())?.toDomainModel()

    /**
     * Katalog produk berasal dari SeedData (data resmi yang diisi manual), jadi disinkronkan tiap
     * start: produk sintetis lama dihapus dan produk seed ditulis ulang (REPLACE) agar koreksi data
     * — mis. harga yang baru diverifikasi — ikut sampai ke instalasi lama. Keranjang & pesanan
     * menyimpan salinan nama/harga sendiri sehingga tidak terpengaruh.
     */
    override suspend fun seedInitialDataIfNeeded() {
        productDao.deleteProducts(SeedData.retiredProductIds.toList())
        val entities = SeedData.initialProducts.map { ProductEntity.fromDomainModel(it) }
        productDao.insertProducts(entities)
    }
}
