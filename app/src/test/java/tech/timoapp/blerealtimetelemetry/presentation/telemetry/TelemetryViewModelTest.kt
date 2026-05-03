package tech.timoapp.blerealtimetelemetry.presentation.telemetry

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import tech.timoapp.blerealtimetelemetry.domain.model.ConnectionState
import tech.timoapp.blerealtimetelemetry.domain.model.TelemetryData
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetConnectionStateUseCase
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetTelemetryStreamUseCase
import tech.timoapp.blerealtimetelemetry.helpers.LogTestHelper

@OptIn(ExperimentalCoroutinesApi::class)
class TelemetryViewModelTest {

    private val getTelemetryStreamUseCase = mockk<GetTelemetryStreamUseCase>()
    private val getConnectionStateUseCase = mockk<GetConnectionStateUseCase>()
    
    private val telemetryFlow = MutableSharedFlow<TelemetryData>()
    private val connectionFlow = MutableSharedFlow<ConnectionState>()
    
    private val testDispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher()

    @Before
    fun setup() {
        LogTestHelper.setupTestLogger()
        Dispatchers.setMain(testDispatcher)
        every { getTelemetryStreamUseCase() } returns telemetryFlow
        every { getConnectionStateUseCase() } returns connectionFlow
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should be disconnected with empty data`() = runTest {
        val viewModel = TelemetryViewModel(
            getTelemetryStreamUseCase,
            getConnectionStateUseCase
        )
        assertEquals(ConnectionState.Disconnected, viewModel.uiState.value.connectionState)
        assertEquals(true, viewModel.uiState.value.temperaturePoints.isEmpty())
    }

    @Test
    fun `should update connection state when usecase emits`() = runTest {
        val viewModel = TelemetryViewModel(
            getTelemetryStreamUseCase,
            getConnectionStateUseCase
        )
        
        viewModel.uiState.test {
            assertEquals(ConnectionState.Disconnected, awaitItem().connectionState)
            
            connectionFlow.emit(ConnectionState.Connecting)
            assertEquals(ConnectionState.Connecting, awaitItem().connectionState)
            
            connectionFlow.emit(ConnectionState.Connected)
            assertEquals(ConnectionState.Connected, awaitItem().connectionState)
            
            connectionFlow.emit(ConnectionState.BluetoothDisabled)
            assertEquals(ConnectionState.BluetoothDisabled, awaitItem().connectionState)
        }
    }

    @Test
    fun `should accumulate temperature points and current values`() = runTest {
        val viewModel = TelemetryViewModel(
            getTelemetryStreamUseCase,
            getConnectionStateUseCase
        )
        
        viewModel.uiState.test {
            awaitItem() // Initial state
            
            val data1 = TelemetryData(22.0f, 40.0f)
            telemetryFlow.emit(data1)
            
            val state1 = awaitItem()
            assertEquals(22.0f, state1.currentTemperature)
            assertEquals(listOf(22.0f), state1.temperaturePoints)
            
            val data2 = TelemetryData(23.0f, 41.0f)
            telemetryFlow.emit(data2)
            
            val state2 = awaitItem()
            assertEquals(23.0f, state2.currentTemperature)
            assertEquals(listOf(22.0f, 23.0f), state2.temperaturePoints)
        }
    }

    @Test
    fun `should maintain maximum window size for temperature points`() = runTest {
        val viewModel = TelemetryViewModel(
            getTelemetryStreamUseCase,
            getConnectionStateUseCase
        )
        
        // Emit 51 points
        repeat(51) { i ->
            telemetryFlow.emit(TelemetryData(i.toFloat(), 40.0f))
        }
        
        val finalState = viewModel.uiState.value
        assertEquals(50, finalState.temperaturePoints.size)
        assertEquals(1.0f, finalState.temperaturePoints.first())
        assertEquals(50.0f, finalState.temperaturePoints.last())
    }
}
