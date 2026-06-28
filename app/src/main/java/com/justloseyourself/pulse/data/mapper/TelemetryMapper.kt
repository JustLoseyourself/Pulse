package com.justloseyourself.pulse.data.mapper

import com.justloseyourself.pulse.data.dto.BatteryDto
import com.justloseyourself.pulse.data.dto.BikeDto
import com.justloseyourself.pulse.data.dto.DiagnosticDto
import com.justloseyourself.pulse.data.dto.MotorDto
import com.justloseyourself.pulse.data.dto.RideSettingsDto
import com.justloseyourself.pulse.data.dto.SessionDto
import com.justloseyourself.pulse.data.dto.TelemetryDto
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
import kotlinx.datetime.Instant

fun TelemetryDto.toDomain(): TelemetrySnapshot = TelemetrySnapshot(
    bike = bike.toDomain(),
    capturedAt = Instant.parse(timestamp),
    battery = battery.toDomain(),
    motor = motor.toDomain(),
    rideSettings = rideSettings.toDomain(),
    session = session.toDomain(),
    warnings = diagnostics.warnings.map { it.toDomain() },
    faultCodes = diagnostics.faultCodes.map { it.toDomain() },
)

private fun BikeDto.toDomain(): Bike = Bike(
    model = model,
    variant = variant,
    firmwareVersion = firmwareVersion,
    imageUrl = imageUrl,
)

private fun BatteryDto.toDomain(): Battery = Battery(
    stateOfChargePct = stateOfChargePct,
    estimatedRangeKm = estimatedRangeKm,
    temperatureC = temperatureC,
    chargingState = chargingState.toChargingState(),
)

private fun MotorDto.toDomain(): Motor = Motor(
    powerHp = powerHp,
    temperatureC = temperatureC,
)

private fun RideSettingsDto.toDomain(): RideSettings = RideSettings(
    powerMap = powerMap.toPowerMap(),
    maxPowerHp = maxPowerHp,
    engineBrakingPct = engineBrakingPct,
    regenPct = regenPct,
)

private fun SessionDto.toDomain(): Session = Session(
    durationS = durationS,
    distanceKm = distanceKm,
    maxSpeedKmh = maxSpeedKmh,
)

private fun DiagnosticDto.toDomain(): Diagnostic = Diagnostic(
    code = code,
    message = message,
    severity = severity.toSeverity(),
)

private fun String.toChargingState(): ChargingState = when (lowercase()) {
    "charging" -> ChargingState.Charging
    "discharging" -> ChargingState.Discharging
    "idle" -> ChargingState.Idle
    else -> ChargingState.Unknown(this)
}

private fun String.toPowerMap(): PowerMap = when (lowercase()) {
    "sport" -> PowerMap.Sport
    "enduro" -> PowerMap.Enduro
    "rain" -> PowerMap.Rain
    "track" -> PowerMap.Track
    else -> PowerMap.Unknown(this)
}

private fun String.toSeverity(): Severity = when (lowercase()) {
    "info" -> Severity.Info
    "warning" -> Severity.Warning
    "critical" -> Severity.Critical
    else -> Severity.Unknown(this)
}
