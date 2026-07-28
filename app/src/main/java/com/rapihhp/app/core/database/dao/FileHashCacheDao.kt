package com.rapihhp.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rapihhp.app.core.database.entity.FileHashCacheEntity

@Dao
interface FileHashCacheDao {
    @Query("SELECT * FROM file_hash_cache WHERE uri = :uri")
    suspend fun get(uri: String): FileHashCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: FileHashCacheEntity)
}
