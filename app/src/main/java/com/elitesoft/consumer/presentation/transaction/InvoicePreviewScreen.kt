package com.elitesoft.consumer.presentation.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.core.components.CommonButton
import com.elitesoft.consumer.core.components.CommonItemCard
import com.elitesoft.consumer.ui.theme.*

// Data structure representing the selected item context
data class SelectedItemState(
    val materialId: Int,
    val materialName: String,
    val materialCode: String,
    val quantity: Int,
    val unitPrice: Double,
    val lineTotal: Double
)

// Data representation object for calculations matching selected state values
data class InvoiceCalculationResult(
    val basisAmount: Double,
    val vatAmount: Double,
    val netAmount: Double,
    val itemDiscountAmt: Double,
    val finalTotalPayable: Double
)

@Composable
fun InvoicePreviewScreen(
    navController: NavController,
    rawSubTotal: Double,
    selectedItems: List<SelectedItemState> = emptyList()
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    val calculatedState by remember(rawSubTotal) {
        derivedStateOf {
            val basis = rawSubTotal / 1.18
            val vat = rawSubTotal - basis
            val discount = 0.0
            val net = basis - discount
            val finalTotal = rawSubTotal - discount

            InvoiceCalculationResult(
                basisAmount = basis,
                vatAmount = vat,
                netAmount = net,
                itemDiscountAmt = discount,
                finalTotalPayable = finalTotal
            )
        }
    }

    Scaffold(
        topBar = {
            CommonAppBar(
                title = "Invoice Summary",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(LightBackground)
                .padding(horizontal = spacing.medium)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
                contentPadding = PaddingValues(top = spacing.medium, bottom = spacing.medium)
            ) {
                item {
                    Text(
                        text = "Review Selected Items",
                        style = typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                }

                if (selectedItems.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = spacing.large),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No items selected.",
                                style = typography.bodyMedium,
                                color = TextGrey
                            )
                        }
                    }
                } else {
                    items(selectedItems) { itemState ->
                        CommonItemCard(
                            title = itemState.materialName,
                            subtitle = "Code: ${itemState.materialCode} • UGX ${String.format("%.2f", itemState.unitPrice)} / unit",
                            imageUrl = com.elitesoft.consumer.R.drawable.cart,
                            price = String.format("%.2f", itemState.lineTotal),
                            quantity = itemState.quantity,
                            isEditableQuantity = false,
                            showBorder = true
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(spacing.small))
                    Text(
                        text = "Total Accounting",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                    Spacer(modifier = Modifier.height(spacing.small))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(spacing.medium),
                        colors = CardDefaults.cardColors(containerColor = White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(spacing.medium)) {
                            CalculationSummaryRow(label = "Basic/Basis Amount", value = String.format("UGX %.2f", calculatedState.basisAmount))
                            CalculationSummaryRow(label = "VAT Amount (18%)", value = String.format("UGX %.2f", calculatedState.vatAmount))
                            CalculationSummaryRow(label = "Item Discount", value = String.format("UGX %.2f", calculatedState.itemDiscountAmt))
                            CalculationSummaryRow(label = "Net Amount Value", value = String.format("UGX %.2f", calculatedState.netAmount))

                            HorizontalDivider(modifier = Modifier.padding(vertical = spacing.small), color = LightBackground)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Grand Total Payable", fontWeight = FontWeight.Bold, color = TextBlack, fontSize = 16.sp)
                                Text(text = String.format("UGX %.2f", calculatedState.finalTotalPayable), fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }

            CommonButton(
                text = "Confirm and Post Invoice",
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = spacing.medium)
            )
        }
    }
}

@Composable
fun CalculationSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextGrey, fontSize = 14.sp)
        Text(text = value, color = TextBlack, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Preview(showBackground = true)
@Composable
private fun InvoicePreviewScreenPreview() {
    B2CTheme {
        InvoicePreviewScreen(
            navController = rememberNavController(),
            rawSubTotal = 118000.0,
            selectedItems = listOf(
                SelectedItemState(1, "Movit Hair Gel", "MHG01", 2, 50000.0, 100000.0),
                SelectedItemState(2, "Orchid Soap", "OS002", 3, 6000.0, 18000.0)
            )
        )
    }
}
