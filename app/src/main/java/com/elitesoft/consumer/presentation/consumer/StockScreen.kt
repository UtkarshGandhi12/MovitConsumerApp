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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.elitesoft.consumer.core.components.ButtonBlue
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.presentation.navigation.NavigationScreen
import com.elitesoft.consumer.ui.theme.*

// Dynamic Product Item reflecting real legacy master values
data class ProductItem(
    val code: String,
    val name: String,
    val basePrice: Double, // Raw base price per standard single unit
    val color: Color,
    val vatPercentage: String = "18" // Default VAT rate applied in the legacy app
)

// Active salesman state mapping what is added to the order
data class CartItem(
    val product: ProductItem,
    val quantity: Int,
    val selectedUnit: String,
    val unitMultiplier: Int, // e.g., Pcs = 1, Box = 12, Pack = 6
    val finalUnitPrice: Double // Multiplied price based on the UoM chosen
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStockScreen(
    navController: NavController,
    customerCode: String
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    val brands = listOf("BABY JUNIOR", "MOVIT", "NAN", "PINEAPPLE")
    var selectedBrand by remember { mutableStateOf("BABY JUNIOR") }
    var search by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<ProductItem?>(null) }

    // State management tracking the items selected by the salesman
    val cartItems = remember { mutableStateMapOf<String, CartItem>() }

    // Automatically compute inverse calculations in a derived state block
    val totalGrossPrice by remember {
        derivedStateOf {
            cartItems.values.sumOf { it.finalUnitPrice * it.quantity }
        }
    }

    val productList = listOf(
        ProductItem("4001039", "BABY JUNIOR 425G & GENTLE SOAP 100G PACK", 8500.0, Color(0xFF8E6AD8)),
        ProductItem("4000541", "BABY JUNIOR COMFORT SOAP 100 GM", 4500.0, Color(0xFFF26A5B)),
        ProductItem("4000556", "BABY JUNIOR COMFORT VALUE PACK 100G", 12000.0, Color(0xFFD1DF63)),
        ProductItem("4000410", "BABY JUNIOR GENTLE SOAP 100 GM", 3500.0, Color(0xFF49C33F)),
        ProductItem("4000559", "BABY JUNIOR GENTLE VALUE PACK 100G", 5600.0, Color(0xFFB39DDB)),
        ProductItem("4000411", "BABY JUNIOR HERBAL SOAP 100 GM", 2800.0, Color(0xFF66BB6A)),
        ProductItem("4000561", "BABY JUNIOR HERBAL VALUE PACK 100G", 7500.0, Color(0xFFF06292)),
        ProductItem("4000540", "BABY JUNIOR JELLY 200G + POWDER 25G", 9500.0, Color(0xFFFFF176))
    )

    // Filter list based on selected brand pill and active search string
    val filteredProducts = productList.filter { product ->
        product.name.contains(selectedBrand, ignoreCase = true) &&
                product.name.contains(search, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            CommonAppBar(
                title = "Select Products ($customerCode)",
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            BottomProceedBar(
                totalGrossAmount = totalGrossPrice,
                onProceedClick = {
                    if (totalGrossPrice > 0) {
                        // Pass computed sum forward to your calculation invoice review preview screen
                        navController.navigate("${NavigationScreen.InvoicePreviewScreen.route}/$totalGrossPrice")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightBackground)
        ) {

            // BRANDS - ELEGANT PILLS
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = spacing.medium, vertical = spacing.medium)
            ) {
                brands.forEach { brand ->
                    val isSelected = brand == selectedBrand

                    Box(
                        modifier = Modifier
                            .padding(end = spacing.small)
                            .shadow(
                                elevation = if (isSelected) 4.dp else 0.dp,
                                shape = RoundedCornerShape(50)
                            )
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) Color(0xFF171735) else White)
                            .border(width = 1.dp, color = Color(0xFF171735), shape = RoundedCornerShape(50))
                            .clickable { selectedBrand = brand }
                            .padding(horizontal = spacing.large, vertical = spacing.small)
                    ) {
                        Text(
                            text = brand,
                            color = if (isSelected) White else Color.Black,
                            style = typography.titleMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }

            // SEARCH - FLOATING DESIGN
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.medium)
                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(spacing.medium))
                    .background(White, RoundedCornerShape(spacing.medium))
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search products...", color = TextGrey, style = typography.bodyLarge)
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = PrimaryPurple)
                    },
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

            // PRODUCT LIST
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = spacing.medium, end = spacing.medium, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                items(filteredProducts) { product ->
                    val addedQuantity = cartItems[product.code]?.quantity ?: 0
                    ProductCard(
                        product = product,
                        addedQuantity = addedQuantity,
                        onClick = {
                            selectedProduct = product
                            showDialog = true
                        }
                    )
                }
            }
        }
    }

    // POPUP DIALOG
    if (showDialog && selectedProduct != null) {
        val existingItem = cartItems[selectedProduct!!.code]
        AddProductDialog(
            product = selectedProduct!!,
            initialQty = existingItem?.quantity ?: 1,
            initialUnit = existingItem?.selectedUnit ?: "Pcs",
            onDismiss = { showDialog = false },
            onConfirm = { calculatedCartItem ->
                if (calculatedCartItem.quantity > 0) {
                    cartItems[selectedProduct!!.code] = calculatedCartItem
                } else {
                    cartItems.remove(selectedProduct!!.code)
                }
                showDialog = false
            }
        )
    }
}

@Composable
fun ProductCard(
    product: ProductItem,
    addedQuantity: Int,
    onClick: () -> Unit
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                    .background(product.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.name.take(1),
                    color = product.color,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(spacing.medium))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = typography.titleMedium.copy(lineHeight = 20.sp),
                    color = TextBlack,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(spacing.extraSmall))

                Text(text = "Ref: ${product.code}", style = typography.labelSmall, color = TextGrey)

                Spacer(modifier = Modifier.height(spacing.extraSmall))

                Text(
                    text = "UGX ${product.basePrice}",
                    style = typography.titleMedium,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(spacing.small))

            // Show active counter badge or an Add icon button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (addedQuantity > 0) BrandRed else PrimaryPurpleBg),
                contentAlignment = Alignment.Center
            ) {
                if (addedQuantity > 0) {
                    Text(
                        text = addedQuantity.toString(),
                        color = White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add to Cart",
                        tint = PrimaryPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductDialog(
    product: ProductItem,
    initialQty: Int,
    initialUnit: String,
    onDismiss: () -> Unit,
    onConfirm: (CartItem) -> Unit
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    var qty by remember { mutableStateOf(initialQty.toString()) }
    var selectedUnit by remember { mutableStateOf(initialUnit) }
    val units = listOf("Pcs", "Box", "Pack")
    var expanded by remember { mutableStateOf(false) }

    // Map wholesale pricing multipliers derived from business logic configurations
    val unitMultiplier = when (selectedUnit) {
        "Box" -> 12
        "Pack" -> 6
        else -> 1
    }
    val calculatedUnitPrice = product.basePrice * unitMultiplier

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = {},
        containerColor = White,
        shape = RoundedCornerShape(spacing.mediumLarge),
        text = {
            Column {
                Text(text = product.name, style = typography.titleLarge, color = TextBlack)
                Spacer(modifier = Modifier.height(spacing.large))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedUnit,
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
                            units.forEach { unit ->
                                DropdownMenuItem(
                                    text = { Text(unit) },
                                    onClick = {
                                        selectedUnit = unit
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
                            IconButton(
                                onClick = {
                                    val current = qty.toIntOrNull() ?: 0
                                    if (current > 0) qty = (current - 1).toString()
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", tint = TextGrey)
                            }
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val current = qty.toIntOrNull() ?: 0
                                    qty = (current + 1).toString()
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = PrimaryBlue)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(spacing.mediumLarge))

                Text(text = "Price per Unit (${selectedUnit}):", style = typography.bodyLarge, color = TextGrey)
                Spacer(modifier = Modifier.height(spacing.extraSmall))

                OutlinedTextField(
                    value = "UGX $calculatedUnitPrice",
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
                                CartItem(
                                    product = product,
                                    quantity = finalQty,
                                    selectedUnit = selectedUnit,
                                    unitMultiplier = unitMultiplier,
                                    finalUnitPrice = calculatedUnitPrice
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