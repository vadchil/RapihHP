package com.rapihhp.app.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuplicateModelsTest {

    @Test
    fun `reclaimableBytes returns zero when group size is one or less`() {
        val group1 = DuplicateGroup("1", "hash1", 100L, listOf(createFile("a")))
        assertEquals(0L, group1.reclaimableBytes)
    }

    @Test
    fun `reclaimableBytes returns size per file times count minus one`() {
        val group = DuplicateGroup("1", "hash1", 500L, listOf(createFile("a"), createFile("b"), createFile("c")))
        assertEquals(1000L, group.reclaimableBytes)
    }

    @Test
    fun `rankKeepRecommendation prefers Camera path over resolution and date`() {
        val f1 = createFile("f1", path = "Download/file.jpg", width = 4000L, height = 3000L, modified = 1000L)
        val f2 = createFile("f2", path = "DCIM/Camera/IMG_001.jpg", width = 1000L, height = 1000L, modified = 2000L)
        val best = rankKeepRecommendation(listOf(f1, f2))
        assertEquals("f2", best?.stableId)
    }

    @Test
    fun `rankKeepRecommendation prefers larger resolution when paths tie`() {
        val f1 = createFile("f1", path = "Pictures/a.jpg", width = 1000L, height = 1000L, modified = 1000L)
        val f2 = createFile("f2", path = "Pictures/b.jpg", width = 2000L, height = 2000L, modified = 2000L)
        val best = rankKeepRecommendation(listOf(f1, f2))
        assertEquals("f2", best?.stableId)
    }

    @Test
    fun `rankKeepRecommendation prefers older date when paths and resolution tie`() {
        val f1 = createFile("f1", path = "Pictures/a.jpg", width = 1000L, height = 1000L, modified = 2000L)
        val f2 = createFile("f2", path = "Pictures/b.jpg", width = 1000L, height = 1000L, modified = 1000L)
        val best = rankKeepRecommendation(listOf(f1, f2))
        assertEquals("f2", best?.stableId)
    }

    @Test
    fun `canSelectDuplicateFile rejects selecting the last unselected file in group`() {
        val f1 = createFile("f1")
        val f2 = createFile("f2")
        val f3 = createFile("f3")
        val group = DuplicateGroup("1", "h", 10L, listOf(f1, f2, f3))

        val selected = setOf("f1", "f2")

        // Unselecting f1 should be allowed
        assertTrue(canSelectDuplicateFile(group, selected, "f1"))
        // Selecting f3 would select all 3 files in the group -> MUST BE REJECTED
        assertFalse(canSelectDuplicateFile(group, selected, "f3"))
    }

    @Test
    fun `canSelectDuplicateFile allows selection if at least one remains unselected`() {
        val f1 = createFile("f1")
        val f2 = createFile("f2")
        val f3 = createFile("f3")
        val group = DuplicateGroup("1", "h", 10L, listOf(f1, f2, f3))

        val selected = setOf("f1")

        // Selecting f2 leaves f3 unselected -> ALLOWED
        assertTrue(canSelectDuplicateFile(group, selected, "f2"))
    }

    private fun createFile(
        id: String,
        path: String? = null,
        width: Long? = null,
        height: Long? = null,
        modified: Long? = null,
    ) = ScannedFile(
        stableId = id,
        uri = "content://$id",
        displayName = id,
        sizeBytes = 100L,
        mimeType = "image/jpeg",
        category = FileCategory.IMAGE,
        relativePath = path,
        dateModifiedEpochSeconds = modified,
        dateAddedEpochSeconds = null,
        source = FileSource.MEDIA_STORE,
        canRequestTrash = true,
        canRequestDelete = true,
        hash = "hash",
        widthPixels = width,
        heightPixels = height,
    )
}
