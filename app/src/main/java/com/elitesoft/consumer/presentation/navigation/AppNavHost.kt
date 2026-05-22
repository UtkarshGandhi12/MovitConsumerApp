package com.elitesoft.consumer.presentation.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.elitesoft.consumer.core.utils.PreferenceManager
import com.elitesoft.consumer.presentation.auth.LoginScreen
import com.elitesoft.consumer.presentation.complaint.AddComplaintScreen
import com.elitesoft.consumer.presentation.complaint.ComplaintListScreen
import com.elitesoft.consumer.presentation.complaint.ComplaintViewModel
import com.elitesoft.consumer.presentation.consumer.AddStockScreen

import com.elitesoft.consumer.presentation.consumer.ConsumerAccountScreen
import com.elitesoft.consumer.presentation.consumer.ConsumerDashboardScreen
import com.elitesoft.consumer.presentation.consumer.ConsumerMainScreen
import com.elitesoft.consumer.presentation.transaction.InvoicePreviewScreen
import com.elitesoft.consumer.presentation.transaction.OrderListScreen
import com.elitesoft.consumer.presentation.transaction.SelectedItemState
import com.elitesoft.consumer.presentation.transaction.TransactionMenuScreen


const val AUTH_GRAPH_ROUTE = "auth_graph"
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    navigator: Navigator
) {
    LaunchedEffect(Unit) {
        navigator.commands.collect { command ->
            when (command) {
                is NavigationCommand.Navigate -> {
                    navController.navigate(command.route)
                }

                is NavigationCommand.NavigateAndClear -> {
                    navController.navigate(command.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
    }
    val context = LocalContext.current
    val preferenceManager = remember { PreferenceManager(context) }

    NavHost(
        navController = navController, startDestination = NavigationScreen.ConsumerAccountMenu.route,
        // Forward: New screen slides in from right
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it })
        },
        // Forward: Old screen slides out to left
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { -it })
        },
        // Backward: New screen slides in from left
        popEnterTransition = {
            slideInHorizontally(initialOffsetX = { -it })
        },
        // Backward: Old screen slides out to right
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it })
        }) {

        composable(NavigationScreen.Login.route) {
            LoginScreen(navController)
        }
        composable(NavigationScreen.ConsumerAccountMenu.route) {
            ConsumerAccountScreen(navController)
        }
        composable(NavigationScreen.ConsumerDashboardScreen.route) {
            ConsumerDashboardScreen(navController)
        }
        composable(NavigationScreen.ConsumerMainScreen.route) {
            ConsumerMainScreen(navController)
        }
        composable(NavigationScreen.TransactionScreen.route) {
            TransactionMenuScreen(navController)
        }
        composable(NavigationScreen.OrderListScreen.route) {
            val loggedInCustomerId = preferenceManager.getCustomerId()

            OrderListScreen(
                navController = navController,
                customerId = loggedInCustomerId
            )
        }
        composable(
            route = "${NavigationScreen.AddStockScreen.route}/{customerCode}"
        ) { backStackEntry ->

            val customerCode =
                backStackEntry.arguments?.getString("customerCode") ?: ""

            AddStockScreen(
                navController = navController,
                customerCode = customerCode
            )
        }
        composable(
            route = "${NavigationScreen.InvoicePreviewScreen.route}/{rawSubTotal}",
            arguments = listOf(navArgument("rawSubTotal") { type = NavType.StringType })
        ) { backStackEntry ->
            val rawSubTotal = backStackEntry.arguments?.getString("rawSubTotal")?.toDoubleOrNull() ?: 0.0

            // Extract the saved array bundle safely
            val selectedItems = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<List<SelectedItemState>>("selected_items_key") ?: emptyList()

            InvoicePreviewScreen(
                navController = navController,
                rawSubTotal = rawSubTotal,
                selectedItems = selectedItems
            )
        }
        composable(NavigationScreen.ComplaintListScreen.route) {
            val complaintViewModel: ComplaintViewModel = hiltViewModel()


            ComplaintListScreen(
                navController = navController,
                viewModel = complaintViewModel
            )
        }
        composable(NavigationScreen.AddComplaintScreen.route) {
            val complaintViewModel: ComplaintViewModel = hiltViewModel()


            AddComplaintScreen(
                navController = navController,
                viewModel = complaintViewModel
            )
        }
    }
}
@Composable
inline fun <reified T : ViewModel> NavBackStackEntry.sharedViewModel(
    navController: NavHostController, graphRoute: String
): T {
    val parentEntry = remember(this) {
        navController.getBackStackEntry(graphRoute)
    }
    return hiltViewModel(parentEntry)
}