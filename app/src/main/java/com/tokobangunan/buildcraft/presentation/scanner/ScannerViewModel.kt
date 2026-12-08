package com.tokobangunan.buildcraft.presentation.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.repository.CartRepository
import com.tokobangunan.buildcraft.data.repository.ProductRepository
import com.tokobangunan.buildcraft.domain.model.ScanResult
import com.tokobangunan.buildcraft.domain.model.ScanType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScannerUiState(
    val scanType: ScanType = ScanType.BARCODE_QR,
    val lastScannedCode: String = "",
    val matchedProduct: Product? = null,
    val isSearching: Boolean = false,
    val errorMessage: String? = null
)

class ScannerViewModel(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun setScanType(type: ScanType) {
        _uiState.update { it.copy(scanType = type, errorMessage = null) }
    }

    fun onBarcodeDetected(barcode: String) {
        if (_uiState.value.lastScannedCode == barcode && _uiState.value.matchedProduct != null) return

        _uiState.update { it.copy(lastScannedCode = barcode, isSearching = true, errorMessage = null) }
        viewModelScope.launch {
            val product = productRepository.getProductByBarcode(barcode)
            if (product != null) {
                _uiState.update { it.copy(matchedProduct = product, isSearching = false) }
            } else {
                _uiState.update {
                    it.copy(
                        matchedProduct = null,
                        isSearching = false,
                        errorMessage = "Barcode '$barcode' tidak terdaftar dalam katalog toko."
                    )
                }
            }
        }
    }

    fun onTextRecognized(text: String) {
        _uiState.update { it.copy(lastScannedCode = text, isSearching = true, errorMessage = null) }
        viewModelScope.launch {
            // Cari produk berdasarkan teks pada kemasan (misal "Dulux", "Roman", "Navy", "60x60")
            val words = text.split(" ", "\n", "-").filter { it.length >= 3 }
            var found: Product? = null

            for (word in words) {
                val matches = productRepository.searchProducts(word).first()
                if (matches.isNotEmpty()) {
                    found = matches.first()
                    break
                }
            }

            if (found != null) {
                _uiState.update { it.copy(matchedProduct = found, isSearching = false) }
            } else {
                _uiState.update {
                    it.copy(
                        matchedProduct = null,
                        isSearching = false,
                        errorMessage = "Teks label: \"${text.take(30)}...\" tidak cocok dengan katalog."
                    )
                }
            }
        }
    }

    fun addMatchedProductToCart(quantity: Int = 1) {
        val product = _uiState.value.matchedProduct ?: return
        // Harga belum diverifikasi → tidak masuk keranjang (total keranjang akan salah).
        if (!product.hasVerifiedPrice) return
        viewModelScope.launch {
            cartRepository.addToCart(product, quantity, "Scan ML Kit")
        }
    }

    fun dismissResult() {
        _uiState.update { it.copy(lastScannedCode = "", matchedProduct = null, errorMessage = null) }
    }
}
