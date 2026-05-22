package com.elitesoft.consumer.presentation.consumer

import android.app.Application
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elitesoft.consumer.data.model.BrandDetail
import com.elitesoft.consumer.data.model.MaterialDetail
import com.elitesoft.consumer.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.times

data class StockUiState(
    val brands: List<BrandDetail> = emptyList(),
    val materials: List<MaterialDetail> = emptyList(),
    val filteredMaterials: List<MaterialDetail> = emptyList(),
    val selectedBrand: BrandDetail? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class StockViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.apiService

    private val _uiState = MutableStateFlow(StockUiState())
    val uiState: StateFlow<StockUiState> = _uiState.asStateFlow()

    // State management tracking tracking the live active items selected by the salesman
    val cartItems = mutableStateMapOf<Int, LiveCartItem>()

    fun loadInitialData(routeId: Any) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val brandRes = apiService.getBrandDetails()
                val materialRes = apiService.getMaterialDetails(routeId.toString())

                if (brandRes.isSuccessful && materialRes.isSuccessful) {
                    val brandsList = brandRes.body()?.result ?: emptyList()
                    val materialsList = materialRes.body()?.result ?: emptyList()
                    val initialBrand = brandsList.firstOrNull()

                    _uiState.update {
                        it.copy(
                            brands = brandsList,
                            materials = materialsList,
                            selectedBrand = initialBrand,
                            isLoading = false
                        )
                    }
                    filterProducts()
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to pull catalog details from backend server.") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Network Error: ${e.localizedMessage}") }
            }
        }
    }

    fun selectBrand(brand: BrandDetail) {
        _uiState.update { it.copy(selectedBrand = brand) }
        filterProducts()
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        filterProducts()
    }

    private fun filterProducts() {
        val current = _uiState.value
        val brandIdStr = current.selectedBrand?.brandId?.toString()

        val filtered = current.materials.filter { material ->
            val matchesBrand = brandIdStr == null || material.brandId == brandIdStr
            val matchesSearch = material.materialName.contains(current.searchQuery, ignoreCase = true) ||
                    material.materialCode.contains(current.searchQuery, ignoreCase = true)
            matchesBrand && matchesSearch
        }
        _uiState.update { it.copy(filteredMaterials = filtered) }
    }

    fun updateCart(materialId: Int, cartItem: LiveCartItem) {
        // FIX: Sum up quantities inside the list, replacing the broken .quantity reference
        val totalItemsQty = cartItem.uomSelections.sumOf { it.quantity }

        if (totalItemsQty > 0) {
            cartItems[materialId] = cartItem
        } else {
            cartItems.remove(materialId)
        }
    }

    fun getTotalGrossPrice(): Double {
        return cartItems.values.sumOf { cartItem ->
            cartItem.uomSelections.sumOf { entry -> entry.unitPrice * entry.quantity }
        }
    }
}

data class LiveCartItem(
    val material: MaterialDetail,
    val uomSelections: List<SelectedUomEntry>
)

data class SelectedUomEntry(
    val uomId: Int,
    val uomName: String,
    val quantity: Int,
    val unitPrice: Double,
    val packingSize: Int
)

