package com.tokobangunan.buildcraft.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.tokobangunan.buildcraft.data.local.entity.CartItemEntity
import com.tokobangunan.buildcraft.data.local.entity.OrderEntity
import com.tokobangunan.buildcraft.data.repository.CartRepository
import com.tokobangunan.buildcraft.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class CheckoutUiState(
    val selectedBranch: String = "Graha Bangunan Sentosa - Cabang Soekarno Hatta",
    val customerName: String = "",
    val customerPhone: String = "",
    val pickupDate: String = "Besok, Pukul 10:00 WIB",
    val notes: String = "Mohon siapkan forklift / kuli angkut untuk muat ke pick-up",
    val isLoading: Boolean = false,
    val completedOrder: OrderEntity? = null
)

class CheckoutViewModel(
    private val orderRepository: OrderRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    val storeBranches = listOf(
        "Graha Bangunan Sentosa - Cabang Soekarno Hatta (Pusat)",
        "Graha Bangunan Sentosa - Cabang Ahmad Yani Superstore",
        "Graha Bangunan Sentosa - Cabang Sawojajar Express"
    )

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    val orders: StateFlow<List<OrderEntity>> = orderRepository.getAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectBranch(branch: String) {
        _uiState.update { it.copy(selectedBranch = branch) }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(customerName = name) }
    }

    fun onPhoneChanged(phone: String) {
        _uiState.update { it.copy(customerPhone = phone) }
    }

    fun onPickupDateChanged(date: String) {
        _uiState.update { it.copy(pickupDate = date) }
    }

    fun onNotesChanged(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    fun submitPickupOrder(
        items: List<CartItemEntity>,
        totalAmount: Double,
        onSuccess: (orderId: String) -> Unit
    ) {
        if (items.isEmpty()) return

        val state = _uiState.value
        val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val randomSuffix = Random.nextInt(1000, 9999)
        val orderId = "TB-$dateStr-$randomSuffix"

        val summaryJson = Gson().toJson(items)

        val order = OrderEntity(
            orderId = orderId,
            storeBranchName = state.selectedBranch,
            pickupDate = state.pickupDate,
            customerName = state.customerName.ifBlank { "Pelanggan Toko" },
            customerPhone = state.customerPhone.ifBlank { "08123456789" },
            totalItems = items.sumOf { it.quantity },
            totalAmount = totalAmount,
            orderStatus = "SIAP_DIAMBIL",
            qrCodePayload = "BUILD_CRAFT_PICKUP|$orderId|$totalAmount|${state.selectedBranch}",
            orderSummaryJson = summaryJson,
            notes = state.notes
        )

        viewModelScope.launch {
            orderRepository.createOrder(order)
            cartRepository.clearCart()
            _uiState.update { it.copy(completedOrder = order) }
            onSuccess(orderId)
        }
    }

    suspend fun getOrderById(orderId: String): OrderEntity? = orderRepository.getOrderById(orderId)
}
