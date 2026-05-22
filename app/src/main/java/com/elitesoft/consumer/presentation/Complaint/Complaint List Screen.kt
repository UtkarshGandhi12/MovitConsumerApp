package com.elitesoft.consumer.presentation.complaint

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.elitesoft.consumer.core.components.CommonAppBar
import com.elitesoft.consumer.core.components.CommonComplaintCard
import com.elitesoft.consumer.presentation.navigation.NavigationScreen
import com.elitesoft.consumer.ui.theme.*

@Composable
fun ComplaintListScreen(
    navController: NavController,
    viewModel: ComplaintViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    ComplaintListContent(
        uiState = uiState,
        onBackClick = { navController.popBackStack() },
        onSyncClick = { viewModel.syncComplaintsFromServer() },
        onAddClick = { navController.navigate(NavigationScreen.AddComplaintScreen.route) },
        onComplaintClick = { complaint ->
            // Handle complaint click if needed, e.g., navigate to details
            // navController.navigate("complaint_details/${complaint.complaintId}")
        }
    )
}

@Composable
fun ComplaintListContent(
    uiState: ComplaintUiState,
    onBackClick: () -> Unit,
    onSyncClick: () -> Unit,
    onAddClick: () -> Unit,
    onComplaintClick: (ComplaintItem) -> Unit
) {
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "Complaint Feedback",
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(onClick = onSyncClick) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync",
                            tint = White
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = PrimaryBlue,
                contentColor = White,
                shape = Shapes.large
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Complaint")
            }
        },
        containerColor = Color(0xFFF8F9FA)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = PrimaryBlue
                )
            } else if (uiState.complaints.isEmpty()) {
                Text(
                    text = "No Complaints found.",
                    style = AppTypography.bodyLarge.copy(color = TextGrey, fontSize = 18.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.large)
                        .align(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(Spacing.medium),
                    verticalArrangement = Arrangement.spacedBy(Spacing.medium)
                ) {
                    items(uiState.complaints) { complaint ->
                        CommonComplaintCard(
                            item = complaint,
                            onClick = { onComplaintClick(complaint) }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Complaint List - Populated State", showBackground = true)
@Composable
private fun ComplaintListScreenPopulatedPreview() {
    B2CTheme {
        ComplaintListContent(
            uiState = ComplaintUiState(
                complaints = listOf(
                    ComplaintItem(
                        complaintId = "CMP00231",
                        title = "Damaged outer packaging",
                        categoryName = "Movit Hair Care",
                        itemName = "Movit Gel 250g",
                        status = "Open"
                    ),
                    ComplaintItem(
                        complaintId = "CMP00212",
                        title = "Delayed item dropoff",
                        categoryName = "Predator Energy",
                        itemName = "Predator Can 330ml",
                        status = "Resolved"
                    )
                )
            ),
            onBackClick = {},
            onSyncClick = {},
            onAddClick = {},
            onComplaintClick = {}
        )
    }
}

@Preview(name = "Complaint List - Empty State", showBackground = true)
@Composable
private fun ComplaintListScreenEmptyPreview() {
    B2CTheme {
        ComplaintListContent(
            uiState = ComplaintUiState(complaints = emptyList()),
            onBackClick = {},
            onSyncClick = {},
            onAddClick = {},
            onComplaintClick = {}
        )
    }
}

@Preview(name = "Complaint List - Loading State", showBackground = true)
@Composable
private fun ComplaintListScreenLoadingPreview() {
    B2CTheme {
        ComplaintListContent(
            uiState = ComplaintUiState(isLoading = true),
            onBackClick = {},
            onSyncClick = {},
            onAddClick = {},
            onComplaintClick = {}
        )
    }
}
