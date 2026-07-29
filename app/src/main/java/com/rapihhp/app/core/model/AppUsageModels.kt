package com.rapihhp.app.core.model

enum class AppUsageCategory {
    UNUSED_90_DAYS,
    UNUSED_30_DAYS,
    FREQUENTLY_USED,
    UNAVAILABLE,
}

data class AppUsageInfo(
    val packageName: String,
    val label: String,
    val lastTimeUsedEpochMs: Long,
    val foregroundTime30DaysMs: Long,
    val category: AppUsageCategory,
)

/**
 * Pure classifier — no Android deps, unit-testable.
 * Categories are mutually exclusive; 90-day checked first.
 */
fun classifyAppUsage(
    lastTimeUsedMs: Long,
    nowMs: Long,
): AppUsageCategory {
    if (lastTimeUsedMs <= 0L) return AppUsageCategory.UNAVAILABLE
    val elapsedMs = nowMs - lastTimeUsedMs
    val days30Ms = 30L * 24 * 3600 * 1000
    val days90Ms = 90L * 24 * 3600 * 1000
    return when {
        elapsedMs >= days90Ms -> AppUsageCategory.UNUSED_90_DAYS
        elapsedMs >= days30Ms -> AppUsageCategory.UNUSED_30_DAYS
        else -> AppUsageCategory.FREQUENTLY_USED
    }
}
