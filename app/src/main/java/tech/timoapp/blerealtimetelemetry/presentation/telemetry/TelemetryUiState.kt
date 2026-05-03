package tech.timoapp.blerealtimetelemetry.presentation.telemetry

import tech.timoapp.blerealtimetelemetry.domain.model.ConnectionState

data class TelemetryUiState(
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val temperaturePoints: List<Float> = emptyList(),
    val humidityPoints: List<Float> = emptyList(),
    val timestamps: List<Long> = emptyList(),
    val currentTemperature: Float? = null,
    val currentHumidity: Float? = null
)
