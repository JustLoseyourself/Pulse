package com.justloseyourself.pulse.data.remote

import com.justloseyourself.pulse.data.dto.TelemetryDto
import com.justloseyourself.pulse.data.repository.TelemetryDataSource
import javax.inject.Inject

class RemoteTelemetryDataSource @Inject constructor(
    private val api: TelemetryApi,
) : TelemetryDataSource {

    override suspend fun fetch(): TelemetryDto {
        throw NotImplementedError("Sprint 2: BLE pairing and REST snapshot endpoint")
    }
}
