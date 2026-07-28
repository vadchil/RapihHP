package com.rapihhp.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rapihhp.app.core.database.dao.CleanupRecordDao
import com.rapihhp.app.core.database.dao.FileHashCacheDao
import com.rapihhp.app.core.database.dao.FolderPermissionDao
import com.rapihhp.app.core.database.dao.ScanSessionDao
import com.rapihhp.app.core.database.dao.ScannedFileDao
import com.rapihhp.app.core.database.entity.CleanupRecordEntity
import com.rapihhp.app.core.database.entity.FileHashCacheEntity
import com.rapihhp.app.core.database.entity.FolderPermissionEntity
import com.rapihhp.app.core.database.entity.ScanSessionEntity
import com.rapihhp.app.core.database.entity.ScannedFileEntity

@Database(
    entities = [
        CleanupRecordEntity::class,
        ScanSessionEntity::class,
        ScannedFileEntity::class,
        FolderPermissionEntity::class,
        FileHashCacheEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
abstract class RapihHpDatabase : RoomDatabase() {
    abstract fun cleanupRecordDao(): CleanupRecordDao
    abstract fun scanSessionDao(): ScanSessionDao
    abstract fun scannedFileDao(): ScannedFileDao
    abstract fun folderPermissionDao(): FolderPermissionDao
    abstract fun fileHashCacheDao(): FileHashCacheDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `scan_sessions` (
                        `id` TEXT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `completedAt` INTEGER,
                        `status` TEXT NOT NULL,
                        `filesScanned` INTEGER NOT NULL,
                        `bytesScanned` INTEGER NOT NULL,
                        `duplicateBytes` INTEGER NOT NULL,
                        `reclaimableCandidateBytes` INTEGER NOT NULL,
                        `largeFileCount` INTEGER NOT NULL,
                        `screenshotCount` INTEGER NOT NULL,
                        `downloadCount` INTEGER NOT NULL,
                        `apkCount` INTEGER NOT NULL,
                        `emptyFileCount` INTEGER NOT NULL,
                        `inaccessibleSources` TEXT NOT NULL,
                        `errorMessage` TEXT,
                        PRIMARY KEY(`id`)
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `scanned_files` (
                        `scanSessionId` TEXT NOT NULL,
                        `stableId` TEXT NOT NULL,
                        `uri` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `sizeBytes` INTEGER NOT NULL,
                        `mimeType` TEXT,
                        `category` TEXT NOT NULL,
                        `relativePath` TEXT,
                        `dateModifiedEpochSeconds` INTEGER,
                        `dateAddedEpochSeconds` INTEGER,
                        `source` TEXT NOT NULL,
                        `canRequestTrash` INTEGER NOT NULL,
                        `canRequestDelete` INTEGER NOT NULL,
                        `hash` TEXT,
                        PRIMARY KEY(`scanSessionId`, `stableId`)
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `folder_permissions` (
                        `uri` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `addedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`uri`)
                    )"""
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `scanned_files` ADD COLUMN `widthPixels` INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE `scanned_files` ADD COLUMN `heightPixels` INTEGER DEFAULT NULL")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `file_hash_cache` (
                        `uri` TEXT NOT NULL,
                        `sizeBytes` INTEGER NOT NULL,
                        `modifiedEpochSeconds` INTEGER,
                        `partialHash` TEXT NOT NULL,
                        `fullHash` TEXT,
                        `updatedAtEpochSeconds` INTEGER NOT NULL,
                        PRIMARY KEY(`uri`)
                    )"""
                )
            }
        }
    }
}
