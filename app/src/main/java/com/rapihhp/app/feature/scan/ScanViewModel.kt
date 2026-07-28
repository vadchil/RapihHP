package com.rapihhp.app.feature.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rapihhp.app.core.model.ScanProgress
import com.rapihhp.app.core.model.ScanSource
import com.rapihhp.app.core.model.ScanStatus
import com.rapihhp.app.domain.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val scanRepository: ScanRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    private var scanJob: Job? = null

    fun onPermissionsReady() {
        startScan()
    }

    fun onPermissionsDenied() {
        // proceed with limited access — SAF folders only or whatever MediaStore allows
        startScan()
    }

    fun requestPermissions() {
        _uiState.value = ScanUiState.RequestingPermission
    }

    private fun startScan() {
        if (scanJob?.isActive == true) return
        scanJob = viewModelScope.launch {
            _uiState.value = ScanUiState.Scanning(
                ScanProgress(ScanSource.IMAGES, 0, 0)
            )
            try {
                val result = scanRepository.runScan { progress ->
                    _uiState.value = ScanUiState.Scanning(progress)
                }
                val session = result.session
                when (session.status) {
                    ScanStatus.CANCELLED -> _uiState.value = ScanUiState.Cancelled
                    ScanStatus.FAILED -> _uiState.value = ScanUiState.Failed(session.errorMessage ?: "")
                    ScanStatus.COMPLETED -> {
                        val summary = result.summary
                        if (summary == null) {
                            _uiState.value = ScanUiState.Failed("")
                        } else {
                            _uiState.value = ScanUiState.Completed(session, summary)
                        }
                    }
                    ScanStatus.RUNNING -> _uiState.value = ScanUiState.Failed("")
                }
            } catch (_: CancellationException) {
                _uiState.value = ScanUiState.Cancelled
            } catch (e: Exception) {
                _uiState.value = ScanUiState.Failed(e.message?.take(200) ?: "")
            }
        }
    }

    fun addSafFolderAndScan(uri: String, displayName: String) {
        viewModelScope.launch {
            scanRepository.addSafFolder(uri, displayName)
            startScan()
        }
    }

    fun cancelScan() {
        scanJob?.cancel()
    }

    fun retry() {
        _uiState.value = ScanUiState.Idle
    }
}
