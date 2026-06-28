package com.justloseyourself.pulse.domain.model

data class Battery(
    val stateOfChargePct: Int,
    val estimatedRangeKm: Int?,
    val temperatureC: Double?,
    val chargingState: ChargingState
)

sealed class ChargingState {
    data object Charging : ChargingState()
    data object Discharging : ChargingState()
    data object Idle : ChargingState()
    data class Unknown(val raw: String) : ChargingState()
}
