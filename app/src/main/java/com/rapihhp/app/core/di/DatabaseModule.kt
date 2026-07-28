package com.rapihhp.app.core.di

import android.content.Context
import androidx.room.Room
import com.rapihhp.app.core.database.RapihHpDatabase
import com.rapihhp.app.core.database.dao.CleanupRecordDao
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
            "rapihhp.db"
        ).build()
    }

    @Provides
    fun provideCleanupRecordDao(database: RapihHpDatabase): CleanupRecordDao =
        database.cleanupRecordDao()
}
