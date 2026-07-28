package com.rapihhp.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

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
