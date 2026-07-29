package com.rapihhp.app.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ScheduledScanIntervalTest {
    @Test
    fun testFromStorageValue() {
        assertEquals(ScheduledScanInterval.DISABLED, ScheduledScanInterval.fromStorageValue(null))
        assertEquals(ScheduledScanInterval.DISABLED, ScheduledScanInterval.fromStorageValue("invalid"))
        assertEquals(ScheduledScanInterval.DISABLED, ScheduledScanInterval.fromStorageValue("disabled"))
        assertEquals(ScheduledScanInterval.WEEKLY, ScheduledScanInterval.fromStorageValue("weekly"))
        assertEquals(ScheduledScanInterval.BIWEEKLY, ScheduledScanInterval.fromStorageValue("biweekly"))
        assertEquals(ScheduledScanInterval.MONTHLY, ScheduledScanInterval.fromStorageValue("monthly"))
    }

    @Test
    fun testIntervalDays() {
        assertEquals(0L, ScheduledScanInterval.DISABLED.days)
        assertEquals(7L, ScheduledScanInterval.WEEKLY.days)
        assertEquals(14L, ScheduledScanInterval.BIWEEKLY.days)
        assertEquals(30L, ScheduledScanInterval.MONTHLY.days)
    }
}
