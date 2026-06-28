package com.justloseyourself.pulse.domain.repository

import com.justloseyourself.pulse.domain.model.TelemetrySnapshot

interface TelemetryRepository {
    suspend fun getSnapshot(): Result<TelemetrySnapshot>
}