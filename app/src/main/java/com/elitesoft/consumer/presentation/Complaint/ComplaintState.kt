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

    // Dropdown/Dialog options derived from Master Data
    val complaintTypes: List<Pair<String, String>> = listOf(
        "Quality Issue" to "1",
        "Expired Stock" to "2",
        "Packaging Damage" to "3",
        "Delivery Delay" to "4",
        "Pricing Discrepancy" to "5"
    ),
    val brands: List<Pair<String, String>> = listOf(
        "Movit Hair Care" to "B1",
        "Orchid Skin Care" to "B2",
        "Predator Energy" to "B3",
        "Sm Tang" to "B4"
    ),
    val itemsByBrand: Map<String, List<Pair<String, String>>> = mapOf(
        "B1" to listOf("Movit Gel 250g" to "I1", "Movit Spray 150ml" to "I2"),
        "B2" to listOf("Orchid Lotion 400ml" to "I3", "Orchid Soap 100g" to "I4"),
        "B3" to listOf("Predator Can 330ml" to "I5"),
        "B4" to listOf("Sm Tang Powder" to "I6")
    )
)