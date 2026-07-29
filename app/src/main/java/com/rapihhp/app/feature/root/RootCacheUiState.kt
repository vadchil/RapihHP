package com.rapihhp.app.feature.root

import com.rapihhp.app.core.root.RootAvailability
import com.rapihhp.app.core.root.RootCacheTarget
import com.rapihhp.app.core.root.RootCleanupResult

sealed interface RootCacheUiState {
    data object Loading : RootCacheUiState
    data class Unavailable(val availability: RootAvailability) : RootCacheUiState
    data class Ready(
        val targets: List<RootCacheTarget>,
        val selectedPaths: Set<String> = emptySet(),
        val isAnalyzing: Boolean = false,
        val isCleaning: Boolean = false,
        val result: RootCleanupResult? = null,
    ) : RootCacheUiState
}
