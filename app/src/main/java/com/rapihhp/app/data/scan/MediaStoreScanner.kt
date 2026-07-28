package com.rapihhp.app.data.scan

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.rapihhp.app.core.model.FileSource
import com.rapihhp.app.core.model.ScannedFile
import com.rapihhp.app.core.model.ScanProgress
import com.rapihhp.app.core.model.ScanSource
import com.rapihhp.app.core.util.FileClassifier
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

@Singleton
class MediaStoreScanner @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val resolver = context.contentResolver

    suspend fun scan(
        onBatch: suspend (List<ScannedFile>) -> Unit,
        onProgress: suspend (ScanProgress) -> Unit,
    ): ScanSourceResult = withContext(Dispatchers.IO) {
        var totalFiles = 0L
        var totalBytes = 0L
        val inaccessible = linkedSetOf<ScanSource>()

        for (spec in sources()) {
            currentCoroutineContext().ensureActive()
            onProgress(ScanProgress(spec.source, totalFiles, totalBytes, inaccessible.toList()))
            try {
                val result = scanSource(spec, totalFiles, totalBytes, onBatch, onProgress, inaccessible)
                totalFiles += result.first
                totalBytes += result.second
            } catch (_: SecurityException) {
                inaccessible += spec.source
            } catch (_: IllegalArgumentException) {
                inaccessible += spec.source
            } catch (_: IllegalStateException) {
                inaccessible += spec.source
            }
        }

        ScanSourceResult(totalFiles, totalBytes, inaccessible)
    }

    private suspend fun scanSource(
        spec: SourceSpec,
        filesBefore: Long,
        bytesBefore: Long,
        onBatch: suspend (List<ScannedFile>) -> Unit,
        onProgress: suspend (ScanProgress) -> Unit,
        inaccessible: Set<ScanSource>,
    ): Pair<Long, Long> {
        var sourceFiles = 0L
        var sourceBytes = 0L
        val batch = ArrayList<ScannedFile>(BATCH_SIZE)
        val projection = buildList {
            add(MediaStore.MediaColumns._ID)
            add(MediaStore.MediaColumns.DISPLAY_NAME)
            add(MediaStore.MediaColumns.SIZE)
            add(MediaStore.MediaColumns.MIME_TYPE)
            add(MediaStore.MediaColumns.DATE_MODIFIED)
            add(MediaStore.MediaColumns.DATE_ADDED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.MediaColumns.RELATIVE_PATH)
            }
            add(MediaStore.MediaColumns.WIDTH)
            add(MediaStore.MediaColumns.HEIGHT)
        }.toTypedArray()

        resolver.query(spec.uri, projection, spec.selection, spec.selectionArgs, null)?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameIndex = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val mimeIndex = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
            val modifiedIndex = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
            val addedIndex = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            val pathIndex = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
            } else {
                -1
            }
            val widthIndex = cursor.getColumnIndex(MediaStore.MediaColumns.WIDTH)
            val heightIndex = cursor.getColumnIndex(MediaStore.MediaColumns.HEIGHT)

            while (cursor.moveToNext()) {
                currentCoroutineContext().ensureActive()
                val id = cursor.getLong(idIndex)
                val name = cursor.getString(nameIndex) ?: ""
                val size = cursor.getLong(sizeIndex).coerceAtLeast(0L)
                val mime = cursor.getString(mimeIndex)
                val itemUri = ContentUris.withAppendedId(spec.uri, id)
                batch += ScannedFile(
                    stableId = itemUri.toString(),
                    uri = itemUri.toString(),
                    displayName = name,
                    sizeBytes = size,
                    mimeType = mime,
                    category = FileClassifier.determineCategory(name, mime),
                    relativePath = pathIndex.takeIf { it >= 0 }?.let(cursor::getString),
                    dateModifiedEpochSeconds = cursor.nullableLong(modifiedIndex),
                    dateAddedEpochSeconds = cursor.nullableLong(addedIndex),
                    source = FileSource.MEDIA_STORE,
                    canRequestTrash = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R,
                    canRequestDelete = true,
                    widthPixels = widthIndex.takeIf { it >= 0 }?.let { cursor.nullableLong(it) },
                    heightPixels = heightIndex.takeIf { it >= 0 }?.let { cursor.nullableLong(it) },
                )
                sourceFiles++
                sourceBytes += size

                if (batch.size == BATCH_SIZE) {
                    onBatch(batch.toList())
                    batch.clear()
                    onProgress(
                        ScanProgress(
                            spec.source,
                            filesBefore + sourceFiles,
                            bytesBefore + sourceBytes,
                            inaccessible.toList(),
                        )
                    )
                }
            }
        }
        if (batch.isNotEmpty()) onBatch(batch)
        onProgress(
            ScanProgress(
                spec.source,
                filesBefore + sourceFiles,
                bytesBefore + sourceBytes,
                inaccessible.toList(),
            )
        )
        return sourceFiles to sourceBytes
    }

    private fun sources(): List<SourceSpec> = buildList {
        add(SourceSpec(ScanSource.IMAGES, MediaStore.Images.Media.EXTERNAL_CONTENT_URI))
        add(SourceSpec(ScanSource.VIDEOS, MediaStore.Video.Media.EXTERNAL_CONTENT_URI))
        add(SourceSpec(ScanSource.AUDIO, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            add(SourceSpec(ScanSource.DOWNLOADS, MediaStore.Downloads.EXTERNAL_CONTENT_URI))
        }
        val mediaTypeColumn = MediaStore.Files.FileColumns.MEDIA_TYPE
        val selection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "$mediaTypeColumn = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} NOT LIKE ?"
        } else {
            "$mediaTypeColumn = ?"
        }
        val args = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            arrayOf(MediaStore.Files.FileColumns.MEDIA_TYPE_NONE.toString(), "Download/%")
        } else {
            arrayOf(MediaStore.Files.FileColumns.MEDIA_TYPE_NONE.toString())
        }
        add(
            SourceSpec(
                ScanSource.FILES,
                MediaStore.Files.getContentUri("external"),
                selection,
                args,
            )
        )
    }

    private data class SourceSpec(
        val source: ScanSource,
        val uri: Uri,
        val selection: String? = null,
        val selectionArgs: Array<String>? = null,
    )

    private fun android.database.Cursor.nullableLong(index: Int): Long? =
        if (isNull(index)) null else getLong(index)

    private companion object {
        const val BATCH_SIZE = 200
    }
}
