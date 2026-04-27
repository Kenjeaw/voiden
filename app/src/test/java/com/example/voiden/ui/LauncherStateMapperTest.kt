package com.example.voiden.ui

import com.example.voiden.data.model.AppInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherStateMapperTest {

    @Test
    fun emptyStateMapsEmptyListsAndCarriesPermissionFields() {
        val state = mapLauncherUiState(
            sortedApps = emptyList(),
            query = "",
            favorites = emptySet(),
            visibleAppsSet = emptySet(),
            permissionState = LauncherPermissionState(
                onboardingCompleted = false,
                mindfulApps = setOf("pkg.mindful"),
                usagePermissionGranted = true,
                showPermissionPrompt = true
            )
        )

        assertEquals("", state.searchQuery)
        assertEquals(emptySet<String>(), state.favorites)
        assertEquals(emptyList<AppInfo>(), state.favoriteApps)
        assertEquals(emptyList<AppInfo>(), state.otherApps)
        assertEquals(emptyList<AppInfo>(), state.allApps)
        assertEquals(emptySet<String>(), state.visibleAppsSet)
        assertEquals(setOf("pkg.mindful"), state.mindfulApps)
        assertTrue(state.usagePermissionGranted)
        assertTrue(state.showPermissionPrompt)
        assertFalse(state.onboardingCompleted)
        assertFalse(state.isLoading)
    }

    @Test
    fun visibilitySetExcludesHiddenAppsBeforePartitioning() {
        val visible = AppInfo("pkg.visible", "Visible")
        val hiddenFavorite = AppInfo("pkg.hidden", "Hidden")

        val state = mapLauncherUiState(
            sortedApps = listOf(visible, hiddenFavorite),
            query = "",
            favorites = setOf("pkg.hidden"),
            visibleAppsSet = setOf("pkg.visible"),
            permissionState = defaultPermissionState()
        )

        assertEquals(listOf(visible, hiddenFavorite), state.allApps)
        assertEquals(setOf("pkg.visible"), state.visibleAppsSet)
        assertEquals(emptyList<AppInfo>(), state.favoriteApps)
        assertEquals(listOf(visible), state.otherApps)
    }

    @Test
    fun favoritesArePartitionedFromFilteredVisibleAppsPreservingSortedOrder() {
        val alpha = AppInfo("pkg.alpha", "Alpha")
        val beta = AppInfo("pkg.beta", "Beta")
        val gamma = AppInfo("pkg.gamma", "Gamma")

        val state = mapLauncherUiState(
            sortedApps = listOf(alpha, beta, gamma),
            query = "",
            favorites = setOf("pkg.gamma", "pkg.alpha"),
            visibleAppsSet = setOf("pkg.alpha", "pkg.beta", "pkg.gamma"),
            permissionState = defaultPermissionState()
        )

        assertEquals(listOf(alpha, gamma), state.favoriteApps)
        assertEquals(listOf(beta), state.otherApps)
    }

    @Test
    fun searchIsCaseInsensitiveLabelBasedAndAppliedBeforeFavoritePartitioning() {
        val alpha = AppInfo("pkg.alpha", "Alpha Notes")
        val beta = AppInfo("pkg.beta", "Beta Browser")
        val gamma = AppInfo("pkg.gamma", "Gamma Notes")

        val state = mapLauncherUiState(
            sortedApps = listOf(alpha, beta, gamma),
            query = "notes",
            favorites = setOf("pkg.beta", "pkg.gamma"),
            visibleAppsSet = setOf("pkg.alpha", "pkg.beta", "pkg.gamma"),
            permissionState = defaultPermissionState()
        )

        assertEquals(listOf(gamma), state.favoriteApps)
        assertEquals(listOf(alpha), state.otherApps)
    }

    private fun defaultPermissionState(): LauncherPermissionState {
        return LauncherPermissionState(
            onboardingCompleted = true,
            mindfulApps = emptySet(),
            usagePermissionGranted = false,
            showPermissionPrompt = false
        )
    }
}
