package tech.timoapp.blerealtimetelemetry

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Rule
import org.junit.Test
import tech.timoapp.blerealtimetelemetry.domain.model.ConnectionState
import tech.timoapp.blerealtimetelemetry.domain.model.TelemetryData
import tech.timoapp.blerealtimetelemetry.domain.repository.BleRepository
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetConnectionStateUseCase
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetTelemetryStreamUseCase
import tech.timoapp.blerealtimetelemetry.presentation.telemetry.TelemetryScreen
import tech.timoapp.blerealtimetelemetry.presentation.telemetry.TelemetryViewModel
import tech.timoapp.blerealtimetelemetry.ui.theme.BLERealTimeTelemetryTheme

class TelemetryE2ETest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val repository = mockk<BleRepository>(relaxed = true)
    
    private val telemetryFlow = MutableSharedFlow<TelemetryData>(replay = 1)
    private val connectionFlow = MutableSharedFlow<ConnectionState>(replay = 1)

    @Test
    fun fullFlow_dataUpdate_isReflectedOnUi() {
        // Given
        every { repository.getTelemetryStream() } returns telemetryFlow
        every { repository.getConnectionState() } returns connectionFlow
        
        val getTelemetryStreamUseCase = GetTelemetryStreamUseCase(repository)
        val getConnectionStateUseCase = GetConnectionStateUseCase(repository)
        val viewModel = TelemetryViewModel(getTelemetryStreamUseCase, getConnectionStateUseCase)

        composeTestRule.setContent {
            BLERealTimeTelemetryTheme {
                TelemetryScreen(viewModel = viewModel)
            }
        }

        // When: Connection state change
        connectionFlow.tryEmit(ConnectionState.Connected)
        
        // Then: UI shows Connected
        composeTestRule.onNodeWithText("Connected").assertIsDisplayed()

        // When: Telemetry data arrives
        val testData = TelemetryData(temperature = 25.4f, humidity = 50f)
        telemetryFlow.tryEmit(testData)

        // Then: UI shows values
        composeTestRule.onNodeWithText("25.4°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("50.0%").assertIsDisplayed()
    }
}
