package com.tokobangunan.buildcraft.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migrasi skema Room. SQL di sini diuji terhadap skema hasil ekspor Room
 * (app/schemas/…/3.json dan 4.json) oleh `MigrationSchemaTest`, sehingga validasi Room saat membuka
 * database tidak gagal karena kolom/tipe yang berbeda.
 */
object Migrations {

    /** Kolom baru `products` di versi 3 (Fase 2: aset & tautan produk nyata). */
    internal val PRODUCT_COLUMNS_ADDED_V3: List<String> = listOf(
        "`textureAsset` TEXT",
        "`sku` TEXT",
        "`productUrl` TEXT",
        "`assetSource` TEXT",
        "`assetLicense` TEXT",
        "`purchaseLinks` TEXT NOT NULL DEFAULT '[]'"
    )

    /** Tabel katalog perabotan versi 3 (sama persis dengan createSql Room untuk FurnitureEntity). */
    internal const val CREATE_FURNITURE_V3: String =
        "CREATE TABLE IF NOT EXISTS `furniture_items` (`id` TEXT NOT NULL, `sku` TEXT NOT NULL, " +
            "`name` TEXT NOT NULL, `brand` TEXT NOT NULL, `category` TEXT NOT NULL, " +
            "`roomCategory` TEXT NOT NULL, `price` REAL, `priceCheckedAt` INTEGER, " +
            "`widthCm` INTEGER NOT NULL, `depthCm` INTEGER NOT NULL, `heightCm` INTEGER NOT NULL, " +
            "`measurementsRaw` TEXT NOT NULL, `color` TEXT NOT NULL, `colorHex` TEXT NOT NULL, " +
            "`material` TEXT NOT NULL, `description` TEXT NOT NULL, `productUrl` TEXT, " +
            "`purchaseLinks` TEXT NOT NULL, `modelAsset` TEXT, `thumbnailAsset` TEXT, " +
            "`assetSource` TEXT, `assetLicense` TEXT, `attributionText` TEXT, PRIMARY KEY(`id`))"

    /**
     * 2 → 3: tambah kolom aset/tautan ke `products` (baris lama dipertahankan karena dirujuk
     * keranjang & pesanan), lalu buat ulang `furniture_items`. Tabel perabotan hanya berisi
     * katalog seed lama (sampel Kaggle dengan harga belum terverifikasi) yang diganti produk
     * nyata; tabel kosong diisi ulang oleh `FurnitureRepository.seedInitialDataIfNeeded()`.
     */
    val MIGRATION_2_3: Migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            PRODUCT_COLUMNS_ADDED_V3.forEach { column ->
                db.execSQL("ALTER TABLE `products` ADD COLUMN $column")
            }
            db.execSQL("DROP TABLE IF EXISTS `furniture_items`")
            db.execSQL(CREATE_FURNITURE_V3)
        }
    }

    /** Kolom baru `products` di versi 4 (Fase 4–5: harga terverifikasi & data resmi cat). */
    internal val PRODUCT_COLUMNS_ADDED_V4: List<String> = listOf(
        "`priceCheckedAt` INTEGER",
        "`spreadRateM2PerL` REAL",
        "`packSizeL` REAL",
        "`colorCode` TEXT"
    )

    /**
     * 3 → 4: kolom tambahan saja (semua nullable), baris lama dipertahankan. Produk cat & keramik
     * sintetis lama dihapus/diganti saat start oleh `ProductRepository.seedInitialDataIfNeeded()`
     * (lihat `SeedData.retiredProductIds`), bukan di sini, agar SQL migrasi tetap sederhana.
     */
    val MIGRATION_3_4: Migration = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            PRODUCT_COLUMNS_ADDED_V4.forEach { column ->
                db.execSQL("ALTER TABLE `products` ADD COLUMN $column")
            }
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_2_3, MIGRATION_3_4)
}
