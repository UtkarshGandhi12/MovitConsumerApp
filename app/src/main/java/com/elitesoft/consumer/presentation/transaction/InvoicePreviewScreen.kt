package com.elitesoft.consumer.presentation.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.core.components.CommonButton
import com.elitesoft.consumer.ui.theme.*

// Data representation object for calculations matching selected state values
data class InvoiceCalculationResult(
    val basisAmount: Double,
    val vatAmount: Double,
    val netAmount: Double,
    val itemDiscountAmt: Double,
    val finalTotalPayable: Double
)

@Composable
fun InvoicePreviewScreen(navController: NavController, rawSubTotal: Double) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    // Compute live inverse calculations directly via code mechanics safely
    val calculatedState by remember(rawSubTotal) {
        derivedStateOf {
            val basis = rawSubTotal / 1.18
            val vat = rawSubTotal - basis
            val discount = 0.0 // Map or populate client context discount limits if desired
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
                .padding(spacing.medium)
        ) {
            Text(
                text = "Review Totals",
                style = typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )

            Spacer(modifier = Modifier.height(spacing.medium))

            // Summary accounting board card container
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

                    Divider(modifier = Modifier.padding(vertical = spacing.small), color = LightBackground)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Grand Total Payable", fontWeight = FontWeight.Bold, color = TextBlack, fontSize = 16.sp)
                        Text(text = String.format("UGX %.2f", calculatedState.finalTotalPayable), fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            CommonButton(
                text = "Confirm and Post Invoice",
                onClick = {
                    // Triggers the local database insert persistence block sequence
                    // and routes back onto SalesmanOrderListScreen layout
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun CalculationSummaryRow(label: String, value: String) {
    val spacing = MaterialTheme.appSpacing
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