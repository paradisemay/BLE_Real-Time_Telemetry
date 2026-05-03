package tech.timoapp.blerealtimetelemetry

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.core.app.ActivityCompat
import tech.timoapp.blerealtimetelemetry.data.repository.BleRepositoryImpl
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetConnectionStateUseCase
import tech.timoapp.blerealtimetelemetry.domain.usecase.GetTelemetryStreamUseCase
import tech.timoapp.blerealtimetelemetry.presentation.telemetry.TelemetryScreen
import tech.timoapp.blerealtimetelemetry.presentation.telemetry.TelemetryViewModel
import tech.timoapp.blerealtimetelemetry.ui.theme.BLERealTimeTelemetryTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: TelemetryViewModel
    private lateinit var repository: BleRepositoryImpl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual DI / Initialization
        repository = BleRepositoryImpl(applicationContext)
        
        val getTelemetryStreamUseCase = GetTelemetryStreamUseCase(repository)
        val getConnectionStateUseCase = GetConnectionStateUseCase(repository)
        
        viewModel = TelemetryViewModel(
            getTelemetryStreamUseCase,
            getConnectionStateUseCase
        )

        requestPermissions()
        
        enableEdgeToEdge()
        setContent {
            BLERealTimeTelemetryTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    TelemetryScreen(viewModel = viewModel)
                }
            }
        }
    }

    private fun requestPermissions() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        
        val missingPermissions = permissions.filter {
            ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        
        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), 1)
        } else {
            repository.connect()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            repository.connect()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        repository.disconnect()
    }
}
