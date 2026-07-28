package com.rapihhp.app.feature.scan

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rapihhp.app.R
import com.rapihhp.app.core.model.ScanSource

@Composable
fun ScanScreen(
    onNavigateBack: () -> Unit,
    onViewDuplicates: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ScanViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        if (grants.values.any { it }) viewModel.onPermissionsReady() else viewModel.onPermissionsDenied()
    }
    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags and Intent.FLAG_GRANT_READ_URI_PERMISSION)
            viewModel.addSafFolderAndScan(uri.toString(), uri.lastPathSegment ?: uri.toString())
        }
    }

    when (val state = uiState) {
        ScanUiState.Idle -> ScanIdle(
            onScan = {
                val permissions = scanPermissions()
                if (permissions.isNotEmpty() && !hasAnyPermission(context, permissions)) {
                    permissionLauncher.launch(permissions)
                } else {
                    viewModel.onPermissionsReady()
                }
            },
            onPickFolder = { folderLauncher.launch(null) },
            onBack = onNavigateBack,
            modifier = modifier,
        )
        ScanUiState.RequestingPermission -> Unit
        is ScanUiState.Scanning -> ScanProgressContent(
            state = state,
            onCancel = viewModel::cancelScan,
            modifier = modifier,
        )
        is ScanUiState.Completed -> ScanCompleted(
            state = state,
            onBack = onNavigateBack,
            onViewDuplicates = onViewDuplicates,
            modifier = modifier,
        )
        ScanUiState.Cancelled -> ScanCancelled(onBack = onNavigateBack, modifier = modifier)
        is ScanUiState.Failed -> ScanFailed(
            onRetry = viewModel::retry,
            onBack = onNavigateBack,
            modifier = modifier,
        )
    }
}

@Composable
private fun ScanIdle(
    onScan: () -> Unit,
    onPickFolder: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.scan_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        item {
            Text(
                text = stringResource(R.string.scan_permission_limited),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        item {
            Button(onClick = onScan, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.dashboard_scan_button))
            }
        }
        item {
            OutlinedButton(onClick = onPickFolder, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.scan_pick_folder))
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
private fun ScanProgressContent(
    state: ScanUiState.Scanning,
    onCancel: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val progressDescription = stringResource(R.string.scan_progress_description)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.scan_scanning),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(16.dp))
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = progressDescription },
        )
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.scan_current_source, stringResource(sourceLabel(state.progress.currentSource))))
        Text(stringResource(R.string.scan_files_found, state.progress.filesFound))
        Text(stringResource(R.string.scan_bytes_analyzed, Formatter.formatFileSize(context, state.progress.bytesAnalyzed)))
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.scan_cancel))
        }
    }
}

@Composable
private fun ScanCompleted(
    state: ScanUiState.Completed,
    onBack: () -> Unit,
    onViewDuplicates: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.scan_completed_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(stringResource(R.string.scan_summary_files, state.summary.filesScanned))
                    Text(stringResource(R.string.scan_summary_bytes, Formatter.formatFileSize(context, state.summary.bytesScanned)))
                    SummaryRow(R.string.scan_summary_large, state.summary.largeFileCount)
                    SummaryRow(R.string.scan_summary_screenshots, state.summary.screenshotCount)
                    SummaryRow(R.string.scan_summary_downloads, state.summary.downloadCount)
                    SummaryRow(R.string.scan_summary_apk, state.summary.apkCount)
                    SummaryRow(R.string.scan_summary_empty, state.summary.emptyFileCount)
                }
            }
        }
        if (state.session.duplicateBytes > 0L) {
            item {
                Text(
                    stringResource(
                        R.string.scan_summary_duplicate_bytes,
                        Formatter.formatFileSize(context, state.session.duplicateBytes),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            item {
                Button(onClick = onViewDuplicates, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.scan_view_duplicates))
                }
            }
        }
        if (state.summary.inaccessibleSources.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.scan_permission_limited),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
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
private fun SummaryRow(label: Int, value: Int) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(label))
        Text(value.toString())
    }
}

@Composable
private fun ScanCancelled(onBack: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.scan_cancelled_message), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_back))
        }
    }
}

@Composable
private fun ScanFailed(onRetry: () -> Unit, onBack: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.scan_error_message), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_retry))
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_back))
        }
    }
}

private fun scanPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_AUDIO,
        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
    )
    Build.VERSION.SDK_INT >= 33 -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_AUDIO,
    )
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun hasAnyPermission(context: android.content.Context, permissions: Array<String>) =
    permissions.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

private fun sourceLabel(source: ScanSource): Int = when (source) {
    ScanSource.IMAGES -> R.string.scan_source_images
    ScanSource.VIDEOS -> R.string.scan_source_videos
    ScanSource.AUDIO -> R.string.scan_source_audio
    ScanSource.DOWNLOADS -> R.string.scan_source_downloads
    ScanSource.FILES -> R.string.scan_source_files
    ScanSource.SAF -> R.string.scan_source_saf
    ScanSource.DUPLICATES -> R.string.scan_source_duplicates
}
