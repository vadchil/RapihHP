package com.rapihhp.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rapihhp.app.core.model.ScheduledScanInterval
import com.rapihhp.app.core.ui.theme.ThemeMode
import com.rapihhp.app.data.work.ScheduledScanScheduler
import com.rapihhp.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data class Ready(
        val themeMode: ThemeMode,
        val isOnboardingCompleted: Boolean,
        val isSavingOnboarding: Boolean,
        val onboardingSaveFailed: Boolean,
        val scheduledScanInterval: ScheduledScanInterval = ScheduledScanInterval.DISABLED,
    ) : SettingsUiState
}

private enum class OnboardingWriteState {
    Idle,
    Saving,
    Failed,
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val scheduledScanScheduler: ScheduledScanScheduler,
) : ViewModel() {
    private val onboardingWriteState = MutableStateFlow(OnboardingWriteState.Idle)

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ThemeMode.System,
    )

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.themeMode,
        settingsRepository.isOnboardingCompleted,
        onboardingWriteState,
        settingsRepository.scheduledScanInterval,
    ) { themeMode, isOnboardingCompleted, writeState, scanInterval ->
        SettingsUiState.Ready(
            themeMode = themeMode,
            isOnboardingCompleted = isOnboardingCompleted,
            isSavingOnboarding = writeState == OnboardingWriteState.Saving,
            onboardingSaveFailed = writeState == OnboardingWriteState.Failed,
            scheduledScanInterval = scanInterval,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState.Loading,
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setScheduledScanInterval(interval: ScheduledScanInterval) {
        viewModelScope.launch {
            settingsRepository.setScheduledScanInterval(interval)
            scheduledScanScheduler.schedule(interval)
        }
    }

    fun completeOnboarding() {
        if (onboardingWriteState.value == OnboardingWriteState.Saving) return
        viewModelScope.launch {
            onboardingWriteState.value = OnboardingWriteState.Saving
            try {
                settingsRepository.setOnboardingCompleted(true)
                onboardingWriteState.value = OnboardingWriteState.Idle
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                onboardingWriteState.value = OnboardingWriteState.Failed
            }
        }
    }
}
