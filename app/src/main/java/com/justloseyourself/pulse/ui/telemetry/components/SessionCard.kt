package com.justloseyourself.pulse.ui.telemetry.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.justloseyourself.pulse.domain.model.Session
import com.justloseyourself.pulse.ui.theme.Dimens
import com.justloseyourself.pulse.ui.theme.PulseTheme

private const val SECONDS_PER_HOUR = 3_600L
private const val SECONDS_PER_MINUTE = 60L

@Composable
fun SessionCard(session: Session, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Dimens.CardPadding)) {
            Text(text = "Session", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Duration ${formatDuration(session.durationS)}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Distance ${session.distanceKm} km",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Max speed ${session.maxSpeedKmh} km/h",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private fun formatDuration(seconds: Long): String {
    val hours = seconds / SECONDS_PER_HOUR
    val minutes = (seconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
    val rest = seconds % SECONDS_PER_MINUTE
    return if (hours > 0) "${hours}h ${minutes}m ${rest}s" else "${minutes}m ${rest}s"
}

@Preview(showBackground = true)
@Composable
private fun SessionCardPreview() {
    PulseTheme {
        SessionCard(
            session = Session(durationS = 3742L, distanceKm = 24.7, maxSpeedKmh = 94.1),
        )
    }
}
