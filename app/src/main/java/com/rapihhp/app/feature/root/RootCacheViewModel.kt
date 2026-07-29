package com.rapihhp.app.feature.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rapihhp.app.core.root.RootAvailability
import com.rapihhp.app.core.root.RootCacheTarget
import com.rapihhp.app.core.root.RootGateway
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RootCacheViewModel @Inject constructor(
    private val rootGateway: RootGateway,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RootCacheUiState>(RootCacheUiState.Loading)
    val uiState: StateFlow<RootCacheUiState> = _uiState.asStateFlow()

    init {
        checkAvailabilityAndLoad()
    }

    fun checkAvailabilityAndLoad() {
        viewModelScope.launch {
            _uiState.value = RootCacheUiState.Loading
            val availability = rootGateway.checkAvailability()
            if (availability != RootAvailability.Granted) {
                _uiState.value = RootCacheUiState.Unavailable(availability)
                return@launch
            }

            loadTargets()
        }
    }

    fun loadTargets() {
        viewModelScope.launch {
            val currentState = _uiState.value
            val currentSelected = (currentState as? RootCacheUiState.Ready)?.selectedPaths ?: emptySet()
            _uiState.value = RootCacheUiState.Ready(
                targets = emptyList(),
                selectedPaths = currentSelected,
                isAnalyzing = true,
            )

            val targets = rootGateway.analyzeCacheTargets()
            _uiState.value = RootCacheUiState.Ready(
                targets = targets,
                selectedPaths = targets.map { it.cachePath }.toSet(),
                isAnalyzing = false,
            )
        }
    }

    fun toggleTarget(path: String) {
        val currentState = _uiState.value as? RootCacheUiState.Ready ?: return
        val updated = currentState.selectedPaths.toMutableSet()
        if (updated.contains(path)) {
            updated.remove(path)
        } else {
            updated.add(path)
        }
        _uiState.value = currentState.copy(selectedPaths = updated)
    }

    fun cleanSelectedCaches() {
        val currentState = _uiState.value as? RootCacheUiState.Ready ?: return
        if (currentState.isCleaning || currentState.selectedPaths.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = currentState.copy(isCleaning = true)

            val selectedTargets = currentState.targets.filter { it.cachePath in currentState.selectedPaths }
            val cleanupResult = rootGateway.cleanSelectedCaches(selectedTargets)

            val refreshedTargets = rootGateway.analyzeCacheTargets()
            _uiState.value = RootCacheUiState.Ready(
                targets = refreshedTargets,
                selectedPaths = refreshedTargets.map { it.cachePath }.toSet(),
                isAnalyzing = false,
                isCleaning = false,
                result = cleanupResult,
            )
        }
    }

    fun clearResult() {
        val currentState = _uiState.value as? RootCacheUiState.Ready ?: return
        _uiState.value = currentState.copy(result = null)
    }
}
