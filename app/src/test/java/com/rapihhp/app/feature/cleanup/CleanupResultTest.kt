package com.rapihhp.app.feature.cleanup

import com.rapihhp.app.core.model.CleanupAction
import com.rapihhp.app.core.model.CleanupItemResult
import com.rapihhp.app.core.model.CleanupItemStatus
import com.rapihhp.app.core.model.CleanupResult
import com.rapihhp.app.core.model.CleanupStatus
import com.rapihhp.app.core.model.FileCategory
import com.rapihhp.app.core.model.FileSource
import com.rapihhp.app.core.model.ScannedFile
import org.junit.Assert.assertEquals
import org.junit.Test

class CleanupResultTest {
    @Test
    fun `calculates statistics correctly`() {
        val items = listOf(
            CleanupItemResult(file("a", 100L), CleanupItemStatus.TRASHED),
            CleanupItemResult(file("b", 200L), CleanupItemStatus.DELETED),
            CleanupItemResult(file("c", 400L), CleanupItemStatus.FAILED),
            CleanupItemResult(file("d", 800L), CleanupItemStatus.USER_CANCELLED),
            CleanupItemResult(file("e", 1600L), CleanupItemStatus.ALREADY_MISSING),
            CleanupItemResult(file("f", 3200L), CleanupItemStatus.PERMISSION_REVOKED),
        )

        val result = CleanupResult(CleanupAction.MIXED, items)

        assertEquals(6, result.requestedCount)
        assertEquals(6300L, result.requestedBytes)
        assertEquals(1, result.trashedCount)
        assertEquals(1, result.deletedCount)
        assertEquals(1, result.failedCount)
        assertEquals(1, result.cancelledCount)
        assertEquals(1, result.missingCount)
        assertEquals(1, result.permissionRevokedCount)
        assertEquals(100L, result.trashedBytes)
        assertEquals(200L, result.reclaimedBytes)
        assertEquals(CleanupStatus.PARTIAL, result.status)
    }

    private fun file(name: String, size: Long) = ScannedFile(
        stableId = name,
        uri = "content://$name",
        displayName = name,
        sizeBytes = size,
        mimeType = null,
        category = FileCategory.OTHER,
        relativePath = null,
        dateModifiedEpochSeconds = null,
        dateAddedEpochSeconds = null,
        source = FileSource.MEDIA_STORE,
        canRequestTrash = true,
        canRequestDelete = true,
    )
}
