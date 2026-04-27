package com.example.voiden.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "voiden_preferences")

class PreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val FAVORITES = stringSetPreferencesKey("favorites")
        val VISIBLE_APPS = stringSetPreferencesKey("visible_apps")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val MINDFUL_APPS = stringSetPreferencesKey("mindful_apps")
        val DAILY_OPEN_COUNTS = stringPreferencesKey("daily_open_counts")
        val LAST_OPEN_TIMESTAMPS = stringPreferencesKey("last_open_timestamps")
        val LAST_RESET_DATE = longPreferencesKey("last_reset_date")
        val USAGE_PERMISSION_GRANTED = booleanPreferencesKey("usage_permission_granted")
        val USAGE_PERMISSION_PROMPT_SHOWN = booleanPreferencesKey("usage_permission_prompt_shown")
    }

    val favoritesFlow: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.FAVORITES] ?: emptySet()
    }

    val visibleAppsFlow: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.VISIBLE_APPS] ?: emptySet()
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
    }

    suspend fun addFavorite(packageName: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[PreferencesKeys.FAVORITES] ?: emptySet()
            preferences[PreferencesKeys.FAVORITES] = currentFavorites + packageName
        }
    }

    suspend fun removeFavorite(packageName: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[PreferencesKeys.FAVORITES] ?: emptySet()
            preferences[PreferencesKeys.FAVORITES] = currentFavorites - packageName
        }
    }

    suspend fun addVisibleApp(packageName: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.VISIBLE_APPS] ?: emptySet()
            preferences[PreferencesKeys.VISIBLE_APPS] = current + packageName
        }
    }

    suspend fun removeVisibleApp(packageName: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.VISIBLE_APPS] ?: emptySet()
            preferences[PreferencesKeys.VISIBLE_APPS] = current - packageName
            val currentFavorites = preferences[PreferencesKeys.FAVORITES] ?: emptySet()
            preferences[PreferencesKeys.FAVORITES] = currentFavorites - packageName
        }
    }

    suspend fun setVisibleApps(packageNames: Set<String>) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VISIBLE_APPS] = packageNames
        }
    }

    suspend fun clearPackage(packageName: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[PreferencesKeys.FAVORITES] ?: emptySet()
            val currentVisible = preferences[PreferencesKeys.VISIBLE_APPS] ?: emptySet()
            preferences[PreferencesKeys.FAVORITES] = currentFavorites - packageName
            preferences[PreferencesKeys.VISIBLE_APPS] = currentVisible - packageName
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = completed
        }
    }

    // Mindful apps
    val mindfulAppsFlow: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.MINDFUL_APPS] ?: emptySet()
    }

    suspend fun addMindfulApp(packageName: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.MINDFUL_APPS] ?: emptySet()
            preferences[PreferencesKeys.MINDFUL_APPS] = current + packageName
        }
    }

    suspend fun removeMindfulApp(packageName: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.MINDFUL_APPS] ?: emptySet()
            preferences[PreferencesKeys.MINDFUL_APPS] = current - packageName
        }
    }

    suspend fun isMindfulApp(packageName: String): Boolean {
        return mindfulAppsFlow.first().contains(packageName)
    }

    // Daily open counts
    private fun parseOpenCounts(data: String?): MutableMap<String, Int> {
        if (data.isNullOrBlank()) return mutableMapOf()
        return data.split(";")
            .filter { it.isNotBlank() }
            .mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
            }
            .toMap()
            .toMutableMap()
    }

    private fun serializeOpenCounts(counts: Map<String, Int>): String {
        return counts.entries.joinToString(";") { "${it.key}=${it.value}" }
    }

    private fun parseTimestamps(data: String?): MutableMap<String, Long> {
        if (data.isNullOrBlank()) return mutableMapOf()
        return data.split(";")
            .filter { it.isNotBlank() }
            .mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) parts[0] to (parts[1].toLongOrNull() ?: 0L) else null
            }
            .toMap()
            .toMutableMap()
    }

    private fun serializeTimestamps(timestamps: Map<String, Long>): String {
        return timestamps.entries.joinToString(";") { "${it.key}=${it.value}" }
    }

    private suspend fun checkAndResetDaily() {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { preferences ->
            val lastReset = preferences[PreferencesKeys.LAST_RESET_DATE] ?: 0L
            if (lastReset < today) {
                preferences[PreferencesKeys.DAILY_OPEN_COUNTS] = ""
                preferences[PreferencesKeys.LAST_RESET_DATE] = today
            }
        }
    }

    suspend fun incrementOpenCount(packageName: String) {
        checkAndResetDaily()
        context.dataStore.edit { preferences ->
            val counts = parseOpenCounts(preferences[PreferencesKeys.DAILY_OPEN_COUNTS])
            counts[packageName] = (counts[packageName] ?: 0) + 1
            preferences[PreferencesKeys.DAILY_OPEN_COUNTS] = serializeOpenCounts(counts)
        }
    }

    suspend fun getOpenCount(packageName: String): Int {
        checkAndResetDaily()
        val data = context.dataStore.data.first()[PreferencesKeys.DAILY_OPEN_COUNTS]
        return parseOpenCounts(data)[packageName] ?: 0
    }

    suspend fun setLastOpenTimestamp(packageName: String, timestamp: Long) {
        context.dataStore.edit { preferences ->
            val timestamps = parseTimestamps(preferences[PreferencesKeys.LAST_OPEN_TIMESTAMPS])
            timestamps[packageName] = timestamp
            preferences[PreferencesKeys.LAST_OPEN_TIMESTAMPS] = serializeTimestamps(timestamps)
        }
    }

    suspend fun getLastOpenTimestamp(packageName: String): Long? {
        val data = context.dataStore.data.first()[PreferencesKeys.LAST_OPEN_TIMESTAMPS]
        return parseTimestamps(data)[packageName]
    }

    // Usage permission tracking
    val usagePermissionGrantedFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.USAGE_PERMISSION_GRANTED] ?: false
    }

    val usagePermissionPromptShownFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.USAGE_PERMISSION_PROMPT_SHOWN] ?: false
    }

    suspend fun setUsagePermissionGranted(granted: Boolean) {
        context.dataStore.edit { preferences ->
            val wasGranted = preferences[PreferencesKeys.USAGE_PERMISSION_GRANTED] ?: false
            preferences[PreferencesKeys.USAGE_PERMISSION_GRANTED] = granted
            // If permission was revoked, allow re-prompt
            if (wasGranted && !granted) {
                preferences[PreferencesKeys.USAGE_PERMISSION_PROMPT_SHOWN] = false
            }
        }
    }

    suspend fun setUsagePermissionPromptShown(shown: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.USAGE_PERMISSION_PROMPT_SHOWN] = shown
        }
    }

    suspend fun shouldShowPermissionPrompt(): Boolean {
        val data = context.dataStore.data.first()
        val granted = data[PreferencesKeys.USAGE_PERMISSION_GRANTED] ?: false
        val promptShown = data[PreferencesKeys.USAGE_PERMISSION_PROMPT_SHOWN] ?: false
        return !granted && !promptShown
    }
}
