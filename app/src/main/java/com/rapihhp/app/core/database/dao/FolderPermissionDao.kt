package com.rapihhp.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rapihhp.app.core.database.entity.FolderPermissionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderPermissionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(permission: FolderPermissionEntity)

    @Query("SELECT * FROM folder_permissions ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<FolderPermissionEntity>>

    @Query("SELECT * FROM folder_permissions ORDER BY addedAt DESC")
    suspend fun getAll(): List<FolderPermissionEntity>

    @Query("DELETE FROM folder_permissions WHERE uri = :uri")
    suspend fun delete(uri: String)
}
