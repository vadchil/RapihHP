package com.rapihhp.app.feature.dashboard

enum class StorageStatus {
    Good,
    Low,
    Critical,
}

data class StorageOverview(
    val totalBytes: Long,
    val usedBytes: Long,
    val availableBytes: Long,
    val availableFraction: Double,
    val status: StorageStatus,
) {
    val availablePercent: Double = availableFraction * 100.0

    companion object {
        fun from(totalBytes: Long, availableBytes: Long): StorageOverview? {
            if (totalBytes <= 0L) return null
            val safeAvailable = availableBytes.coerceIn(0L, totalBytes)
            val availableFraction = safeAvailable.toDouble() / totalBytes.toDouble()
            return StorageOverview(
                totalBytes = totalBytes,
                usedBytes = totalBytes - safeAvailable,
                availableBytes = safeAvailable,
                availableFraction = availableFraction,
                status = storageStatus(availableFraction),
            )
        }
    }
}

enum class DashboardRecommendation {
    StorageAlmostFull,
    NeverScanned,
    ScanSessionStale,
    UsageAccessMissing,
}

fun storageStatus(availableFraction: Double): StorageStatus = when {
    availableFraction >= 0.20 -> StorageStatus.Good
    availableFraction >= 0.10 -> StorageStatus.Low
    else -> StorageStatus.Critical
}

fun dashboardRecommendations(
    storageStatus: StorageStatus,
    hasUsageAccess: Boolean,
    lastScanTimeEpochSeconds: Long?,
    currentTimeEpochSeconds: Long = System.currentTimeMillis() / 1000L,
): List<DashboardRecommendation> = buildList {
    if (storageStatus == StorageStatus.Critical) {
        add(DashboardRecommendation.StorageAlmostFull)
    }
    if (lastScanTimeEpochSeconds == null) {
        add(DashboardRecommendation.NeverScanned)
    } else {
        val ageSeconds = currentTimeEpochSeconds - lastScanTimeEpochSeconds
        val sevenDaysSeconds = 7L * 24L * 60L * 60L
        if (ageSeconds >= sevenDaysSeconds) {
            add(DashboardRecommendation.ScanSessionStale)
        }
    }
    if (!hasUsageAccess) {
        add(DashboardRecommendation.UsageAccessMissing)
    }
}
