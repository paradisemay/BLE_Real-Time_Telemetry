package tech.timoapp.blerealtimetelemetry.domain.usecase

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import tech.timoapp.blerealtimetelemetry.domain.model.ConnectionState
import tech.timoapp.blerealtimetelemetry.domain.repository.BleRepository

class GetConnectionStateUseCaseTest {

    private val repository = mockk<BleRepository>()
    private val useCase = GetConnectionStateUseCase(repository)

    @Test
    fun `invoke should return connection state stream from repository`() = runTest {
        // Given
        val states = listOf(
            ConnectionState.Disconnected,
            ConnectionState.Connecting,
            ConnectionState.Connected
        )
        every { repository.getConnectionState() } returns flowOf(*states.toTypedArray())

        // When & Then
        useCase().test {
            assertEquals(states[0], awaitItem())
            assertEquals(states[1], awaitItem())
            assertEquals(states[2], awaitItem())
            awaitComplete()
        }
    }
}
