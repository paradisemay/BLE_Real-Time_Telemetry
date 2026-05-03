package tech.timoapp.blerealtimetelemetry.domain.model

data class TelemetryData(
    val temperature: Float,
    val humidity: Float,
    val timestamp: Long = System.currentTimeMillis()
)
