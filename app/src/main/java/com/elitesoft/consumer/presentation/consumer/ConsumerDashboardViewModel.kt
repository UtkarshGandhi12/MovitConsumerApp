package com.elitesoft.consumer.presentation.consumer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elitesoft.consumer.core.utils.PreferenceManager
import com.elitesoft.consumer.data.model.DashboardRequest
import com.elitesoft.consumer.data.model.DashboardResponse
import com.elitesoft.consumer.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class DashboardUiState(
    val dashboardData: DashboardResponse? = null,
    val isLoading: Boolean = false,
    val isFilterVisible: Boolean = false, // Toggle visibility state for dropdown filter panel
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR), // Default to current year
    val errorMessage: String? = null
)

class ConsumerDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val preferenceManager = PreferenceManager(application)
    private val apiService = RetrofitClient.apiService

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun toggleFilterVisibility() {
        _uiState.update { it.copy(isFilterVisible = !it.isFilterVisible) }
    }

    fun updateYear(year: Int) {
        _uiState.update { it.copy(selectedYear = year) }
    }

    fun loadDashboard() {
        val savedCustomerId = preferenceManager.getCustomerId().toIntOrNull() ?: 6159
        val targetYear = _uiState.value.selectedYear

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = apiService.getCustomerDashboard(
                    DashboardRequest(customerId = savedCustomerId, year = targetYear)
                )

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.status) {
                        _uiState.update { it.copy(dashboardData = body, isLoading = false) }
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