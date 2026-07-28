package com.rapihhp.app.feature.dashboard

import android.app.AppOpsManager
import android.content.Context
import android.os.Build
import android.os.Process
import android.os.StatFs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rapihhp.app.domain.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Ready(
        val storageOverview: StorageOverview,
        val hasUsageAccess: Boolean,
        val recommendations: List<DashboardRecommendation>,
        val lastScanTimeEpochSeconds: Long?,
    ) : DashboardUiState
    data object Error : DashboardUiState
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scanRepository: ScanRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            try {
                val overview = withContext(Dispatchers.IO) {
                    readStorageOverview(context)
                } ?: run {
                    _uiState.value = DashboardUiState.Error
                    return@launch
                }
                val hasUsageAccess = hasUsageStatsAccess(context)
                val latestSession = scanRepository.observeLatestCompletedSession().first()
                val lastScanTime = latestSession?.completedAt
                _uiState.value = DashboardUiState.Ready(
                    storageOverview = overview,
                    hasUsageAccess = hasUsageAccess,
                    recommendations = dashboardRecommendations(
                        storageStatus = overview.status,
                        hasUsageAccess = hasUsageAccess,
                        lastScanTimeEpochSeconds = lastScanTime,
                    ),
                    lastScanTimeEpochSeconds = lastScanTime,
                )
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.value = DashboardUiState.Error
            }
        }
    }
}

private fun readStorageOverview(context: Context): StorageOverview? {
    val stats = StatFs(context.filesDir.absolutePath)
    val totalBytes = stats.totalBytes
    val availableBytes = stats.availableBytes
    return StorageOverview.from(totalBytes = totalBytes, availableBytes = availableBytes)
}

@Suppress("DEPRECATION")
private fun hasUsageStatsAccess(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
    } else {
        appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
    }
    return mode == AppOpsManager.MODE_ALLOWED
}
