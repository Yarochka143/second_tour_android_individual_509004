package ru.nto.guestmanagement.mobile.task.a3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassScreenState
import ru.nto.guestmanagement.mobile.ui.TestIds

@Composable
fun PassLoadControls(
    state: PassScreenState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (state) {
            is PassScreenState.InitialLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .testTag(TestIds.PASS_LOADING),
                )
            }

            is PassScreenState.InitialError -> {
                Text(
                    text = state.message,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestIds.PASS_ERROR),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onRetry,
                    modifier = Modifier.testTag(TestIds.PASS_RETRY),
                ) {
                    Text(stringResource(R.string.action_retry))
                }
            }

            is PassScreenState.Content -> {
                if (state.isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .testTag(TestIds.PASS_LOADING),
                    )
                    Button(
                        onClick = onRefresh,
                        enabled = false,
                        modifier = Modifier.testTag(TestIds.PASS_REFRESH),
                    ) {
                        Text(stringResource(R.string.action_refresh))
                    }
                } else {
                    Button(
                        onClick = onRefresh,
                        modifier = Modifier.testTag(TestIds.PASS_REFRESH),
                    ) {
                        Text(stringResource(R.string.action_refresh))
                    }
                    if (state.isOffline) {
                        Text(
                            text = stringResource(R.string.offline),
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .testTag(TestIds.PASS_OFFLINE),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
