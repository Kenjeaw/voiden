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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.voiden.data.model.AppInfo
import com.example.voiden.ui.components.AppPickerRow
import com.example.voiden.ui.components.BackTitleTopBar
import com.example.voiden.ui.components.SearchBar
import com.example.voiden.ui.theme.Spacing16
import com.example.voiden.ui.theme.Spacing32
import com.example.voiden.ui.theme.Spacing48

@Composable
fun AppPickerScreen(
    allApps: List<AppInfo>,
    selectedApps: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var localSelection by remember(selectedApps) { mutableStateOf(selectedApps) }

    val filteredApps = remember(allApps, searchQuery) {
        if (searchQuery.isBlank()) {
            allApps
        } else {
            allApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Spacer(modifier = Modifier.height(Spacing48))

        BackTitleTopBar(
            title = "Manage Apps",
            onBackClick = {
                onSelectionChange(localSelection)
                onBackClick()
            },
            trailingContent = {
                Text(
                    text = "${localSelection.size} selected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = Spacing16)
                )
            }
        )

        SearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = Spacing32)
        ) {
            items(
                items = filteredApps,
                key = { it.packageName }
            ) { app ->
                AppPickerRow(
                    appInfo = app,
                    isSelected = app.packageName in localSelection,
                    onToggle = {
                        localSelection = if (app.packageName in localSelection) {
                            localSelection - app.packageName
                        } else {
                            localSelection + app.packageName
                        }
                    }
                )
            }
        }
    }
}
