package com.justloseyourself.pulse.domain.model

data class Diagnostic(
    val code: String,
    val message: String,
    val severity: Severity
)

sealed class Severity {
    data object Info : Severity()
    data object Warning : Severity()
    data object Critical : Severity()
    data class Unknown(val raw: String) : Severity()
}