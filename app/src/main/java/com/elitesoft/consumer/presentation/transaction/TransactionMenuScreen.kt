package com.elitesoft.consumer.presentation.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.presentation.navigation.NavigationScreen
import com.elitesoft.consumer.ui.theme.*

data class TransactionOption(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val iconColor: Color,
    val iconBgColor: Color,
    val route: String
)

@Composable
fun TransactionMenuScreen(parentNavController: NavController) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    val options = listOf(
        TransactionOption(
            title = "Order",
            description = "Place a new order and view history",
            icon = Icons.Default.ShoppingCart,
            iconColor = PrimaryBlue,
            iconBgColor = Color(0xFF0E3F2F),
            route = NavigationScreen.OrderListScreen.route // Fallback route or map to an order flow
        ),
        TransactionOption(
            title = "Stock Inquiry",
            description = "Check real-time stock balances & add items",
            icon = Icons.Default.Inventory,
            iconColor = PrimaryPurple,
            iconBgColor = PrimaryPurpleBg,
            route = NavigationScreen.AddStockScreen.route // Triggers your original AddStockScreen
        ),
        TransactionOption(
            title = "Complaint",
            description = "Raise issues or give feedback on shipments",
            icon = Icons.Default.Description,
            iconColor = BrandRed,
            iconBgColor = Color(0xFFFFEBEE),
            route = NavigationScreen.ConsumerAccountMenu.route // Fallback route or map to your complaints menu
        )
    )

    Scaffold(
        topBar = {
            CommonAppBar(
                title = "Transactions",
                onBackClick = { parentNavController.popBackStack() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(LightBackground)
                .padding(horizontal = spacing.medium, vertical = spacing.mediumLarge)
        ) {
            Text(
                text = "Select an Operation",
                style = typography.titleLarge,
                color = TextBlack,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(spacing.small))

            Text(
                text = "Choose from the transactions below to proceed with your workflow.",
                style = typography.bodyLarge,
                color = TextGrey,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(spacing.large))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(options.size) { index ->
                    val option = options[index]
                    TransactionMenuCard(
                        option = option,
                        onClick = {
                            parentNavController.navigate(option.route)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionMenuCard(
    option: TransactionOption,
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
            // Icon Placeholder matching ProductCard's styling language
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(spacing.small))
                    .background(option.iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = option.title,
                    tint = option.iconColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(spacing.medium))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    style = typography.titleMedium,
                    color = TextBlack,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = option.description,
                    style = typography.bodyMedium,
                    color = TextGrey,
                    lineHeight = 16.sp
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                tint = TextGrey,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}