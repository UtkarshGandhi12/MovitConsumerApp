package com.elitesoft.consumer.presentation.consumer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.elitesoft.consumer.ui.theme.appSpacing

@Composable
fun ConsumerDashboardScreen(
    navController: NavController
) {

    val spacing = MaterialTheme.appSpacing
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {

        // SHOP DETAILS CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "XYZ Shop",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Trading Center, Kampala",
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Uganda",
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Outlined.Call,
                        contentDescription = null,
                        tint = Color(0xFF1565C0),
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "Phone No.: +256 987654321",
                        fontSize = 15.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // STATISTICS SECTION
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    DashboardInfoItem(
                        title = "Total Order",
                        value = "256",
                        icon = Icons.Outlined.ShoppingCart
                    )

                    DashboardInfoItem(
                        title = "Stock Capacity",
                        value = "1200",
                        icon = Icons.Outlined.Inventory2
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    DashboardInfoItem(
                        title = "Total Invoice",
                        value = "890",
                        icon = Icons.Outlined.Payments
                    )

                    DashboardInfoItem(
                        title = "Outstanding",
                        value = "450",
                        icon = Icons.Outlined.Payments
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Order History Bar Chart",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(18.dp))

                // SIMPLE BAR CHART
                SimpleBarChart()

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

    Column(
        modifier = Modifier.width(140.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF1565C0),
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = title,
                fontSize = 15.sp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}

@Composable
fun SimpleBarChart() {

    val chartData = listOf(
        Pair("Mar", 327),
        Pair("Apr", 1185),
        Pair("May", 5500),
        Pair("Jun", 14321),
        Pair("Jul", 16364),
        Pair("Aug", 11189),
        Pair("Sep", 15791)
    )

    val maxValue = chartData.maxOf { it.second }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {

        chartData.forEach { item ->

            val percentage = item.second.toFloat() / maxValue.toFloat()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {

                Text(
                    text = item.second.toString(),
                    fontSize = 11.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height((180 * percentage).dp)
                        .background(
                            Color(0xFF3F7AE0),
                            RoundedCornerShape(
                                topStart = 6.dp,
                                topEnd = 6.dp
                            )
                        )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.first,
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}