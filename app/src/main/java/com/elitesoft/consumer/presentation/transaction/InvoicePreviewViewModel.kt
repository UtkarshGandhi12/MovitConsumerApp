package com.elitesoft.consumer.presentation.transaction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elitesoft.consumer.core.utils.PreferenceManager
import com.elitesoft.consumer.data.model.OrderSaveItem
import com.elitesoft.consumer.data.model.OrderSaveRequest
import com.elitesoft.consumer.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class InvoicePreviewUiState(
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class InvoicePreviewViewModel(application: Application) : AndroidViewModel(application) {

    private val preferenceManager = PreferenceManager(application)
    private val apiService = RetrofitClient.apiService

    private val _uiState = MutableStateFlow(InvoicePreviewUiState())
    val uiState: StateFlow<InvoicePreviewUiState> = _uiState.asStateFlow()

    fun createCustomerOrder(
        rawSubTotal: Double,
        selectedItems: List<SelectedItemState>,
        onSuccess: (String) -> Unit
    ) {
        if (selectedItems.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "No items selected to post.") }
            return
        }

        // Fetch saved user/customer preferences safely from persistent storage
        val customerResponse = preferenceManager.getCustomerResponse()?.data
        val customerId = customerResponse?.id ?: 5
        val warehouseId = customerResponse?.warehouse_id ?: 1
        val routeId = customerResponse?.route_id ?: 3
        val tradingCenterId = customerResponse?.trading_center_id ?: 1
        val currencyId = customerResponse?.currency_id ?: 1

        // Complete inverse math matrices matching target 18% VAT validation configurations
        val basisAmount = rawSubTotal / 1.18
        val vatAmount = rawSubTotal - basisAmount
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // Transform incoming flat screen items bundle matrix into required API item collection rows
        val payloadItems = selectedItems.map { item ->
            OrderSaveItem(
                materialId = item.materialId,
                uomId = 1, // Default fallback or map dynamically if needed
                quantity = item.quantity,
                unitPrice = item.unitPrice,
                discount = 0.0,
                discountId = 1
            )
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                val payload = OrderSaveRequest(
                    tripId = 2,
                    warehouseId = warehouseId,
                    orderDate = todayStr,
                    customerId = customerId,
                    routeId = routeId,
                    tradingCenterId = tradingCenterId,
                    remark = "Mobile Consumer Application Order",
                    currencyId = currencyId,
                    totalGross = rawSubTotal,
                    totalVat = vatAmount,
                    netTotalAmount = basisAmount,
                    totalDiscount = 0.0,
                    totalInvoiceValue = rawSubTotal,
                    footerTotal = rawSubTotal,
                    isDeliver = 1,
                    routeDeliveryDate = todayStr,
                    latitude = customerResponse?.latitude ?: "0.0",
                    longitude = customerResponse?.longitude ?: "0.0",
                    items = payloadItems
                )

                val response = apiService.saveCustomerRouteOrder(payload)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.apiStatus == 1) {
                        _uiState.update { it.copy(isSubmitting = false) }
                        onSuccess(body.orderNumber ?: "Success")
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = body.message) }
                    }
                } else {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = "Server Response Error: ${response.code()}") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = "Network Failure: ${e.localizedMessage}") }
            }
        }
    }
}