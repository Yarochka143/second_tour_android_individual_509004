package ru.nto.guestmanagement.mobile.task.a2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.TimeProvider
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.ui.PassQr
import ru.nto.guestmanagement.mobile.ui.TestIds
import ru.nto.guestmanagement.mobile.ui.statusColor

@Composable
fun PassAccessPanel(data: PassData, timeProvider: TimeProvider, modifier: Modifier = Modifier) {
    val t = timeProvider.now()
    val s = calculatePassStatus(data.pass, data.scans, t)
    val c = colorResource(cr(s))

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(tr(s)),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(c.copy(alpha = 0.12f))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .testTag(TestIds.PASS_STATUS)
                    .statusColor(c),
                color = c,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            if (s == PassStatus.ACTIVE) {
                PassQr(content = data.pass.qrCode)
                Text(
                    text = stringResource(R.string.qr_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            } else {
                Text(
                    text = stringResource(R.string.qr_unavailable),
                    modifier = Modifier.testTag(TestIds.PASS_QR_HIDDEN),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private fun tr(s: PassStatus): Int = when (s) {
    PassStatus.ACTIVE -> R.string.pass_status_active
    PassStatus.NOT_STARTED -> R.string.pass_status_not_started
    PassStatus.EXPIRED -> R.string.pass_status_expired
    PassStatus.EXHAUSTED -> R.string.pass_status_exhausted
    PassStatus.BLOCKED -> R.string.pass_status_blocked
}

private fun cr(s: PassStatus): Int = when (s) {
    PassStatus.ACTIVE -> R.color.status_active
    PassStatus.NOT_STARTED -> R.color.status_not_started
    PassStatus.EXPIRED -> R.color.status_expired
    PassStatus.EXHAUSTED -> R.color.status_exhausted
    PassStatus.BLOCKED -> R.color.status_blocked
}
