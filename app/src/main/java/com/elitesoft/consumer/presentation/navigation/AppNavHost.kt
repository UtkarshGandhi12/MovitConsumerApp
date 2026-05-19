package com.elitesoft.consumer.presentation.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.elitesoft.consumer.presentation.consumer.AddStockScreen

import com.elitesoft.consumer.presentation.consumer.ConsumerAccountScreen
import com.elitesoft.consumer.presentation.consumer.ConsumerDashboardScreen
import com.elitesoft.consumer.presentation.consumer.ConsumerMainScreen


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

    NavHost(
        navController = navController, startDestination = NavigationScreen.ConsumerMainScreen.route,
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

        composable(NavigationScreen.ConsumerAccountMenu.route) {
            ConsumerAccountScreen(navController)
        }
        composable(NavigationScreen.ConsumerDashboardScreen.route) {
            ConsumerDashboardScreen(navController)
        }
        composable(NavigationScreen.ConsumerMainScreen.route) {
            ConsumerMainScreen(navController)
        }
        composable(NavigationScreen.AddStockScreen.route) {
            AddStockScreen(navController)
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