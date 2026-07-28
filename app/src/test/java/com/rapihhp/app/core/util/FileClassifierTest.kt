package com.rapihhp.app.core.util

import com.rapihhp.app.core.model.FileCategory
import com.rapihhp.app.core.model.FileSource
import com.rapihhp.app.core.model.ScannedFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileClassifierTest {
    @Test
    fun `determines category from mime type`() {
        assertEquals(FileCategory.IMAGE, FileClassifier.determineCategory("foto", "image/jpeg"))
        assertEquals(FileCategory.VIDEO, FileClassifier.determineCategory("video", "video/mp4"))
        assertEquals(FileCategory.AUDIO, FileClassifier.determineCategory("lagu", "audio/mpeg"))
        assertEquals(FileCategory.DOCUMENT, FileClassifier.determineCategory("catatan", "text/plain"))
    }

    @Test
    fun `determines category from extension fallback`() {
        assertEquals(FileCategory.APK, FileClassifier.determineCategory("app.apk", null))
        assertEquals(FileCategory.ARCHIVE, FileClassifier.determineCategory("arsip.zip", null))
        assertEquals(FileCategory.DOCUMENT, FileClassifier.determineCategory("laporan.pdf", null))
        assertEquals(FileCategory.OTHER, FileClassifier.determineCategory("berkas.aneh", null))
    }

    @Test
    fun `detects screenshots and downloads`() {
        assertTrue(FileClassifier.isScreenshot("Screenshot_20260726.png", "Pictures/Screenshots/"))
        assertTrue(FileClassifier.isDownload("Download/"))
        assertFalse(FileClassifier.isDownload("Pictures/"))
    }

    @Test
    fun `summarizes metadata without hashing`() {
        val files = listOf(
            scannedFile("besar.mp4", 101L * 1024L * 1024L, FileCategory.VIDEO, "Movies/"),
            scannedFile("Screenshot_1.png", 10L, FileCategory.IMAGE, "Pictures/Screenshots/"),
            scannedFile("installer.apk", 20L, FileCategory.APK, "Download/"),
            scannedFile("kosong.txt", 0L, FileCategory.DOCUMENT, "Download/"),
            scannedFile("emoji-📱.zip", 42L, FileCategory.ARCHIVE, "Archive/"),
        )

        val summary = FileClassifier.summarize(files)

        assertEquals(5L, summary.filesScanned)
        assertEquals(101L * 1024L * 1024L + 72L, summary.bytesScanned)
        assertEquals(1, summary.largeFileCount)
        assertEquals(1, summary.screenshotCount)
        assertEquals(2, summary.downloadCount)
        assertEquals(1, summary.apkCount)
        assertEquals(1, summary.emptyFileCount)
    }

    private fun scannedFile(
        name: String,
        size: Long,
        category: FileCategory,
        path: String,
    ) = ScannedFile(
        stableId = name,
        uri = "content://$name",
        displayName = name,
        sizeBytes = size,
        mimeType = null,
        category = category,
        relativePath = path,
        dateModifiedEpochSeconds = null,
        dateAddedEpochSeconds = null,
        source = FileSource.MEDIA_STORE,
        canRequestTrash = true,
        canRequestDelete = true,
    )
}
