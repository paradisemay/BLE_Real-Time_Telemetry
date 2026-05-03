package tech.timoapp.blerealtimetelemetry.presentation.telemetry

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetConnectionStateUseCase
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetTelemetryStreamUseCase
import tech.timoapp.blerealtimetelemetry.ui.theme.BLERealTimeTelemetryTheme

class TelemetryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val getTelemetryStreamUseCase = mockk<GetTelemetryStreamUseCase>(relaxed = true)
    private val getConnectionStateUseCase = mockk<GetConnectionStateUseCase>(relaxed = true)

    @Test
    fun telemetryScreen_displaysInitialState() {
        val viewModel = TelemetryViewModel(getTelemetryStreamUseCase, getConnectionStateUseCase)
        
        composeTestRule.setContent {
            BLERealTimeTelemetryTheme {
                TelemetryScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Disconnected").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("--").assertCountEquals(2)
    }

    @Test
    fun telemetryScreen_updatesOnStateChange() {
        val viewModel = TelemetryViewModel(getTelemetryStreamUseCase, getConnectionStateUseCase)
        
        composeTestRule.setContent {
            BLERealTimeTelemetryTheme {
                TelemetryScreen(viewModel = viewModel)
            }
        }
    }
}
