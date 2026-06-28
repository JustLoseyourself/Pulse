package com.justloseyourself.pulse.ui.telemetry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.justloseyourself.pulse.data.repository.ParseException
import com.justloseyourself.pulse.domain.repository.TelemetryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class TelemetryViewModel @Inject constructor(
    private val repository: TelemetryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() {
        load()
    }

    private fun load() {
        _state.value = when (val current = _state.value) {
            is UiState.Success -> current.copy(isRefreshing = true)
            else -> UiState.Loading
        }
        viewModelScope.launch {
            _state.value = repository.getSnapshot().fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { it.toErrorState() },
            )
        }
    }

    private fun Throwable.toErrorState(): UiState.Error = when (this) {
        is IOException -> UiState.Error(ErrorReason.NetworkUnavailable)
        is ParseException -> UiState.Error(ErrorReason.ParseFailure(message.orEmpty()))
        else -> UiState.Error(ErrorReason.Unknown(this))
    }
}
