package com.justloseyourself.pulse.domain.model

import kotlinx.datetime.Instant

data class TelemetrySnapshot(
    val bike: Bike,
    val capturedAt: Instant,
    val battery: Battery,
    val motor: Motor,
    val rideSettings: RideSettings,
    val session: Session,
    val warnings: List<Diagnostic>,
    val faultCodes: List<Diagnostic>
)
