package com.rapihhp.app.core.database.entity

import androidx.room.Entity
import com.rapihhp.app.core.model.FileCategory
import com.rapihhp.app.core.model.FileSource
import com.rapihhp.app.core.model.ScannedFile

@Entity(
    tableName = "scanned_files",
    primaryKeys = ["scanSessionId", "stableId"],
)
data class ScannedFileEntity(
    val scanSessionId: String,
    val stableId: String,
    val uri: String,
    val displayName: String,
    val sizeBytes: Long,
    val mimeType: String?,
    val category: String,
    val relativePath: String?,
    val dateModifiedEpochSeconds: Long?,
    val dateAddedEpochSeconds: Long?,
    val source: String,
    val canRequestTrash: Boolean,
    val canRequestDelete: Boolean,
    val hash: String?,
    val widthPixels: Long?,
    val heightPixels: Long?,
)

fun ScannedFileEntity.toDomain() = ScannedFile(
    stableId = stableId,
    uri = uri,
    displayName = displayName,
    sizeBytes = sizeBytes,
    mimeType = mimeType,
    category = FileCategory.valueOf(category),
    relativePath = relativePath,
    dateModifiedEpochSeconds = dateModifiedEpochSeconds,
    dateAddedEpochSeconds = dateAddedEpochSeconds,
    source = FileSource.valueOf(source),
    canRequestTrash = canRequestTrash,
    canRequestDelete = canRequestDelete,
    hash = hash,
    widthPixels = widthPixels,
    heightPixels = heightPixels,
)

fun ScannedFile.toEntity(scanSessionId: String) = ScannedFileEntity(
    scanSessionId = scanSessionId,
    stableId = stableId,
    uri = uri,
    displayName = displayName,
    sizeBytes = sizeBytes,
    mimeType = mimeType,
    category = category.name,
    relativePath = relativePath,
    dateModifiedEpochSeconds = dateModifiedEpochSeconds,
    dateAddedEpochSeconds = dateAddedEpochSeconds,
    source = source.name,
    canRequestTrash = canRequestTrash,
    canRequestDelete = canRequestDelete,
    hash = hash,
    widthPixels = widthPixels,
    heightPixels = heightPixels,
)
