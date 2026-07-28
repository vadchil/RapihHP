package com.rapihhp.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rapihhp.app.core.model.FolderPermission

@Entity(tableName = "folder_permissions")
data class FolderPermissionEntity(
    @PrimaryKey val uri: String,
    val displayName: String,
    val addedAt: Long,
)

fun FolderPermissionEntity.toDomain() = FolderPermission(uri, displayName, addedAt)
fun FolderPermission.toEntity() = FolderPermissionEntity(uri, displayName, addedAt)
