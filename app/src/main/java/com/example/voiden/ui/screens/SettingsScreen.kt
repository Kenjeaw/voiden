package com.example.voiden.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.voiden.ui.components.BackTitleTopBar
import com.example.voiden.ui.components.SettingsRow
import com.example.voiden.ui.components.UsageAccessRow
import com.example.voiden.ui.theme.Spacing24
import com.example.voiden.ui.theme.Spacing48

@Composable
fun SettingsScreen(
    visibleAppsCount: Int,
    usagePermissionGranted: Boolean,
    onBackClick: () -> Unit,
    onManageAppsClick: () -> Unit,
    onOpenUsageSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Spacer(modifier = Modifier.height(Spacing48))

        BackTitleTopBar(
            title = "Settings",
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(Spacing24))

        SettingsRow(
            title = "Manage Apps",
            subtitle = "$visibleAppsCount apps visible",
            onClick = onManageAppsClick
        )

        UsageAccessRow(
            isGranted = usagePermissionGranted,
            onOpenSettings = onOpenUsageSettings
        )
    }
}
