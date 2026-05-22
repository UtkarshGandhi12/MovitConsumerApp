package com.elitesoft.consumer.presentation.complaint

// Representation matching legacy Complaint model
data class ComplaintItem(
    val complaintId: String = "",
    val title: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val itemId: String = "",
    val itemName: String = "",
    val customerId: String = "",
    val description: String = "",
    val status: String = "Open",
    val imageUrl: String = "",
    val respondedName: String? = null,
    val respondedMsg: String? = null,
    val respondedDate: String? = null,
    val complaintTypeId: String = "",
    val complaintTypeName: String = ""
)

// UI State for handling the screens
data class ComplaintUiState(
    val complaints: List<ComplaintItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    // Form fields for AddComplaint
    val currentStep: Int = 0,
    val capturedImageUri: String = "",
    val selectedComplaintType: String = "",
    val selectedComplaintTypeId: String = "",
    val selectedBrand: String = "",
    val selectedBrandId: String = "",
    val selectedItem: String = "",
    val selectedItemId: String = "",
    val aboutText: String = "",
    val descriptionText: String = "",

    val complaintTypes: List<Pair<String, String>> = emptyList(),
    val brands: List<Pair<String, String>> = emptyList(),
    val itemsByBrand: Map<String, List<Pair<String, String>>> = emptyMap()
)