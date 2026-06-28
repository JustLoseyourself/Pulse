package com.justloseyourself.pulse.ui.telemetry

import com.justloseyourself.pulse.domain.model.TelemetrySnapshot

sealed class UiState {
    data object Loading : UiState()
    data class Success(
        val snapshot: TelemetrySnapshot,
        val isStale: Boolean = false,
        val isRefreshing: Boolean = false,
    ) : UiState()
    data class Error(val reason: ErrorReason) : UiState()
    data object Empty : UiState()
}

sealed class ErrorReason {
    data object NetworkUnavailable : ErrorReason()
    data object BikeOffline : ErrorReason()
    data class ParseFailure(val detail: String) : ErrorReason()
    data class Unknown(val cause: Throwable) : ErrorReason()
}
