package com.example.voiden.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.voiden.R
import com.example.voiden.data.model.AppInfo
import com.example.voiden.ui.LauncherUiState
import com.example.voiden.ui.components.AppActionSheet
import com.example.voiden.ui.components.AppRow
import com.example.voiden.ui.components.SearchBar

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
        Spacer(modifier = Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "VOIDEN",
                style = MaterialTheme.typography.headlineMedium.copy(
                    letterSpacing = 4.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_settings),
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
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
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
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
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)
                    )
                }
            } else if (uiState.favoriteApps.isEmpty() && searchQuery.isBlank()) {
                item {
                    Text(
                        text = "Long-press an app to add it to Favorites",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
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

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
    )
}
