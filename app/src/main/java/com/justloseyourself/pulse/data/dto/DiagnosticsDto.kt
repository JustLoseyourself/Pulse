package com.justloseyourself.pulse.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DiagnosticsDto(
    @SerialName("fault_codes") val faultCodes: List<DiagnosticDto> = emptyList(),
    val warnings: List<DiagnosticDto> = emptyList()
)

@Serializable
data class DiagnosticDto(
    val code: String,
    val message: String,
    val severity: String
)
