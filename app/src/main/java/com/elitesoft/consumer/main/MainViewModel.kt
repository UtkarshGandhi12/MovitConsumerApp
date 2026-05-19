package com.elitesoft.consumer.main

import androidx.lifecycle.viewModelScope
import com.elitesoft.consumer.core.components.BaseViewModel
import com.elitesoft.consumer.core.event.UiEventChannel
import com.elitesoft.consumer.presentation.navigation.NavigationScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    uiEventChannel: UiEventChannel
) : BaseViewModel(uiEventChannel) {


    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()


    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    init {
        checkUserSession()
    }

    private fun checkUserSession() {
        viewModelScope.launch {
            try {
                delay(1000)
                _startDestination.value = NavigationScreen.ConsumerDashboardScreen.route
            } catch (e: Exception) {
                // Fallback to login on error
            } finally {
                // 3. Stop the loading state to dismiss the splash screen
                _isLoading.value = false
            }
        }
    }
}