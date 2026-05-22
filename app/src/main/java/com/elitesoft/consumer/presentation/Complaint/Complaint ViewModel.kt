package com.elitesoft.consumer.presentation.complaint

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elitesoft.consumer.core.utils.PreferenceManager
import com.elitesoft.consumer.data.model.ComplaintListRequest
import com.elitesoft.consumer.data.model.ComplaintSaveRequest
import com.elitesoft.consumer.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ComplaintViewModel(application: Application) : AndroidViewModel(application) {

    private val preferenceManager = PreferenceManager(application)
    private val apiService = RetrofitClient.apiService

    private val _uiState = MutableStateFlow(ComplaintUiState())
    val uiState: StateFlow<ComplaintUiState> = _uiState.asStateFlow()

    init {
        fetchComplaintsFromServer()
        fetchComplaintMasterFormOptions()
    }

    fun fetchComplaintsFromServer() {
        val savedCustomerId = preferenceManager.getCustomerId()

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val requestPayload = ComplaintListRequest(
                    fromDate = "",
                    toDate = "",
                    customerId = savedCustomerId
                )
                val response = apiService.getConsumerComplaints(requestPayload)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.apiStatus == 1) {
                        val uiItems = body.result.map { remote ->
                            ComplaintItem(
                                complaintId = remote.complaintNumber,
                                title = remote.aboutFeedback ?: remote.complaintType,
                                itemName = remote.materialName ?: "",
                                status = remote.status.replaceFirstChar { it.uppercase() },
                                description = remote.note ?: "",
                                complaintTypeName = remote.complaintType,
                                respondedName = remote.responsiblePerson,
                                respondedMsg = remote.resolution
                            )
                        }
                        _uiState.update { it.copy(complaints = uiItems, isLoading = false) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = body.message) }
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Server Response Error: ${response.code()}") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Network Error: ${e.localizedMessage}") }
            }
        }
    }

    private fun fetchComplaintMasterFormOptions() {
        val customerResponse = preferenceManager.getCustomerResponse()
        val routeId = customerResponse?.data?.route_id?.toString() ?: "5"

        viewModelScope.launch {
            try {
                // 1. Fetch Dynamic Complaint Types
                val typeResponse = apiService.getComplaintTypes()
                if (typeResponse.isSuccessful && typeResponse.body() != null) {
                    val body = typeResponse.body()!!
                    if (body.apiStatus == 1) {
                        val dynamicTypes = body.result.map {
                            it.complaintTypeName to it.complaintTypeId.toString()
                        }
                        _uiState.update { it.copy(complaintTypes = dynamicTypes) }
                    }
                }

                // 2. Fetch Dynamic Brands
                val brandResponse = apiService.getBrandDetails()
                if (brandResponse.isSuccessful && brandResponse.body() != null) {
                    val brandBody = brandResponse.body()!!
                    // Maps backend brand list objects to Pair(BrandName, BrandID)
                    // Assuming schema field names are brand_name and brand_id inside brandBody.data
                    val dynamicBrands = brandBody.result.map { brand ->
                        brand.brandName to brand.brandId.toString()
                    }
                    _uiState.update { it.copy(brands = dynamicBrands) }
                }

                // 3. Fetch Dynamic Catalog Products grouped by Route ID
                val materialResponse = apiService.getMaterialDetails(routeId)
                if (materialResponse.isSuccessful && materialResponse.body() != null) {
                    val materialBody = materialResponse.body()!!


                    val dynamicItemsMap = materialBody.result
                        .groupBy { it.brandId.toString() }
                        .mapValues { entry ->
                            entry.value.map { item ->
                                item.materialName to item.materialId.toString()
                            }
                        }

                    _uiState.update { it.copy(itemsByBrand = dynamicItemsMap) }
                }

            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Failed to load master lookup metrics: ${e.localizedMessage}") }
            }
        }
    }

    fun syncComplaintsFromServer() {
        fetchComplaintsFromServer()
    }

    fun submitComplaint(onSuccess: () -> Unit) {
        val state = _uiState.value
        val savedCustomerId = preferenceManager.getCustomerId()
        val customerResponse = preferenceManager.getCustomerResponse()

        val routeId = customerResponse?.data?.route_id?.toString() ?: "5"
        val warehouseId = customerResponse?.data?.warehouse_id?.toString() ?: "3"
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val savePayload = ComplaintSaveRequest(
                    complaintType = state.selectedComplaintType,
                    note = state.descriptionText,
                    routeId = routeId,
                    materialId = state.selectedItemId.ifEmpty { "5" },
                    brandId = state.selectedBrandId.ifEmpty { "5" },
                    customerId = savedCustomerId,
                    warehouseId = warehouseId,
                    dateTime = timestamp,
                    aboutFeedback = state.aboutText,
                    status = "pending",
                    images = state.capturedImageUri
                )

                val response = apiService.saveConsumerComplaint(savePayload)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.apiStatus == 1) {
                        _uiState.update {
                            it.copy(
                                currentStep = 0,
                                capturedImageUri = "",
                                selectedComplaintType = "",
                                selectedComplaintTypeId = "",
                                selectedBrand = "",
                                selectedBrandId = "",
                                selectedItem = "",
                                selectedItemId = "",
                                        aboutText = "",
                                descriptionText = ""
                            )
                        }
                        fetchComplaintsFromServer()
                        onSuccess()
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = body.message) }
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Post Error Code: ${response.code()}") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Post Network Failed: ${e.localizedMessage}") }
            }
        }
    }

    fun nextStep() {
        _uiState.update { state ->
            if (state.currentStep < 2) state.copy(currentStep = state.currentStep + 1) else state
        }
    }

    fun previousStep() {
        _uiState.update { state ->
            if (state.currentStep > 0) state.copy(currentStep = state.currentStep - 1) else state
        }
    }

    fun updateImage(uri: String) {
        _uiState.update { it.copy(capturedImageUri = uri) }
    }

    fun selectComplaintType(name: String, id: String) {
        _uiState.update { it.copy(selectedComplaintType = name, selectedComplaintTypeId = id) }
    }

    fun selectBrand(name: String, id: String) {
        _uiState.update {
            it.copy(
                selectedBrand = name,
                selectedBrandId = id,
                selectedItem = "",
                selectedItemId = ""
            )
        }
    }

    fun selectItem(name: String, id: String) {
        _uiState.update { it.copy(selectedItem = name, selectedItemId = id) }
    }

    fun updateAbout(text: String) {
        _uiState.update { it.copy(aboutText = text) }
    }

    fun updateDescription(text: String) {
        _uiState.update { it.copy(descriptionText = text) }
    }
}