package com.rapihhp.app.data.repository

import android.app.AppOpsManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import com.rapihhp.app.core.model.AppUsageInfo
import com.rapihhp.app.core.model.classifyAppUsage
import com.rapihhp.app.domain.repository.AppUsageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class DefaultAppUsageRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppUsageRepository {
    override fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    override suspend fun getAppsWithUsage(): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        if (!hasUsageAccess()) return@withContext emptyList()

        val packageManager = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val launchableApps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0),
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, 0)
        }
            .asSequence()
            .map { it.activityInfo.applicationInfo }
            .filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }
            .toList()

        val now = System.currentTimeMillis()
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val stats90Days = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_BEST,
            now - DAYS_90_MS,
            now,
        ).orEmpty()
        val stats30Days = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_BEST,
            now - DAYS_30_MS,
            now,
        ).orEmpty()
        val lastUsedByPackage = stats90Days
            .groupBy(UsageStats::getPackageName)
            .mapValues { (_, stats) -> stats.maxOfOrNull(UsageStats::getLastTimeUsed) ?: 0L }
        val foregroundByPackage = stats30Days
            .groupBy(UsageStats::getPackageName)
            .mapValues { (_, stats) -> stats.sumOf(UsageStats::getTotalTimeInForeground) }

        launchableApps.map { applicationInfo ->
            val packageName = applicationInfo.packageName
            val lastUsed = lastUsedByPackage[packageName] ?: 0L
            AppUsageInfo(
                packageName = packageName,
                label = applicationInfo.loadLabel(packageManager).toString(),
                lastTimeUsedEpochMs = lastUsed,
                foregroundTime30DaysMs = foregroundByPackage[packageName] ?: 0L,
                category = classifyAppUsage(lastUsed, now),
            )
        }.sortedBy { it.label.lowercase() }
    }

    private companion object {
        const val DAYS_30_MS = 30L * 24L * 60L * 60L * 1000L
        const val DAYS_90_MS = 90L * 24L * 60L * 60L * 1000L
    }
}
