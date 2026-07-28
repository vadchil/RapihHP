package com.rapihhp.app.data.repository

import android.annotation.SuppressLint
import android.app.RecoverableSecurityException
import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import com.rapihhp.app.core.database.dao.CleanupRecordDao
import com.rapihhp.app.core.database.entity.toDomain
import com.rapihhp.app.core.database.entity.toEntity
import com.rapihhp.app.core.model.CleanupAction
import com.rapihhp.app.core.model.CleanupItemResult
import com.rapihhp.app.core.model.CleanupItemStatus
import com.rapihhp.app.core.model.CleanupPlan
import com.rapihhp.app.core.model.CleanupRecord
import com.rapihhp.app.core.model.CleanupResult
import com.rapihhp.app.core.model.CleanupSystemRequest
import com.rapihhp.app.core.model.DirectCleanupResult
import com.rapihhp.app.core.model.FileSource
import com.rapihhp.app.core.model.ScannedFile
import com.rapihhp.app.domain.repository.CleanupRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.FileNotFoundException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class DefaultCleanupRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val cleanupRecordDao: CleanupRecordDao,
) : CleanupRepository {
    private val resolver: ContentResolver = context.contentResolver

    override suspend fun prepare(files: List<ScannedFile>, preferTrash: Boolean): CleanupPlan =
        withContext(Dispatchers.IO) {
            val initial = mutableListOf<CleanupItemResult>()
            val existing = files.filter { file ->
                if (exists(file)) true else {
                    initial += CleanupItemResult(file, CleanupItemStatus.ALREADY_MISSING)
                    false
                }
            }
            val trash = existing.filter {
                preferTrash && it.source == FileSource.MEDIA_STORE && it.canRequestTrash &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
            }
            val remaining = existing - trash.toSet()
            val systemDelete = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                remaining.filter { it.source == FileSource.MEDIA_STORE && it.canRequestDelete }
            } else {
                emptyList()
            }
            CleanupPlan(
                trashFiles = trash,
                systemDeleteFiles = systemDelete,
                directDeleteFiles = remaining - systemDelete.toSet(),
                initialResults = initial,
            )
        }

    @SuppressLint("NewApi")
    override fun createSystemRequest(
        files: List<ScannedFile>,
        action: CleanupAction,
    ): CleanupSystemRequest {
        require(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
        val uris = files.map { Uri.parse(it.uri) }
        val sender = when (action) {
            CleanupAction.TRASH -> MediaStore.createTrashRequest(resolver, uris, true).intentSender
            CleanupAction.DELETE -> MediaStore.createDeleteRequest(resolver, uris).intentSender
            CleanupAction.MIXED -> error("Mixed cleanup has no single system request")
        }
        return CleanupSystemRequest(sender, files, action)
    }

    override suspend fun verifySystemResult(
        request: CleanupSystemRequest,
        approved: Boolean,
    ): List<CleanupItemResult> = withContext(Dispatchers.IO) {
        if (!approved) {
            return@withContext request.files.map {
                CleanupItemResult(it, CleanupItemStatus.USER_CANCELLED)
            }
        }
        request.files.map { file ->
            val gone = !exists(file)
            val status = when {
                gone && request.action == CleanupAction.TRASH -> CleanupItemStatus.TRASHED
                gone -> CleanupItemStatus.DELETED
                else -> CleanupItemStatus.FAILED
            }
            CleanupItemResult(file, status)
        }
    }

    @SuppressLint("NewApi")
    override suspend fun deleteDirect(files: List<ScannedFile>): DirectCleanupResult =
        withContext(Dispatchers.IO) {
            val results = mutableListOf<CleanupItemResult>()
            files.forEachIndexed { index, file ->
                if (!file.canRequestDelete) {
                    results += CleanupItemResult(file, CleanupItemStatus.PERMISSION_REVOKED)
                    return@forEachIndexed
                }
                try {
                    val uri = Uri.parse(file.uri)
                    val deleted = if (file.source == FileSource.SAF) {
                        DocumentsContract.deleteDocument(resolver, uri)
                    } else {
                        resolver.delete(uri, null, null) > 0
                    }
                    results += CleanupItemResult(
                        file,
                        if (deleted && !exists(file)) CleanupItemStatus.DELETED else CleanupItemStatus.FAILED,
                    )
                } catch (error: RecoverableSecurityException) {
                    if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
                        return@withContext DirectCleanupResult.ConfirmationRequired(
                            completedResults = results,
                            request = CleanupSystemRequest(
                                intentSender = error.userAction.actionIntent.intentSender,
                                files = listOf(file),
                                action = CleanupAction.DELETE,
                            ),
                            remainingFiles = files.drop(index + 1),
                        )
                    }
                    results += CleanupItemResult(file, CleanupItemStatus.PERMISSION_REVOKED)
                } catch (_: SecurityException) {
                    results += CleanupItemResult(file, CleanupItemStatus.PERMISSION_REVOKED)
                } catch (_: FileNotFoundException) {
                    results += CleanupItemResult(file, CleanupItemStatus.ALREADY_MISSING)
                } catch (_: IllegalArgumentException) {
                    results += CleanupItemResult(file, CleanupItemStatus.ALREADY_MISSING)
                } catch (_: Exception) {
                    results += CleanupItemResult(file, CleanupItemStatus.FAILED)
                }
            }
            DirectCleanupResult.Complete(results)
        }

    override suspend fun saveHistory(result: CleanupResult) {
        val record = CleanupRecord(
            id = UUID.randomUUID().toString(),
            timestamp = System.currentTimeMillis() / 1000L,
            itemCount = result.requestedCount,
            requestedBytes = result.requestedBytes,
            confirmedBytes = result.reclaimedBytes,
            cleanupType = result.action,
            status = result.status,
        )
        cleanupRecordDao.upsert(record.toEntity())
    }

    override fun observeHistory(): Flow<List<CleanupRecord>> =
        cleanupRecordDao.observeAll().map { records -> records.map { it.toDomain() } }

    override suspend fun clearHistory() = cleanupRecordDao.deleteAll()

    private fun exists(file: ScannedFile): Boolean = try {
        val projection = if (file.source == FileSource.SAF) {
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
        } else {
            arrayOf(MediaStore.MediaColumns._ID)
        }
        resolver.query(Uri.parse(file.uri), projection, null, null, null)
            ?.use { it.moveToFirst() } ?: false
    } catch (_: SecurityException) {
        true
    } catch (_: IllegalArgumentException) {
        false
    }
}
