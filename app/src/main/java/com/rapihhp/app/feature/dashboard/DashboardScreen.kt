package com.rapihhp.app.feature.dashboard

import android.text.format.Formatter
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rapihhp.app.R

@Composable
fun DashboardScreen(
    onScanClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    when (val state = uiState) {
        DashboardUiState.Loading -> DashboardLoading(modifier)
        DashboardUiState.Error -> DashboardError(
            onRetry = viewModel::refresh,
            modifier = modifier,
        )
        is DashboardUiState.Ready -> DashboardContent(
            state = state,
            onScanClick = onScanClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun DashboardLoading(modifier: Modifier) {
    val description = stringResource(R.string.dashboard_loading_storage)
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.semantics {
                contentDescription = description
            }
        )
    }
}

@Composable
private fun DashboardError(
    onRetry: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.dashboard_error_loading),
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState.Ready,
    onScanClick: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val overview = state.storageOverview
    val statusColor = statusColor(overview.status)
    val statusLabel = stringResource(statusLabel(overview.status))

    val lastScanText = if (state.lastScanTimeEpochSeconds != null) {
        val date = java.util.Date(state.lastScanTimeEpochSeconds * 1000L)
        val format = android.text.format.DateFormat.getMediumDateFormat(context)
        format.format(date)
    } else {
        stringResource(R.string.dashboard_last_scan_never)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.dashboard_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        item {
            StorageCard(
                total = Formatter.formatFileSize(context, overview.totalBytes),
                used = Formatter.formatFileSize(context, overview.usedBytes),
                available = Formatter.formatFileSize(context, overview.availableBytes),
                availableFraction = overview.availableFraction.toFloat(),
                statusLabel = statusLabel,
                statusColor = statusColor,
            )
        }
        item {
            Text(
                text = if (overview.status == StorageStatus.Critical) {
                    stringResource(R.string.recom_storage_full_desc)
                } else {
                    stringResource(R.string.dashboard_message)
                },
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        item {
            Text(
                text = stringResource(
                    R.string.dashboard_last_scan,
                    lastScanText,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item {
            Button(
                onClick = onScanClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.dashboard_scan_button))
            }
        }
        items(state.recommendations) { recommendation ->
            RecommendationCard(recommendation)
        }
    }
}

@Composable
private fun StorageCard(
    total: String,
    used: String,
    available: String,
    availableFraction: Float,
    statusLabel: String,
    statusColor: Color,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.titleMedium,
                color = statusColor,
            )
            LinearProgressIndicator(
                progress = { availableFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = statusLabel
                    },
                color = statusColor,
            )
            Text(text = stringResource(R.string.dashboard_storage_total, total))
            Text(text = stringResource(R.string.dashboard_storage_used, used))
            Text(text = stringResource(R.string.dashboard_storage_free, available))
        }
    }
}

@Composable
private fun RecommendationCard(recommendation: DashboardRecommendation) {
    val title: Int
    val description: Int
    when (recommendation) {
        DashboardRecommendation.StorageAlmostFull -> {
            title = R.string.recom_storage_full_title
            description = R.string.recom_storage_full_desc
        }
        DashboardRecommendation.NeverScanned -> {
            title = R.string.recom_never_scanned_title
            description = R.string.recom_never_scanned_desc
        }
        DashboardRecommendation.ScanSessionStale -> {
            title = R.string.recom_scan_stale_title
            description = R.string.recom_scan_stale_desc
        }
        DashboardRecommendation.UsageAccessMissing -> {
            title = R.string.recom_usage_access_title
            description = R.string.recom_usage_access_desc
        }
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(description),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@StringRes
private fun statusLabel(status: StorageStatus): Int = when (status) {
    StorageStatus.Good -> R.string.dashboard_storage_status_good
    StorageStatus.Low -> R.string.dashboard_storage_status_low
    StorageStatus.Critical -> R.string.dashboard_storage_status_critical
}

@Composable
private fun statusColor(status: StorageStatus): Color = when (status) {
    StorageStatus.Good -> MaterialTheme.colorScheme.primary
    StorageStatus.Low -> MaterialTheme.colorScheme.tertiary
    StorageStatus.Critical -> MaterialTheme.colorScheme.error
}
