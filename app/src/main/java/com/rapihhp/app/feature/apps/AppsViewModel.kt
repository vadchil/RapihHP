package com.rapihhp.app.feature.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rapihhp.app.core.model.AppUsageCategory
import com.rapihhp.app.domain.repository.AppUsageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface AppsAction {
    data object OpenUsageAccessSettings : AppsAction
    data class OpenAppDetails(val packageName: String) : AppsAction
    data class UninstallApp(val packageName: String) : AppsAction
}

@HiltViewModel
class AppsViewModel @Inject constructor(
    private val repository: AppUsageRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<AppsUiState>(AppsUiState.Loading)
    val uiState: StateFlow<AppsUiState> = _uiState.asStateFlow()

    private val _events = Channel<AppsAction>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var selectedCategory: AppUsageCategory? = null
    private var refreshJob: Job? = null

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            if (!repository.hasUsageAccess()) {
                _uiState.value = AppsUiState.PermissionRequired
                return@launch
            }
            _uiState.value = AppsUiState.Loading
            try {
                val apps = repository.getAppsWithUsage()
                if (apps.isEmpty()) {
                    _uiState.value = AppsUiState.Empty
                } else {
                    _uiState.value = AppsUiState.Loaded(
                        categories = apps.groupBy { it.category },
                        selectedCategory = selectedCategory,
                        totalCount = apps.size,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.value = AppsUiState.Error
            }
        }
    }

    fun selectCategory(category: AppUsageCategory?) {
        selectedCategory = category
        val current = _uiState.value
        if (current is AppsUiState.Loaded) {
            _uiState.value = current.copy(selectedCategory = category)
        }
    }

    fun openUsageAccessSettings() {
        viewModelScope.launch { _events.send(AppsAction.OpenUsageAccessSettings) }
    }

    fun openAppDetails(packageName: String) {
        viewModelScope.launch { _events.send(AppsAction.OpenAppDetails(packageName)) }
    }

    fun uninstallApp(packageName: String) {
        viewModelScope.launch { _events.send(AppsAction.UninstallApp(packageName)) }
    }
}
