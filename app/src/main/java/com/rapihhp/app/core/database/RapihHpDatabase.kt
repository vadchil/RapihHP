package com.rapihhp.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rapihhp.app.core.database.dao.CleanupRecordDao
import com.rapihhp.app.core.database.entity.CleanupRecordEntity

@Database(
    entities = [CleanupRecordEntity::class],
    version = 1,
    exportSchema = true
)
abstract class RapihHpDatabase : RoomDatabase() {
    abstract fun cleanupRecordDao(): CleanupRecordDao
}
