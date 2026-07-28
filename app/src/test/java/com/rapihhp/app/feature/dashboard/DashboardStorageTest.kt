package com.rapihhp.app.feature.dashboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardStorageTest {
    @Test
    fun `storage overview calculation returns null on invalid total`() {
        assertNull(StorageOverview.from(totalBytes = 0L, availableBytes = 100L))
        assertNull(StorageOverview.from(totalBytes = -50L, availableBytes = 20L))
    }

    @Test
    fun `storage overview clamps available bytes`() {
        val overviewOver = StorageOverview.from(totalBytes = 100L, availableBytes = 150L)!!
        assertEquals(100L, overviewOver.availableBytes)
        assertEquals(0L, overviewOver.usedBytes)
        assertEquals(100.0, overviewOver.availablePercent, 0.001)

        val overviewUnder = StorageOverview.from(totalBytes = 100L, availableBytes = -10L)!!
        assertEquals(0L, overviewUnder.availableBytes)
        assertEquals(100L, overviewUnder.usedBytes)
        assertEquals(0.0, overviewUnder.availablePercent, 0.001)
    }

    @Test
    fun `storage status boundary limits`() {
        // >= 20% is Good
        assertEquals(StorageStatus.Good, storageStatus(0.20))
        assertEquals(StorageStatus.Good, storageStatus(0.99))
        assertEquals(StorageStatus.Good, storageStatus(1.0))

        // 10% to < 20% is Low
        assertEquals(StorageStatus.Low, storageStatus(0.199))
        assertEquals(StorageStatus.Low, storageStatus(0.10))

        // < 10% is Critical
        assertEquals(StorageStatus.Critical, storageStatus(0.099))
        assertEquals(StorageStatus.Critical, storageStatus(0.0))
    }

    @Test
    fun `dashboard recommendations based on state`() {
        // Good storage, usage stats allowed
        val recoms1 = dashboardRecommendations(StorageStatus.Good, hasUsageAccess = true, lastScanTimeEpochSeconds = null)
        assertEquals(1, recoms1.size)
        assertTrue(recoms1.contains(DashboardRecommendation.NeverScanned))

        // Good storage, usage stats missing
        val recoms2 = dashboardRecommendations(StorageStatus.Good, hasUsageAccess = false, lastScanTimeEpochSeconds = null)
        assertEquals(2, recoms2.size)
        assertTrue(recoms2.contains(DashboardRecommendation.NeverScanned))
        assertTrue(recoms2.contains(DashboardRecommendation.UsageAccessMissing))

        // Critical storage, usage stats missing
        val recoms3 = dashboardRecommendations(StorageStatus.Critical, hasUsageAccess = false, lastScanTimeEpochSeconds = null)
        assertEquals(3, recoms3.size)
        assertTrue(recoms3.contains(DashboardRecommendation.StorageAlmostFull))
        assertTrue(recoms3.contains(DashboardRecommendation.NeverScanned))
        assertTrue(recoms3.contains(DashboardRecommendation.UsageAccessMissing))
    }

    @Test
    fun `dashboard marks completed scan stale after seven days`() {
        val now = 1_000_000L
        val recent = dashboardRecommendations(
            StorageStatus.Good,
            hasUsageAccess = true,
            lastScanTimeEpochSeconds = now - 6L * 24L * 60L * 60L,
            currentTimeEpochSeconds = now,
        )
        val stale = dashboardRecommendations(
            StorageStatus.Good,
            hasUsageAccess = true,
            lastScanTimeEpochSeconds = now - 7L * 24L * 60L * 60L,
            currentTimeEpochSeconds = now,
        )

        assertFalse(recent.contains(DashboardRecommendation.ScanSessionStale))
        assertTrue(stale.contains(DashboardRecommendation.ScanSessionStale))
        assertFalse(stale.contains(DashboardRecommendation.NeverScanned))
    }
}
