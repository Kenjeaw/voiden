package com.example.voiden

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.voiden.data.repository.PreferencesRepository
import com.example.voiden.data.repository.UsageStatsHelper
import com.example.voiden.ui.theme.VoidenTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PauseScreenActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_PACKAGE_NAME = "package_name"
        private const val EXTRA_APP_LABEL = "app_label"

        fun createIntent(context: Context, packageName: String, appLabel: String): Intent {
            return Intent(context, PauseScreenActivity::class.java).apply {
                putExtra(EXTRA_PACKAGE_NAME, packageName)
                putExtra(EXTRA_APP_LABEL, appLabel)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: run {
            finish()
            return
        }
        val appLabel = intent.getStringExtra(EXTRA_APP_LABEL) ?: packageName

        val preferencesRepository = PreferencesRepository(this)
        val usageStatsHelper = UsageStatsHelper(this)

        setContent {
            VoidenTheme {
                PauseScreen(
                    packageName = packageName,
                    appLabel = appLabel,
                    preferencesRepository = preferencesRepository,
                    usageStatsHelper = usageStatsHelper,
                    onNotNow = { finish() },
                    onOpen = {
                        launchApp(packageName)
                        finish()
                    }
                )
            }
        }
    }

    private fun launchApp(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent)
        }
    }
}

@Composable
private fun PauseScreen(
    packageName: String,
    appLabel: String,
    preferencesRepository: PreferencesRepository,
    usageStatsHelper: UsageStatsHelper,
    onNotNow: () -> Unit,
    onOpen: () -> Unit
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
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = appLabel,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            StatsRow(
                label = "opens",
                value = "$openCount"
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatsRow(
                label = "used",
                value = timeUsed ?: "—"
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatsRow(
                label = "",
                value = lastOpened ?: "—"
            )

            if (!hasPermission) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Enable usage access →",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    }
                )
            }

            Spacer(modifier = Modifier.height(64.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(
                    onClick = onNotNow,
                    shape = RoundedCornerShape(8.dp),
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

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = onOpen,
                    shape = RoundedCornerShape(8.dp),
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

@Composable
private fun StatsRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
            color = MaterialTheme.colorScheme.onBackground
        )
        if (label.isNotBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
