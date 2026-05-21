package com.elitesoft.consumer.presentation.transaction

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.data.model.RouteOrderData
import com.elitesoft.consumer.presentation.navigation.NavigationScreen
import com.elitesoft.consumer.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OrderListScreen(
    navController: NavController,
    customerId: String,
    viewModel: OrderListViewModel = viewModel()
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsState()

    val calendar = remember { Calendar.getInstance() }
    val dateFormatter = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    // Initialize network configuration bindings on runtime launch safely
    LaunchedEffect(key1 = customerId) {
        viewModel.initScreen(customerId)
    }

    // Reactively surface backend notifications to users
    LaunchedEffect(key1 = uiState.errorMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    fun showDatePicker(onDateSelected: (String) -> Unit) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                onDateSelected(dateFormatter.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        topBar = {
            CommonAppBar(
                title = "Order History ($customerId)",
                onBackClick = { navController.popBackStack() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("${NavigationScreen.AddStockScreen.route}/$customerId")
                },
                containerColor = PrimaryBlue,
                contentColor = White,
                shape = RoundedCornerShape(spacing.medium)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add New Order")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(LightBackground)
                .padding(horizontal = spacing.medium)
        ) {
            // Action Panel Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.small),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Orders",
                    style = typography.titleMedium,
                    color = TextBlack,
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.toggleFilterVisibility() }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Toggle Filters",
                            tint = if (uiState.isFilterVisible) PrimaryBlue else TextBlack
                        )
                    }

                    TextButton(
                        onClick = { viewModel.fetchOrders() },
                        colors = ButtonDefaults.textButtonColors(contentColor = PrimaryBlue)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Sync", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Sync", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Expandable Date Filter Box Layout
            AnimatedVisibility(
                visible = uiState.isFilterVisible,
                enter = expandVertically(animationSpec = tween(300)),
                exit = shrinkVertically(animationSpec = tween(300))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = spacing.medium)
                        .background(White, RoundedCornerShape(spacing.medium))
                        .border(width = 1.dp, color = Color(0xFFE0E0E0), shape = RoundedCornerShape(spacing.medium))
                        .padding(spacing.medium)
                ) {
                    Text(text = "Select Delivery Window", style = typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextBlack)
                    Spacer(modifier = Modifier.height(spacing.small))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.small)
                    ) {
                        DateSelectorField(
                            label = "From Date",
                            currentValue = uiState.fromDate,
                            modifier = Modifier.weight(1f),
                            onClick = { showDatePicker { viewModel.updateFromDate(it) } }
                        )

                        DateSelectorField(
                            label = "To Date",
                            currentValue = uiState.toDate,
                            modifier = Modifier.weight(1f),
                            onClick = { showDatePicker { viewModel.updateToDate(it) } }
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.medium))

                    // Row holding Apply and Reset logic triggers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.small)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.resetFilters() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(spacing.small),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextGrey)
                        ) {
                            Text(text = "Reset", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { viewModel.fetchOrders() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(spacing.small),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue, contentColor = White)
                        ) {
                            Text(text = "Apply", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Main Content Area matching design language schemas
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryBlue)
                }
            } else if (uiState.ordersList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No orders found for this timeframe.", style = typography.bodyMedium, color = TextGrey)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.medium),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.ordersList) { orderData ->
                        SalesOrderRowItem(orderData = orderData)
                    }
                }
            }
        }
    }
}

@Composable
fun SalesOrderRowItem(orderData: RouteOrderData) {
    val spacing = MaterialTheme.appSpacing
    val header = orderData.header

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(spacing.medium),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(spacing.medium)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = header.orderNumber, fontWeight = FontWeight.Bold, color = TextBlack, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "Date: ${header.orderDate}", color = TextGrey, fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "UGX ${header.totalInvoiceValue}", fontWeight = FontWeight.Bold, color = PrimaryPurple, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = header.status.uppercase(Locale.getDefault()),
                        color = if (header.status.equals("approved", ignoreCase = true)) Color(0xFF2E7D32) else Color(0xFFE65100),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = spacing.small), color = LightBackground)
            orderData.details.take(2).forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "${item.quantity}x ${item.materialName}", color = TextGrey, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Text(text = "UGX ${item.lineTotal}", color = TextBlack, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
            if (orderData.details.size > 2) {
                Text(
                    text = "+ ${orderData.details.size - 2} more products",
                    color = PrimaryBlue,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun DateSelectorField(
    label: String,
    currentValue: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val spacing = MaterialTheme.appSpacing

    Column(modifier = modifier) {
        Text(text = label, fontSize = 12.sp, color = TextGrey, modifier = Modifier.padding(bottom = 4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(spacing.small))
                .background(LightBackground)
                .border(width = 1.dp, color = Color(0xFFD9D9D9), shape = RoundedCornerShape(spacing.small))
                .clickable { onClick() }
                .padding(horizontal = spacing.small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = currentValue.ifEmpty { "YYYY-MM-DD" },
                fontSize = 13.sp,
                color = if (currentValue.isEmpty()) TextGrey else TextBlack,
                fontWeight = FontWeight.Medium
            )
            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = "Select Date", tint = PrimaryPurple, modifier = Modifier.size(18.dp))
        }
    }
}