package com.justloseyourself.pulse.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BikeDto(
    val model: String,
    val variant: String,
    @SerialName("firmware_version") val firmwareVersion: String? = null,
    @SerialName("image_url") val imageUrl: String? = null
)
