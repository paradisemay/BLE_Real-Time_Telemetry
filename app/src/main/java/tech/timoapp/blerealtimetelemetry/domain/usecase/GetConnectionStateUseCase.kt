package tech.timoapp.blerealtimetelemetry.domain.usecase

import kotlinx.coroutines.flow.Flow
import tech.timoapp.blerealtimetelemetry.domain.model.ConnectionState
import tech.timoapp.blerealtimetelemetry.domain.repository.BleRepository

class GetConnectionStateUseCase(
    private val repository: BleRepository
) {
    operator fun invoke(): Flow<ConnectionState> {
        return repository.getConnectionState()
    }
}
