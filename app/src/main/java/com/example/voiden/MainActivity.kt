package com.example.voiden

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.voiden.ui.LauncherViewModel
import com.example.voiden.ui.components.UsageAccessBottomSheet
import com.example.voiden.ui.screens.AppPickerScreen
import com.example.voiden.ui.screens.LauncherScreen
import com.example.voiden.ui.screens.OnboardingScreen
import com.example.voiden.ui.screens.SettingsScreen
import com.example.voiden.ui.theme.VoidenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VoidenTheme {
                val viewModel: LauncherViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsState()
                val searchQuery by viewModel.searchQuery.collectAsState()

                var currentScreen by remember { mutableStateOf(Screen.Launcher) }

                // Refresh permission state on resume
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.refreshPermissionState()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                // Show permission prompt bottom sheet
                if (uiState.showPermissionPrompt) {
                    UsageAccessBottomSheet(
                        onDismiss = viewModel::dismissPermissionPrompt,
                        onEnable = viewModel::onPermissionPromptEnable
                    )
                }

                BackHandler(enabled = currentScreen == Screen.Launcher) {
                    // Consume back press on launcher screen - do nothing
                }

                BackHandler(enabled = currentScreen == Screen.Settings) {
                    currentScreen = Screen.Launcher
                }

                BackHandler(enabled = currentScreen == Screen.AppPicker) {
                    currentScreen = Screen.Settings
                }

                if (!uiState.onboardingCompleted && !uiState.isLoading) {
                    OnboardingScreen(
                        onComplete = {
                            viewModel.completeOnboarding()
                        }
                    )
                } else {
                    when (currentScreen) {
                        Screen.Launcher -> {
                            LauncherScreen(
                                uiState = uiState,
                                searchQuery = searchQuery,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onAppClick = viewModel::openApp,
                                onAddFavorite = viewModel::addFavorite,
                                onRemoveFavorite = viewModel::removeFavorite,
                                onRemoveApp = viewModel::removeVisibleApp,
                                onAddMindful = viewModel::addMindfulApp,
                                onRemoveMindful = viewModel::removeMindfulApp,
                                onSettingsClick = { currentScreen = Screen.Settings },
                                isFavorite = { packageName ->
                                    uiState.favoriteApps.any { it.packageName == packageName }
                                },
                                isMindful = { packageName ->
                                    uiState.mindfulApps.contains(packageName)
                                }
                            )
                        }
                        Screen.Settings -> {
                            SettingsScreen(
                                visibleAppsCount = uiState.visibleAppsSet.size,
                                usagePermissionGranted = uiState.usagePermissionGranted,
                                onBackClick = { currentScreen = Screen.Launcher },
                                onManageAppsClick = { currentScreen = Screen.AppPicker },
                                onOpenUsageSettings = {
                                    startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                                }
                            )
                        }
                        Screen.AppPicker -> {
                            AppPickerScreen(
                                allApps = uiState.allApps,
                                selectedApps = uiState.visibleAppsSet,
                                onSelectionChange = viewModel::setVisibleApps,
                                onBackClick = { currentScreen = Screen.Settings }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
    }
}

enum class Screen {
    Launcher,
    Settings,
    AppPicker
}
