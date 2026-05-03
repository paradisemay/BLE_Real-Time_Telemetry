package tech.timoapp.blerealtimetelemetry.domain.model

sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    object Connected : ConnectionState()
    object BluetoothDisabled : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}
