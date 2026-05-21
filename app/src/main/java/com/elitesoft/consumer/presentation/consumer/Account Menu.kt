package com.elitesoft.consumer.presentation.consumer

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.elitesoft.consumer.core.utils.PreferenceManager
import com.elitesoft.consumer.presentation.navigation.NavigationScreen
import com.elitesoft.consumer.ui.theme.appSpacing

data class AccountGridItem(
    val title: String,
    val icon: ImageVector,
    val iconTint: Color
)

data class MenuCategory(
    val title: String,
    val items: List<AccountGridItem>
)

@Composable
fun ConsumerAccountScreen(navController: NavController) {

    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography
    val scrollState = rememberScrollState()

    val accountDetails = listOf(
        AccountGridItem("Dashboard", Icons.Outlined.WorkOutline, Color(0xFF6A4CC3)),
        AccountGridItem("AIF Portfolio", Icons.Outlined.BusinessCenter, Color(0xFF6A4CC3)),
        AccountGridItem("Transaction History", Icons.Outlined.PieChartOutline, Color(0xFFD94B64)),
        AccountGridItem("Transact", Icons.Outlined.CurrencyRupee, Color(0xFFD94B64)),
        AccountGridItem("NAV", Icons.Outlined.ShowChart, Color(0xFFB57A28)),
        AccountGridItem("IDCW", Icons.Outlined.VolunteerActivism, Color(0xFF3AA76D)),
        AccountGridItem("Statements", Icons.Outlined.ReceiptLong, Color(0xFF3AA76D)),
        AccountGridItem("SIP Calendar", Icons.Outlined.CalendarMonth, Color(0xFF6B6B6B))
    )

    val personalDetails = listOf(
        AccountGridItem("Join NPS", Icons.Outlined.PersonAddAlt, Color(0xFF6A4CC3)),
        AccountGridItem("Link Family Folios", Icons.Outlined.CopyAll, Color(0xFF6A4CC3)),
        AccountGridItem("Pause/Cancel\nSystematic\nTransactions", Icons.Outlined.Cancel, Color(0xFFD94B64)),
        AccountGridItem("Notifications", Icons.Outlined.NotificationsNone, Color(0xFFD94B64))
    )

    val customerSupport = listOf(
        AccountGridItem("KOTM", Icons.Outlined.Print, Color(0xFFB57A28)),
        AccountGridItem("Rate Us", Icons.Outlined.StarBorder, Color(0xFF3AA76D)),
        AccountGridItem("Invite Friends", Icons.Outlined.Share, Color(0xFF2C7FB8)),
        AccountGridItem("InApp Rating", Icons.Outlined.RateReview, Color(0xFF9B4D5D))
    )

    val categories = listOf(
        MenuCategory("Account Details", accountDetails),
        MenuCategory("Personal Details", personalDetails),
        MenuCategory("Customer Support", customerSupport)
    )
    val context = LocalContext.current
    val preferenceManager = remember { PreferenceManager(context) }
    val customer = preferenceManager.getCustomerResponse()
    BackHandler {
        (context as? Activity)?.finish()
    }
    Column(
        modifier = Modifier
            .fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .background(Color(0xFFF7F7F7))
            .verticalScroll(scrollState)
    ) {

        // TOP SECTION
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = spacing.mediumLarge, vertical = spacing.mediumLarge)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column {
                    customer?.data?.email?.let {
                        Text(
                            text = it,
                            style = typography.titleLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.small))

                    Text(
                        text = "Version : 4.5.188",
                        style = typography.bodyLarge,
                        color = Color.Gray
                    )
                }


            }

            Spacer(modifier = Modifier.height(spacing.large))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Change Language",
                    style = typography.bodyLarge.copy(fontSize = 18.sp)
                )

                Box(
                    modifier = Modifier
                        .background(
                            Color(0xFFE6E6E6),
                            RoundedCornerShape(spacing.medium)
                        )
                        .padding(horizontal = spacing.mediumLarge, vertical = spacing.mediumSmall)
                ) {
                    Text(
                        text = "English",
                        style = typography.bodyLarge.copy(fontSize = 18.sp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.small))

        // ITERATE OVER CATEGORIES
        categories.forEach { category ->

            // TITLE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = spacing.medium),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.title,
                    style = typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.Gray
                )
            }

            // CHUNKED GRID ITEMS
            val rows = category.items.chunked(3)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                rows.forEachIndexed { index, rowItems ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (i in 0 until 3) {
                            if (i < rowItems.size) {
                                val item = rowItems[i]
                                MenuItemComposable(
                                    title = item.title,
                                    icon = item.icon,
                                    iconTint = item.iconTint,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (item.title == "Transact") {
                                        navController.navigate(NavigationScreen.TransactionScreen.route)
                                    }
                                    if (item.title == "Dashboard") {
                                        navController.navigate(NavigationScreen.ConsumerDashboardScreen.route)
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    if (index < rows.size - 1) {
                        HorizontalDivider(
                            color = Color(0xFFE2E2E2),
                            thickness = 1.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.small))
        }
    }
}

@Composable
fun MenuItemComposable(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.typography

    Column(
        modifier = modifier
            .height(180.dp)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(74.dp)
                .shadow(
                    elevation = spacing.extraSmall,
                    shape = CircleShape
                )
                .background(
                    Color.White,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        Text(
            text = title,
            style = typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = spacing.small)
        )
    }
}