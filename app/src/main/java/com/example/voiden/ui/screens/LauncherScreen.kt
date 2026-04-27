package com.example.voiden.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.voiden.data.model.AppInfo
import com.example.voiden.ui.LauncherUiState
import com.example.voiden.ui.components.AppActionSheet
import com.example.voiden.ui.components.AppRow
import com.example.voiden.ui.components.LauncherTopBar
import com.example.voiden.ui.components.SearchBar
import com.example.voiden.ui.components.SectionHeader
import com.example.voiden.ui.theme.Spacing16
import com.example.voiden.ui.theme.Spacing24
import com.example.voiden.ui.theme.Spacing32
import com.example.voiden.ui.theme.Spacing48
import com.example.voiden.ui.theme.Spacing8

@Composable
fun LauncherScreen(
    uiState: LauncherUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (String, String) -> Unit,
    onAddFavorite: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onRemoveApp: (String) -> Unit,
    onAddMindful: (String) -> Unit,
    onRemoveMindful: (String) -> Unit,
    onSettingsClick: () -> Unit,
    isFavorite: (String) -> Boolean,
    isMindful: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var selectedApp by remember { mutableStateOf<AppInfo?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Spacer(modifier = Modifier.height(Spacing48))

        LauncherTopBar(onSettingsClick = onSettingsClick)

        SearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = Spacing32)
        ) {
            if (uiState.favoriteApps.isNotEmpty() && searchQuery.isBlank()) {
                item {
                    SectionHeader(title = "Favorites")
                }
                items(
                    items = uiState.favoriteApps,
                    key = { "fav_${it.packageName}" }
                ) { app ->
                    AppRow(
                        appInfo = app,
                        onClick = { onAppClick(app.packageName, app.label) },
                        onLongClick = { selectedApp = app },
                        onMenuClick = { selectedApp = app }
                    )
                }
                item {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = Spacing24, vertical = Spacing8),
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            if (uiState.favoriteApps.isEmpty() && uiState.otherApps.isEmpty() && searchQuery.isBlank()) {
                item {
                    Text(
                        text = "No apps added yet.\nGo to Settings to add apps.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Spacing24, vertical = Spacing32)
                    )
                }
            } else if (uiState.favoriteApps.isEmpty() && searchQuery.isBlank()) {
                item {
                    Text(
                        text = "Long-press an app to add it to Favorites",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Spacing24, vertical = Spacing16)
                    )
                }
            }

            if (searchQuery.isBlank()) {
                item {
                    SectionHeader(title = "All apps")
                }
            }

            items(
                items = if (searchQuery.isBlank()) uiState.otherApps else uiState.favoriteApps + uiState.otherApps,
                key = { "app_${it.packageName}" }
            ) { app ->
                AppRow(
                    appInfo = app,
                    onClick = { onAppClick(app.packageName, app.label) },
                    onLongClick = { selectedApp = app },
                    onMenuClick = { selectedApp = app }
                )
            }
        }
    }

    selectedApp?.let { app ->
        AppActionSheet(
            appInfo = app,
            isFavorite = isFavorite(app.packageName),
            isMindful = isMindful(app.packageName),
            onDismiss = { selectedApp = null },
            onToggleFavorite = {
                if (isFavorite(app.packageName)) {
                    onRemoveFavorite(app.packageName)
                } else {
                    onAddFavorite(app.packageName)
                }
            },
            onToggleMindful = {
                if (isMindful(app.packageName)) {
                    onRemoveMindful(app.packageName)
                } else {
                    onAddMindful(app.packageName)
                }
            },
            onRemove = { onRemoveApp(app.packageName) }
        )
    }
}
