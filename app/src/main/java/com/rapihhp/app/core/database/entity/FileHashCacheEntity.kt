package com.rapihhp.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "file_hash_cache")
data class FileHashCacheEntity(
    @PrimaryKey val uri: String,
    val sizeBytes: Long,
    val modifiedEpochSeconds: Long?,
    val partialHash: String,
    val fullHash: String?,
    val updatedAtEpochSeconds: Long,
)
