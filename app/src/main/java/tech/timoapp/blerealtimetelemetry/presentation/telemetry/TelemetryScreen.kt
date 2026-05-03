package tech.timoapp.blerealtimetelemetry.presentation.telemetry

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.timoapp.blerealtimetelemetry.domain.model.ConnectionState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelemetryScreen(
    viewModel: TelemetryViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BLE Telemetry") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ConnectionStatusCard(uiState.connectionState)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            CurrentValuesRow(
                temperature = uiState.currentTemperature,
                humidity = uiState.currentHumidity
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Temperature Chart
            Text(
                text = "Temperature Trend",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    LabeledChart(
                        points = uiState.temperaturePoints,
                        timestamps = uiState.timestamps,
                        lineColor = Color.Red,
                        unit = "°C"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Humidity Chart
            Text(
                text = "Humidity Trend",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    LabeledChart(
                        points = uiState.humidityPoints,
                        timestamps = uiState.timestamps,
                        lineColor = Color.Blue,
                        unit = "%"
                    )
                }
            }
        }
    }
}

@Composable
fun ConnectionStatusCard(state: ConnectionState) {
    val (color, text) = when (state) {
        is ConnectionState.Connected -> Color(0xFF4CAF50) to "Connected"
        is ConnectionState.Connecting -> Color(0xFF2196F3) to "Connecting..."
        is ConnectionState.Disconnected -> Color(0xFFF44336) to "Disconnected"
        is ConnectionState.BluetoothDisabled -> Color(0xFF9C27B0) to "Bluetooth Disabled"
        is ConnectionState.Error -> Color(0xFFF44336) to "Error: ${state.message}"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(12.dp),
                shape = MaterialTheme.shapes.small,
                color = color
            ) {}
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CurrentValuesRow(
    temperature: Float?,
    humidity: Float?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ValueItem(label = "Temp", value = temperature?.let { "%.1f°C".format(Locale.US, it) } ?: "--", color = Color.Red)
        ValueItem(label = "Humidity", value = humidity?.let { "%.1f%%".format(Locale.US, it) } ?: "--", color = Color.Blue)
    }
}

@Composable
fun ValueItem(label: String, value: String, color: Color = MaterialTheme.colorScheme.primary) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
