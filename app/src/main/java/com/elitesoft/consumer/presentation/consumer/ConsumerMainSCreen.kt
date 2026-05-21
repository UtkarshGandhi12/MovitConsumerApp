package com.elitesoft.consumer.presentation.consumer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.elitesoft.consumer.core.utils.glassShadow
import com.elitesoft.consumer.ui.theme.AppTypography
import com.elitesoft.consumer.ui.theme.BrandRed
import com.elitesoft.consumer.ui.theme.TextBlack
import com.elitesoft.consumer.ui.theme.TextGrey
import com.elitesoft.consumer.ui.theme.White

sealed class ConsumerBottomNav(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Dashboard : ConsumerBottomNav(
        route = "dashboard",
        title = "Dashboard",
        icon = Icons.Default.Dashboard
    )

    object Transaction : ConsumerBottomNav(
        route = "transaction",
        title = "Transaction",
        icon = Icons.Default.ReceiptLong
    )
}

@Composable
fun ConsumerMainScreen(parentNavController: NavController) {

    val bottomNavController = rememberNavController()

    val bottomItems = listOf(
        ConsumerBottomNav.Dashboard,
        ConsumerBottomNav.Transaction
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            val barShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                // Custom NavigationBar container without the FAB
                NavigationBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .align(Alignment.BottomCenter)
                        .glassShadow(
                            color = Color(0xFF000000),
                            alpha = 0.08f,
                            shape = barShape,
                            shadowRadius = 24.dp,
                            offsetY = -8.dp
                        )
                        .clip(barShape),
                    containerColor = White,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp), // Symmetrical padding since FAB is gone
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bottomItems.forEach { item ->
                            val isSelected = currentRoute == item.route

                            ConsumerBottomNavItem(
                                icon = item.icon,
                                label = item.title,
                                isSelected = isSelected,
                                onClick = {
                                    bottomNavController.navigate(item.route) {
                                        popUpTo(bottomNavController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = bottomNavController,
            startDestination = ConsumerBottomNav.Dashboard.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(ConsumerBottomNav.Dashboard.route) {
                ConsumerDashboardScreen(parentNavController)
            }

            composable(ConsumerBottomNav.Transaction.route) {
                ConsumerAccountScreen(parentNavController)
            }
        }
    }
}

@Composable
private fun ConsumerBottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val iconColor = if (isSelected) BrandRed else TextGrey
    val textColor = if (isSelected) BrandRed else TextBlack

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(8.dp) // Added slight touch padding for better tap targets
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            style = AppTypography.bodyLarge.copy(lineHeight = 12.sp)
        )
    }
}