package com.elitesoft.consumer.presentation.consumer

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.data.model.MonthlyReportItem
import com.elitesoft.consumer.ui.theme.White
import java.util.Calendar
import java.util.Locale

@Composable
fun ConsumerDashboardScreen(
    navController: NavController,
    viewModel: ConsumerDashboardViewModel = viewModel()
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val uiState by viewModel.uiState.collectAsState()
    var isYearMenuExpanded by remember { mutableStateOf(false) }

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val yearOptions = remember { (currentYear downTo currentYear - 5).toList() }

    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    fun formatCurrency(value: String?): String {
        if (value.isNullOrBlank()) return "0.00"
        val doubleValue = value.toDoubleOrNull() ?: 0.0
        return String.format(Locale.US, "%.2f", doubleValue)
    }

    Scaffold(
        topBar = {
            // FIXED: Set onBackClick = null to hide the back button icon container cleanly
            CommonAppBar(
                title = "Dashboard",
                onBackClick = null,
                trailingContent = {
                    IconButton(onClick = { viewModel.toggleFilterVisibility() }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Toggle Filters",
                            tint = White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        // FIXED: Removed the extra parent layout Box layer to clear top-to-bottom white gaps
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1565C0))
            }
        } else {
            val data = uiState.dashboardData
            val customer = data?.customerDetails
            val summary = data?.summary

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5))
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
                // EXPANDABLE FILTER BOX SECTION
                AnimatedVisibility(
                    visible = uiState.isFilterVisible,
                    enter = expandVertically(animationSpec = tween(300)),
                    exit = shrinkVertically(animationSpec = tween(300))
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Filter Options",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = "Select Reporting Year", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))

                            // Year Dropdown Trigger Box
                            Box {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFF0F0F0))
                                        .border(1.dp, Color(0xFFD9D9D9), RoundedCornerShape(6.dp))
                                        .clickable { isYearMenuExpanded = true }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = uiState.selectedYear.toString(),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black
                                    )
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }

                                DropdownMenu(
                                    expanded = isYearMenuExpanded,
                                    onDismissRequest = { isYearMenuExpanded = false },
                                    modifier = Modifier.fillMaxWidth(0.85f).background(Color.White)
                                ) {
                                    yearOptions.forEach { year ->
                                        DropdownMenuItem(
                                            text = { Text(text = year.toString(), color = Color.Black) },
                                            onClick = {
                                                viewModel.updateYear(year)
                                                isYearMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    viewModel.loadDashboard()
                                    viewModel.toggleFilterVisibility()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                            ) {
                                Text(text = "Apply Filters", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }

                // SHOP DETAILS CARD
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = customer?.customerName ?: "Loading Shop...",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = customer?.address?.ifEmpty { "Address Not Configured" } ?: "...",
                            fontSize = 16.sp,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        // STATISTICS SECTION
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DashboardInfoItem(
                                title = "Total Orders",
                                value = (summary?.totalOrders ?: 0).toString(),
                                icon = Icons.Outlined.ShoppingCart
                            )

                            DashboardInfoItem(
                                title = "Outstanding",
                                value = "UGX ${String.format(Locale.US, "%.2f", summary?.totalOutstandingAmount ?: 0.0)}",
                                icon = Icons.Outlined.Inventory2
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DashboardInfoItem(
                                title = "Invoice Value",
                                value = "UGX ${formatCurrency(summary?.totalInvoiceValue)}",
                                icon = Icons.Outlined.Payments
                            )

                            DashboardInfoItem(
                                title = "Net Amount",
                                value = "UGX ${formatCurrency(summary?.totalNetAmount)}",
                                icon = Icons.Outlined.Payments
                            )
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        Text(
                            text = "Order History Bar Chart (${summary?.year ?: ""})",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        val rawReport = data?.monthlyReport ?: emptyList()
                        DynamicBarChart(reportList = rawReport)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardInfoItem(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(modifier = Modifier.width(150.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF1565C0),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}

@Composable
fun DynamicBarChart(reportList: List<MonthlyReportItem>) {
    val allMonthsTemplate = listOf(
        Pair(1, "Jan"), Pair(2, "Feb"), Pair(3, "Mar"), Pair(4, "Apr"),
        Pair(5, "May"), Pair(6, "Jun"), Pair(7, "Jul"), Pair(8, "Aug"),
        Pair(9, "Sep"), Pair(10, "Oct"), Pair(11, "Nov"), Pair(12, "Dec")
    )

    val responseMap = reportList.associateBy { it.monthNumber }

    val normalizedList = allMonthsTemplate.map { (monthNum, monthName) ->
        responseMap[monthNum] ?: MonthlyReportItem(
            monthNumber = monthNum,
            monthName = monthName,
            totalOrders = 0,
            totalInvoiceValue = "0.00",
            totalNetAmount = "0.00"
        )
    }

    val maxValue = normalizedList.maxOfOrNull { it.totalOrders } ?: 1
    val safeMax = if (maxValue == 0) 1 else maxValue

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .border(width = 1.dp, color = Color.LightGray, shape = RoundedCornerShape(8.dp))
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        normalizedList.forEach { item ->
            val percentage = item.totalOrders.toFloat() / safeMax.toFloat()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.totalOrders.toString(),
                    fontSize = 10.sp,
                    color = if (item.totalOrders > 0) Color.Black else Color.Gray,
                    fontWeight = if (item.totalOrders > 0) FontWeight.Bold else FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(6.dp))

                val barHeight = (150 * percentage).dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(if (item.totalOrders > 0) barHeight else 2.dp)
                        .background(
                            color = if (item.totalOrders > 0) Color(0xFF3F7AE0) else Color(0xFFE0E0E0),
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                        )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.monthName.take(3),
                    fontSize = 10.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}