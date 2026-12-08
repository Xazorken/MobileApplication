package com.tokobangunan.buildcraft.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tokobangunan.buildcraft.data.local.dao.CartDao
import com.tokobangunan.buildcraft.data.local.dao.FurnitureDao
import com.tokobangunan.buildcraft.data.local.dao.OrderDao
import com.tokobangunan.buildcraft.data.local.dao.ProductDao
import com.tokobangunan.buildcraft.data.local.dao.ProjectDao
import com.tokobangunan.buildcraft.data.local.entity.CartItemEntity
import com.tokobangunan.buildcraft.data.local.entity.FurnitureEntity
import com.tokobangunan.buildcraft.data.local.entity.OrderEntity
import com.tokobangunan.buildcraft.data.local.entity.ProductEntity
import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        ProjectEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        FurnitureEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun projectDao(): ProjectDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun furnitureDao(): FurnitureDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "buildcraft_toko_bangunan.db"
                ).addCallback(DatabaseSeedCallback(scope))
                 // 2 → 3 memakai migrasi nyata (data keranjang, proyek & pesanan tetap utuh).
                 .addMigrations(*Migrations.ALL)
                 // Versi 1 (pra-rilis) tidak punya migrasi: aman dibuat ulang dari seed.
                 .fallbackToDestructiveMigrationFrom(true, 1)
                 // APK lama di atas database baru (mis. saat uji debug) dibuat ulang, bukan crash.
                 .fallbackToDestructiveMigrationOnDowngrade(true)
                 .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseSeedCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch {
                    val productEntities = SeedData.initialProducts.map { ProductEntity.fromDomainModel(it) }
                    database.productDao().insertProducts(productEntities)

                    val furnitureEntities = SeedData.initialFurniture.map { FurnitureEntity.fromDomainModel(it) }
                    database.furnitureDao().insertFurnitureList(furnitureEntities)
                }
            }
        }
    }
}
