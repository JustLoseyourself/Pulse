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
import com.justloseyourself.pulse.domain.model.PowerMap
import com.justloseyourself.pulse.domain.model.RideSettings
import com.justloseyourself.pulse.ui.theme.Dimens
import com.justloseyourself.pulse.ui.theme.PulseTheme

@Composable
fun RideSettingsCard(settings: RideSettings, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Dimens.CardPadding)) {
            Text(text = "Ride settings", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Mode ${settings.powerMap.label()}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Max power ${settings.maxPowerHp} hp",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Engine braking ${settings.engineBrakingPct}%",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Regen ${settings.regenPct}%",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private fun PowerMap.label(): String = when (this) {
    PowerMap.Sport -> "Sport"
    PowerMap.Enduro -> "Enduro"
    PowerMap.Rain -> "Rain"
    PowerMap.Track -> "Track"
    is PowerMap.Unknown -> "$raw (new)"
}

@Preview(showBackground = true)
@Composable
private fun RideSettingsCardPreview() {
    PulseTheme {
        RideSettingsCard(
            settings = RideSettings(
                powerMap = PowerMap.Enduro,
                maxPowerHp = 80,
                engineBrakingPct = 45,
                regenPct = 60,
            ),
        )
    }
}
