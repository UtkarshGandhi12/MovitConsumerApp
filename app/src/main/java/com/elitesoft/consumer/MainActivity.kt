package com.elitesoft.consumer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.navigation.compose.rememberNavController
import com.elitesoft.consumer.core.components.GradientBackground
import com.elitesoft.consumer.core.event.UiEventChannel
import com.elitesoft.consumer.main.MainViewModel
import com.elitesoft.consumer.presentation.navigation.AppNavHost
import com.elitesoft.consumer.presentation.navigation.Navigator
import com.elitesoft.consumer.ui.theme.B2CTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    @Inject
    lateinit var uiEventChannel: UiEventChannel
    @Inject
    lateinit var navigator: Navigator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            B2CTheme() {
                GradientBackground {
                    val navController = rememberNavController()

                    AppNavHost(
                        navController = navController,
                        navigator = navigator,
                    )
                }
            }
        }
    }
}