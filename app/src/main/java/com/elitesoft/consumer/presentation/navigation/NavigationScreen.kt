package com.elitesoft.consumer.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import com.elitesoft.consumer.R

sealed class NavigationScreen(
    val route: String,
    @StringRes val title: Int = R.string.app_name,
    val navIcon: (@Composable () -> Unit) = {
        Icon(
            Icons.Filled.Home, contentDescription = "home"
        )
    },
    val objectName: String = "",
    val objectPath: String = ""
) {


    data object Login : NavigationScreen("Login")
    data object ConsumerAccountMenu : NavigationScreen("Consumer Account Menu")
    data object ConsumerDashboardScreen : NavigationScreen("Consumer Dashboard Screen")
    data object ConsumerMainScreen : NavigationScreen("Consumer Main Screen")
    data object TransactionScreen : NavigationScreen("Transaction Screen")
    data object OrderListScreen : NavigationScreen("Order List Screen")
    data object AddStockScreen : NavigationScreen("Add_stock_screen")
    data object InvoicePreviewScreen : NavigationScreen("Invoice Preview Screen")
    data object ComplaintListScreen : NavigationScreen("Complaint List Screen")
    data object AddComplaintScreen : NavigationScreen("Add Complaint Screen")


}
