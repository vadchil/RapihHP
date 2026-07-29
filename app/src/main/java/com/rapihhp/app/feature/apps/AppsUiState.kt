package com.rapihhp.app.feature.apps

import com.rapihhp.app.core.model.AppUsageCategory
import com.rapihhp.app.core.model.AppUsageInfo

sealed interface AppsUiState {
    data object Loading : AppsUiState
    data object PermissionRequired : AppsUiState
    data class Loaded(
        val categories: Map<AppUsageCategory, List<AppUsageInfo>>,
        val selectedCategory: AppUsageCategory?,
        val totalCount: Int,
    ) : AppsUiState
    data object Empty : AppsUiState
    data object Error : AppsUiState
}
