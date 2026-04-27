package com.example.voiden.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import com.example.voiden.data.repository.PreferencesRepository
import com.example.voiden.data.repository.UsageStatsHelper
import com.example.voiden.ui.components.StatsRow
import com.example.voiden.ui.theme.Spacing8
import com.example.voiden.ui.theme.Spacing12
import com.example.voiden.ui.theme.Spacing16
import com.example.voiden.ui.theme.Spacing32
import com.example.voiden.ui.theme.Spacing48
import com.example.voiden.ui.theme.Spacing64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PauseScreen(
    packageName: String,
    appLabel: String,
    preferencesRepository: PreferencesRepository,
    usageStatsHelper: UsageStatsHelper,
    onNotNow: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var openCount by remember { mutableStateOf(0) }
    var timeUsed by remember { mutableStateOf<String?>(null) }
    var lastOpened by remember { mutableStateOf<String?>(null) }
    var hasPermission by remember { mutableStateOf(true) }

    BackHandler { onNotNow() }

    LaunchedEffect(packageName) {
        withContext(Dispatchers.IO) {
            openCount = preferencesRepository.getOpenCount(packageName)
            hasPermission = usageStatsHelper.hasUsageStatsPermission()

            val timeUsedMs = usageStatsHelper.getTimeUsedToday(packageName)
            timeUsed = timeUsedMs?.let { usageStatsHelper.formatTimeUsed(it) }

            val lastTimeUsed = usageStatsHelper.getLastTimeUsed(packageName)
            lastOpened = lastTimeUsed?.let { usageStatsHelper.formatRelativeTime(it) }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing32),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = appLabel,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(Spacing48))

            StatsRow(
                label = "opens",
                value = "$openCount"
            )

            Spacer(modifier = Modifier.height(Spacing12))

            StatsRow(
                label = "used",
                value = timeUsed ?: "—"
            )

            Spacer(modifier = Modifier.height(Spacing12))

            StatsRow(
                label = "last opened",
                value = lastOpened ?: "—"
            )

            if (!hasPermission) {
                Spacer(modifier = Modifier.height(Spacing16))
                Text(
                    text = "Enable usage access →",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    }
                )
            }

            Spacer(modifier = Modifier.height(Spacing64))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(
                    onClick = onNotNow,
                    shape = RoundedCornerShape(Spacing8),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Not now",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Spacer(modifier = Modifier.width(Spacing16))

                Button(
                    onClick = onOpen,
                    shape = RoundedCornerShape(Spacing8),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Open",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}
