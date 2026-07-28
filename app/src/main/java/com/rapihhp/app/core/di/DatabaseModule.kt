package com.rapihhp.app.core.di

import android.content.Context
import androidx.room.Room
import com.rapihhp.app.core.database.RapihHpDatabase
import com.rapihhp.app.core.database.dao.CleanupRecordDao
import com.rapihhp.app.core.database.dao.FileHashCacheDao
import com.rapihhp.app.core.database.dao.FolderPermissionDao
import com.rapihhp.app.core.database.dao.ScanSessionDao
import com.rapihhp.app.core.database.dao.ScannedFileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RapihHpDatabase {
        return Room.databaseBuilder(
            context,
            RapihHpDatabase::class.java,
            "rapihhp.db",
        ).addMigrations(
            RapihHpDatabase.MIGRATION_1_2,
            RapihHpDatabase.MIGRATION_2_3,
        ).build()
    }

    @Provides
    fun provideCleanupRecordDao(database: RapihHpDatabase): CleanupRecordDao =
        database.cleanupRecordDao()

    @Provides
    fun provideScanSessionDao(database: RapihHpDatabase): ScanSessionDao =
        database.scanSessionDao()

    @Provides
    fun provideScannedFileDao(database: RapihHpDatabase): ScannedFileDao =
        database.scannedFileDao()

    @Provides
    fun provideFolderPermissionDao(database: RapihHpDatabase): FolderPermissionDao =
        database.folderPermissionDao()

    @Provides
    fun provideFileHashCacheDao(database: RapihHpDatabase): FileHashCacheDao =
        database.fileHashCacheDao()
}
