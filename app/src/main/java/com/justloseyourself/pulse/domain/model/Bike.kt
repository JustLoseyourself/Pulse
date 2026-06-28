package com.justloseyourself.pulse.domain.model

data class Bike(
    val model: String,
    val variant: String,
    val firmwareVersion: String?,
    val imageUrl: String?
)
