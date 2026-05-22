package com.elitesoft.consumer.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elitesoft.consumer.presentation.complaint.ComplaintItem
import com.elitesoft.consumer.ui.theme.*

@Composable
fun CommonComplaintCard(
    item: ComplaintItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    // Mimics the horizontal background envelope shape with margins and custom outer padding
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 10.dp)
            .background(White, Shapes.medium)
            .border(1.dp, BorderLight, Shapes.medium)
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        // 1. Complaint Number Text Log
        Text(
            text = "Complaint No : ${item.complaintId}",
            fontFamily = Signika,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = TextBlack
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 2. Feedback Text Line Field Log
        Text(
            text = "Feedback : ${item.title}",
            fontFamily = Signika,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = TextBlack
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 3. Item Text Name Log
        Text(
            text = "Item : ${item.itemName}",
            fontFamily = Signika,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = TextBlack
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 4. Status Text Level Log Row
        val statusColor = when (item.status.lowercase()) {
            "pending" -> PrimaryBlue
            "approved", "resolved" -> SuccessGreen
            else -> TextGrey
        }

        Text(
            text = "Status : ${item.status}",
            fontFamily = Signika,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = statusColor
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FA)
@Composable
private fun CommonComplaintCardPreview() {
    B2CTheme {
        Box(modifier = Modifier.padding(Spacing.medium)) {
            CommonComplaintCard(
                item = ComplaintItem(
                    complaintId = "CMP123",
                    title = "Damaged Product",
                    itemName = "Movit Gel",
                    status = "Pending"
                ),
                onClick = {}
            )
        }
    }
}
