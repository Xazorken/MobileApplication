package com.tokobangunan.buildcraft.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class CatalogViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory

    private val _selectedRoom = MutableStateFlow<RoomType>(RoomType.SEMUA)
    val selectedRoom: StateFlow<RoomType> = _selectedRoom

    val products: StateFlow<List<Product>> = combine(
        productRepository.getAllProducts(),
        _searchQuery,
        _selectedCategory,
        _selectedRoom
    ) { allProducts, query, category, room ->
        allProducts.filter { product ->
            val matchQuery = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.brand.contains(query, ignoreCase = true) ||
                    product.barcode.contains(query, ignoreCase = true)

            val matchCategory = category == null || product.category == category

            val matchRoom = room == RoomType.SEMUA ||
                    product.suitableRooms.contains(room) ||
                    product.suitableRooms.contains(RoomType.SEMUA)

            matchQuery && matchCategory && matchRoom
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: Category?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun onRoomSelected(room: RoomType) {
        _selectedRoom.value = room
    }
}
