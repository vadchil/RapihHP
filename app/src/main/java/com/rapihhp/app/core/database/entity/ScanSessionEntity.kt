package com.rapihhp.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rapihhp.app.core.model.ScanSession
import com.rapihhp.app.core.model.ScanSource
import com.rapihhp.app.core.model.ScanStatus
import com.rapihhp.app.core.model.ScanSummary

@Entity(tableName = "scan_sessions")
data class ScanSessionEntity(
    @PrimaryKey val id: String,
    val startedAt: Long,
    val completedAt: Long?,
    val status: String,
    val filesScanned: Long,
    val bytesScanned: Long,
    val duplicateBytes: Long,
    val reclaimableCandidateBytes: Long,
    val largeFileCount: Int,
    val screenshotCount: Int,
    val downloadCount: Int,
    val apkCount: Int,
    val emptyFileCount: Int,
    val inaccessibleSources: String,
    val errorMessage: String?,
)

fun ScanSessionEntity.toDomain() = ScanSession(
    id = id,
    startedAt = startedAt,
    completedAt = completedAt,
    status = ScanStatus.valueOf(status),
    filesScanned = filesScanned,
    bytesScanned = bytesScanned,
    duplicateBytes = duplicateBytes,
    reclaimableCandidateBytes = reclaimableCandidateBytes,
    errorMessage = errorMessage,
)

fun ScanSessionEntity.toSummary() = ScanSummary(
    filesScanned = filesScanned,
    bytesScanned = bytesScanned,
    largeFileCount = largeFileCount,
    screenshotCount = screenshotCount,
    downloadCount = downloadCount,
    apkCount = apkCount,
    emptyFileCount = emptyFileCount,
    inaccessibleSources = if (inaccessibleSources.isEmpty()) {
        emptyList()
    } else {
        inaccessibleSources.split(",").map { ScanSource.valueOf(it) }
    },
)

fun ScanSession.toEntity(
    summary: ScanSummary?,
) = ScanSessionEntity(
    id = id,
    startedAt = startedAt,
    completedAt = completedAt,
    status = status.name,
    filesScanned = filesScanned,
    bytesScanned = bytesScanned,
    duplicateBytes = duplicateBytes,
    reclaimableCandidateBytes = reclaimableCandidateBytes,
    largeFileCount = summary?.largeFileCount ?: 0,
    screenshotCount = summary?.screenshotCount ?: 0,
    downloadCount = summary?.downloadCount ?: 0,
    apkCount = summary?.apkCount ?: 0,
    emptyFileCount = summary?.emptyFileCount ?: 0,
    inaccessibleSources = summary?.inaccessibleSources?.joinToString(",") { it.name } ?: "",
    errorMessage = errorMessage,
)
