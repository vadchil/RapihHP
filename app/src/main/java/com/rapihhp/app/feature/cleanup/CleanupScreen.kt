package com.rapihhp.app.feature.cleanup

import android.app.Activity
import android.text.format.DateFormat
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rapihhp.app.R
import com.rapihhp.app.core.model.CleanupAction
import com.rapihhp.app.core.model.CleanupItemStatus
import com.rapihhp.app.core.model.CleanupRecord
import com.rapihhp.app.core.model.CleanupResult
import com.rapihhp.app.core.model.DuplicateGroup
import com.rapihhp.app.core.model.FileCategory
import com.rapihhp.app.core.model.ScannedFile
import java.util.Date

@Composable
fun CleanupScreen(
    modifier: Modifier = Modifier,
    initialCategory: CleanupCategory? = null,
    viewModel: CleanupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(initialCategory) {
        initialCategory?.let(viewModel::selectCategory)
    }
    val systemLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        viewModel.onSystemConfirmationResult(result.resultCode == Activity.RESULT_OK)
    }
    val ready = uiState as? CleanupUiState.Ready
    LaunchedEffect(ready?.systemRequest) {
        ready?.systemRequest?.let { request ->
            systemLauncher.launch(IntentSenderRequest.Builder(request.intentSender).build())
        }
    }

    when (val state = uiState) {
        CleanupUiState.Loading -> CleanupLoading(modifier)
        CleanupUiState.NoScan -> CleanupNoScan(modifier)
        is CleanupUiState.Ready -> when (state.stage) {
            CleanupStage.BROWSE -> CleanupContent(
                state = state,
                onCategorySelected = viewModel::selectCategory,
                onSortSelected = viewModel::setSort,
                onFilterSelected = viewModel::setFilter,
                onToggleFile = viewModel::toggleFileSelection,
                onReview = viewModel::reviewSelection,
                onHistory = viewModel::showHistory,
                modifier = modifier,
            )
            CleanupStage.REVIEW -> CleanupReview(
                files = state.selectedFiles,
                onBack = viewModel::backToBrowse,
                onConfirm = viewModel::showConfirm,
                modifier = modifier,
            )
            CleanupStage.CONFIRM -> CleanupConfirmation(
                onDismiss = { viewModel.backToBrowse() },
                onConfirm = { viewModel.startCleanup(state.selectedFiles) },
            )
            CleanupStage.PROCESSING -> CleanupLoading(modifier)
            CleanupStage.RESULT -> CleanupResultContent(
                result = requireNotNull(state.result),
                onDone = viewModel::clearResult,
                modifier = modifier,
            )
            CleanupStage.HISTORY -> CleanupHistory(
                history = state.history,
                onBack = viewModel::backToBrowse,
                onClear = viewModel::clearHistory,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun CleanupLoading(modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun CleanupNoScan(modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.cleanup_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.cleanup_no_scan),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun CleanupContent(
    state: CleanupUiState.Ready,
    onCategorySelected: (CleanupCategory) -> Unit,
    onSortSelected: (CleanupSort) -> Unit,
    onFilterSelected: (CleanupFilter) -> Unit,
    onToggleFile: (String) -> Unit,
    onReview: () -> Unit,
    onHistory: () -> Unit,
    modifier: Modifier,
) {
    val files = state.categoryFiles[state.selectedCategory].orEmpty()
    val visibleFiles = CleanupStateHelper.filterAndSort(files, state.filter, state.sort)
    val selectedFiles = state.categoryFiles.values.flatten().filter { it.stableId in state.selectedIds }
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.cleanup_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        item {
            CategoryRow(
                categoryFiles = state.categoryFiles,
                selected = state.selectedCategory,
                onSelected = onCategorySelected,
            )
        }
        if (state.selectedCategory == CleanupCategory.APK_FILES) {
            item {
                Text(
                    text = stringResource(R.string.cleanup_apk_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        if (state.selectedCategory == CleanupCategory.DUPLICATES) {
            item {
                Text(
                    text = stringResource(R.string.cleanup_duplicates_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        } else {
            item {
                SortRow(selected = state.sort, onSelected = onSortSelected)
            }
            item {
                FilterRow(selected = state.filter, onSelected = onFilterSelected)
            }
        }
        item {
            Text(
                text = stringResource(
                    R.string.cleanup_selection_summary,
                    selectedFiles.size,
                    Formatter.formatFileSize(context, selectedFiles.sumOf { it.sizeBytes }),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item {
            Button(
                onClick = onReview,
                enabled = selectedFiles.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.cleanup_review_action))
            }
        }
        item {
            OutlinedButton(onClick = onHistory, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.cleanup_history_title))
            }
        }
        if (visibleFiles.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.cleanup_category_empty),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        } else if (state.selectedCategory == CleanupCategory.DUPLICATES) {
            val dupGroups = CleanupStateHelper.duplicateGroups(files)
            items(dupGroups, key = { it.id }) { group ->
                DuplicateGroupCard(
                    group = group,
                    selectedIds = state.selectedIds,
                    onToggleFile = onToggleFile,
                )
            }
        } else {
            items(visibleFiles, key = { it.stableId }) { file ->
                CleanupFileRow(
                    file = file,
                    selected = file.stableId in state.selectedIds,
                    onToggle = { onToggleFile(file.stableId) },
                )
            }
        }
    }
}

@Composable
private fun CleanupReview(
    files: List<ScannedFile>,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Text(stringResource(R.string.cleanup_review_title), style = MaterialTheme.typography.headlineMedium) }
        item {
            Text(
                stringResource(
                    R.string.cleanup_review_summary,
                    files.size,
                    Formatter.formatFileSize(context, files.sumOf { it.sizeBytes }),
                )
            )
        }
        item { Text(stringResource(R.string.cleanup_review_warning), color = MaterialTheme.colorScheme.error) }
        items(files, key = { it.stableId }) { file ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(file.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(Formatter.formatFileSize(context, file.sizeBytes))
                }
            }
        }
        item {
            Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.cleanup_confirm_action))
            }
        }
        item {
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_back))
            }
        }
    }
}

@Composable
private fun CleanupConfirmation(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.cleanup_confirm_title)) },
        text = { Text(stringResource(R.string.cleanup_confirm_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.cleanup_confirm_action)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_back)) }
        },
    )
}

@Composable
private fun CleanupResultContent(result: CleanupResult, onDone: () -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Text(stringResource(R.string.cleanup_result_title), style = MaterialTheme.typography.headlineMedium) }
        item { Text(stringResource(R.string.cleanup_result_requested, result.requestedCount)) }
        item { Text(stringResource(R.string.cleanup_result_trashed, result.trashedCount)) }
        item { Text(stringResource(R.string.cleanup_result_deleted, result.deletedCount)) }
        item { Text(stringResource(R.string.cleanup_result_missing, result.missingCount)) }
        item { Text(stringResource(R.string.cleanup_result_cancelled, result.cancelledCount)) }
        item { Text(stringResource(R.string.cleanup_result_permission, result.permissionRevokedCount)) }
        item { Text(stringResource(R.string.cleanup_result_failed, result.failedCount)) }
        item {
            Text(
                stringResource(
                    R.string.cleanup_result_trashed_bytes,
                    Formatter.formatFileSize(context, result.trashedBytes),
                )
            )
        }
        item {
            Text(
                stringResource(
                    R.string.cleanup_result_reclaimed_bytes,
                    Formatter.formatFileSize(context, result.reclaimedBytes),
                ),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        item {
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.cleanup_result_done))
            }
        }
    }
}

@Composable
private fun CleanupHistory(
    history: List<CleanupRecord>,
    onBack: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text(stringResource(R.string.cleanup_history_title), style = MaterialTheme.typography.headlineMedium) }
        if (history.isEmpty()) {
            item { Text(stringResource(R.string.cleanup_history_empty)) }
        } else {
            items(history, key = { it.id }) { record ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(DateFormat.getMediumDateFormat(context).format(Date(record.timestamp * 1000L)))
                        Text(stringResource(R.string.cleanup_history_items, record.itemCount))
                        Text(
                            stringResource(
                                R.string.cleanup_history_reclaimed,
                                Formatter.formatFileSize(context, record.confirmedBytes),
                            )
                        )
                    }
                }
            }
            item {
                OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.cleanup_history_clear))
                }
            }
        }
        item {
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_back))
            }
        }
    }
}

@Composable
private fun CategoryRow(
    categoryFiles: Map<CleanupCategory, List<ScannedFile>>,
    selected: CleanupCategory,
    onSelected: (CleanupCategory) -> Unit,
) {
    val context = LocalContext.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(CleanupCategory.entries) { category ->
            val files = categoryFiles[category].orEmpty()
            FilterChip(
                selected = selected == category,
                onClick = { onSelected(category) },
                label = {
                    Text(
                        stringResource(category.labelId()) + " · " +
                            files.size + " · " +
                            Formatter.formatFileSize(context, files.sumOf { it.sizeBytes })
                    )
                },
            )
        }
    }
}

@Composable
private fun SortRow(selected: CleanupSort, onSelected: (CleanupSort) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(CleanupSort.entries) { sort ->
            AssistChip(
                onClick = { onSelected(sort) },
                label = { Text(stringResource(sort.labelId())) },
                enabled = selected != sort,
            )
        }
    }
}

@Composable
private fun FilterRow(selected: CleanupFilter, onSelected: (CleanupFilter) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(CleanupFilter.entries) { filter ->
            FilterChip(
                selected = selected == filter,
                onClick = { onSelected(filter) },
                label = { Text(stringResource(filter.labelId())) },
            )
        }
    }
}

@Composable
private fun DuplicateGroupCard(
    group: DuplicateGroup,
    selectedIds: Set<String>,
    onToggleFile: (String) -> Unit,
) {
    val context = LocalContext.current
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                stringResource(
                    R.string.cleanup_duplicate_group_summary,
                    group.files.size,
                    Formatter.formatFileSize(context, group.sizePerFileBytes),
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                stringResource(
                    R.string.cleanup_duplicate_reclaimable,
                    Formatter.formatFileSize(context, group.reclaimableBytes),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            group.files.forEach { file ->
                CleanupFileRow(
                    file = file,
                    selected = file.stableId in selectedIds,
                    recommendedToKeep = group.recommendedToKeep?.stableId == file.stableId,
                    onToggle = { onToggleFile(file.stableId) },
                )
            }
        }
    }
}

@Composable
private fun CleanupFileRow(
    file: ScannedFile,
    selected: Boolean,
    recommendedToKeep: Boolean = false,
    onToggle: () -> Unit,
) {
    val context = LocalContext.current
    Card(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = selected, onCheckedChange = { onToggle() })
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(file.displayName, style = MaterialTheme.typography.titleMedium)
                if (recommendedToKeep) {
                    Text(
                        text = stringResource(R.string.cleanup_duplicate_keep_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = Formatter.formatFileSize(context, file.sizeBytes),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = listOfNotNull(
                        stringResource(file.category.labelId()),
                        file.relativePath,
                        file.dateModifiedEpochSeconds?.let {
                            DateFormat.getMediumDateFormat(context).format(Date(it * 1000L))
                        },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@StringRes
private fun CleanupCategory.labelId(): Int = when (this) {
    CleanupCategory.LARGE_FILES -> R.string.cleanup_category_large
    CleanupCategory.OLD_SCREENSHOTS -> R.string.cleanup_category_screenshots
    CleanupCategory.OLD_DOWNLOADS -> R.string.cleanup_category_downloads
    CleanupCategory.APK_FILES -> R.string.cleanup_category_apk
    CleanupCategory.EMPTY_FILES -> R.string.cleanup_category_empty_files
    CleanupCategory.DUPLICATES -> R.string.cleanup_category_duplicates
}

@StringRes
private fun CleanupSort.labelId(): Int = when (this) {
    CleanupSort.BIGGEST -> R.string.cleanup_sort_biggest
    CleanupSort.SMALLEST -> R.string.cleanup_sort_smallest
    CleanupSort.NEWEST -> R.string.cleanup_sort_newest
    CleanupSort.OLDEST -> R.string.cleanup_sort_oldest
    CleanupSort.NAME -> R.string.cleanup_sort_name
}

@StringRes
private fun CleanupFilter.labelId(): Int = when (this) {
    CleanupFilter.ALL -> R.string.cleanup_filter_all
    CleanupFilter.VIDEO -> R.string.cleanup_filter_video
    CleanupFilter.IMAGE -> R.string.cleanup_filter_image
    CleanupFilter.AUDIO -> R.string.cleanup_filter_audio
    CleanupFilter.DOCUMENT -> R.string.cleanup_filter_document
    CleanupFilter.ARCHIVE -> R.string.cleanup_filter_archive
    CleanupFilter.APK -> R.string.cleanup_filter_apk
    CleanupFilter.OTHER -> R.string.cleanup_filter_other
}

@StringRes
private fun FileCategory.labelId(): Int = when (this) {
    FileCategory.VIDEO -> R.string.cleanup_filter_video
    FileCategory.IMAGE -> R.string.cleanup_filter_image
    FileCategory.AUDIO -> R.string.cleanup_filter_audio
    FileCategory.DOCUMENT -> R.string.cleanup_filter_document
    FileCategory.ARCHIVE -> R.string.cleanup_filter_archive
    FileCategory.APK -> R.string.cleanup_filter_apk
    FileCategory.OTHER -> R.string.cleanup_filter_other
}
