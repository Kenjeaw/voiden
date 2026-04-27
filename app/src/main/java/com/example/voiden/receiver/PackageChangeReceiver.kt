package com.example.voiden.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.voiden.data.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PackageChangeReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val packageName = intent.data?.schemeSpecificPart ?: return

        when (intent.action) {
            Intent.ACTION_PACKAGE_REMOVED -> {
                if (!intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                    val preferencesRepository = PreferencesRepository(context)
                    scope.launch {
                        preferencesRepository.clearPackage(packageName)
                    }
                }
            }
        }

        val refreshIntent = Intent(ACTION_REFRESH_APPS).apply {
            setPackage(context.packageName)
        }
        context.sendBroadcast(refreshIntent)
    }

    companion object {
        const val ACTION_REFRESH_APPS = "com.example.voiden.ACTION_REFRESH_APPS"
    }
}
