package com.justloseyourself.pulse.data.local

import android.content.Context
import com.justloseyourself.pulse.data.dto.TelemetryDto
import com.justloseyourself.pulse.data.repository.TelemetryDataSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

private const val ASSET_FILE = "telemetry.json"

class LocalTelemetryDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
) : TelemetryDataSource {

    override suspend fun fetch(): TelemetryDto = withContext(Dispatchers.IO) {
        val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
        json.decodeFromString(TelemetryDto.serializer(), raw)
    }
}
