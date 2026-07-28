package com.rapihhp.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rapihhp.app.core.model.CleanupAction
import com.rapihhp.app.core.model.CleanupRecord
import com.rapihhp.app.core.model.CleanupStatus

@Entity(tableName = "cleanup_records")
data class CleanupRecordEntity(
    @PrimaryKey val id: String,
    val timestamp: Long,
    val itemCount: Int,
    val requestedBytes: Long,
    val confirmedBytes: Long?,
    val cleanupType: String,
    val status: String
)

fun CleanupRecordEntity.toDomain() = CleanupRecord(
    id = id,
    timestamp = timestamp,
    itemCount = itemCount,
    requestedBytes = requestedBytes,
    confirmedBytes = confirmedBytes ?: 0L,
    cleanupType = CleanupAction.valueOf(cleanupType),
    status = CleanupStatus.valueOf(status)
)

fun CleanupRecord.toEntity() = CleanupRecordEntity(
    id = id,
    timestamp = timestamp,
    itemCount = itemCount,
    requestedBytes = requestedBytes,
    confirmedBytes = confirmedBytes,
    cleanupType = cleanupType.name,
    status = status.name
)
