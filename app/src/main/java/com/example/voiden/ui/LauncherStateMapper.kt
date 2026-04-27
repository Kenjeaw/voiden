package com.example.voiden.ui

import com.example.voiden.data.model.AppInfo

internal data class LauncherPermissionState(
    val onboardingCompleted: Boolean,
    val mindfulApps: Set<String>,
    val usagePermissionGranted: Boolean,
    val showPermissionPrompt: Boolean
)

internal fun mapLauncherUiState(
    sortedApps: List<AppInfo>,
    query: String,
    favorites: Set<String>,
    visibleAppsSet: Set<String>,
    permissionState: LauncherPermissionState
): LauncherUiState {
    val visibleApps = sortedApps.filter { it.packageName in visibleAppsSet }

    val filteredApps = if (query.isBlank()) {
        visibleApps
    } else {
        visibleApps.filter { it.label.contains(query, ignoreCase = true) }
    }

    val favoriteApps = filteredApps.filter { it.packageName in favorites }
    val otherApps = filteredApps.filter { it.packageName !in favorites }

    return LauncherUiState(
        searchQuery = query,
        favorites = favorites,
        favoriteApps = favoriteApps,
        otherApps = otherApps,
        allApps = sortedApps,
        visibleAppsSet = visibleAppsSet,
        mindfulApps = permissionState.mindfulApps,
        usagePermissionGranted = permissionState.usagePermissionGranted,
        showPermissionPrompt = permissionState.showPermissionPrompt,
        onboardingCompleted = permissionState.onboardingCompleted,
        isLoading = false
    )
}
