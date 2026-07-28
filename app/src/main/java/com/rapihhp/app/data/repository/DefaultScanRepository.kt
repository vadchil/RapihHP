package com.rapihhp.app.data.repository

import com.rapihhp.app.core.database.dao.FolderPermissionDao
import com.rapihhp.app.core.database.dao.ScanSessionDao
import com.rapihhp.app.core.database.dao.ScannedFileDao
import com.rapihhp.app.core.database.entity.FolderPermissionEntity
import com.rapihhp.app.core.database.entity.toDomain
import com.rapihhp.app.core.database.entity.toEntity
import com.rapihhp.app.core.model.FolderPermission
import com.rapihhp.app.core.model.ScannedFile
import com.rapihhp.app.core.model.ScanProgress
import com.rapihhp.app.core.model.ScanRunResult
import com.rapihhp.app.core.model.ScanSession
import com.rapihhp.app.core.model.ScanStatus
import com.rapihhp.app.core.util.FileClassifier
import com.rapihhp.app.data.duplicates.DuplicateDetector
import com.rapihhp.app.data.scan.MediaStoreScanner
import com.rapihhp.app.data.scan.SafFolderScanner
import com.rapihhp.app.domain.repository.ScanRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class DefaultScanRepository @Inject constructor(
    private val scanSessionDao: ScanSessionDao,
    private val scannedFileDao: ScannedFileDao,
    private val folderPermissionDao: FolderPermissionDao,
    private val mediaStoreScanner: MediaStoreScanner,
    private val safFolderScanner: SafFolderScanner,
    private val duplicateDetector: DuplicateDetector,
) : ScanRepository {

    override fun observeLatestCompletedSession(): Flow<ScanSession?> =
        scanSessionDao.observeLatestCompleted().map { it?.toDomain() }

    override fun observeScannedFiles(sessionId: String): Flow<List<ScannedFile>> =
        scannedFileDao.observeForSession(sessionId).map { list -> list.map { it.toDomain() } }

    override suspend fun runScan(
        onProgress: suspend (ScanProgress) -> Unit,
    ): ScanRunResult = withContext(Dispatchers.IO) {
        val sessionId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis() / 1000L
        val session = ScanSession(
            id = sessionId,
            startedAt = now,
            completedAt = null,
            status = ScanStatus.RUNNING,
            filesScanned = 0,
            bytesScanned = 0,
            duplicateBytes = 0,
            reclaimableCandidateBytes = 0,
            errorMessage = null,
        )
        scanSessionDao.upsert(session.toEntity(null))

        var summary = FileClassifier.emptySummary()

        suspend fun persistBatch(batch: List<ScannedFile>) {
            summary = batch.fold(summary) { acc, file ->
                with(FileClassifier) { acc.plus(file) }
            }
            scannedFileDao.upsertAll(batch.map { it.toEntity(sessionId) })
        }

        try {
            val mediaResult = mediaStoreScanner.scan(
                onBatch = ::persistBatch,
                onProgress = onProgress,
            )

            val folders = folderPermissionDao.getAll().map { it.toDomain() }
            val safResult = safFolderScanner.scan(
                folders = folders,
                initialFiles = mediaResult.filesFound,
                initialBytes = mediaResult.bytesAnalyzed,
                initialInaccessibleSources = mediaResult.inaccessibleSources,
                onBatch = ::persistBatch,
                onProgress = onProgress,
            )

            val finalSummary = summary.copy(
                inaccessibleSources = safResult.inaccessibleSources.toList()
            )

            // Step 3: Run Duplicate Detector on scanned files
            val currentScannedFiles = scannedFileDao.getForSession(sessionId).map { it.toDomain() }
            val duplicateGroups = duplicateDetector.detectDuplicates(
                files = currentScannedFiles,
                onProgress = onProgress,
                onFileHashComputed = { stableId, hash ->
                    scannedFileDao.updateHash(sessionId, stableId, hash)
                },
            )
            val duplicateBytes = duplicateGroups.sumOf { it.reclaimableBytes }

            val completedSession = session.copy(
                completedAt = System.currentTimeMillis() / 1000L,
                status = ScanStatus.COMPLETED,
                filesScanned = finalSummary.filesScanned,
                bytesScanned = finalSummary.bytesScanned,
                duplicateBytes = duplicateBytes,
            )
            scanSessionDao.upsert(completedSession.toEntity(finalSummary))

            // Clean up stale data from old incomplete sessions
            scanSessionDao.deleteIncomplete()
            scannedFileDao.deleteIncompleteSessionFiles()

            ScanRunResult(completedSession, finalSummary)
        } catch (ce: CancellationException) {
            val cancelled = session.copy(
                completedAt = System.currentTimeMillis() / 1000L,
                status = ScanStatus.CANCELLED,
            )
            withContext(NonCancellable) {
                scanSessionDao.upsert(cancelled.toEntity(null))
                scannedFileDao.deleteForSession(sessionId)
            }
            ScanRunResult(cancelled, null)
        } catch (e: Exception) {
            val failed = session.copy(
                completedAt = System.currentTimeMillis() / 1000L,
                status = ScanStatus.FAILED,
                errorMessage = e::class.simpleName?.take(100),
            )
            withContext(NonCancellable) {
                scanSessionDao.upsert(failed.toEntity(null))
                scannedFileDao.deleteForSession(sessionId)
            }
            ScanRunResult(failed, null)
        }
    }

    override suspend fun addSafFolder(uri: String, displayName: String) {
        folderPermissionDao.upsert(
            FolderPermissionEntity(uri, displayName, System.currentTimeMillis() / 1000L)
        )
    }

    override fun observeSafFolders(): Flow<List<FolderPermission>> =
        folderPermissionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun removeSafFolder(uri: String) {
        folderPermissionDao.delete(uri)
    }
}
