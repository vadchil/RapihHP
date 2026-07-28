package com.rapihhp.app.core.database

import com.rapihhp.app.core.database.entity.CleanupRecordEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CleanupRecordEntityTest {
    @Test
    fun `entity fields map correctly`() {
        val entity = CleanupRecordEntity(
            id = "rec-1",
            timestamp = 1700000000L,
            itemCount = 5,
            requestedBytes = 1_000_000L,
            confirmedBytes = 800_000L,
            cleanupType = "trash",
            status = "completed"
        )
        assertEquals("rec-1", entity.id)
        assertEquals(1700000000L, entity.timestamp)
        assertEquals(5, entity.itemCount)
        assertEquals(1_000_000L, entity.requestedBytes)
        assertEquals(800_000L, entity.confirmedBytes)
        assertEquals("trash", entity.cleanupType)
        assertEquals("completed", entity.status)
    }

    @Test
    fun `confirmedBytes can be null`() {
        val entity = CleanupRecordEntity(
            id = "rec-2",
            timestamp = 0L,
            itemCount = 0,
            requestedBytes = 0L,
            confirmedBytes = null,
            cleanupType = "delete",
            status = "pending"
        )
        assertNull(entity.confirmedBytes)
    }
}
