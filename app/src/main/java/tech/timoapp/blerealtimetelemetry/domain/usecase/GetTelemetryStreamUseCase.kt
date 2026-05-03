package tech.timoapp.blerealtimetelemetry.domain.usecase

import kotlinx.coroutines.flow.Flow
import tech.timoapp.blerealtimetelemetry.domain.model.TelemetryData
import tech.timoapp.blerealtimetelemetry.domain.repository.BleRepository

class GetTelemetryStreamUseCase(
    private val repository: BleRepository
) {
    operator fun invoke(): Flow<TelemetryData> {
        return repository.getTelemetryStream()
    }
}
