package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppMode
import com.example.navigation.BakalaDestination
import com.example.ui.admin.AdminRootScreen
import com.example.ui.components.BakalaGlobalLoadingOverlay
import com.example.ui.components.BakalaTopModeBar
import com.example.ui.components.InvestorPitchGuideDialog
import com.example.ui.components.ShareRideDialog
import com.example.ui.components.SosEmergencyDialog
import com.example.ui.driver.DriverRootScreen
import com.example.ui.passenger.PassengerRootScreen
import com.example.ui.theme.BakalaObsidian
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.BakalaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true) {
                BakalaApp()
            }
        }
    }
}

@Composable
fun BakalaApp(viewModel: BakalaViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BakalaObsidian,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Screen View according to sealed BakalaDestination (Passenger, Driver, Admin)
            AnimatedContent(
                targetState = uiState.currentDestination,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "SealedDestinationTransition",
                modifier = Modifier.fillMaxSize()
            ) { destination ->
                when (destination) {
                    is BakalaDestination.Passenger -> {
                        PassengerRootScreen(
                            viewModel = viewModel,
                            uiState = uiState,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    is BakalaDestination.Driver -> {
                        DriverRootScreen(
                            viewModel = viewModel,
                            uiState = uiState,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    is BakalaDestination.Admin -> {
                        AdminRootScreen(
                            viewModel = viewModel,
                            uiState = uiState,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Top Floating Investor Mode Switcher Bar
            BakalaTopModeBar(
                currentMode = uiState.currentMode,
                onModeSelect = { viewModel.setAppMode(it) },
                onOpenGuide = { viewModel.togglePitchGuide(true) },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Global Branded Loading Overlay for smooth navigation transitions
            BakalaGlobalLoadingOverlay(
                visible = uiState.isNavigatingTransition,
                message = uiState.navigationLoadingMessage,
                targetMode = uiState.transitionTargetMode
            )

            // Dialogs
            if (uiState.isDemoPitchGuideOpen) {
                InvestorPitchGuideDialog(
                    onDismiss = { viewModel.togglePitchGuide(false) },
                    onSwitchMode = { viewModel.setAppMode(it) }
                )
            }

            if (uiState.showSosDialog) {
                SosEmergencyDialog(
                    onDismiss = { viewModel.toggleSosDialog(false) }
                )
            }

            if (uiState.showShareDialog) {
                ShareRideDialog(
                    ridePin = uiState.activeRide?.securityPin ?: "7394",
                    onDismiss = { viewModel.toggleShareDialog(false) }
                )
            }
        }
    }
}
