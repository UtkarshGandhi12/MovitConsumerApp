package com.elitesoft.consumer.presentation.complaint

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.core.components.AppInput
import com.elitesoft.consumer.core.components.CommonButton
import com.elitesoft.consumer.ui.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AddComplaintScreen(
    navController: NavController,
    viewModel: ComplaintViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showSubmitConfirmation by remember { mutableStateOf(false) }
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }
    var tempFilePath by remember { mutableStateOf("") }
    var showPermissionRationaleDialog by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempFilePath.isNotEmpty()) {
            viewModel.updateImage(tempFilePath)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val (uri, path) = createImageFileUri(context)
            tempImageUri = uri
            tempFilePath = path
            uri?.let { cameraLauncher.launch(it) }
        } else {
            val activity = context as? android.app.Activity
            val shouldShowRationale = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } ?: false
            if (!shouldShowRationale) {
                showPermissionRationaleDialog = true
            } else {
                Toast.makeText(context, "Camera permission is required to snap photos.", Toast.LENGTH_LONG).show()
            }
        }
    }

    AddComplaintContent(
        uiState = uiState,
        onBackClick = {
            if (uiState.currentStep > 0) viewModel.previousStep() else navController.popBackStack()
        },
        onCaptureClick = {
            val hasCamPermission = ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            if (hasCamPermission) {
                val (uri, path) = createImageFileUri(context)
                tempImageUri = uri
                tempFilePath = path
                uri?.let { cameraLauncher.launch(it) }
            } else {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        },
        onComplaintTypeSelected = { name, id -> viewModel.selectComplaintType(name, id) },
        onBrandSelected = { name, id -> viewModel.selectBrand(name, id) },
        onItemSelected = { name, id -> viewModel.selectItem(name, id) },
        onAboutChange = { viewModel.updateAbout(it) },
        onDescriptionChange = { viewModel.updateDescription(it) },
        onNextClick = { viewModel.nextStep() },
        onSubmitClick = { showSubmitConfirmation = true }
    )

    if (showPermissionRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionRationaleDialog = false },
            title = { Text("Permission Required", fontFamily = Signika, fontWeight = FontWeight.Bold) },
            text = { Text("Camera access has been disabled. Please enable it in system settings to attach photos to your complaint.", style = AppTypography.bodyLarge) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionRationaleDialog = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                ) {
                    Text("Open Settings", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationaleDialog = false }) {
                    Text("Cancel", color = TextGrey)
                }
            }
        )
    }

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
}

@Composable
fun AddComplaintContent(
    uiState: ComplaintUiState,
    onBackClick: () -> Unit,
    onCaptureClick: () -> Unit,
    onComplaintTypeSelected: (String, String) -> Unit,
    onBrandSelected: (String, String) -> Unit,
    onItemSelected: (String, String) -> Unit,
    onAboutChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onNextClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val stepTitles = listOf("Capture Image", "Add your complaint", "Review & Confirm")

    Scaffold(
        topBar = {
            CommonAppBar(
                title = stepTitles[if (uiState.currentStep > 2) 2 else uiState.currentStep],
                onBackClick = onBackClick
            )
        },
        containerColor = White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .padding(Spacing.medium)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(Spacing.mediumLarge)
        ) {
            // Wizard Progress Bar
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

            when (uiState.currentStep) {
                0 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .border(BorderStroke(1.dp, TextBlack.copy(alpha = 0.15f)), Shapes.large)
                            .background(BorderLight.copy(alpha = 0.4f), Shapes.large)
                            .clickable { onCaptureClick() },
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
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = uiState.capturedImageUri,
                                    contentDescription = "Captured Attachment",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(Spacing.small)
                                        .background(Color.Black.copy(alpha = 0.6f), Shapes.small)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "Tap to retake photo", style = AppTypography.labelSmall, color = White)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    AppInput(
                        label = "Select Complaint Type",
                        value = uiState.selectedComplaintType,
                        onValueChange = {},
                        placeholder = "Choose category type",
                        options = uiState.complaintTypes.map { it.first },
                        onOptionSelected = { selected ->
                            val match = uiState.complaintTypes.first { it.first == selected }
                            onComplaintTypeSelected(match.first, match.second)
                        }
                    )
                    AppInput(
                        label = "Select Brand",
                        value = uiState.selectedBrand,
                        onValueChange = {},
                        placeholder = "Choose brand",
                        options = uiState.brands.map { it.first },
                        onOptionSelected = { selected ->
                            val match = uiState.brands.find { it.first == selected }
                            if (match != null) onBrandSelected(match.first, match.second)
                        }
                    )
                    val currentBrandId = uiState.selectedBrandId.trim()
                    if (currentBrandId.isNotEmpty()) {
                        val matchingItems = uiState.itemsByBrand[currentBrandId] ?: emptyList()
                        AppInput(
                            label = "Select Item",
                            value = uiState.selectedItem,
                            onValueChange = {},
                            placeholder = "Choose catalog item",
                            options = matchingItems.map { it.first },
                            onOptionSelected = { selected ->
                                val match = matchingItems.find { it.first == selected }
                                if (match != null) onItemSelected(match.first, match.second)
                            }
                        )
                    }
                    AppInput(
                        label = "About Summary",
                        value = uiState.aboutText,
                        onValueChange = onAboutChange,
                        placeholder = "Brief short description headline"
                    )
                    AppInput(
                        label = "Detailed Complaint",
                        value = uiState.descriptionText,
                        onValueChange = onDescriptionChange,
                        placeholder = "Write context descriptions regarding your complaints...",
                        isMultiline = true
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Spacing.medium)
                    ) {
                        Text(text = "Complaint Snapshot", style = AppTypography.labelLarge, color = TextGrey, fontWeight = FontWeight.SemiBold)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BorderLight.copy(alpha = 0.5f)),
                            shape = Shapes.large,
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                        ) {
                            if (uiState.capturedImageUri.isNotEmpty()) {
                                AsyncImage(
                                    model = uiState.capturedImageUri,
                                    contentDescription = "Full Review Preview Attachment",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No image captured", style = AppTypography.bodyMedium, color = TextGrey)
                                }
                            }
                        }
                        Text(text = "Verification Details", style = AppTypography.labelLarge, color = TextGrey, fontWeight = FontWeight.SemiBold)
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
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
            ) {
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = Shapes.medium,
                    border = BorderStroke(1.dp, PrimaryBlue),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue)
                ) {
                    Text("Back", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                val isSubmitStep = uiState.currentStep >= 2
                CommonButton(
                    text = if (isSubmitStep) "Submit Complaint" else "Next",
                    isEnabled = when (uiState.currentStep) {
                        0 -> uiState.capturedImageUri.isNotEmpty()
                        1 -> uiState.selectedComplaintTypeId.isNotEmpty() && uiState.aboutText.isNotBlank() && uiState.descriptionText.isNotBlank()
                        else -> true
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    onClick = { if (isSubmitStep) onSubmitClick() else onNextClick() }
                )
            }
        }
    }
}

private fun createImageFileUri(context: Context): Pair<Uri?, String> {
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
    val file = File.createTempFile("SFA_IMG_${timestamp}_", ".png", storageDir)
    val uri = try {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (e: Exception) {
        null
    }
    return Pair(uri, file.absolutePath)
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

@Preview(showBackground = true)
@Composable
private fun AddComplaintStep0Preview() {
    B2CTheme {
        AddComplaintContent(
            uiState = ComplaintUiState(currentStep = 0),
            onBackClick = {},
            onCaptureClick = {},
            onComplaintTypeSelected = { _, _ -> },
            onBrandSelected = { _, _ -> },
            onItemSelected = { _, _ -> },
            onAboutChange = {},
            onDescriptionChange = {},
            onNextClick = {},
            onSubmitClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AddComplaintStep1Preview() {
    B2CTheme {
        AddComplaintContent(
            uiState = ComplaintUiState(
                currentStep = 1,
                selectedBrand = "Movit Hair Care",
                selectedBrandId = "B1"
            ),
            onBackClick = {},
            onCaptureClick = {},
            onComplaintTypeSelected = { _, _ -> },
            onBrandSelected = { _, _ -> },
            onItemSelected = { _, _ -> },
            onAboutChange = {},
            onDescriptionChange = {},
            onNextClick = {},
            onSubmitClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AddComplaintStep2Preview() {
    B2CTheme {
        AddComplaintContent(
            uiState = ComplaintUiState(
                currentStep = 2,
                selectedComplaintType = "Packaging Damage",
                selectedBrand = "Movit Hair Care",
                selectedItem = "Movit Gel 250g",
                aboutText = "Broken Lids",
                descriptionText = "Received 2 cartons with broken lids during delivery."
            ),
            onBackClick = {},
            onCaptureClick = {},
            onComplaintTypeSelected = { _, _ -> },
            onBrandSelected = { _, _ -> },
            onItemSelected = { _, _ -> },
            onAboutChange = {},
            onDescriptionChange = {},
            onNextClick = {},
            onSubmitClick = {}
        )
    }
}
