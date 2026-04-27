package com.example.voiden.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.Stable
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.voiden.data.model.AppInfo
import com.example.voiden.data.repository.AppRepository
import com.example.voiden.data.repository.PreferencesRepository
import com.example.voiden.data.repository.UsageStatsHelper
import com.example.voiden.receiver.PackageChangeReceiver
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale

private data class PermissionState(
    val onboardingCompleted: Boolean,
    val mindfulApps: Set<String>,
    val usagePermissionGranted: Boolean,
    val showPermissionPrompt: Boolean
)

@Stable
data class LauncherUiState(
    val searchQuery: String = "",
    val favorites: Set<String> = emptySet(),
    val favoriteApps: List<AppInfo> = emptyList(),
    val otherApps: List<AppInfo> = emptyList(),
    val allApps: List<AppInfo> = emptyList(),
    val visibleAppsSet: Set<String> = emptySet(),
    val mindfulApps: Set<String> = emptySet(),
    val usagePermissionGranted: Boolean = false,
    val showPermissionPrompt: Boolean = false,
    val onboardingCompleted: Boolean = true,
    val isLoading: Boolean = true
)

@OptIn(FlowPreview::class)
class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepository = AppRepository(application)
    private val preferencesRepository = PreferencesRepository(application)
    private val usageStatsHelper = UsageStatsHelper(application)
    private val collator: Collator = Collator.getInstance(Locale.getDefault())

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _sortedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showPermissionPrompt = MutableStateFlow(false)
    private val _usagePermissionGranted = MutableStateFlow(false)

    private val refreshReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            refreshApps(forceRefresh = true)
        }
    }

    init {
        val filter = IntentFilter(PackageChangeReceiver.ACTION_REFRESH_APPS)
        ContextCompat.registerReceiver(
            application,
            refreshReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        refreshApps()
        refreshPermissionState()
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        _sortedApps,
        _searchQuery.debounce(150),
        preferencesRepository.favoritesFlow,
        preferencesRepository.visibleAppsFlow,
        combine(
            preferencesRepository.onboardingCompletedFlow,
            preferencesRepository.mindfulAppsFlow,
            _usagePermissionGranted,
            _showPermissionPrompt
        ) { onboardingCompleted, mindfulApps, usagePermissionGranted, showPermissionPrompt ->
            PermissionState(
                onboardingCompleted,
                mindfulApps,
                usagePermissionGranted,
                showPermissionPrompt
            )
        }
    ) { sortedApps, query, favorites, visibleAppsSet, permState ->
        val visibleApps = sortedApps.filter { it.packageName in visibleAppsSet }

        val filteredApps = if (query.isBlank()) {
            visibleApps
        } else {
            visibleApps.filter { it.label.contains(query, ignoreCase = true) }
        }

        val favoriteApps = filteredApps.filter { it.packageName in favorites }
        val otherApps = filteredApps.filter { it.packageName !in favorites }

        LauncherUiState(
            searchQuery = query,
            favorites = favorites,
            favoriteApps = favoriteApps,
            otherApps = otherApps,
            allApps = sortedApps,
            visibleAppsSet = visibleAppsSet,
            mindfulApps = permState.mindfulApps,
            usagePermissionGranted = permState.usagePermissionGranted,
            showPermissionPrompt = permState.showPermissionPrompt,
            onboardingCompleted = permState.onboardingCompleted,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LauncherUiState()
    )

    fun refreshApps(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (forceRefresh) {
                appRepository.invalidateCache()
            }
            val apps = appRepository.getLaunchableApps(forceRefresh)
            _allApps.value = apps
            _sortedApps.value = apps.sortedWith { a, b -> collator.compare(a.label, b.label) }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openApp(packageName: String, appLabel: String? = null) {
        viewModelScope.launch {
            val isMindful = preferencesRepository.isMindfulApp(packageName)
            if (isMindful && appLabel != null) {
                preferencesRepository.incrementOpenCount(packageName)
                preferencesRepository.setLastOpenTimestamp(packageName, System.currentTimeMillis())
                appRepository.openPauseScreen(packageName, appLabel)
            } else {
                appRepository.openApp(packageName)
            }
        }
    }

    fun addFavorite(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.addFavorite(packageName)
        }
    }

    fun removeFavorite(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.removeFavorite(packageName)
        }
    }

    fun addVisibleApp(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.addVisibleApp(packageName)
        }
    }

    fun removeVisibleApp(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.removeVisibleApp(packageName)
        }
    }

    fun setVisibleApps(packageNames: Set<String>) {
        viewModelScope.launch {
            preferencesRepository.setVisibleApps(packageNames)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
        }
    }

    fun isFavorite(packageName: String, favorites: Set<String>? = null): Boolean {
        return favorites?.contains(packageName) ?: false
    }

    fun addMindfulApp(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.addMindfulApp(packageName)
            // Check if should show permission prompt
            if (preferencesRepository.shouldShowPermissionPrompt()) {
                _showPermissionPrompt.value = true
            }
        }
    }

    fun removeMindfulApp(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.removeMindfulApp(packageName)
        }
    }

    fun refreshPermissionState() {
        viewModelScope.launch {
            val granted = usageStatsHelper.hasUsageStatsPermission()
            _usagePermissionGranted.value = granted
            preferencesRepository.setUsagePermissionGranted(granted)
        }
    }

    fun dismissPermissionPrompt() {
        viewModelScope.launch {
            _showPermissionPrompt.value = false
            preferencesRepository.setUsagePermissionPromptShown(true)
        }
    }

    fun onPermissionPromptEnable() {
        viewModelScope.launch {
            _showPermissionPrompt.value = false
            preferencesRepository.setUsagePermissionPromptShown(true)
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            getApplication<Application>().unregisterReceiver(refreshReceiver)
        } catch (e: Exception) {
            // Receiver might not be registered
        }
    }
}
