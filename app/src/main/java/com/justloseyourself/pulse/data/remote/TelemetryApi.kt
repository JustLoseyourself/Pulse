package com.justloseyourself.pulse.data.remote

import com.justloseyourself.pulse.data.dto.TelemetryDto
import retrofit2.http.GET
import retrofit2.http.Path

interface TelemetryApi {

    @GET("v1/bikes/{bikeId}/telemetry/snapshot")
    suspend fun getSnapshot(@Path("bikeId") bikeId: String): TelemetryDto
}
