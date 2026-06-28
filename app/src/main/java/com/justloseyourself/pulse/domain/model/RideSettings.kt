package com.justloseyourself.pulse.domain.model

data class RideSettings(
    val powerMap: PowerMap,
    val maxPowerHp: Int,
    val engineBrakingPct: Int,
    val regenPct: Int
)

sealed class PowerMap {
    data object Sport : PowerMap()
    data object Enduro : PowerMap()
    data object Rain : PowerMap()
    data object Track : PowerMap()
    data class Unknown(val raw: String) : PowerMap()
}