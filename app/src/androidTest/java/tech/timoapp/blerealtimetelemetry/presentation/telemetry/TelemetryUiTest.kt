package tech.timoapp.blerealtimetelemetry.presentation.telemetry

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import tech.timoapp.blerealtimetelemetry.domain.model.ConnectionState
import tech.timoapp.blerealtimetelemetry.ui.theme.BLERealTimeTelemetryTheme

class TelemetryUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun connectionStatusCard_showsConnectedState() {
        composeTestRule.setContent {
            BLERealTimeTelemetryTheme {
                ConnectionStatusCard(state = ConnectionState.Connected)
            }
        }

        composeTestRule.onNodeWithText("Connected").assertIsDisplayed()
    }

    @Test
    fun connectionStatusCard_showsConnectingState() {
        composeTestRule.setContent {
            BLERealTimeTelemetryTheme {
                ConnectionStatusCard(state = ConnectionState.Connecting)
            }
        }

        composeTestRule.onNodeWithText("Connecting...").assertIsDisplayed()
    }

    @Test
    fun connectionStatusCard_showsDisconnectedState() {
        composeTestRule.setContent {
            BLERealTimeTelemetryTheme {
                ConnectionStatusCard(state = ConnectionState.Disconnected)
            }
        }

        composeTestRule.onNodeWithText("Disconnected").assertIsDisplayed()
    }

    @Test
    fun connectionStatusCard_showsErrorState() {
        val errorMsg = "Bluetooth disabled"
        composeTestRule.setContent {
            BLERealTimeTelemetryTheme {
                ConnectionStatusCard(state = ConnectionState.Error(errorMsg))
            }
        }

        composeTestRule.onNodeWithText("Error: $errorMsg").assertIsDisplayed()
    }

    @Test
    fun currentValuesRow_showsFormattedValues() {
        composeTestRule.setContent {
            BLERealTimeTelemetryTheme {
                CurrentValuesRow(
                    temperature = 22.5f,
                    humidity = 45f
                )
            }
        }

        composeTestRule.onNodeWithText("22.5°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("45.0%").assertIsDisplayed()
    }

    @Test
    fun currentValuesRow_showsPlaceholders_whenValuesAreNull() {
        composeTestRule.setContent {
            BLERealTimeTelemetryTheme {
                CurrentValuesRow(
                    temperature = null,
                    humidity = null
                )
            }
        }

        composeTestRule.onAllNodesWithText("--").assertCountEquals(2)
    }
}
