package com.justloseyourself.pulse.data.repository

import com.justloseyourself.pulse.data.dto.TelemetryDto

interface TelemetryDataSource {
    suspend fun fetch(): TelemetryDto
}
