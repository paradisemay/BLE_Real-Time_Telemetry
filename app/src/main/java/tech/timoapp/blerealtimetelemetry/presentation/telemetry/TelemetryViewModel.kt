package tech.timoapp.blerealtimetelemetry.presentation.telemetry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetConnectionStateUseCase
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetTelemetryStreamUseCase
import tech.timoapp.blerealtimetelemetry.util.TelemetryLogger
import tech.timoapp.blerealtimetelemetry.util.TelemetryLogger.TAG_UI

class TelemetryViewModel(
    private val getTelemetryStreamUseCase: GetTelemetryStreamUseCase,
    private val getConnectionStateUseCase: GetConnectionStateUseCase,
    private val maxWindowSize: Int = 50
) : ViewModel() {

    private val _uiState = MutableStateFlow(TelemetryUiState())
    val uiState: StateFlow<TelemetryUiState> = _uiState.asStateFlow()

    init {
        observeConnectionState()
        observeTelemetryStream()
    }

    private fun observeConnectionState() {
        viewModelScope.launch {
            getConnectionStateUseCase().collect { state ->
                TelemetryLogger.v(TAG_UI, "Connection state updated: $state")
                _uiState.update { it.copy(connectionState = state) }
            }
        }
    }

    private fun observeTelemetryStream() {
        viewModelScope.launch {
            getTelemetryStreamUseCase().collect { data ->
                TelemetryLogger.v(TAG_UI, "Telemetry data received: $data")
                _uiState.update { currentState ->
                    val updatedTempPoints = (currentState.temperaturePoints + data.temperature)
                        .takeLast(maxWindowSize)
                    
                    val updatedHumPoints = (currentState.humidityPoints + data.humidity)
                        .takeLast(maxWindowSize)
                    
                    val updatedTimestamps = (currentState.timestamps + data.timestamp)
                        .takeLast(maxWindowSize)
                    
                    currentState.copy(
                        temperaturePoints = updatedTempPoints,
                        humidityPoints = updatedHumPoints,
                        timestamps = updatedTimestamps,
                        currentTemperature = data.temperature,
                        currentHumidity = data.humidity
                    )
                }
            }
        }
    }
}
