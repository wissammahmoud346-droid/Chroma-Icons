package com.chroma.icons.discovery

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.chroma.icons.data.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppDiscovery(private val context: Context) {
    @Suppress("DEPRECATION")
    suspend fun load(includeSystem: Boolean): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(query, PackageManager.ResolveInfoFlags.of(0L))
        } else pm.queryIntentActivities(query, 0)
        activities.mapNotNull { info ->
            val ai = info.activityInfo ?: return@mapNotNull null
            if (ai.packageName == context.packageName) return@mapNotNull null
            val appInfo = ai.applicationInfo
            val system = appInfo.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            if (!includeSystem && system) return@mapNotNull null
            runCatching {
                InstalledApp(
                    label = info.loadLabel(pm)?.toString()?.ifBlank { ai.packageName } ?: ai.packageName,
                    packageName = ai.packageName,
                    activityName = ai.name,
                    icon = info.loadIcon(pm),
                    isSystem = system
                )
            }.getOrNull()
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
    }
}
