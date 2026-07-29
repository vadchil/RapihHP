package com.rapihhp.app.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppUsageCategoryTest {

    private val nowMs = 1_000_000_000_000L // arbitrary fixed time
    private val dayMs = 24L * 3600L * 1000L

    @Test
    fun `returns UNAVAILABLE when timestamp is zero or negative`() {
        assertEquals(AppUsageCategory.UNAVAILABLE, classifyAppUsage(0L, nowMs))
        assertEquals(AppUsageCategory.UNAVAILABLE, classifyAppUsage(-100L, nowMs))
    }

    @Test
    fun `returns FREQUENTLY_USED when last used under 30 days ago`() {
        val lastUsed29Days = nowMs - (29L * dayMs)
        assertEquals(AppUsageCategory.FREQUENTLY_USED, classifyAppUsage(lastUsed29Days, nowMs))

        val lastUsedToday = nowMs - 1000L
        assertEquals(AppUsageCategory.FREQUENTLY_USED, classifyAppUsage(lastUsedToday, nowMs))
    }

    @Test
    fun `returns UNUSED_30_DAYS when last used between 30 and 89 days ago`() {
        val lastUsed30Days = nowMs - (30L * dayMs)
        assertEquals(AppUsageCategory.UNUSED_30_DAYS, classifyAppUsage(lastUsed30Days, nowMs))

        val lastUsed89Days = nowMs - (89L * dayMs)
        assertEquals(AppUsageCategory.UNUSED_30_DAYS, classifyAppUsage(lastUsed89Days, nowMs))
    }

    @Test
    fun `returns UNUSED_90_DAYS when last used 90 days or more ago`() {
        val lastUsed90Days = nowMs - (90L * dayMs)
        assertEquals(AppUsageCategory.UNUSED_90_DAYS, classifyAppUsage(lastUsed90Days, nowMs))

        val lastUsed365Days = nowMs - (365L * dayMs)
        assertEquals(AppUsageCategory.UNUSED_90_DAYS, classifyAppUsage(lastUsed365Days, nowMs))
    }
}
