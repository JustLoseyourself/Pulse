package com.justloseyourself.pulse.ui.telemetry

import app.cash.turbine.test
import com.justloseyourself.pulse.data.repository.ParseException
import com.justloseyourself.pulse.domain.model.Battery
import com.justloseyourself.pulse.domain.model.Bike
import com.justloseyourself.pulse.domain.model.ChargingState
import com.justloseyourself.pulse.domain.model.Motor
import com.justloseyourself.pulse.domain.model.PowerMap
import com.justloseyourself.pulse.domain.model.RideSettings
import com.justloseyourself.pulse.domain.model.Session
import com.justloseyourself.pulse.domain.model.TelemetrySnapshot
import com.justloseyourself.pulse.domain.repository.TelemetryRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.Instant
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class TelemetryViewModelTest {

    private val repository: TelemetryRepository = mockk()
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial load transitions from Loading to Success`() = runTest(dispatcher) {
        coEvery { repository.getSnapshot() } returns Result.success(validSnapshot())
        val vm = TelemetryViewModel(repository)

        vm.state.test {
            assertEquals(UiState.Loading, awaitItem())
            val success = awaitItem() as UiState.Success
            assertEquals("Stark VARG MX 1.2", success.snapshot.bike.model)
            assertFalse(success.isRefreshing)
            assertFalse(success.isStale)
        }
    }

    @Test
    fun `parse failure surfaces as Error ParseFailure`() = runTest(dispatcher) {
        coEvery { repository.getSnapshot() } returns Result.failure(
            ParseException(RuntimeException("malformed payload")),
        )
        val vm = TelemetryViewModel(repository)

        vm.state.test {
            assertEquals(UiState.Loading, awaitItem())
            val error = awaitItem() as UiState.Error
            assertTrue(error.reason is ErrorReason.ParseFailure)
        }
    }

    @Test
    fun `io failure surfaces as Error NetworkUnavailable`() = runTest(dispatcher) {
        coEvery { repository.getSnapshot() } returns Result.failure(IOException("offline"))
        val vm = TelemetryViewModel(repository)

        vm.state.test {
            assertEquals(UiState.Loading, awaitItem())
            assertEquals(UiState.Error(ErrorReason.NetworkUnavailable), awaitItem())
        }
    }

    @Test
    fun `other failure surfaces as Error Unknown`() = runTest(dispatcher) {
        val cause = RuntimeException("disk on fire")
        coEvery { repository.getSnapshot() } returns Result.failure(cause)
        val vm = TelemetryViewModel(repository)

        vm.state.test {
            assertEquals(UiState.Loading, awaitItem())
            val error = awaitItem() as UiState.Error
            val unknown = error.reason as ErrorReason.Unknown
            assertEquals(cause, unknown.cause)
        }
    }

    @Test
    fun `refresh from error returns to Loading then Success`() = runTest(dispatcher) {
        coEvery { repository.getSnapshot() } returns Result.failure(IOException("offline"))
        val vm = TelemetryViewModel(repository)

        vm.state.test {
            assertEquals(UiState.Loading, awaitItem())
            assertEquals(UiState.Error(ErrorReason.NetworkUnavailable), awaitItem())

            coEvery { repository.getSnapshot() } returns Result.success(validSnapshot())
            vm.refresh()

            assertEquals(UiState.Loading, awaitItem())
            val success = awaitItem() as UiState.Success
            assertEquals("Stark VARG MX 1.2", success.snapshot.bike.model)
        }
    }

    @Test
    fun `refresh from Success goes through isRefreshing then back to Success`() = runTest(dispatcher) {
        coEvery { repository.getSnapshot() } returns Result.success(validSnapshot())
        val vm = TelemetryViewModel(repository)

        vm.state.test {
            assertEquals(UiState.Loading, awaitItem())
            val first = awaitItem() as UiState.Success
            assertFalse(first.isRefreshing)

            vm.refresh()

            val refreshing = awaitItem() as UiState.Success
            assertTrue(refreshing.isRefreshing)

            val final = awaitItem() as UiState.Success
            assertFalse(final.isRefreshing)
        }
    }

    private fun validSnapshot() = TelemetrySnapshot(
        bike = Bike(
            model = "Stark VARG MX 1.2",
            variant = "Alpha",
            firmwareVersion = "3.4.1",
            imageUrl = "https://assets.starkfuture.com/example.webp",
        ),
        capturedAt = Instant.parse("2025-05-19T10:32:45Z"),
        battery = Battery(
            stateOfChargePct = 73,
            estimatedRangeKm = 38,
            temperatureC = 34.7,
            chargingState = ChargingState.Discharging,
        ),
        motor = Motor(powerHp = 52.4, temperatureC = 61.2),
        rideSettings = RideSettings(
            powerMap = PowerMap.Enduro,
            maxPowerHp = 80,
            engineBrakingPct = 45,
            regenPct = 60,
        ),
        session = Session(durationS = 3742L, distanceKm = 24.7, maxSpeedKmh = 94.1),
        warnings = emptyList(),
        faultCodes = emptyList(),
    )
}
