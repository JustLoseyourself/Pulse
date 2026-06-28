package com.justloseyourself.pulse.ui.telemetry

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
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
import com.justloseyourself.pulse.ui.theme.PulseTheme
import kotlinx.datetime.Instant
import org.junit.Rule
import org.junit.Test

class TelemetryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun happyPathRendersBikeBatteryAndWarning() {
        composeTestRule.setContent {
            PulseTheme {
                TelemetryScreenContent(
                    state = UiState.Success(validSnapshot()),
                    onRetry = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("Stark VARG MX 1.2", substring = true)
            .assertIsDisplayed()

        composeTestRule
            .onNode(hasScrollAction())
            .performScrollToNode(hasText("73%", substring = true))
        composeTestRule
            .onNodeWithText("73%", substring = true)
            .assertIsDisplayed()

        composeTestRule
            .onNode(hasScrollAction())
            .performScrollToNode(hasText("W_MOT_TEMP_HIGH", substring = true))
        composeTestRule
            .onNodeWithText("W_MOT_TEMP_HIGH", substring = true)
            .assertIsDisplayed()
    }

    private fun validSnapshot() = TelemetrySnapshot(
        bike = Bike(
            model = "Stark VARG MX 1.2",
            variant = "Alpha",
            firmwareVersion = "3.4.1",
            imageUrl = "https://assets.starkfuture.com/example.webp",
        ),
        capturedAt = Instant.parse("2025-05-19T10:32:45Z"),
        battery = Battery(
            stateOfChargePct = 73,
            estimatedRangeKm = 38,
            temperatureC = 34.7,
            chargingState = ChargingState.Discharging,
        ),
        motor = Motor(powerHp = 52.4, temperatureC = 61.2),
        rideSettings = RideSettings(
            powerMap = PowerMap.Enduro,
            maxPowerHp = 80,
            engineBrakingPct = 45,
            regenPct = 60,
        ),
        session = Session(durationS = 3742L, distanceKm = 24.7, maxSpeedKmh = 94.1),
        warnings = listOf(
            Diagnostic(
                code = "W_MOT_TEMP_HIGH",
                message = "Motor temperature elevated",
                severity = Severity.Warning,
            ),
        ),
        faultCodes = emptyList(),
    )
}
