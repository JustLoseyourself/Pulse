package com.justloseyourself.pulse.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TelemetryDto(
    val bike: BikeDto,
    val timestamp: String,
    val battery: BatteryDto,
    val motor: MotorDto,
    @SerialName("ride_settings") val rideSettings: RideSettingsDto,
    val session: SessionDto,
    val diagnostics: DiagnosticsDto,
)
