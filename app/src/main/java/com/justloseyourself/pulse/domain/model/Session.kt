package com.justloseyourself.pulse.domain.model

data class Session(
    val durationS: Long,
    val distanceKm: Double,
    val maxSpeedKmh: Double
)
