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
import com.justloseyourself.pulse.domain.model.Battery
import com.justloseyourself.pulse.domain.model.ChargingState
import com.justloseyourself.pulse.ui.theme.Dimens
import com.justloseyourself.pulse.ui.theme.PulseTheme

@Composable
fun BatteryCard(battery: Battery, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Dimens.CardPadding)) {
            Text(text = "Battery", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${battery.stateOfChargePct}%",
                style = MaterialTheme.typography.displaySmall,
            )
            battery.estimatedRangeKm?.let {
                Text(text = "Range $it km", style = MaterialTheme.typography.bodyMedium)
            }
            battery.temperatureC?.let {
                Text(text = "Temperature $it °C", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = "State ${battery.chargingState.label()}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private fun ChargingState.label(): String = when (this) {
    ChargingState.Charging -> "Charging"
    ChargingState.Discharging -> "Discharging"
    ChargingState.Idle -> "Idle"
    is ChargingState.Unknown -> "$raw (new)"
}

@Preview(showBackground = true)
@Composable
private fun BatteryCardPreview() {
    PulseTheme {
        BatteryCard(
            battery = Battery(
                stateOfChargePct = 73,
                estimatedRangeKm = 38,
                temperatureC = 34.7,
                chargingState = ChargingState.Discharging,
            ),
        )
    }
}
