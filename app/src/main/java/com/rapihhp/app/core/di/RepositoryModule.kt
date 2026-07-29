package com.rapihhp.app.core.di

import com.rapihhp.app.data.repository.DataStoreSettingsRepository
import com.rapihhp.app.data.repository.DefaultAppUsageRepository
import com.rapihhp.app.data.repository.DefaultCleanupRepository
import com.rapihhp.app.data.repository.DefaultScanRepository
import com.rapihhp.app.domain.repository.AppUsageRepository
import com.rapihhp.app.domain.repository.CleanupRepository
import com.rapihhp.app.domain.repository.ScanRepository
import com.rapihhp.app.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindSettingsRepository(
        implementation: DataStoreSettingsRepository,
    ): SettingsRepository

    @Binds
    abstract fun bindScanRepository(
        implementation: DefaultScanRepository,
    ): ScanRepository

    @Binds
    abstract fun bindCleanupRepository(
        implementation: DefaultCleanupRepository,
    ): CleanupRepository

    @Binds
    abstract fun bindAppUsageRepository(
        implementation: DefaultAppUsageRepository,
    ): AppUsageRepository
}
