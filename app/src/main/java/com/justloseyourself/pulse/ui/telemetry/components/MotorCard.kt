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
import com.justloseyourself.pulse.domain.model.Motor
import com.justloseyourself.pulse.ui.theme.Dimens
import com.justloseyourself.pulse.ui.theme.PulseTheme

@Composable
fun MotorCard(motor: Motor, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Dimens.CardPadding)) {
            Text(text = "Motor", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${motor.powerHp} hp",
                style = MaterialTheme.typography.headlineSmall,
            )
            motor.temperatureC?.let {
                Text(text = "Temperature $it °C", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MotorCardPreview() {
    PulseTheme {
        MotorCard(motor = Motor(powerHp = 52.4, temperatureC = 61.2))
    }
}
