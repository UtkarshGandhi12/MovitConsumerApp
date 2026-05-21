package com.elitesoft.consumer.presentation.complaint

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.core.components.AppInput
import com.elitesoft.consumer.core.components.CommonButton
import com.elitesoft.consumer.ui.theme.*

@Composable
fun AddComplaintScreen(
    navController: NavController,
    viewModel: ComplaintViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    var showSubmitConfirmation by remember { mutableStateOf(false) }

    // Submit dialog matching the legacy confirmation popup alert builder
    if (showSubmitConfirmation) {
        AlertDialog(
            onDismissRequest = { showSubmitConfirmation = false },
            title = { Text("Alert", fontFamily = Signika, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to submit complaint?", style = AppTypography.bodyLarge) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSubmitConfirmation = false
                        viewModel.submitComplaint {
                            navController.popBackStack()
                        }
                    }
                ) {
                    Text("Yes", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirmation = false }) {
                    Text("No", color = TextGrey)
                }
            }
        )
    }

    val stepTitles = listOf("Capture Image", "Add your complaint", "Review complaint")

    Scaffold(
        topBar = {
            CommonAppBar(
                title = stepTitles[uiState.currentStep],
                onBackClick = {
                    if (uiState.currentStep > 0) viewModel.previousStep() else navController.popBackStack()
                }
            )
        },
        containerColor = White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(Spacing.medium)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(Spacing.mediumLarge)
        ) {

            // --- Step Wizard Bar Progress Indicator ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.small),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0..2) {
                    val isCompletedOrCurrent = i <= uiState.currentStep
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(if (isCompletedOrCurrent) PrimaryBlue else BorderLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (i + 1).toString(),
                            color = if (isCompletedOrCurrent) White else TextGrey,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (i < 2) {
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .height(2.dp)
                                .background(if (i < uiState.currentStep) PrimaryBlue else BorderLight)
                        )
                    }
                }
            }

            // --- Dynamic Multi-Step Screen Content View Execution ---
            when (uiState.currentStep) {
                0 -> {
                    // STEP 0: Photo Capture Layout Window
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .border(BorderStroke(1.dp, TextBlack.copy(alpha = 0.15f)), Shapes.large)
                            .background(BorderLight.copy(alpha = 0.4f), Shapes.large)
                            .clickable { viewModel.updateImage("SFA_IMG_${System.currentTimeMillis()}.png") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.capturedImageUri.isEmpty()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Capture Box",
                                    tint = TextGrey,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(Spacing.small))
                                Text("Tap to Capture Photo", style = AppTypography.labelLarge, color = TextGrey)
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(Color(0xFFE8F5E9), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color(0xFF2E7D32))
                                }
                                Spacer(modifier = Modifier.height(Spacing.medium))
                                Text("Photo Attached", style = AppTypography.titleMedium, color = TextBlack)
                                Text(uiState.capturedImageUri, style = AppTypography.labelSmall, color = TextGrey)
                            }
                        }
                    }
                }

                1 -> {
                    // STEP 1: Form Inputs with corrected parameters
                    AppInput(
                        label = "Select Complaint Type",
                        value = uiState.selectedComplaintType,
                        onValueChange = {}, // Added to resolve the missing parameter compilation error
                        placeholder = "Choose category type",
                        options = uiState.complaintTypes.map { it.first },
                        onOptionSelected = { selected ->
                            val match = uiState.complaintTypes.first { it.first == selected }
                            viewModel.selectComplaintType(match.first, match.second)
                        }
                    )

                    AppInput(
                        label = "Select Brand",
                        value = uiState.selectedBrand,
                        onValueChange = {}, // Added to resolve the missing parameter compilation error
                        placeholder = "Choose brand",
                        options = uiState.brands.map { it.first },
                        onOptionSelected = { selected ->
                            val match = uiState.brands.first { it.first == selected }
                            viewModel.selectBrand(match.first, match.second)
                        }
                    )

                    if (uiState.selectedBrandId.isNotEmpty()) {
                        val matchingItems = uiState.itemsByBrand[uiState.selectedBrandId] ?: emptyList()
                        AppInput(
                            label = "Select Item",
                            value = uiState.selectedItem,
                            onValueChange = {}, // Added to resolve the missing parameter compilation error
                            placeholder = "Choose catalog item",
                            options = matchingItems.map { it.first },
                            onOptionSelected = { selected ->
                                val match = matchingItems.first { it.first == selected }
                                viewModel.selectItem(match.first, match.second)
                            }
                        )
                    }

                    AppInput(
                        label = "About Summary",
                        value = uiState.aboutText,
                        onValueChange = { viewModel.updateAbout(it) }, // Explicit value modifier updates viewmodel state
                        placeholder = "Brief short description headline"
                    )

                    AppInput(
                        label = "Detailed Complaint",
                        value = uiState.descriptionText,
                        onValueChange = { viewModel.updateDescription(it) }, // Explicit value modifier updates viewmodel state
                        placeholder = "Write context descriptions regarding your complaints...",
                        isMultiline = true
                    )
                }

                2 -> {
                    // STEP 2: Final Confirmation Review View
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BorderLight.copy(alpha = 0.3f)),
                        shape = Shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.medium),
                            verticalArrangement = Arrangement.spacedBy(Spacing.medium)
                        ) {
                            ReviewFieldItem("Complaint Type", uiState.selectedComplaintType)
                            ReviewFieldItem("Selected Brand", uiState.selectedBrand)
                            ReviewFieldItem("Target Product Sku", uiState.selectedItem)
                            ReviewFieldItem("Headline Subject", uiState.aboutText)

                            HorizontalDivider(color = TextBlack.copy(alpha = 0.08f), thickness = 1.dp)

                            Text("Full Log Description", style = AppTypography.labelSmall, color = TextGrey)
                            Text(uiState.descriptionText, style = AppTypography.bodyLarge, color = TextBlack)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // --- Navigation Direction Button Controls ---
            CommonButton(
                text = if (uiState.currentStep == 2) "Submit Complaint" else "Next",
                isEnabled = when (uiState.currentStep) {
                    0 -> uiState.capturedImageUri.isNotEmpty()
                    1 -> uiState.selectedComplaintTypeId.isNotEmpty() && uiState.aboutText.isNotBlank() && uiState.descriptionText.isNotBlank()
                    else -> true
                },
                onClick = {
                    if (uiState.currentStep == 2) {
                        showSubmitConfirmation = true
                    } else {
                        viewModel.nextStep()
                    }
                }
            )
        }
    }
}

@Composable
private fun ReviewFieldItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = AppTypography.bodyMedium, color = TextGrey)
        Text(text = value.ifEmpty { "N/A" }, style = AppTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = TextBlack)
    }
}

// ==========================================
// FORM FLOW STATE PREVIEWS
// ==========================================

@Preview(name = "Add Form - Step 0 (Capture Photo)", showBackground = true)
@Composable
private fun AddComplaintStepZeroPreview() {
    B2CTheme {
        val mockViewModel: ComplaintViewModel = hiltViewModel()
        ComplaintListScreenEmptyPreview() // Generates initial empty configurations
        AddComplaintScreen(
            navController = rememberNavController(),
            viewModel = mockViewModel
        )
    }
}

@Preview(name = "Add Form - Step 1 (Inputs Form)", showBackground = true)
@Composable
private fun AddComplaintStepOnePreview() {
    B2CTheme {
        val mockViewModel: ComplaintViewModel = hiltViewModel()
        mockViewModel.updateImage("sample_image_attached.png")
        mockViewModel.nextStep() // Programmatically jump to Step 1 Form page layout context

        AddComplaintScreen(
            navController = rememberNavController(),
            viewModel = mockViewModel
        )
    }
}

@Preview(name = "Add Form - Step 2 (Review Page)", showBackground = true)
@Composable
private fun AddComplaintStepTwoPreview() {
    B2CTheme {
        val mockViewModel: ComplaintViewModel = hiltViewModel()
        mockViewModel.updateImage("sample_image_attached.png")
        mockViewModel.selectComplaintType("Packaging Damage", "3")
        mockViewModel.selectBrand("Movit Hair Care", "B1")
        mockViewModel.selectItem("Movit Gel 250g", "I1")
        mockViewModel.updateAbout("Broken container caps")
        mockViewModel.updateDescription("Received cartons containing inventory elements where individual storage cap materials have cracks.")
        mockViewModel.nextStep() // To Step 1
        mockViewModel.nextStep() // To Step 2 Review summary screen

        AddComplaintScreen(
            navController = rememberNavController(),
            viewModel = mockViewModel
        )
    }
}