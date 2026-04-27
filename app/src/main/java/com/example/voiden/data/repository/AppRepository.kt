package com.example.voiden.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.example.voiden.PauseScreenActivity
import com.example.voiden.data.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private var cachedApps: List<AppInfo>? = null
    private val cacheMutex = Mutex()

    suspend fun getLaunchableApps(forceRefresh: Boolean = false): List<AppInfo> {
        cachedApps?.takeIf { !forceRefresh }?.let { return it }
        
        return cacheMutex.withLock {
            cachedApps?.takeIf { !forceRefresh } ?: loadApps().also { cachedApps = it }
        }
    }

    private suspend fun loadApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfoList = packageManager.queryIntentActivities(intent, 0)
        val ownPackage = context.packageName

        resolveInfoList
            .asSequence()
            .map { it.activityInfo.packageName }
            .distinct()
            .filter { it != ownPackage }
            .map { packageName ->
                val label = resolveInfoList
                    .first { it.activityInfo.packageName == packageName }
                    .loadLabel(packageManager)
                    .toString()
                AppInfo(packageName = packageName, label = label)
            }
            .toList()
    }

    fun invalidateCache() {
        cachedApps = null
    }

    fun openApp(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        }
    }

    fun openPauseScreen(packageName: String, appLabel: String) {
        val intent = PauseScreenActivity.createIntent(context, packageName, appLabel)
        context.startActivity(intent)
    }
}
