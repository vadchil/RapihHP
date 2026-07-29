package com.rapihhp.app.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rapihhp.app.BuildConfig
import com.rapihhp.app.R
import com.rapihhp.app.core.model.ScheduledScanInterval
import com.rapihhp.app.core.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    onRootCacheClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    val readyState = uiState as? SettingsUiState.Ready

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        readyState?.let { state ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .selectableGroup()
                ) {
                    Text(
                        text = stringResource(R.string.theme_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ThemeOption(
                        label = stringResource(R.string.theme_system),
                        selected = state.themeMode == ThemeMode.System,
                        onClick = { viewModel.setThemeMode(ThemeMode.System) }
                    )
                    ThemeOption(
                        label = stringResource(R.string.theme_light),
                        selected = state.themeMode == ThemeMode.Light,
                        onClick = { viewModel.setThemeMode(ThemeMode.Light) }
                    )
                    ThemeOption(
                        label = stringResource(R.string.theme_dark),
                        selected = state.themeMode == ThemeMode.Dark,
                        onClick = { viewModel.setThemeMode(ThemeMode.Dark) }
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .selectableGroup()
                ) {
                    Text(
                        text = stringResource(R.string.scheduled_scan_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ScheduledOption(
                        label = stringResource(R.string.scheduled_scan_disabled),
                        selected = state.scheduledScanInterval == ScheduledScanInterval.DISABLED,
                        onClick = { viewModel.setScheduledScanInterval(ScheduledScanInterval.DISABLED) }
                    )
                    ScheduledOption(
                        label = stringResource(R.string.scheduled_scan_weekly),
                        selected = state.scheduledScanInterval == ScheduledScanInterval.WEEKLY,
                        onClick = { viewModel.setScheduledScanInterval(ScheduledScanInterval.WEEKLY) }
                    )
                    ScheduledOption(
                        label = stringResource(R.string.scheduled_scan_biweekly),
                        selected = state.scheduledScanInterval == ScheduledScanInterval.BIWEEKLY,
                        onClick = { viewModel.setScheduledScanInterval(ScheduledScanInterval.BIWEEKLY) }
                    )
                    ScheduledOption(
                        label = stringResource(R.string.scheduled_scan_monthly),
                        selected = state.scheduledScanInterval == ScheduledScanInterval.MONTHLY,
                        onClick = { viewModel.setScheduledScanInterval(ScheduledScanInterval.MONTHLY) }
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.privacy_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.privacy_message),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (BuildConfig.ROOT_FEATURES_ENABLED) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.root_info_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.root_status_root),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (onRootCacheClick != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onRootCacheClick) {
                            Text(stringResource(R.string.root_cache_nav))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ScheduledOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}
