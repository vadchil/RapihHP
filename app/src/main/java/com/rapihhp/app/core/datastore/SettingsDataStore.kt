package com.rapihhp.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rapihhp.app.core.model.ScheduledScanInterval
import com.rapihhp.app.core.ui.theme.ThemeMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(
    private val context: Context
) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val onboardingCompletedKey = booleanPreferencesKey("onboarding_completed")
    private val scheduledScanIntervalKey = stringPreferencesKey("scheduled_scan_interval")

    private fun safePreferences(): Flow<Preferences> = context.dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }

    val themeMode: Flow<ThemeMode> = safePreferences()
        .map { prefs -> ThemeMode.fromStorageValue(prefs[themeModeKey]) }

    val isOnboardingCompleted: Flow<Boolean> = safePreferences()
        .map { prefs -> prefs[onboardingCompletedKey] ?: false }

    val scheduledScanInterval: Flow<ScheduledScanInterval> = safePreferences()
        .map { prefs -> ScheduledScanInterval.fromStorageValue(prefs[scheduledScanIntervalKey]) }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[themeModeKey] = mode.storageValue
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[onboardingCompletedKey] = completed
        }
    }

    suspend fun setScheduledScanInterval(interval: ScheduledScanInterval) {
        context.dataStore.edit { prefs ->
            prefs[scheduledScanIntervalKey] = interval.storageValue
        }
    }
}
