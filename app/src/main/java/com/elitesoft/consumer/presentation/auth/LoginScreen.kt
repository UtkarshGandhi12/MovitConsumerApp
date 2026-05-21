package com.elitesoft.consumer.presentation.auth

import android.content.pm.PackageInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.elitesoft.consumer.R
import com.elitesoft.consumer.presentation.navigation.NavigationScreen
import com.elitesoft.consumer.ui.theme.*

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LoginContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onOtpChange = viewModel::onOtpChange,
        onActionClick = {
            if (uiState.isOtpSent) {
                viewModel.verifyOtp(
                    onSuccess = {
                        navController.navigate(NavigationScreen.ConsumerAccountMenu.route)
                    }
                )
            } else {
                viewModel.sendOtp()
            }
        }
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onActionClick: () -> Unit
) {
    val context = LocalContext.current
    var appVersion by remember { mutableStateOf("1.0") }

    LaunchedEffect(Unit) {
        try {
            val pInfo: PackageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            appVersion = pInfo.versionName ?: "1.0"
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PinkMovit)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().weight(3f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_movit_icon),
                contentDescription = "App Logo",
                modifier = Modifier.size(120.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(7f)
                .padding(start = 10.dp, end = 10.dp, bottom = 50.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = PinkLogin),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                        .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 16.dp)
                ) {

                    Text(
                        text = if (uiState.isOtpSent) "Verification" else "Login",
                        color = PinkText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )

                    Text(
                        text = if (uiState.isOtpSent) "Enter the OTP sent to your email" else "Enter your email to receive an OTP",
                        color = PinkText,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(start = 3.dp, top = 20.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Status Messages
                    uiState.errorMessage?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 3.dp, bottom = 8.dp)
                        )
                    }
                    uiState.successMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = SuccessGreen,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 3.dp, bottom = 8.dp)
                        )
                    }

                    // Email Input (Always visible, but disabled if OTP is sent)
                    CustomInputBox(
                        value = uiState.email,
                        onValueChange = onEmailChange,
                        hint = "Email",
                        iconRes = R.drawable.email,
                        isEnabled = !uiState.isOtpSent
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // OTP Input (Appears only after Email is sent)
                    AnimatedVisibility(visible = uiState.isOtpSent) {
                        CustomInputBox(
                            value = uiState.otp,
                            onValueChange = onOtpChange,
                            hint = "Enter OTP",
                            iconRes = R.drawable.shield, // Uses password shield style icon
                            isPassword = true
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Action Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(horizontal = 3.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (uiState.isLoading) ColorGrey else PinkText)
                            .clickable(enabled = !uiState.isLoading) { onActionClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        val btnText = when {
                            uiState.isLoading -> "Please wait..."
                            uiState.isOtpSent -> "Verify & Login"
                            else -> "Send OTP"
                        }
                        Text(
                            text = btnText,
                            color = ColorWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Footer
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(text = "Copyright @ EliteSale", color = PinkText, fontSize = 10.sp)
                        Text(text = "Build Version $appVersion", color = PinkText, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    iconRes: Int,
    isPassword: Boolean = false,
    isEnabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(horizontal = 3.dp)
            .background(if (isEnabled) ColorWhite else LightGray, RoundedCornerShape(8.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(2f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = PinkText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.width(2.dp).height(30.dp).background(ColorStroke))
        }

        Box(
            modifier = Modifier.weight(8f).fillMaxHeight(),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(text = hint, color = ColorText, fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                enabled = isEnabled,
                textStyle = TextStyle(color = ColorBlack, fontSize = 14.sp),
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}