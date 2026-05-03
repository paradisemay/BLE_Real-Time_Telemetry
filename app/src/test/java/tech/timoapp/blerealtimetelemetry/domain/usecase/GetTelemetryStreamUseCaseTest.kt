package tech.timoapp.blerealtimetelemetry.domain.usecase

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import tech.timoapp.blerealtimetelemetry.domain.model.TelemetryData
import tech.timoapp.blerealtimetelemetry.domain.repository.BleRepository

class GetTelemetryStreamUseCaseTest {

    private val repository = mockk<BleRepository>()
    private val useCase = GetTelemetryStreamUseCase(repository)

    @Test
    fun `invoke should return telemetry stream from repository`() = runTest {
        // Given
        val expectedData = listOf(
            TelemetryData(22.5f, 45.0f),
            TelemetryData(22.6f, 45.1f)
        )
        every { repository.getTelemetryStream() } returns flowOf(*expectedData.toTypedArray())

        // When & Then
        useCase().test {
            assertEquals(expectedData[0], awaitItem())
            assertEquals(expectedData[1], awaitItem())
            awaitComplete()
        }
    }
}
