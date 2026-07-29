package com.rapihhp.app.feature.root

import android.text.format.Formatter
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rapihhp.app.R
import com.rapihhp.app.core.root.RootAvailability
import com.rapihhp.app.core.root.RootCacheTarget
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RootCacheScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RootCacheViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.root_cache_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            OutlinedButton(onClick = onNavigateBack) {
                Text(stringResource(R.string.action_back))
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = stringResource(R.string.root_warning_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.root_warning_message),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        when (val state = uiState) {
            RootCacheUiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.root_checking_status))
                }
            }
            is RootCacheUiState.Unavailable -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = when (state.availability) {
                            RootAvailability.Unsupported -> stringResource(R.string.root_status_standard)
                            RootAvailability.NotGranted -> stringResource(R.string.root_not_granted)
                            RootAvailability.Denied -> stringResource(R.string.root_denied)
                            else -> stringResource(R.string.root_error)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = viewModel::checkAvailabilityAndLoad) {
                        Text(stringResource(R.string.action_retry))
                    }
                }
            }
            is RootCacheUiState.Ready -> {
                if (state.isAnalyzing) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(R.string.root_analyzing_caches))
                    }
                } else if (state.targets.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(stringResource(R.string.root_no_caches_found))
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = viewModel::loadTargets) {
                            Text(stringResource(R.string.action_retry))
                        }
                    }
                } else {
                    val totalSelectedBytes = state.targets
                        .filter { it.cachePath in state.selectedPaths }
                        .sumOf { it.sizeBytes }

                    Text(
                        text = stringResource(
                            R.string.root_selected_summary,
                            state.selectedPaths.size,
                            Formatter.formatFileSize(context, totalSelectedBytes),
                        ),
                        style = MaterialTheme.typography.titleSmall,
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.targets, key = { it.cachePath }) { target ->
                            RootTargetRow(
                                target = target,
                                isSelected = target.cachePath in state.selectedPaths,
                                onToggle = { viewModel.toggleTarget(target.cachePath) },
                            )
                        }
                    }

                    HoldToCleanButton(
                        enabled = state.selectedPaths.isNotEmpty() && !state.isCleaning,
                        isCleaning = state.isCleaning,
                        onHoldComplete = viewModel::cleanSelectedCaches,
                    )
                }
            }
        }
    }
}

@Composable
private fun RootTargetRow(
    target: RootCacheTarget,
    isSelected: Boolean,
    onToggle: () -> Unit,
) {
    val context = LocalContext.current
    Card(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = isSelected, onCheckedChange = { onToggle() })
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(target.packageName, style = MaterialTheme.typography.titleMedium)
                Text(target.cachePath, style = MaterialTheme.typography.bodySmall)
                Text(
                    Formatter.formatFileSize(context, target.sizeBytes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
private fun HoldToCleanButton(
    enabled: Boolean,
    isCleaning: Boolean,
    onHoldComplete: () -> Unit,
) {
    var holdProgress by remember { mutableStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Button(
        onClick = {},
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        holdProgress = 0f
                        val startTime = System.currentTimeMillis()
                        val durationMs = 1500L

                        val job = scope.launch {
                            while (isHolding && holdProgress < 1.0f) {
                                val elapsed = System.currentTimeMillis() - startTime
                                holdProgress = (elapsed.toFloat() / durationMs).coerceIn(0f, 1f)
                                if (holdProgress >= 1.0f) {
                                    onHoldComplete()
                                    break
                                }
                                delay(50)
                            }
                        }

                        tryAwaitRelease()
                        isHolding = false
                        holdProgress = 0f
                        job.cancel()
                    }
                )
            },
    ) {
        val buttonText = if (isCleaning) {
            stringResource(R.string.root_cleaning_in_progress)
        } else if (isHolding) {
            stringResource(R.string.root_hold_to_confirm_progress, (holdProgress * 100).toInt())
        } else {
            stringResource(R.string.root_hold_to_clean_button)
        }
        Text(buttonText)
    }
}
