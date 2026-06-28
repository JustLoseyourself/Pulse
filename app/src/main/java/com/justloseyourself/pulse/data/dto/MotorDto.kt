package com.justloseyourself.pulse.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MotorDto(
    @SerialName("power_hp") val powerHp: Double,
    @SerialName("temperature_c") val temperatureC: Double? = null
)
