package com.tokobangunan.buildcraft.presentation.estimator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokobangunan.buildcraft.data.local.SeedData
import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.data.repository.CartRepository
import com.tokobangunan.buildcraft.data.repository.ProductRepository
import com.tokobangunan.buildcraft.data.repository.ProjectRepository
import com.tokobangunan.buildcraft.domain.calculator.MaterialEstimatorEngine
import com.tokobangunan.buildcraft.domain.model.EstimationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstimatorInputState(
    val lengthMText: String = "4.0",
    val widthMText: String = "3.0",
    val heightMText: String = "3.0",
    val doorWindowAreaM2Text: String = "0.0",
    val wastePercentage: Double = 10.0,
    val coats: Int = 2,
    val selectedProduct: Product = SeedData.initialProducts.first(),
    val estimationResult: EstimationResult? = null,
    val saveProjectSuccess: Boolean = false,
    val addToCartSuccess: Boolean = false,
    /** Luas terukur dari bidang ARCore (m²); null = pakai panjang × lebar × tinggi yang diisi. */
    val arAreaM2: Double? = null,
    /** Keterangan asal luas AR, mis. "2 dinding dicat di AR". */
    val arAreaLabel: String? = null
)

class EstimatorViewModel(
    private val productRepository: ProductRepository,
    private val projectRepository: ProjectRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EstimatorInputState())
    val state: StateFlow<EstimatorInputState> = _state.asStateFlow()

    val availableProducts: StateFlow<List<Product>> = productRepository.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.initialProducts)

    init {
        recalculate()
    }

    fun selectProduct(product: Product) {
        _state.update { it.copy(selectedProduct = product) }
        recalculate()
    }

    fun setDimensions(length: Double, width: Double, height: Double = 3.0) {
        _state.update {
            it.copy(
                lengthMText = String.format("%.2f", length).replace(",", "."),
                widthMText = String.format("%.2f", width).replace(",", "."),
                heightMText = String.format("%.2f", height).replace(",", "."),
                arAreaM2 = null,
                arAreaLabel = null
            )
        }
        recalculate()
    }

    /**
     * Luas dari AR (dinding yang dicat / lantai yang dipasangi keramik) dikirim ke Estimator.
     * Kalkulasi memakai luas ini sampai pengguna mengubah ukuran manual atau menekan "Pakai ukuran manual".
     */
    fun setArArea(product: Product, areaM2: Double, label: String, wastePercentage: Double? = null) {
        _state.update {
            it.copy(
                selectedProduct = product,
                arAreaM2 = areaM2,
                arAreaLabel = label,
                wastePercentage = wastePercentage ?: it.wastePercentage
            )
        }
        recalculate()
    }

    fun clearArArea() {
        _state.update { it.copy(arAreaM2 = null, arAreaLabel = null) }
        recalculate()
    }

    fun onLengthChanged(text: String) {
        _state.update { it.copy(lengthMText = text, arAreaM2 = null, arAreaLabel = null) }
        recalculate()
    }

    fun onWidthChanged(text: String) {
        _state.update { it.copy(widthMText = text, arAreaM2 = null, arAreaLabel = null) }
        recalculate()
    }

    fun onHeightChanged(text: String) {
        _state.update { it.copy(heightMText = text, arAreaM2 = null, arAreaLabel = null) }
        recalculate()
    }

    fun onDoorWindowChanged(text: String) {
        _state.update { it.copy(doorWindowAreaM2Text = text, arAreaM2 = null, arAreaLabel = null) }
        recalculate()
    }

    fun onWastePercentageChanged(percentage: Double) {
        _state.update { it.copy(wastePercentage = percentage) }
        recalculate()
    }

    fun onCoatsChanged(coats: Int) {
        _state.update { it.copy(coats = coats) }
        recalculate()
    }

    private fun recalculate() {
        val s = _state.value
        val length = s.lengthMText.toDoubleOrNull() ?: 4.0
        val width = s.widthMText.toDoubleOrNull() ?: 3.0
        val height = s.heightMText.toDoubleOrNull() ?: 3.0
        val doorWindow = s.doorWindowAreaM2Text.toDoubleOrNull() ?: 0.0

        val product = s.selectedProduct
        val isPaint = product.category == Category.CAT_INTERIOR || product.category == Category.CAT_EKSTERIOR
        val arArea = s.arAreaM2
        val result = if (arArea != null) {
            if (isPaint) {
                MaterialEstimatorEngine.calculatePaintForArea(product, arArea, s.coats, areaSource = s.arAreaLabel)
            } else {
                MaterialEstimatorEngine.calculateTileForArea(product, arArea, s.wastePercentage, areaSource = s.arAreaLabel)
            }
        } else if (isPaint) {
            MaterialEstimatorEngine.calculatePaint(
                product = product,
                lengthM = length,
                widthM = width,
                heightM = height,
                coats = s.coats,
                doorWindowAreaM2 = doorWindow
            )
        } else {
            MaterialEstimatorEngine.calculateTile(
                product = product,
                lengthM = length,
                widthM = width,
                heightM = height,
                wastePercentage = s.wastePercentage,
                doorWindowAreaM2 = doorWindow
            )
        }

        _state.update { it.copy(estimationResult = result, saveProjectSuccess = false, addToCartSuccess = false) }
    }

    fun saveAsProject(projectName: String, roomName: String) {
        val res = _state.value.estimationResult ?: return
        viewModelScope.launch {
            val entity = ProjectEntity(
                projectName = projectName.ifBlank { "Proyek Renovasi Baru" },
                roomName = roomName.ifBlank { "Ruangan Utama" },
                roomType = "Utama",
                lengthM = res.roomLengthM,
                widthM = res.roomWidthM,
                heightM = res.roomHeightM,
                productId = res.product.id,
                productName = res.product.name,
                productCategory = res.product.category.displayName,
                surfaceType = res.product.surfaceType.displayName,
                colorHex = res.product.colorHex,
                grossAreaM2 = res.grossAreaM2,
                unitsRequired = res.unitsRequired,
                unitPrice = res.unitPrice,
                estimatedTotalCost = res.estimatedTotalCost,
                notes = res.breakdownNote
            )
            projectRepository.saveProject(entity)
            _state.update { it.copy(saveProjectSuccess = true) }
        }
    }

    fun addEstimationToCart() {
        val res = _state.value.estimationResult ?: return
        // Jumlah kemasan atau harga belum terverifikasi → tidak masuk keranjang (total akan salah).
        if (!res.unitsKnown || !res.priceVerified || res.unitsRequired <= 0) return
        viewModelScope.launch {
            cartRepository.addToCart(
                product = res.product,
                quantity = res.unitsRequired,
                notes = "Hasil Estimator: Luas %.1f m² (Dimensi %.1fx%.1fm)".format(res.grossAreaM2, res.roomLengthM, res.roomWidthM)
            )
            _state.update { it.copy(addToCartSuccess = true) }
        }
    }
}
