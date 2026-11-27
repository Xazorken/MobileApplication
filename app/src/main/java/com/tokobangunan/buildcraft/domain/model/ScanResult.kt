package com.tokobangunan.buildcraft.domain.model

import com.tokobangunan.buildcraft.data.model.Product

/**
 * Hasil pemindaian ML Kit Barcode atau OCR Text Recognition.
 */
data class ScanResult(
    val rawValue: String,
    val scanType: ScanType,
    val matchedProduct: Product? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class ScanType {
    BARCODE_QR,
    OCR_LABEL_TEXT
}
