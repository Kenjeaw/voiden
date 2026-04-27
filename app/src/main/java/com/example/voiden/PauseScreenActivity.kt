package com.example.voiden

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.voiden.data.repository.PreferencesRepository
import com.example.voiden.data.repository.UsageStatsHelper
import com.example.voiden.ui.screens.PauseScreen
import com.example.voiden.ui.theme.VoidenTheme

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
