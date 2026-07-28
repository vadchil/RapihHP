package com.rapihhp.app.data.duplicates

import android.content.Context
import android.net.Uri
import com.rapihhp.app.core.database.dao.FileHashCacheDao
import com.rapihhp.app.core.database.entity.FileHashCacheEntity
import com.rapihhp.app.core.model.DuplicateGroup
import com.rapihhp.app.core.model.ScanProgress
import com.rapihhp.app.core.model.ScanSource
import com.rapihhp.app.core.model.ScannedFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.FileNotFoundException
import java.io.InputStream
import java.nio.ByteBuffer
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

@Singleton
class DuplicateDetector private constructor(
    private val fileHashCacheDao: FileHashCacheDao,
    private val streamOpener: (String) -> InputStream?,
) {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        fileHashCacheDao: FileHashCacheDao,
    ) : this(
        fileHashCacheDao = fileHashCacheDao,
        streamOpener = { uriString ->
            try {
                context.contentResolver.openInputStream(Uri.parse(uriString))
            } catch (_: FileNotFoundException) {
                null
            } catch (_: SecurityException) {
                null
            }
        },
    )

    internal constructor(
        fileHashCacheDao: FileHashCacheDao,
        streamOpener: (String) -> InputStream?,
        @Suppress("UNUSED_PARAMETER") testOnly: Unit = Unit,
    ) : this(fileHashCacheDao, streamOpener)

    suspend fun detectDuplicates(
        files: List<ScannedFile>,
        onProgress: suspend (ScanProgress) -> Unit,
        onFileHashComputed: suspend (stableId: String, hash: String) -> Unit,
    ): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        val totalFiles = files.size.toLong()
        val totalBytes = files.sumOf { it.sizeBytes }
        onProgress(ScanProgress(ScanSource.DUPLICATES, totalFiles, totalBytes))

        // Step 1: Ignore 0-byte files, group by size
        val sizeGroups = files.filter { it.sizeBytes > 0 }
            .groupBy { it.sizeBytes }
            .filterValues { it.size > 1 }

        if (sizeGroups.isEmpty()) return@withContext emptyList()

        val candidateFiles = sizeGroups.values.flatten()
        val partialHashedFiles = mutableListOf<Pair<ScannedFile, String>>()

        // Step 2: Compute partial SHA-256 for size candidates
        for (file in candidateFiles) {
            currentCoroutineContext().ensureActive()
            val cached = fileHashCacheDao.get(file.uri)
            val partialHash = if (
                cached != null &&
                file.dateModifiedEpochSeconds != null &&
                cached.sizeBytes == file.sizeBytes &&
                cached.modifiedEpochSeconds == file.dateModifiedEpochSeconds
            ) {
                cached.partialHash
            } else {
                val computedPartial = computePartialHash(file) ?: continue
                val now = System.currentTimeMillis() / 1000L
                val newEntity = FileHashCacheEntity(
                    uri = file.uri,
                    sizeBytes = file.sizeBytes,
                    modifiedEpochSeconds = file.dateModifiedEpochSeconds,
                    partialHash = computedPartial,
                    fullHash = null,
                    updatedAtEpochSeconds = now,
                )
                fileHashCacheDao.upsert(newEntity)
                computedPartial
            }
            partialHashedFiles.add(file to partialHash)
        }

        // Step 3: Regroup by (sizeBytes + partialHash)
        val partialGroups = partialHashedFiles.groupBy { (file, partial) -> "${file.sizeBytes}:$partial" }
            .filterValues { it.size > 1 }

        if (partialGroups.isEmpty()) return@withContext emptyList()

        val survivorFiles = partialGroups.values.flatten().map { it.first }
        val fullHashedFiles = mutableListOf<Pair<ScannedFile, String>>()

        // Step 4: Compute full SHA-256 for survivors
        for (file in survivorFiles) {
            currentCoroutineContext().ensureActive()
            val cached = fileHashCacheDao.get(file.uri)
            val fullHash = if (
                cached?.fullHash != null &&
                file.dateModifiedEpochSeconds != null &&
                cached.sizeBytes == file.sizeBytes &&
                cached.modifiedEpochSeconds == file.dateModifiedEpochSeconds
            ) {
                cached.fullHash
            } else {
                val computedFull = computeFullHash(file) ?: continue
                val now = System.currentTimeMillis() / 1000L
                val partialHash = cached?.partialHash ?: computePartialHash(file) ?: ""
                val newEntity = FileHashCacheEntity(
                    uri = file.uri,
                    sizeBytes = file.sizeBytes,
                    modifiedEpochSeconds = file.dateModifiedEpochSeconds,
                    partialHash = partialHash,
                    fullHash = computedFull,
                    updatedAtEpochSeconds = now,
                )
                fileHashCacheDao.upsert(newEntity)
                computedFull
            }

            onFileHashComputed(file.stableId, fullHash)
            fullHashedFiles.add(file to fullHash)
        }

        // Step 5: Regroup by full hash, filter >1
        val finalGroups = fullHashedFiles.groupBy { (file, fullHash) -> file.sizeBytes to fullHash }
            .filterValues { it.size > 1 }

        finalGroups.entries.mapIndexed { index, (key, pairs) ->
            val hash = key.second
            val groupFiles = pairs.map { it.first.copy(hash = hash) }
            val sizePerFile = groupFiles.first().sizeBytes
            DuplicateGroup(
                id = "dup_group_$index",
                hash = hash,
                sizePerFileBytes = sizePerFile,
                files = groupFiles,
            )
        }
    }

    private suspend fun computePartialHash(file: ScannedFile): String? {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val stream = streamOpener(file.uri) ?: return null
            stream.use { input ->
                val buffer = ByteArray(65536)
                var totalRead = 0
                while (totalRead < 65536) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer, totalRead, 65536 - totalRead)
                    if (read == -1) break
                    totalRead += read
                }
                if (totalRead > 0) {
                    digest.update(buffer, 0, totalRead)
                }
            }
            val sizeBytesBuffer = ByteBuffer.allocate(8).putLong(file.sizeBytes).array()
            digest.update(sizeBytesBuffer)
            bytesToHex(digest.digest())
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun computeFullHash(file: ScannedFile): String? {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val stream = streamOpener(file.uri) ?: return null
            stream.use { input ->
                val buffer = ByteArray(32768)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer)
                    if (read == -1) break
                    if (read > 0) {
                        digest.update(buffer, 0, read)
                    }
                }
            }
            bytesToHex(digest.digest())
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            null
        }
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }
}
