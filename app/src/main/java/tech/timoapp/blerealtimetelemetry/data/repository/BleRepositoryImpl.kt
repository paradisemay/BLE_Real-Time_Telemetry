package tech.timoapp.blerealtimetelemetry.data.repository

import android.annotation.SuppressLint
import android.bluetooth.*
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import tech.timoapp.blerealtimetelemetry.data.bluetooth.BluetoothStateObserver
import tech.timoapp.blerealtimetelemetry.data.parser.BleDataParser
import tech.timoapp.blerealtimetelemetry.domain.model.ConnectionState
import tech.timoapp.blerealtimetelemetry.domain.model.TelemetryData
import tech.timoapp.blerealtimetelemetry.domain.repository.BleRepository
import tech.timoapp.blerealtimetelemetry.util.TelemetryLogger
import tech.timoapp.blerealtimetelemetry.util.TelemetryLogger.TAG_DATA
import java.util.*

@SuppressLint("MissingPermission")
class BleRepositoryImpl(
    private val context: Context,
    private val parser: BleDataParser = BleDataParser()
) : BleRepository {

    private val deviceAddress = "A4:C1:38:FE:25:62"
    
    // UUIDs
    private val serviceUuid = UUID.fromString("0000181A-0000-1000-8000-00805f9b34fb")
    private val tempCharUuid = UUID.fromString("00002A6E-0000-1000-8000-00805f9b34fb")
    private val humCharUuid = UUID.fromString("00002A6F-0000-1000-8000-00805f9b34fb")
    private val descriptorUuid = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter = bluetoothManager.adapter
    private val bluetoothStateObserver = BluetoothStateObserver(context)
    
    private var bluetoothGatt: BluetoothGatt? = null
    
    private val _telemetryStream = MutableSharedFlow<TelemetryData>()
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    
    private val scope = CoroutineScope(Dispatchers.IO)
    private var isAutoReconnectEnabled = false
    private var reconnectDelay = 1000L

    // GATT Command Queue
    private val commandQueue: Queue<Runnable> = LinkedList()
    private var isCommandPending = false

    init {
        observeBluetoothState()
    }

    override fun getTelemetryStream(): Flow<TelemetryData> = _telemetryStream
    override fun getConnectionState(): Flow<ConnectionState> = _connectionState

    private fun observeBluetoothState() {
        bluetoothStateObserver.state.onEach { state ->
            TelemetryLogger.v(TAG_DATA, "Bluetooth state changed: $state")
            if (state == BluetoothAdapter.STATE_OFF) {
                _connectionState.value = ConnectionState.BluetoothDisabled

                bluetoothGatt?.close()
                bluetoothGatt = null
                isCommandPending = false
                commandQueue.clear()
            } else if (state == BluetoothAdapter.STATE_ON) {
                if (isAutoReconnectEnabled) {
                    TelemetryLogger.i(TAG_DATA, "Bluetooth re-enabled, triggering auto-reconnect")
                    connect()
                }
            }
        }.launchIn(scope)
    }

    override fun connect() {
        if (!bluetoothStateObserver.isEnabled()) {
            TelemetryLogger.e(TAG_DATA, "Cannot connect: Bluetooth disabled")
            _connectionState.value = ConnectionState.BluetoothDisabled
            return
        }

        TelemetryLogger.v(TAG_DATA, "Attempting to connect to $deviceAddress")
        try {
            val device = adapter.getRemoteDevice(deviceAddress)
            isAutoReconnectEnabled = true
            _connectionState.value = ConnectionState.Connecting
            
            bluetoothGatt = device.connectGatt(context, false, gattCallback)
        } catch (e: Exception) {
            TelemetryLogger.e(TAG_DATA, "Connection failed: ${e.message}")
            _connectionState.value = ConnectionState.Error("Invalid MAC address or hardware error")
        }
    }

    override fun disconnect() {
        TelemetryLogger.v(TAG_DATA, "Disconnecting from $deviceAddress")
        isAutoReconnectEnabled = false
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        _connectionState.value = ConnectionState.Disconnected
        commandQueue.clear()
        isCommandPending = false
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            TelemetryLogger.v(TAG_DATA, "onConnectionStateChange: status=$status, newState=$newState")
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    TelemetryLogger.i(TAG_DATA, "Connected to GATT server")
                    _connectionState.value = ConnectionState.Connected
                    reconnectDelay = 1000L
                    gatt.discoverServices()
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    TelemetryLogger.w(TAG_DATA, "Disconnected from GATT server")
                    if (bluetoothStateObserver.isEnabled()) {
                        _connectionState.value = ConnectionState.Disconnected
                    } else {
                        _connectionState.value = ConnectionState.BluetoothDisabled
                    }
                    isCommandPending = false
                    commandQueue.clear()
                    if (isAutoReconnectEnabled && bluetoothStateObserver.isEnabled()) {
                        attemptReconnect()
                    }
                }
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            TelemetryLogger.v(TAG_DATA, "onServicesDiscovered: status=$status")
            if (status == BluetoothGatt.GATT_SUCCESS) {
                setupNotifications(gatt)
            } else {
                TelemetryLogger.e(TAG_DATA, "Service discovery failed with status: $status")
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            @Suppress("DEPRECATION")
            val data = characteristic.value ?: return
            val value = BleDataParser.parseValue(data)
            
            scope.launch(Dispatchers.Default) {
                if (characteristic.uuid == tempCharUuid) {
                    TelemetryLogger.v(TAG_DATA, "Temp Notification: $value")
                    _telemetryStream.emit(TelemetryData(temperature = value, humidity = lastHumidity))
                    lastTemperature = value
                } else if (characteristic.uuid == humCharUuid) {
                    TelemetryLogger.v(TAG_DATA, "Hum Notification: $value")
                    _telemetryStream.emit(TelemetryData(temperature = lastTemperature, humidity = value))
                    lastHumidity = value
                }
            }
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            TelemetryLogger.v(TAG_DATA, "onDescriptorWrite: ${descriptor.uuid}, status=$status")
            isCommandPending = false
            processNextCommand()
        }
    }

    private var lastTemperature = 0f
    private var lastHumidity = 0f

    private fun setupNotifications(gatt: BluetoothGatt) {
        TelemetryLogger.v(TAG_DATA, "Setting up notifications for Temp and Hum")
        
        val service = gatt.getService(serviceUuid) ?: return
        val tempChar = service.getCharacteristic(tempCharUuid)
        val humChar = service.getCharacteristic(humCharUuid)

        tempChar?.let { queueNotificationSetup(gatt, it) }
        humChar?.let { queueNotificationSetup(gatt, it) }
        
        processNextCommand()
    }

    private fun queueNotificationSetup(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
        commandQueue.add {
            TelemetryLogger.v(TAG_DATA, "Executing notification setup for ${characteristic.uuid}")
            gatt.setCharacteristicNotification(characteristic, true)
            val descriptor = characteristic.getDescriptor(descriptorUuid)
            if (descriptor != null) {
                @Suppress("DEPRECATION")
                descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                gatt.writeDescriptor(descriptor)
            }
        }
    }

    private fun processNextCommand() {
        if (isCommandPending || commandQueue.isEmpty()) return
        
        val command = commandQueue.poll()
        if (command != null) {
            isCommandPending = true
            command.run()
        }
    }

    private fun attemptReconnect() {
        if (!bluetoothStateObserver.isEnabled()) return
        
        TelemetryLogger.v(TAG_DATA, "Attempting reconnect in ${reconnectDelay/1000} seconds")
        scope.launch {
            delay(reconnectDelay)
            if (isAutoReconnectEnabled && bluetoothStateObserver.isEnabled()) {
                reconnectDelay = (reconnectDelay * 2).coerceAtMost(60000L)
                connect()
            }
        }
    }
}
