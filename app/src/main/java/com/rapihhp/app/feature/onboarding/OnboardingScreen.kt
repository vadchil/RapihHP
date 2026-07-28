package com.rapihhp.app.feature.onboarding

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rapihhp.app.R

private data class OnboardingPage(
    @StringRes val title: Int,
    @StringRes val description: Int,
)

private val pages = listOf(
    OnboardingPage(
        title = R.string.onboarding_title_causes,
        description = R.string.onboarding_description_causes,
    ),
    OnboardingPage(
        title = R.string.onboarding_title_review,
        description = R.string.onboarding_description_review,
    ),
    OnboardingPage(
        title = R.string.onboarding_title_privacy,
        description = R.string.onboarding_description_privacy,
    ),
)

@Composable
fun OnboardingScreen(
    isSaving: Boolean,
    saveFailed: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentPage by rememberSaveable { mutableIntStateOf(0) }
    val page = pages[currentPage]
    val pageIndicator = stringResource(
        R.string.onboarding_page_indicator,
        currentPage + 1,
        pages.size,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = stringResource(page.title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(page.description),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = pageIndicator,
            modifier = Modifier.semantics {
                contentDescription = pageIndicator
            },
            style = MaterialTheme.typography.labelLarge,
        )
        if (saveFailed) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.onboarding_save_error),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (currentPage > 0) {
                OutlinedButton(
                    onClick = { currentPage-- },
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = stringResource(R.string.action_back))
                }
            }
            Button(
                onClick = {
                    if (currentPage == pages.lastIndex) {
                        onFinished()
                    } else {
                        currentPage++
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(
                        if (currentPage == pages.lastIndex) {
                            R.string.action_start
                        } else {
                            R.string.action_next
                        }
                    )
                )
            }
        }
    }
}
