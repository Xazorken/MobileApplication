package com.tokobangunan.buildcraft.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity penyimpanan daftar proyek & ruangan simulasi.
 */
@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectName: String,                // misal: "Renovasi Rumah Pak Budi"
    val roomName: String,                   // misal: "Ruang Tamu & Kamar Mandi Utama"
    val roomType: String,
    val lengthM: Double,
    val widthM: Double,
    val heightM: Double,
    val productId: String,
    val productName: String,
    val productCategory: String,
    val surfaceType: String,
    val colorHex: String,
    val grossAreaM2: Double,
    val unitsRequired: Int,
    val unitPrice: Double,
    val estimatedTotalCost: Double,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
