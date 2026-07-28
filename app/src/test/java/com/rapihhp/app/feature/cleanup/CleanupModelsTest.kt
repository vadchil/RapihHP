package com.rapihhp.app.feature.cleanup

import com.rapihhp.app.core.model.FileCategory
import com.rapihhp.app.core.model.FileSource
import com.rapihhp.app.core.model.ScannedFile
import com.rapihhp.app.core.util.FileClassifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CleanupModelsTest {
    private val now = 2_000_000_000L

    @Test
    fun `categorizes cleanup candidates using milestone defaults`() {
        val old = now - 31L * 24L * 60L * 60L
        val recent = now - 30L * 24L * 60L * 60L
        val files = listOf(
            file("large.mp4", FileClassifier.DEFAULT_LARGE_FILE_BYTES, FileCategory.VIDEO),
            file("Screenshot_old.png", 10L, FileCategory.IMAGE, "Pictures/Screenshots/", old),
            file("Screenshot_recent.png", 10L, FileCategory.IMAGE, "Pictures/Screenshots/", recent),
            file("old.pdf", 20L, FileCategory.DOCUMENT, "Download/", old),
            file("installer.apk", 30L, FileCategory.APK),
            file("empty.txt", 0L, FileCategory.DOCUMENT),
        )

        val categories = CleanupStateHelper.categorize(files, currentTimeEpochSeconds = now)

        assertEquals(listOf("large.mp4"), categories.getValue(CleanupCategory.LARGE_FILES).map { it.displayName })
        assertEquals(listOf("Screenshot_old.png"), categories.getValue(CleanupCategory.OLD_SCREENSHOTS).map { it.displayName })
        assertEquals(listOf("old.pdf"), categories.getValue(CleanupCategory.OLD_DOWNLOADS).map { it.displayName })
        assertEquals(listOf("installer.apk"), categories.getValue(CleanupCategory.APK_FILES).map { it.displayName })
        assertEquals(listOf("empty.txt"), categories.getValue(CleanupCategory.EMPTY_FILES).map { it.displayName })
    }

    @Test
    fun `groups exact duplicates only when full hashes match`() {
        val files = listOf(
            file("a.jpg", 10L, FileCategory.IMAGE).copy(hash = "same"),
            file("b.jpg", 10L, FileCategory.IMAGE).copy(hash = "same"),
            file("c.jpg", 10L, FileCategory.IMAGE).copy(hash = "different"),
            file("no-hash.jpg", 10L, FileCategory.IMAGE),
        )

        val groups = CleanupStateHelper.duplicateGroups(files)

        assertEquals(1, groups.size)
        assertEquals(setOf("a.jpg", "b.jpg"), groups.single().files.map { it.displayName }.toSet())
        assertEquals(10L, groups.single().reclaimableBytes)
    }

    @Test
    fun `filters and sorts without touching selected ids`() {
        val files = listOf(
            file("small.mp4", 10L, FileCategory.VIDEO),
            file("large.mp4", 30L, FileCategory.VIDEO),
            file("photo.jpg", 20L, FileCategory.IMAGE),
        )
        val selectedIds = setOf("small.mp4", "photo.jpg")

        val result = CleanupStateHelper.filterAndSort(files, CleanupFilter.VIDEO, CleanupSort.BIGGEST)

        assertEquals(listOf("large.mp4", "small.mp4"), result.map { it.displayName })
        assertTrue("small.mp4" in selectedIds)
        assertTrue("photo.jpg" in selectedIds)
        assertFalse("large.mp4" in selectedIds)
    }

    private fun file(
        name: String,
        size: Long,
        category: FileCategory,
        path: String? = null,
        modified: Long? = null,
    ) = ScannedFile(
        stableId = name,
        uri = "content://$name",
        displayName = name,
        sizeBytes = size,
        mimeType = null,
        category = category,
        relativePath = path,
        dateModifiedEpochSeconds = modified,
        dateAddedEpochSeconds = null,
        source = FileSource.MEDIA_STORE,
        canRequestTrash = true,
        canRequestDelete = true,
    )
}
