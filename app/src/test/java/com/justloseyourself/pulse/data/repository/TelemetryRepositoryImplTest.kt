package com.justloseyourself.pulse.data.repository

import com.justloseyourself.pulse.data.dto.BatteryDto
import com.justloseyourself.pulse.data.dto.BikeDto
import com.justloseyourself.pulse.data.dto.DiagnosticsDto
import com.justloseyourself.pulse.data.dto.MotorDto
import com.justloseyourself.pulse.data.dto.RideSettingsDto
import com.justloseyourself.pulse.data.dto.SessionDto
import com.justloseyourself.pulse.data.dto.TelemetryDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class TelemetryRepositoryImplTest {

    private val dataSource: TelemetryDataSource = mockk()
    private val repository = TelemetryRepositoryImpl(dataSource)

    @Test
    fun `success returns mapped domain wrapped in Result success`() = runTest {
        coEvery { dataSource.fetch() } returns validTelemetryDto()

        val result = repository.getSnapshot()

        val snapshot = result.getOrThrow()
        assertEquals("Stark VARG MX 1.2", snapshot.bike.model)
        assertEquals(73, snapshot.battery.stateOfChargePct)
    }

    @Test
    fun `serialization failure is categorized as ParseException`() = runTest {
        coEvery { dataSource.fetch() } throws SerializationException("malformed payload")

        val result = repository.getSnapshot()

        assertTrue(result.isFailure)
        assertTrue(
            "expected ParseException, got ${result.exceptionOrNull()?.javaClass?.name}",
            result.exceptionOrNull() is ParseException,
        )
    }

    @Test
    fun `io failure propagates as IOException inside Result failure`() = runTest {
        val io = IOException("offline")
        coEvery { dataSource.fetch() } throws io

        val result = repository.getSnapshot()

        assertTrue(result.isFailure)
        assertEquals(io, result.exceptionOrNull())
    }

    @Test
    fun `cancellation propagates instead of becoming a failed Result`() = runTest {
        coEvery { dataSource.fetch() } throws CancellationException("downstream cancelled")

        try {
            repository.getSnapshot()
            fail("expected CancellationException to bubble through the repo")
        } catch (_: CancellationException) {
            // pass
        }
    }

    private fun validTelemetryDto() = TelemetryDto(
        bike = BikeDto(
            model = "Stark VARG MX 1.2",
            variant = "Alpha",
            firmwareVersion = "3.4.1",
            imageUrl = "https://assets.starkfuture.com/example.webp",
        ),
        timestamp = "2025-05-19T10:32:45Z",
        battery = BatteryDto(
            stateOfChargePct = 73,
            estimatedRangeKm = 38,
            temperatureC = 34.7,
            chargingState = "discharging",
        ),
        motor = MotorDto(powerHp = 52.4, temperatureC = 61.2),
        rideSettings = RideSettingsDto(
            powerMap = "enduro",
            maxPowerHp = 80,
            engineBrakingPct = 45,
            regenPct = 60,
        ),
        session = SessionDto(durationS = 3742L, distanceKm = 24.7, maxSpeedKmh = 94.1),
        diagnostics = DiagnosticsDto(
            faultCodes = emptyList(),
            warnings = emptyList(),
        ),
    )
}
