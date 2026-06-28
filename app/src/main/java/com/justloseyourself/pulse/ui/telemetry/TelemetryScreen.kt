package com.justloseyourself.pulse.ui.telemetry

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.justloseyourself.pulse.domain.model.Battery
import com.justloseyourself.pulse.domain.model.Bike
import com.justloseyourself.pulse.domain.model.ChargingState
import com.justloseyourself.pulse.domain.model.Diagnostic
import com.justloseyourself.pulse.domain.model.Motor
import com.justloseyourself.pulse.domain.model.PowerMap
import com.justloseyourself.pulse.domain.model.RideSettings
import com.justloseyourself.pulse.domain.model.Session
import com.justloseyourself.pulse.domain.model.Severity
import com.justloseyourself.pulse.domain.model.TelemetrySnapshot
import com.justloseyourself.pulse.ui.telemetry.components.BatteryCard
import com.justloseyourself.pulse.ui.telemetry.components.BikeHeader
import com.justloseyourself.pulse.ui.telemetry.components.MotorCard
import com.justloseyourself.pulse.ui.telemetry.components.RideSettingsCard
import com.justloseyourself.pulse.ui.telemetry.components.SessionCard
import com.justloseyourself.pulse.ui.telemetry.components.WarningsList
import com.justloseyourself.pulse.ui.theme.Dimens
import com.justloseyourself.pulse.ui.theme.PulseTheme
import kotlinx.datetime.Instant

@Composable
fun TelemetryScreen(
    modifier: Modifier = Modifier,
    viewModel: TelemetryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    TelemetryScreenContent(state = state, onRetry = viewModel::refresh, modifier = modifier)
}

@Composable
fun TelemetryScreenContent(
    state: UiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        when (state) {
            UiState.Loading -> LoadingView()
            UiState.Empty -> EmptyView()
            is UiState.Error -> ErrorView(reason = state.reason, onRetry = onRetry)
            is UiState.Success -> SuccessContent(snapshot = state.snapshot)
        }
    }
}

@Composable
private fun LoadingView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "No telemetry available yet.")
    }
}

@Composable
private fun ErrorView(reason: ErrorReason, onRetry: () -> Unit) {
    val message = when (reason) {
        ErrorReason.NetworkUnavailable -> "Can't reach the network. Tap to retry."
        ErrorReason.BikeOffline -> "Your bike is out of range."
        is ErrorReason.ParseFailure -> "We received unexpected data from the bike."
        is ErrorReason.Unknown -> "Something went wrong."
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onRetry() }
            .padding(Dimens.ErrorViewPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = message, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SuccessContent(snapshot: TelemetrySnapshot) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
    ) {
        item { BikeHeader(bike = snapshot.bike) }
        item { BatteryCard(battery = snapshot.battery) }
        item { MotorCard(motor = snapshot.motor) }
        item { SessionCard(session = snapshot.session) }
        item { RideSettingsCard(settings = snapshot.rideSettings) }
        item { WarningsList(warnings = snapshot.warnings, faultCodes = snapshot.faultCodes) }
    }
}

private fun previewSnapshot() = TelemetrySnapshot(
    bike = Bike(
        model = "Stark VARG MX 1.2",
        variant = "Alpha",
        firmwareVersion = "3.4.1",
        imageUrl = null,
    ),
    capturedAt = Instant.parse("2025-05-19T10:32:45Z"),
    battery = Battery(73, 38, 34.7, ChargingState.Discharging),
    motor = Motor(52.4, 61.2),
    rideSettings = RideSettings(PowerMap.Enduro, 80, 45, 60),
    session = Session(3742L, 24.7, 94.1),
    warnings = listOf(
        Diagnostic("W_MOT_TEMP_HIGH", "Motor temperature elevated", Severity.Warning),
    ),
    faultCodes = emptyList(),
)

@Preview(showBackground = true)
@Composable
private fun TelemetryScreenSuccessPreview() {
    PulseTheme {
        TelemetryScreenContent(
            state = UiState.Success(previewSnapshot()),
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TelemetryScreenLoadingPreview() {
    PulseTheme {
        TelemetryScreenContent(state = UiState.Loading, onRetry = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TelemetryScreenEmptyPreview() {
    PulseTheme {
        TelemetryScreenContent(state = UiState.Empty, onRetry = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TelemetryScreenErrorPreview() {
    PulseTheme {
        TelemetryScreenContent(
            state = UiState.Error(ErrorReason.NetworkUnavailable),
            onRetry = {},
        )
    }
}
