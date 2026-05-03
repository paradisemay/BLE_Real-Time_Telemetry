package tech.timoapp.blerealtimetelemetry.domain.repository

import kotlinx.coroutines.flow.Flow
import tech.timoapp.blerealtimetelemetry.domain.model.ConnectionState
import tech.timoapp.blerealtimetelemetry.domain.model.TelemetryData

interface BleRepository {
    fun getTelemetryStream(): Flow<TelemetryData>
    fun getConnectionState(): Flow<ConnectionState>
    fun connect()
    fun disconnect()
}
