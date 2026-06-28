package com.justloseyourself.pulse.data.mapper

import com.justloseyourself.pulse.data.dto.BatteryDto
import com.justloseyourself.pulse.data.dto.BikeDto
import com.justloseyourself.pulse.data.dto.DiagnosticDto
import com.justloseyourself.pulse.data.dto.DiagnosticsDto
import com.justloseyourself.pulse.data.dto.MotorDto
import com.justloseyourself.pulse.data.dto.RideSettingsDto
import com.justloseyourself.pulse.data.dto.SessionDto
import com.justloseyourself.pulse.data.dto.TelemetryDto
import com.justloseyourself.pulse.domain.model.ChargingState
import com.justloseyourself.pulse.domain.model.PowerMap
import com.justloseyourself.pulse.domain.model.Severity
import kotlinx.datetime.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class TelemetryMapperTest {

    @Test
    fun `happy path maps brief payload to expected domain`() {
        val dto = validTelemetryDto()

        val domain = dto.toDomain()

        assertEquals("Stark VARG MX 1.2", domain.bike.model)
        assertEquals("Alpha", domain.bike.variant)
        assertEquals("3.4.1", domain.bike.firmwareVersion)
        assertEquals(73, domain.battery.stateOfChargePct)
        assertEquals(38, domain.battery.estimatedRangeKm)
        assertEquals(34.7, domain.battery.temperatureC!!, 0.001)
        assertEquals(ChargingState.Discharging, domain.battery.chargingState)
        assertEquals(52.4, domain.motor.powerHp, 0.001)
        assertEquals(PowerMap.Enduro, domain.rideSettings.powerMap)
        assertEquals(80, domain.rideSettings.maxPowerHp)
        assertEquals(3742L, domain.session.durationS)
        assertEquals(Instant.parse("2025-05-19T10:32:45Z"), domain.capturedAt)
        assertEquals(1, domain.warnings.size)
        assertEquals("W_MOT_TEMP_HIGH", domain.warnings.first().code)
        assertEquals(Severity.Warning, domain.warnings.first().severity)
        assertTrue(domain.faultCodes.isEmpty())
    }

    @Test
    fun `unknown charging state preserves the raw value`() {
        val dto = validTelemetryDto().let {
            it.copy(battery = it.battery.copy(chargingState = "balancing"))
        }

        val domain = dto.toDomain()

        assertEquals(ChargingState.Unknown("balancing"), domain.battery.chargingState)
    }

    @Test
    fun `malformed timestamp throws`() {
        val dto = validTelemetryDto().copy(timestamp = "not-a-timestamp")

        try {
            dto.toDomain()
            fail("expected Instant.parse to throw on a malformed timestamp")
        } catch (_: Throwable) {
            // pass
        }
    }

    @Test
    fun `every known charging state maps to its sealed counterpart`() {
        val cases = mapOf(
            "charging" to ChargingState.Charging,
            "discharging" to ChargingState.Discharging,
            "idle" to ChargingState.Idle,
        )

        cases.forEach { (raw, expected) ->
            val dto = validTelemetryDto().let {
                it.copy(battery = it.battery.copy(chargingState = raw))
            }
            assertEquals("for raw=$raw", expected, dto.toDomain().battery.chargingState)
        }
    }

    @Test
    fun `every known severity maps to its sealed counterpart`() {
        val cases = mapOf(
            "info" to Severity.Info,
            "warning" to Severity.Warning,
            "critical" to Severity.Critical,
        )

        cases.forEach { (raw, expected) ->
            val dto = validTelemetryDto().let {
                it.copy(
                    diagnostics = it.diagnostics.copy(
                        warnings = listOf(
                            DiagnosticDto(code = "X", message = "msg", severity = raw),
                        ),
                    ),
                )
            }
            assertEquals("for raw=$raw", expected, dto.toDomain().warnings.first().severity)
        }
    }

    @Test
    fun `every known power map maps to its sealed counterpart`() {
        val cases = mapOf(
            "sport" to PowerMap.Sport,
            "enduro" to PowerMap.Enduro,
            "rain" to PowerMap.Rain,
            "track" to PowerMap.Track,
        )

        cases.forEach { (raw, expected) ->
            val dto = validTelemetryDto().let {
                it.copy(rideSettings = it.rideSettings.copy(powerMap = raw))
            }
            assertEquals("for raw=$raw", expected, dto.toDomain().rideSettings.powerMap)
        }
    }

    @Test
    fun `unknown severity preserves the raw value`() {
        val dto = validTelemetryDto().let {
            it.copy(
                diagnostics = it.diagnostics.copy(
                    warnings = listOf(
                        DiagnosticDto(code = "X", message = "msg", severity = "fatal"),
                    ),
                ),
            )
        }

        val domain = dto.toDomain()

        assertEquals(Severity.Unknown("fatal"), domain.warnings.first().severity)
    }

    @Test
    fun `unknown power map preserves the raw value`() {
        val dto = validTelemetryDto().let {
            it.copy(rideSettings = it.rideSettings.copy(powerMap = "race"))
        }

        val domain = dto.toDomain()

        assertEquals(PowerMap.Unknown("race"), domain.rideSettings.powerMap)
    }

    @Test
    fun `missing optional fields are tolerated`() {
        val dto = validTelemetryDto().let {
            it.copy(
                bike = it.bike.copy(firmwareVersion = null, imageUrl = null),
                battery = it.battery.copy(estimatedRangeKm = null, temperatureC = null),
                motor = it.motor.copy(temperatureC = null),
            )
        }

        val domain = dto.toDomain()

        assertNull(domain.bike.firmwareVersion)
        assertNull(domain.bike.imageUrl)
        assertNull(domain.battery.estimatedRangeKm)
        assertNull(domain.battery.temperatureC)
        assertNull(domain.motor.temperatureC)
    }

    @Test
    fun `empty warnings and fault codes produce empty lists`() {
        val dto = validTelemetryDto().copy(
            diagnostics = DiagnosticsDto(faultCodes = emptyList(), warnings = emptyList()),
        )

        val domain = dto.toDomain()

        assertTrue(domain.warnings.isEmpty())
        assertTrue(domain.faultCodes.isEmpty())
    }

    @Test
    fun `multiple warnings preserve input order`() {
        val dto = validTelemetryDto().let {
            it.copy(
                diagnostics = it.diagnostics.copy(
                    warnings = listOf(
                        DiagnosticDto(code = "W_A", message = "first", severity = "info"),
                        DiagnosticDto(code = "W_B", message = "second", severity = "critical"),
                    ),
                ),
            )
        }

        val domain = dto.toDomain()

        assertEquals(2, domain.warnings.size)
        assertEquals("W_A", domain.warnings[0].code)
        assertEquals("W_B", domain.warnings[1].code)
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
            warnings = listOf(
                DiagnosticDto(
                    code = "W_MOT_TEMP_HIGH",
                    message = "Motor temperature elevated",
                    severity = "warning",
                ),
            ),
        ),
    )
}
