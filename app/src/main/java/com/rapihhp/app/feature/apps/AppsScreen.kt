package com.rapihhp.app.feature.apps

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rapihhp.app.R
import com.rapihhp.app.core.model.AppUsageCategory
import com.rapihhp.app.core.model.AppUsageInfo
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppsScreen(
    modifier: Modifier = Modifier,
    viewModel: AppsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }
    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { action ->
            val intent = when (action) {
                AppsAction.OpenUsageAccessSettings -> usageAccessSettingsIntent(context.packageName)
                is AppsAction.OpenAppDetails -> Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${action.packageName}"),
                )
                is AppsAction.UninstallApp -> Intent(
                    Intent.ACTION_DELETE,
                    Uri.parse("package:${action.packageName}"),
                )
            }
            try {
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                if (action is AppsAction.OpenUsageAccessSettings) {
                    try {
                        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, R.string.apps_action_unavailable, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, R.string.apps_action_unavailable, Toast.LENGTH_SHORT).show()
                }
            } catch (_: SecurityException) {
                Toast.makeText(context, R.string.apps_action_unavailable, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.apps_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(16.dp))

        when (val current = state) {
            AppsUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            AppsUiState.PermissionRequired -> PermissionRequiredCard(
                onOpenSettings = viewModel::openUsageAccessSettings,
            )

            AppsUiState.Empty -> EmptyState()
            AppsUiState.Error -> ErrorState(viewModel::refresh)
            is AppsUiState.Loaded -> LoadedApps(
                state = current,
                onCategorySelected = viewModel::selectCategory,
                onDetails = viewModel::openAppDetails,
                onUninstall = viewModel::uninstallApp,
            )
        }
    }
}

@Composable
private fun PermissionRequiredCard(onOpenSettings: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Default.LockOpen,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.apps_usage_access_missing),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.apps_usage_access_explanation),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = onOpenSettings) {
                Text(stringResource(R.string.apps_open_settings))
            }
        }
    }
}

@Composable
private fun LoadedApps(
    state: AppsUiState.Loaded,
    onCategorySelected: (AppUsageCategory?) -> Unit,
    onDetails: (String) -> Unit,
    onUninstall: (String) -> Unit,
) {
    val categories = listOf(
        AppUsageCategory.UNUSED_90_DAYS,
        AppUsageCategory.UNUSED_30_DAYS,
        AppUsageCategory.FREQUENTLY_USED,
        AppUsageCategory.UNAVAILABLE,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = state.selectedCategory == null,
            onClick = { onCategorySelected(null) },
            label = { Text(stringResource(R.string.apps_category_all, state.totalCount)) },
        )
        categories.forEach { category ->
            val count = state.categories[category].orEmpty().size
            FilterChip(
                selected = state.selectedCategory == category,
                onClick = { onCategorySelected(category) },
                label = { Text("${categoryLabel(category)} ($count)") },
            )
        }
    }
    Spacer(Modifier.height(12.dp))

    val visibleApps = state.selectedCategory
        ?.let { state.categories[it].orEmpty() }
        ?: categories.flatMap { state.categories[it].orEmpty() }

    if (visibleApps.isEmpty()) {
        EmptyState()
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(visibleApps, key = { it.packageName }) { app ->
                AppUsageCard(app, onDetails, onUninstall)
            }
        }
    }
}

@Composable
private fun AppUsageCard(
    app: AppUsageInfo,
    onDetails: (String) -> Unit,
    onUninstall: (String) -> Unit,
) {
    val context = LocalContext.current
    val icon = remember(app.packageName) {
        try {
            context.packageManager.getApplicationIcon(app.packageName)
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(icon, app.label)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(app.label, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = lastUsedText(app),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (app.foregroundTime30DaysMs > 0L) {
                    Text(
                        text = stringResource(
                            R.string.apps_foreground_30_days,
                            formatDuration(app.foregroundTime30DaysMs),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = { onDetails(app.packageName) }) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = stringResource(R.string.apps_detail_description, app.label),
                )
            }
            IconButton(onClick = { onUninstall(app.packageName) }) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = stringResource(R.string.apps_uninstall_description, app.label),
                )
            }
        }
    }
}

@Composable
private fun AppIcon(icon: Drawable?, label: String) {
    if (icon != null) {
        val painter = remember(icon) {
            BitmapPainter(icon.toBitmap(96, 96).asImageBitmap())
        }
        Image(
            painter = painter,
            contentDescription = stringResource(R.string.apps_icon_description, label),
            modifier = Modifier.size(48.dp),
        )
    } else {
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(label.take(1).uppercase(), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun lastUsedText(app: AppUsageInfo): String {
    if (app.lastTimeUsedEpochMs <= 0L) {
        return stringResource(R.string.apps_usage_unavailable)
    }
    val elapsed = (System.currentTimeMillis() - app.lastTimeUsedEpochMs).coerceAtLeast(0L)
    val days = elapsed / (24L * 60L * 60L * 1000L)
    return if (days == 0L) {
        stringResource(R.string.apps_last_used_today)
    } else {
        stringResource(R.string.apps_last_used_days, days)
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(R.string.apps_empty))
    }
}

@Composable
private fun ErrorState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.apps_error_loading))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun categoryLabel(category: AppUsageCategory): String = when (category) {
    AppUsageCategory.UNUSED_90_DAYS -> stringResource(R.string.apps_category_unused_90)
    AppUsageCategory.UNUSED_30_DAYS -> stringResource(R.string.apps_category_unused_30)
    AppUsageCategory.FREQUENTLY_USED -> stringResource(R.string.apps_category_frequently_used)
    AppUsageCategory.UNAVAILABLE -> stringResource(R.string.apps_category_unavailable)
}

@Composable
private fun formatDuration(milliseconds: Long): String {
    val totalMinutes = milliseconds / 60_000L
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return if (hours > 0L) {
        stringResource(R.string.apps_duration_hours_minutes, hours, minutes)
    } else {
        stringResource(R.string.apps_duration_minutes, minutes)
    }
}

private fun usageAccessSettingsIntent(packageName: String): Intent = Intent(
    Settings.ACTION_USAGE_ACCESS_SETTINGS,
    Uri.parse("package:$packageName"),
)
