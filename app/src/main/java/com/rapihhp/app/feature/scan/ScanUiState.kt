package com.rapihhp.app.feature.scan

import com.rapihhp.app.core.model.ScanProgress
import com.rapihhp.app.core.model.ScanSession
import com.rapihhp.app.core.model.ScanSummary

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data object RequestingPermission : ScanUiState
    data class Scanning(val progress: ScanProgress) : ScanUiState
    data class Completed(val session: ScanSession, val summary: ScanSummary) : ScanUiState
    data object Cancelled : ScanUiState
    data class Failed(val message: String) : ScanUiState
}
