package com.rapihhp.app.domain.repository

import com.rapihhp.app.core.model.ScheduledScanInterval
import com.rapihhp.app.core.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    val isOnboardingCompleted: Flow<Boolean>
    val scheduledScanInterval: Flow<ScheduledScanInterval>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setScheduledScanInterval(interval: ScheduledScanInterval)
}
