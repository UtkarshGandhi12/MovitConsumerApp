package com.elitesoft.consumer.presentation.transaction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elitesoft.consumer.core.utils.PreferenceManager
import com.elitesoft.consumer.data.model.RouteOrderData
import com.elitesoft.consumer.data.model.RouteOrderRequest
import com.elitesoft.consumer.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderListUiState(
    val isFilterVisible: Boolean = true, // Visible by default when opening the screen
    val fromDate: String = "2026-05-01",
    val toDate: String = "2026-05-31",
    val ordersList: List<RouteOrderData> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class OrderListViewModel(application: Application) : AndroidViewModel(application) {

    private val preferenceManager = PreferenceManager(application)
    private val apiService = RetrofitClient.apiService

    private val _uiState = MutableStateFlow(OrderListUiState())
    val uiState: StateFlow<OrderListUiState> = _uiState.asStateFlow()

    // Backup to retain parameters context across navigation parameters safely
    private var currentCustomerId: String = "0"

    fun initScreen(customerId: String) {
        currentCustomerId = customerId
        fetchOrders()
    }

    fun toggleFilterVisibility() {
        _uiState.update { it.copy(isFilterVisible = !it.isFilterVisible) }
    }

    fun updateFromDate(date: String) {
        _uiState.update { it.copy(fromDate = date, errorMessage = null) }
    }

    fun updateToDate(date: String) {
        _uiState.update { it.copy(toDate = date, errorMessage = null) }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                fromDate = "",
                toDate = "",
                errorMessage = null
            )
        }
    }

    fun fetchOrders() {
        val state = _uiState.value

        // Resolve dynamic customer account matrix IDs directly from storage
        val preferredIdString = preferenceManager.getCustomerId()
        val parsedCustomerId = preferredIdString.toIntOrNull()
            ?: currentCustomerId.toIntOrNull()
            ?: 0

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val requestPayload = RouteOrderRequest(
                    fromDate = state.fromDate,
                    toDate = state.toDate,
                    customerId = parsedCustomerId
                )
                val response = apiService.getCustomerRouteOrders(requestPayload)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.apiStatus == 1) {
                        _uiState.update { it.copy(ordersList = body.data, isLoading = false) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = body.message) }
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Server Error: ${response.code()}") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Network Error: ${e.localizedMessage}") }
            }
        }
    }
}