package com.rapihhp.app.data.duplicates

import com.rapihhp.app.core.database.dao.FileHashCacheDao
import com.rapihhp.app.core.database.entity.FileHashCacheEntity
import com.rapihhp.app.core.model.FileCategory
import com.rapihhp.app.core.model.FileSource
import com.rapihhp.app.core.model.ScannedFile
import java.io.ByteArrayInputStream
import java.io.InputStream
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DuplicateDetectorTest {

    private val fakeCache = mutableMapOf<String, FileHashCacheEntity>()
    private val fakeDao = object : FileHashCacheDao {
        override suspend fun get(uri: String): FileHashCacheEntity? = fakeCache[uri]
        override suspend fun upsert(entry: FileHashCacheEntity) {
            fakeCache[entry.uri] = entry
        }
    }

    private val fakeStreams = mutableMapOf<String, ByteArray>()

    private lateinit var detector: DuplicateDetector

    @Before
    fun setup() {
        fakeCache.clear()
        fakeStreams.clear()
        detector = DuplicateDetector(
            fileHashCacheDao = fakeDao,
            streamOpener = { uri -> fakeStreams[uri]?.let(::ByteArrayInputStream) },
        )
    }

    @Test
    fun `ignores zero byte files and singletons`() = runBlocking {
        val f0 = createFile("f0", 0L)
        val f1 = createFile("f1", 100L)
        fakeStreams["content://f1"] = "hello".toByteArray()

        val groups = detector.detectDuplicates(
            files = listOf(f0, f1),
            onProgress = {},
            onFileHashComputed = { _, _ -> },
        )

        assertTrue(groups.isEmpty())
    }

    @Test
    fun `detects identical files with matching full hash`() = runBlocking {
        val content = "Identical File Content 123456789".toByteArray()
        val f1 = createFile("f1", content.size.toLong())
        val f2 = createFile("f2", content.size.toLong())
        fakeStreams["content://f1"] = content
        fakeStreams["content://f2"] = content

        val computedHashes = mutableMapOf<String, String>()

        val groups = detector.detectDuplicates(
            files = listOf(f1, f2),
            onProgress = {},
            onFileHashComputed = { id, hash -> computedHashes[id] = hash },
        )

        assertEquals(1, groups.size)
        assertEquals(2, groups.single().files.size)
        assertEquals(content.size.toLong(), groups.single().reclaimableBytes)
        assertEquals(2, computedHashes.size)
    }

    @Test
    fun `does not group files with same size but different content`() = runBlocking {
        val c1 = "Content AAAA".toByteArray()
        val c2 = "Content BBBB".toByteArray()
        val f1 = createFile("f1", c1.size.toLong())
        val f2 = createFile("f2", c2.size.toLong())
        fakeStreams["content://f1"] = c1
        fakeStreams["content://f2"] = c2

        val groups = detector.detectDuplicates(
            files = listOf(f1, f2),
            onProgress = {},
            onFileHashComputed = { _, _ -> },
        )

        assertTrue(groups.isEmpty())
    }

    private fun createFile(id: String, size: Long) = ScannedFile(
        stableId = id,
        uri = "content://$id",
        displayName = id,
        sizeBytes = size,
        mimeType = "text/plain",
        category = FileCategory.DOCUMENT,
        relativePath = "Download/",
        dateModifiedEpochSeconds = 1000L,
        dateAddedEpochSeconds = 1000L,
        source = FileSource.MEDIA_STORE,
        canRequestTrash = true,
        canRequestDelete = true,
    )
}
