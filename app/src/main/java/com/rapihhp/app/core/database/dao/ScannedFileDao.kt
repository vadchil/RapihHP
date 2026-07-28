package com.rapihhp.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rapihhp.app.core.database.entity.ScannedFileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScannedFileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(files: List<ScannedFileEntity>)

    @Query("SELECT * FROM scanned_files WHERE scanSessionId = :scanSessionId")
    fun observeForSession(scanSessionId: String): Flow<List<ScannedFileEntity>>

    @Query("SELECT * FROM scanned_files WHERE scanSessionId = :scanSessionId")
    suspend fun getForSession(scanSessionId: String): List<ScannedFileEntity>

    @Query("DELETE FROM scanned_files WHERE scanSessionId = :scanSessionId")
    suspend fun deleteForSession(scanSessionId: String)

    @Query("DELETE FROM scanned_files WHERE scanSessionId NOT IN (SELECT id FROM scan_sessions WHERE status = 'COMPLETED')")
    suspend fun deleteIncompleteSessionFiles()

    @Query("UPDATE scanned_files SET hash = :hash WHERE scanSessionId = :scanSessionId AND stableId = :stableId")
    suspend fun updateHash(scanSessionId: String, stableId: String, hash: String?)
}
