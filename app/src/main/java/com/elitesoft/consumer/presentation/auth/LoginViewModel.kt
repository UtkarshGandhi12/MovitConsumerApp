package com.elitesoft.consumer.presentation.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elitesoft.consumer.core.utils.PreferenceManager
import com.elitesoft.consumer.data.model.SendOtpRequest
import com.elitesoft.consumer.data.model.VerifyOtpRequest
import com.elitesoft.consumer.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val otp: String = "",
    val isOtpSent: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val preferenceManager = PreferenceManager(application)
    private val apiService = RetrofitClient.apiService

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onOtpChange(otp: String) {
        _uiState.update { it.copy(otp = otp, errorMessage = null) }
    }

    fun sendOtp() {
        val email = _uiState.value.email
        if (email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your email") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val response = apiService.sendOtp(SendOtpRequest(email))
                if (response.isSuccessful && response.body()?.status == true) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOtpSent = true,
                            successMessage = response.body()?.message ?: "OTP Sent"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = response.body()?.message ?: "Failed to send OTP")
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Network Error: ${e.message}") }
            }
        }
    }

    fun verifyOtp(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.otp.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter the OTP") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val response = apiService.verifyOtp(VerifyOtpRequest(state.email, state.otp))
                if (response.isSuccessful && response.body()?.status == true) {

                    // 1. Save data to preferences
                    response.body()?.let {
                        preferenceManager.saveCustomerResponse(it)
                    }

                    _uiState.update { it.copy(isLoading = false) }

                    // 2. Trigger UI Navigation
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = response.body()?.message ?: "Invalid OTP")
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Network Error: ${e.message}") }
            }
        }
    }
}