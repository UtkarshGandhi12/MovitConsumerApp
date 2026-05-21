package com.elitesoft.consumer.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elitesoft.consumer.ui.theme.AppTypography
import com.elitesoft.consumer.ui.theme.Spacing
import com.elitesoft.consumer.ui.theme.White
import com.elitesoft.consumer.ui.theme.mediumTitle

// COLORS ACCORDING TO YOUR SCREENSHOT
val AppBarDark = Color(0xFF171735)
val ButtonBlue = Color(0xFF3746B7)
val ButtonBlueDark = Color(0xFF2C389A)
val BorderGrey = Color(0xFFD8D8D8)

@Preview(showBackground = true)
@Composable
fun CommonAppBarPreview() {

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        CommonAppBar(
            title = "Add Stock",
            onBackClick = {}
        )

        CommonAppBar(
            title = "My Orders",
            onBackClick = {},
            trailingContent = {

                Text(
                    text = "Save",
                    color = White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        )
    }
}

@Composable
fun CommonAppBar(
    modifier: Modifier = Modifier,
    title: String,
    applyStatusBarPadding: Boolean = true,
    componentHeight: Dp = 58.dp,
    onBackClick: (() -> Unit)? = null, // FIXED: Changed to optional nullable callback
    trailingContent: @Composable (BoxScope.() -> Unit)? = null
) {
    val spacing = Spacing

    Surface(
        modifier = modifier.fillMaxWidth().then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier),
        color = AppBarDark,
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(componentHeight)
                .padding(horizontal = spacing.medium),
            contentAlignment = Alignment.Center
        ) {
            // FIXED: Only render the back button container if onBackClick is explicitly provided
            if (onBackClick != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // TITLE
            Text(
                text = title,
                color = White,
                style = AppTypography.mediumTitle.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            // TRAILING
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .defaultMinSize(minWidth = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                trailingContent?.invoke(this)
            }
        }
    }
}