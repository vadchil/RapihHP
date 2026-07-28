package com.rapihhp.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rapihhp.app.core.database.entity.CleanupRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CleanupRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: CleanupRecordEntity)

    @Query("SELECT * FROM cleanup_records ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<CleanupRecordEntity>>

    @Query("SELECT COUNT(*) FROM cleanup_records")
    suspend fun count(): Int

    @Query("DELETE FROM cleanup_records")
    suspend fun deleteAll()
}
