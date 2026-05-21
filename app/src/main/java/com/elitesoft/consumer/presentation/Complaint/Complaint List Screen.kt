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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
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

    Scaffold(
        topBar = {
            CommonAppBar(
                title = "Complaint Feedback",
                onBackClick = { navController.popBackStack() },
                trailingContent = {
                    IconButton(onClick = { viewModel.syncComplaintsFromServer() }) {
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
                onClick = { navController.navigate(NavigationScreen.AddComplaintScreen.route) },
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
                // Equivalent to legacy txtNoContain display visibility toggle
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
                    items(uiState.complaints) { item ->
                        CommonComplaintCard(
                            complaintId = item.complaintId,
                            title = item.title,
                            status = item.status,
                            onClick = {
                                navController.navigate("complaint_details/${item.complaintId}")
                            }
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
        val complaintViewModel: ComplaintViewModel = hiltViewModel()
        ComplaintListScreen(
            navController = rememberNavController(),
            viewModel = complaintViewModel
        )
    }
}

@Preview(name = "Complaint List - Empty State", showBackground = true)
@Composable
fun ComplaintListScreenEmptyPreview() {
    B2CTheme {
        val complaintViewModel: ComplaintViewModel = hiltViewModel()
        ComplaintListScreen(
            navController = rememberNavController(),
            viewModel = complaintViewModel
        )
    }
}