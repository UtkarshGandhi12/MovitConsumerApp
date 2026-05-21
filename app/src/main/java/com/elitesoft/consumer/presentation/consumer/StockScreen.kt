package com.elitesoft.consumer.presentation.consumer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.elitesoft.consumer.core.components.ButtonBlue
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.core.utils.PreferenceManager
import com.elitesoft.consumer.data.model.MaterialDetail
import com.elitesoft.consumer.presentation.navigation.NavigationScreen
import com.elitesoft.consumer.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStockScreen(
    navController: NavController,
    customerCode: String,
    viewModel: StockViewModel = viewModel()
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    val uiState by viewModel.uiState.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var selectedMaterial by remember { mutableStateOf<MaterialDetail?>(null) }
    val context = LocalContext.current
    val preferenceManager = remember { PreferenceManager(context) }
    val routeId = preferenceManager.getCustomerResponse()?.data?.route_id

    LaunchedEffect(routeId) {
        viewModel.loadInitialData(routeId?: "0")
    }

    Scaffold(
        topBar = {
            CommonAppBar(
                title = "Add order",
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            val totalGrossPrice = viewModel.getTotalGrossPrice()
            BottomProceedBar(
                totalGrossAmount = totalGrossPrice,
                onProceedClick = {
                    if (totalGrossPrice > 0) {
                        navController.navigate("${NavigationScreen.InvoicePreviewScreen.route}/$totalGrossPrice")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightBackground)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PrimaryBlue)
            } else if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage ?: "",
                    color = BrandRed,
                    modifier = Modifier.padding(spacing.medium).align(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // LIVE BRANDS SLIDER FROM SERVER
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = spacing.medium, vertical = spacing.medium)
                    ) {
                        uiState.brands.forEach { brand ->
                            val isSelected = brand == uiState.selectedBrand

                            Box(
                                modifier = Modifier
                                    .padding(end = spacing.small)
                                    .shadow(elevation = if (isSelected) 4.dp else 0.dp, shape = RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isSelected) Color(0xFF171735) else White)
                                    .border(width = 1.dp, color = Color(0xFF171735), shape = RoundedCornerShape(50))
                                    .clickable { viewModel.selectBrand(brand) }
                                    .padding(horizontal = spacing.large, vertical = spacing.small)
                            ) {
                                Text(
                                    text = brand.brandName,
                                    color = if (isSelected) White else Color.Black,
                                    style = typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    // FLOATING SEARCH DESIGN
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.medium)
                            .shadow(elevation = 2.dp, shape = RoundedCornerShape(spacing.medium))
                            .background(White, RoundedCornerShape(spacing.medium))
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search products...", color = TextGrey, style = typography.bodyLarge) },
                            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = PrimaryPurple) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFD9D9D9),
                                unfocusedBorderColor = Color(0xFFD9D9D9),
                                focusedContainerColor = White,
                                unfocusedContainerColor = White
                            ),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.mediumLarge))

                    // DYNAMIC MATERIAL LIST
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = spacing.medium, end = spacing.medium, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        items(uiState.filteredMaterials) { material ->
                            val addedQuantity = viewModel.cartItems[material.materialId]?.quantity ?: 0
                            val basePrice = material.materialUomList.firstOrNull()?.price ?: 0.0

                            LiveProductCard(
                                materialName = material.materialName,
                                materialCode = material.materialCode,
                                displayPrice = basePrice,
                                addedQuantity = addedQuantity,
                                onClick = {
                                    selectedMaterial = material
                                    showDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // INTERACTIVE QUANTITY / MULTI-UOM DIALOG PANEL
    if (showDialog && selectedMaterial != null) {
        val existingItem = viewModel.cartItems[selectedMaterial!!.materialId]
        AddLiveProductDialog(
            material = selectedMaterial!!,
            initialQty = existingItem?.quantity ?: 1,
            initialUnitName = existingItem?.selectedUnitName ?: selectedMaterial!!.materialUomList.firstOrNull()?.name ?: "Pcs",
            onDismiss = { showDialog = false },
            onConfirm = { calculatedCartItem ->
                viewModel.updateCart(selectedMaterial!!.materialId, calculatedCartItem)
                showDialog = false
            }
        )
    }
}

@Composable
fun LiveProductCard(
    materialName: String,
    materialCode: String,
    displayPrice: Double,
    addedQuantity: Int,
    onClick: () -> Unit
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography
    val fallbackColor = Color(0xFF8E6AD8)

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(spacing.medium),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(spacing.small))
                    .background(fallbackColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = materialName.take(1),
                    color = fallbackColor,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(spacing.medium))

            var style = typography.titleMedium.copy(lineHeight = 20.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = materialName,
                    color = TextBlack,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(spacing.extraSmall))
                Text(text = "Ref: $materialCode", style = typography.labelSmall, color = TextGrey)
                Spacer(modifier = Modifier.height(spacing.extraSmall))
                Text(
                    text = "UGX %,.0f".format(displayPrice),
                    style = typography.titleMedium,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(spacing.small))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (addedQuantity > 0) BrandRed else PrimaryPurpleBg),
                contentAlignment = Alignment.Center
            ) {
                if (addedQuantity > 0) {
                    Text(text = addedQuantity.toString(), color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                } else {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = PrimaryPurple, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLiveProductDialog(
    material: MaterialDetail,
    initialQty: Int,
    initialUnitName: String,
    onDismiss: () -> Unit,
    onConfirm: (LiveCartItem) -> Unit
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    var qty by remember { mutableStateOf(initialQty.toString()) }
    var selectedUnitName by remember { mutableStateOf(initialUnitName) }
    var expanded by remember { mutableStateOf(false) }

    // Parse configuration mappings safely from matching item list data
    val selectedUomObj = material.materialUomList.firstOrNull { it.name == selectedUnitName }
        ?: material.materialUomList.firstOrNull()
    val calculatedUnitPrice = selectedUomObj?.price ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = {},
        containerColor = White,
        shape = RoundedCornerShape(spacing.mediumLarge),
        text = {
            Column {
                Text(text = material.materialName, style = typography.titleLarge, color = TextBlack)
                Spacer(modifier = Modifier.height(spacing.large))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedUnitName,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.menuAnchor().width(110.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            shape = RoundedCornerShape(spacing.small)
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(White)
                        ) {
                            material.materialUomList.forEach { uom ->
                                DropdownMenuItem(
                                    text = { Text(uom.name) },
                                    onClick = {
                                        selectedUnitName = uom.name
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.mediumSmall))

                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Qty") },
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.small),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                        leadingIcon = {
                            IconButton(onClick = {
                                val current = qty.toIntOrNull() ?: 0
                                if (current > 0) qty = (current - 1).toString()
                            }) {
                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", tint = TextGrey)
                            }
                        },
                        trailingIcon = {
                            IconButton(onClick = {
                                val current = qty.toIntOrNull() ?: 0
                                qty = (current + 1).toString()
                            }) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = PrimaryBlue)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(spacing.mediumLarge))

                Text(text = "Price per Unit (${selectedUnitName}):", style = typography.bodyLarge, color = TextGrey)
                Spacer(modifier = Modifier.height(spacing.extraSmall))

                OutlinedTextField(
                    value = "UGX %,.0f".format(calculatedUnitPrice),
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = LightBackground,
                        unfocusedContainerColor = LightBackground
                    ),
                    shape = RoundedCornerShape(spacing.small)
                )

                Spacer(modifier = Modifier.height(spacing.large))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = LightBackground),
                        shape = RoundedCornerShape(spacing.small),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "CANCEL", color = TextBlack, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            val finalQty = qty.toIntOrNull() ?: 0
                            onConfirm(
                                LiveCartItem(
                                    material = material,
                                    quantity = finalQty,
                                    selectedUnitName = selectedUnitName,
                                    finalPrice = calculatedUnitPrice
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(spacing.small),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "CONFIRM", color = White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    )
}

@Composable
fun BottomProceedBar(
    totalGrossAmount: Double,
    onProceedClick: () -> Unit
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    Surface(
        shadowElevation = 16.dp,
        color = White,
        shape = RoundedCornerShape(topStart = spacing.large, topEnd = spacing.large)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = spacing.medium, vertical = spacing.mediumLarge),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Total Price (Incl. Tax)", style = typography.bodyLarge, color = TextGrey)
                Text(
                    text = "UGX %,.2f".format(totalGrossAmount),
                    style = typography.headlineLarge,
                    color = BrandRed,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onProceedClick,
                enabled = totalGrossAmount > 0,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonBlue),
                modifier = Modifier.height(52.dp),
                contentPadding = PaddingValues(horizontal = spacing.extraLarge)
            ) {
                Text(text = "Proceed", style = typography.titleMedium, color = White)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddStockScreenPreview() {
    B2CTheme {
        AddStockScreen(navController = rememberNavController(),"4643")
    }
}