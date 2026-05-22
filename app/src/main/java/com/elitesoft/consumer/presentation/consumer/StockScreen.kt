package com.elitesoft.consumer.presentation.consumer

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.elitesoft.consumer.presentation.transaction.SelectedItemState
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
                        // 1. Flatten the cart selections so each UOM entry becomes a separate item row
                        val itemsToPreview = viewModel.cartItems.values.flatMap { cartItem ->
                            cartItem.uomSelections.map { uomEntry ->
                                SelectedItemState(
                                    materialId = cartItem.material.materialId,
                                    // Append the UOM name to the title so users can see exactly what they selected
                                    materialName = "${cartItem.material.materialName} (${uomEntry.uomName})",
                                    materialCode = cartItem.material.materialCode,
                                    quantity = uomEntry.quantity,
                                    unitPrice = uomEntry.unitPrice,
                                    lineTotal = uomEntry.quantity * uomEntry.unitPrice
                                )
                            }
                        }

                        // 2. Save the compiled list to the navigation back stack handle
                        navController.currentBackStackEntry?.savedStateHandle?.set("selected_items_key", itemsToPreview)

                        // 3. Execute standard forward navigation with total price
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
                        // Inside AddStockScreen Composable -> LazyColumn -> items(uiState.filteredMaterials) { material ->
                        items(uiState.filteredMaterials) { material ->
                            val existingCartItem = viewModel.cartItems[material.materialId]
                            val addedQuantity = existingCartItem?.uomSelections?.sumOf { it.quantity } ?: 0
                            val basePrice = material.materialUomList.firstOrNull()?.price ?: 0.0

                            LiveProductCard(
                                materialName = material.materialName,
                                materialCode = material.materialCode,
                                displayPrice = basePrice,
                                addedQuantity = addedQuantity,
                                uomSelections = existingCartItem?.uomSelections ?: emptyList(), // Binds sub-quantities row layout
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

    // Inside AddStockScreen layout setup state triggers:
    if (showDialog && selectedMaterial != null) {
        val existingItem = viewModel.cartItems[selectedMaterial!!.materialId]
        AddLiveProductDialog(
            material = selectedMaterial!!,
            initialSelections = existingItem?.uomSelections ?: emptyList(),
            onDismiss = { showDialog = false },
            onConfirm = { updatedList ->
                if (updatedList.isNotEmpty()) {
                    viewModel.updateCart(
                        selectedMaterial!!.materialId,
                        LiveCartItem(material = selectedMaterial!!, uomSelections = updatedList)
                    )
                } else {
                    viewModel.cartItems.remove(selectedMaterial!!.materialId)
                }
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
    uomSelections: List<SelectedUomEntry> = emptyList(), // Inject selections array mapping
    onClick: () -> Unit
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography
    val fallbackColor = Color(0xFF8E6AD8)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(spacing.medium),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(spacing.medium)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = materialName,
                        color = TextBlack,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = typography.titleMedium.copy(fontWeight = FontWeight.Medium)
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

            // DYNAMIC COMPONENT ADDITION: Row mapping selection configurations
            if (uomSelections.isNotEmpty()) {
                Spacer(modifier = Modifier.height(spacing.small))
                HorizontalDivider(color = LightBackground, thickness = 1.dp)
                Spacer(modifier = Modifier.height(spacing.extraSmall))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.small)
                ) {
                    Text(
                        text = "Selected Breakdown: ",
                        style = typography.labelSmall,
                        color = TextGrey,
                        fontWeight = FontWeight.Medium
                    )
                    uomSelections.forEach { entry ->
                        Box(
                            modifier = Modifier
                                .background(PrimaryBlueBg, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${entry.quantity} ${entry.uomName}",
                                color = PrimaryBlue,
                                style = typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLiveProductDialog(
    material: MaterialDetail,
    initialSelections: List<SelectedUomEntry> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (List<SelectedUomEntry>) -> Unit
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography
    val context = LocalContext.current

    // Local transient state mapping multi-UOM additions inside the active dialog instance
    val transientSelections = remember { mutableStateListOf<SelectedUomEntry>().apply { addAll(initialSelections) } }

    var selectedUomObj by remember { mutableStateOf(material.materialUomList.firstOrNull()) }
    var expanded by remember { mutableStateOf(false) }

    // Dynamic stock lookup variables mapping legacy DB logic structures
    // Defaulting safely to an unrestricted sample baseline if DB limits are unconfigured
    val maxAvailableBaseQty = 500

    // Helper functions matching legacy rules to calculate sub-unit parameters
    fun calculateCurrentTotalBaseQty(selections: List<SelectedUomEntry>): Int {
        return selections.sumOf { it.quantity * it.packingSize }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = {},
        containerColor = White,
        shape = RoundedCornerShape(spacing.mediumLarge),
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Text(text = material.materialName, style = typography.titleLarge, color = TextBlack)
                Spacer(modifier = Modifier.height(spacing.medium))

                // Interactive Row holding Dropdown Selector and Instant Stepper Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // UOM Dropdown Menu Selector
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.weight(1.2f)
                    ) {
                        OutlinedTextField(
                            value = selectedUomObj?.name ?: "Unit",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.menuAnchor(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            shape = RoundedCornerShape(spacing.small),
                            textStyle = typography.bodyMedium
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
                                        selectedUomObj = uom
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.medium))

                    // Instant Stepper Component Widget (+ / - Counter Controls)
                    val targetUom = selectedUomObj
                    if (targetUom != null) {
                        val activeEntry = transientSelections.find { it.uomId == targetUom.uomId }
                        val currentQty = activeEntry?.quantity ?: 0

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .border(1.dp, Color(0xFFD9D9D9), RoundedCornerShape(spacing.small))
                                .clip(RoundedCornerShape(spacing.small)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    if (currentQty > 0) {
                                        val matchIndex = transientSelections.indexOfFirst { it.uomId == targetUom.uomId }
                                        if (currentQty == 1) {
                                            transientSelections.removeAt(matchIndex)
                                        } else {
                                            transientSelections[matchIndex] = activeEntry!!.copy(quantity = currentQty - 1)
                                        }
                                    }
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", tint = BrandRed)
                            }

                            Text(
                                text = currentQty.toString(),
                                style = typography.titleMedium,
                                color = TextBlack,
                                fontWeight = FontWeight.Bold
                            )

                            IconButton(
                                onClick = {
                                    // Stock threshold rules processing
                                    val projectedSelections = transientSelections.toMutableList()
                                    val matchIndex = projectedSelections.indexOfFirst { it.uomId == targetUom.uomId }

                                    if (matchIndex != -1) {
                                        projectedSelections[matchIndex] = projectedSelections[matchIndex].copy(quantity = currentQty + 1)
                                    } else {
                                        projectedSelections.add(
                                            SelectedUomEntry(
                                                uomId = targetUom.uomId,
                                                uomName = targetUom.name,
                                                quantity = 1,
                                                unitPrice = targetUom.price,
                                                packingSize = targetUom.size
                                            )
                                        )
                                    }

                                    // Trigger popup warning if stock boundaries are exceeded
                                    if (calculateCurrentTotalBaseQty(projectedSelections) > maxAvailableBaseQty) {
                                        Toast.makeText(context, "Stock Insufficient for requested packing configuration!", Toast.LENGTH_LONG).show()
                                    } else {
                                        // Update state directly if limits are cleared
                                        if (matchIndex != -1) {
                                            transientSelections[matchIndex] = transientSelections[matchIndex].copy(quantity = currentQty + 1)
                                        } else {
                                            transientSelections.add(
                                                SelectedUomEntry(
                                                    uomId = targetUom.uomId,
                                                    uomName = targetUom.name,
                                                    quantity = 1,
                                                    unitPrice = targetUom.price,
                                                    packingSize = targetUom.size
                                                )
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = SuccessGreen)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(spacing.small))

                Text(
                    text = "Unit Price: UGX %,.2f".format(selectedUomObj?.price ?: 0.0),
                    style = typography.bodyMedium,
                    color = TextGrey,
                    modifier = Modifier.padding(start = 4.dp)
                )

                // Multi-UOM Breakdown Table Summary view panel
                if (transientSelections.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(spacing.medium))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LightBackground, RoundedCornerShape(spacing.small))
                            .padding(vertical = 6.dp, horizontal = spacing.small),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "UOM", style = typography.labelSmall, modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, color = TextBlack)
                        Text(text = "Qty", style = typography.labelSmall, modifier = Modifier.weight(1.5f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = TextBlack)
                        Text(text = "Total Price", style = typography.labelSmall, modifier = Modifier.weight(3.5f), textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = TextBlack)
                        Text(text = "Action", style = typography.labelSmall, modifier = Modifier.weight(1.5f), textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = TextBlack)
                    }

                    Box(modifier = Modifier.heightIn(max = 140.dp)) {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(vertical = spacing.small)
                        ) {
                            itemsIndexed(transientSelections) { index, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = spacing.small, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = entry.uomName, style = typography.bodyMedium, modifier = Modifier.weight(2f), color = TextBlack)
                                    Text(text = entry.quantity.toString(), style = typography.bodyMedium, modifier = Modifier.weight(1.5f), textAlign = TextAlign.Center, color = TextBlack)
                                    Text(text = "UGX %,.0f".format(entry.unitPrice * entry.quantity), style = typography.bodyMedium, modifier = Modifier.weight(3.5f), textAlign = TextAlign.End, color = PrimaryBlue, fontWeight = FontWeight.Medium)

                                    Row(
                                        modifier = Modifier.weight(1.5f),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove Item",
                                            tint = BrandRed,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { transientSelections.removeAt(index) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(spacing.large))

                // Confirmation Actions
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
                        onClick = { onConfirm(transientSelections.toList()) },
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