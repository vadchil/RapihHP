package com.rapihhp.app.feature.cleanup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rapihhp.app.core.model.CleanupAction
import com.rapihhp.app.core.model.CleanupItemResult
import com.rapihhp.app.core.model.CleanupItemStatus
import com.rapihhp.app.core.model.CleanupRecord
import com.rapihhp.app.core.model.CleanupResult
import com.rapihhp.app.core.model.CleanupSystemRequest
import com.rapihhp.app.core.model.DirectCleanupResult
import com.rapihhp.app.core.model.ScannedFile
import com.rapihhp.app.core.model.canSelectDuplicateFile
import com.rapihhp.app.core.util.FileClassifier
import com.rapihhp.app.domain.repository.CleanupRepository
import com.rapihhp.app.domain.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class PendingCleanup(
    val completedResults: List<CleanupItemResult>,
    val systemDeleteFiles: List<ScannedFile>,
    val directDeleteFiles: List<ScannedFile>,
    val retryDirectAfterSystem: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CleanupViewModel @Inject constructor(
    private val scanRepository: ScanRepository,
    private val cleanupRepository: CleanupRepository,
) : ViewModel() {

    private val selectedCategoryState = MutableStateFlow(CleanupCategory.LARGE_FILES)
    private val sortState = MutableStateFlow(CleanupSort.BIGGEST)
    private val filterState = MutableStateFlow(CleanupFilter.ALL)
    private val selectedIdsState = MutableStateFlow<Set<String>>(emptySet())
    private val stageState = MutableStateFlow(CleanupStage.BROWSE)
    private val systemRequestState = MutableStateFlow<CleanupSystemRequest?>(null)
    private val resultState = MutableStateFlow<CleanupResult?>(null)
    private var pendingCleanup: PendingCleanup? = null

    val uiState: StateFlow<CleanupUiState> = scanRepository.observeLatestCompletedSession()
        .flatMapLatest { session ->
            if (session == null) {
                flowOf(CleanupUiState.NoScan)
            } else {
                combine(
                    scanRepository.observeScannedFiles(session.id),
                    selectedCategoryState,
                    sortState,
                    filterState,
                    selectedIdsState,
                    stageState,
                    systemRequestState,
                    resultState,
                    cleanupRepository.observeHistory(),
                ) { values ->
                    @Suppress("UNCHECKED_CAST")
                    val files = values[0] as List<com.rapihhp.app.core.model.ScannedFile>
                    val selectedCategory = values[1] as CleanupCategory
                    val sort = values[2] as CleanupSort
                    val filter = values[3] as CleanupFilter
                    val selectedIds = values[4] as Set<String>
                    val stage = values[5] as CleanupStage
                    val systemRequest = values[6] as CleanupSystemRequest?
                    val result = values[7] as CleanupResult?
                    @Suppress("UNCHECKED_CAST")
                    val history = values[8] as List<CleanupRecord>

                    val categorized = CleanupStateHelper.categorize(files)
                    val selectedFiles = categorized.values.flatten()
                        .distinctBy { it.stableId }
                        .filter { it.stableId in selectedIds }
                    CleanupUiState.Ready(
                        categoryFiles = categorized,
                        selectedCategory = selectedCategory,
                        sort = sort,
                        filter = filter,
                        selectedIds = selectedIds,
                        selectedFiles = selectedFiles,
                        stage = stage,
                        systemRequest = systemRequest,
                        result = result,
                        history = history,
                        largeFileThreshold = FileClassifier.DEFAULT_LARGE_FILE_BYTES,
                        screenshotAgeDays = FileClassifier.DEFAULT_OLD_FILE_AGE_DAYS,
                        downloadAgeDays = FileClassifier.DEFAULT_OLD_FILE_AGE_DAYS,
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CleanupUiState.Loading,
        )

    fun selectCategory(category: CleanupCategory) {
        if (selectedCategoryState.value == category) return
        selectedCategoryState.value = category
        filterState.value = CleanupFilter.ALL
        selectedIdsState.value = emptySet()
    }

    fun setSort(sort: CleanupSort) {
        sortState.value = sort
    }

    fun setFilter(filter: CleanupFilter) {
        filterState.value = filter
    }

    fun toggleFileSelection(stableId: String) {
        val current = selectedIdsState.value
        val isSelecting = !current.contains(stableId)

        if (isSelecting && selectedCategoryState.value == CleanupCategory.DUPLICATES) {
            val session = (uiState.value as? CleanupUiState.Ready) ?: return
            val dupGroups = CleanupStateHelper.duplicateGroups(session.categoryFiles[CleanupCategory.DUPLICATES].orEmpty())
            val group = dupGroups.find { g -> g.files.any { it.stableId == stableId } }
            if (group != null && !canSelectDuplicateFile(group, current, stableId)) {
                return
            }
        }

        selectedIdsState.value = if (current.contains(stableId)) current - stableId else current + stableId
    }

    fun reviewSelection() {
        if (selectedIdsState.value.isNotEmpty()) stageState.value = CleanupStage.REVIEW
    }

    fun showConfirm() {
        stageState.value = CleanupStage.CONFIRM
    }

    fun backToBrowse() {
        stageState.value = CleanupStage.BROWSE
        systemRequestState.value = null
        pendingCleanup = null
    }

    fun startCleanup(selectedFiles: List<ScannedFile>) {
        if (selectedFiles.isEmpty()) return
        viewModelScope.launch {
            stageState.value = CleanupStage.PROCESSING
            val plan = cleanupRepository.prepare(selectedFiles, preferTrash = true)
            val pending = PendingCleanup(
                completedResults = plan.initialResults,
                systemDeleteFiles = plan.systemDeleteFiles,
                directDeleteFiles = plan.directDeleteFiles,
            )
            if (plan.trashFiles.isNotEmpty()) {
                pendingCleanup = pending
                systemRequestState.value = cleanupRepository.createSystemRequest(plan.trashFiles, CleanupAction.TRASH)
                stageState.value = CleanupStage.PROCESSING
            } else {
                continueCleanup(pending)
            }
        }
    }

    fun onSystemConfirmationResult(approved: Boolean) {
        val request = systemRequestState.value ?: return
        val pending = pendingCleanup ?: return
        viewModelScope.launch {
            stageState.value = CleanupStage.PROCESSING
            systemRequestState.value = null
            if (pending.retryDirectAfterSystem) {
                val retryFiles = request.files + pending.directDeleteFiles
                val retryResults = if (approved) {
                    when (val direct = cleanupRepository.deleteDirect(retryFiles)) {
                        is DirectCleanupResult.Complete -> direct.results
                        is DirectCleanupResult.ConfirmationRequired -> direct.completedResults +
                            direct.request.files.map { CleanupItemResult(it, CleanupItemStatus.FAILED) } +
                            direct.remainingFiles.map { CleanupItemResult(it, CleanupItemStatus.FAILED) }
                    }
                } else {
                    retryFiles.map { CleanupItemResult(it, CleanupItemStatus.USER_CANCELLED) }
                }
                finish(pending.completedResults + retryResults)
            } else {
                val results = cleanupRepository.verifySystemResult(request, approved)
                continueCleanup(pending.copy(completedResults = pending.completedResults + results))
            }
        }
    }

    fun showHistory() {
        stageState.value = CleanupStage.HISTORY
    }

    fun clearHistory() {
        viewModelScope.launch { cleanupRepository.clearHistory() }
    }

    fun clearResult() {
        resultState.value = null
        stageState.value = CleanupStage.BROWSE
    }

    private suspend fun continueCleanup(pending: PendingCleanup) {
        if (pending.systemDeleteFiles.isNotEmpty()) {
            pendingCleanup = pending.copy(systemDeleteFiles = emptyList())
            systemRequestState.value = cleanupRepository.createSystemRequest(
                pending.systemDeleteFiles,
                CleanupAction.DELETE,
            )
            return
        }
        when (val direct = cleanupRepository.deleteDirect(pending.directDeleteFiles)) {
            is DirectCleanupResult.Complete -> finish(pending.completedResults + direct.results)
            is DirectCleanupResult.ConfirmationRequired -> {
                pendingCleanup = PendingCleanup(
                    completedResults = pending.completedResults + direct.completedResults,
                    systemDeleteFiles = emptyList(),
                    directDeleteFiles = direct.remainingFiles,
                    retryDirectAfterSystem = true,
                )
                systemRequestState.value = direct.request
            }
        }
    }

    private suspend fun finish(results: List<CleanupItemResult>) {
        val action = when {
            results.any { it.status == CleanupItemStatus.TRASHED } &&
                results.any { it.status == CleanupItemStatus.DELETED } -> CleanupAction.MIXED
            results.any { it.status == CleanupItemStatus.TRASHED } -> CleanupAction.TRASH
            else -> CleanupAction.DELETE
        }
        val result = CleanupResult(action, results)
        cleanupRepository.saveHistory(result)
        resultState.value = result
        selectedIdsState.value -= results
            .filter { it.status == CleanupItemStatus.TRASHED || it.status == CleanupItemStatus.DELETED }
            .map { it.file.stableId }
            .toSet()
        pendingCleanup = null
        systemRequestState.value = null
        stageState.value = CleanupStage.RESULT
    }
}
