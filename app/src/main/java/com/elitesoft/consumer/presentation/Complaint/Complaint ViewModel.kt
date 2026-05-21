package com.elitesoft.consumer.presentation.complaint

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ComplaintViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ComplaintUiState())
    val uiState: StateFlow<ComplaintUiState> = _uiState.asStateFlow()

    init {
        loadInitialComplaints()
    }

    private fun loadInitialComplaints() {
        // Mock data to start with matching legacy DB entries
        _uiState.update {
            it.copy(
                complaints = listOf(
                    ComplaintItem(
                        complaintId = "CMP00231",
                        title = "Damaged outer packaging",
                        categoryName = "Movit Hair Care",
                        itemName = "Movit Gel 250g",
                        status = "Open",
                        description = "Received 2 cartons with broken lids.",
                        complaintTypeName = "Packaging Damage"
                    ),
                    ComplaintItem(
                        complaintId = "CMP00212",
                        title = "Delayed item dropoff",
                        categoryName = "Predator Energy",
                        itemName = "Predator Can 330ml",
                        status = "Resolved",
                        description = "Delivery arrived 4 days after the committed invoice timeline.",
                        respondedName = "Support Admin",
                        respondedMsg = "Apologies for the delay. Credit note generated for the delivery charge discrepancy.",
                        respondedDate = "2026-05-18"
                    )
                )
            )
        }
    }

    fun syncComplaintsFromServer() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    // Navigation and Multi-step Form Controls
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
                selectedItem = "", // Reset item selector on brand change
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

    fun submitComplaint(onSuccess: () -> Unit) {
        val state = _uiState.value
        val generatedNo = "CMP" + SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date()).substring(4, 12)

        val newComplaint = ComplaintItem(
            complaintId = generatedNo,
            title = state.aboutText,
            categoryId = state.selectedBrandId,
            categoryName = state.selectedBrand,
            itemId = state.selectedItemId,
            itemName = state.selectedItem,
            status = "Open",
            description = state.descriptionText,
            complaintTypeId = state.selectedComplaintTypeId,
            complaintTypeName = state.selectedComplaintType,
            imageUrl = state.capturedImageUri
        )

        _uiState.update {
            it.copy(
                complaints = listOf(newComplaint) + it.complaints,
                // Reset add form inputs
                currentStep = 0,
                capturedImageUri = "",
                selectedComplaintType = "",
                selectedBrand = "",
                selectedItem = "",
                aboutText = "",
                descriptionText = ""
            )
        }
        onSuccess()
    }
}