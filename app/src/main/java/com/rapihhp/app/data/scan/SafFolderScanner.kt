package com.rapihhp.app.data.scan

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.rapihhp.app.core.model.FileSource
import com.rapihhp.app.core.model.FolderPermission
import com.rapihhp.app.core.model.ScannedFile
import com.rapihhp.app.core.model.ScanProgress
import com.rapihhp.app.core.model.ScanSource
import com.rapihhp.app.core.util.FileClassifier
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.ArrayDeque
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

@Singleton
class SafFolderScanner @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val resolver = context.contentResolver

    suspend fun scan(
        folders: List<FolderPermission>,
        initialFiles: Long,
        initialBytes: Long,
        initialInaccessibleSources: Set<ScanSource>,
        onBatch: suspend (List<ScannedFile>) -> Unit,
        onProgress: suspend (ScanProgress) -> Unit,
    ): ScanSourceResult = withContext(Dispatchers.IO) {
        var files = 0L
        var bytes = 0L
        val inaccessible = initialInaccessibleSources.toMutableSet()

        for (folder in folders) {
            currentCoroutineContext().ensureActive()
            onProgress(
                ScanProgress(
                    ScanSource.SAF,
                    initialFiles + files,
                    initialBytes + bytes,
                    inaccessible.toList(),
                )
            )
            try {
                val result = scanTree(
                    treeUri = Uri.parse(folder.uri),
                    filesBefore = initialFiles + files,
                    bytesBefore = initialBytes + bytes,
                    inaccessible = inaccessible,
                    onBatch = onBatch,
                    onProgress = onProgress,
                )
                files += result.first
                bytes += result.second
            } catch (_: SecurityException) {
                inaccessible += ScanSource.SAF
            } catch (_: IllegalArgumentException) {
                inaccessible += ScanSource.SAF
            } catch (_: IllegalStateException) {
                inaccessible += ScanSource.SAF
            }
        }

        ScanSourceResult(files, bytes, inaccessible)
    }

    private suspend fun scanTree(
        treeUri: Uri,
        filesBefore: Long,
        bytesBefore: Long,
        inaccessible: Set<ScanSource>,
        onBatch: suspend (List<ScannedFile>) -> Unit,
        onProgress: suspend (ScanProgress) -> Unit,
    ): Pair<Long, Long> {
        val rootDocumentId = DocumentsContract.getTreeDocumentId(treeUri)
        val canDelete = resolver.persistedUriPermissions.any {
            it.uri == treeUri && it.isWritePermission
        }
        val pending = ArrayDeque<String>()
        pending += rootDocumentId
        val batch = ArrayList<ScannedFile>(BATCH_SIZE)
        var files = 0L
        var bytes = 0L

        while (pending.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val parentId = pending.removeFirst()
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
            resolver.query(childrenUri, PROJECTION, null, null, null)?.use { cursor ->
                val documentIdIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)
                val mimeIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val modifiedIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                while (cursor.moveToNext()) {
                    currentCoroutineContext().ensureActive()
                    val documentId = cursor.getString(documentIdIndex) ?: continue
                    val name = cursor.getString(nameIndex) ?: ""
                    val mime = cursor.getString(mimeIndex)
                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        pending += documentId
                        continue
                    }
                    val size = cursor.nullableLong(sizeIndex)?.coerceAtLeast(0L) ?: 0L
                    val documentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)
                    batch += ScannedFile(
                        stableId = "saf:${treeUri}:$documentId",
                        uri = documentUri.toString(),
                        displayName = name,
                        sizeBytes = size,
                        mimeType = mime,
                        category = FileClassifier.determineCategory(name, mime),
                        relativePath = documentId.substringBeforeLast('/', missingDelimiterValue = ""),
                        dateModifiedEpochSeconds = cursor.nullableLong(modifiedIndex)?.div(1000L),
                        dateAddedEpochSeconds = null,
                        source = FileSource.SAF,
                        canRequestTrash = false,
                        canRequestDelete = canDelete,
                    )
                    files++
                    bytes += size

                    if (batch.size == BATCH_SIZE) {
                        onBatch(batch.toList())
                        batch.clear()
                        onProgress(
                            ScanProgress(
                                ScanSource.SAF,
                                filesBefore + files,
                                bytesBefore + bytes,
                                inaccessible.toList(),
                            )
                        )
                    }
                }
            }
        }
        if (batch.isNotEmpty()) onBatch(batch)
        onProgress(
            ScanProgress(
                ScanSource.SAF,
                filesBefore + files,
                bytesBefore + bytes,
                inaccessible.toList(),
            )
        )
        return files to bytes
    }

    private fun android.database.Cursor.nullableLong(index: Int): Long? =
        if (isNull(index)) null else getLong(index)

    private companion object {
        const val BATCH_SIZE = 200
        val PROJECTION = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )
    }
}
