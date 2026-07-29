package com.rapihhp.app.data.repository

import com.rapihhp.app.core.datastore.SettingsDataStore
import com.rapihhp.app.core.model.ScheduledScanInterval
import com.rapihhp.app.core.ui.theme.ThemeMode
import com.rapihhp.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: SettingsDataStore
) : SettingsRepository {
    override val themeMode: Flow<ThemeMode> = dataStore.themeMode
    override val isOnboardingCompleted: Flow<Boolean> = dataStore.isOnboardingCompleted
    override val scheduledScanInterval: Flow<ScheduledScanInterval> = dataStore.scheduledScanInterval

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.setThemeMode(mode)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.setOnboardingCompleted(completed)
    }

    override suspend fun setScheduledScanInterval(interval: ScheduledScanInterval) {
        dataStore.setScheduledScanInterval(interval)
    }
}
