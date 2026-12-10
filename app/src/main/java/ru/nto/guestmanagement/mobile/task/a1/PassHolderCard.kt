package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter
import java.util.Locale

private val f1: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
private val f2: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = pass.visitor.fullName,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestIds.PASS_HOLDER),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )

            val o = pass.visitor.organization
            if (!o.isNullOrBlank()) {
                Text(
                    text = o,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestIds.PASS_ORGANIZATION),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = v1(pass),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestIds.PASS_VALID_PERIOD),
                style = MaterialTheme.typography.bodyLarge,
            )

            Text(
                text = v2(pass.maxEntries),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestIds.PASS_ENTRIES_LIMIT),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun v1(pass: PassDetails): String {
    val a = pass.validFrom
    val b = pass.validTo
    return if (a.toLocalDate() == b.toLocalDate()) {
        stringResource(
            R.string.pass_valid_same_day,
            f1.format(a),
            f2.format(a),
            f2.format(b),
        )
    } else {
        stringResource(
            R.string.pass_valid_range,
            "${f1.format(a)} ${f2.format(a)}",
            "${f1.format(b)} ${f2.format(b)}",
        )
    }
}

@Composable
private fun v2(n: Int): String {
    if (n == 1) return stringResource(R.string.pass_single_entry)
    val r = when (w(n)) {
        E.ONE -> R.string.pass_entries_limit_one
        E.FEW -> R.string.pass_entries_limit_few
        E.MANY -> R.string.pass_entries_limit_many
    }
    return stringResource(r, n)
}

private enum class E { ONE, FEW, MANY }

private fun w(v: Int): E {
    val m = v % 100
    if (m in 11..14) return E.MANY
    return when (v % 10) {
        1 -> E.ONE
        2, 3, 4 -> E.FEW
        else -> E.MANY
    }
}
