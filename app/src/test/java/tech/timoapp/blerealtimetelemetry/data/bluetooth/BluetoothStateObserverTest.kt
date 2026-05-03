package tech.timoapp.blerealtimetelemetry.data.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import app.cash.turbine.test
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class BluetoothStateObserverTest {

    private val context = mockk<Context>(relaxed = true)
    private val bluetoothManager = mockk<BluetoothManager>()
    private val adapter = mockk<BluetoothAdapter>()

    @Test
    fun `should emit initial state and respond to broadcast`() = runTest {
        mockkStatic(Intent::class)
        every { context.getSystemService(Context.BLUETOOTH_SERVICE) } returns bluetoothManager
        every { bluetoothManager.adapter } returns adapter
        every { adapter.state } returns BluetoothAdapter.STATE_ON
        
        val observer = BluetoothStateObserver(context)
        val slot = slot<android.content.BroadcastReceiver>()
        every { context.registerReceiver(capture(slot), any()) } returns null
        
        observer.state.test {
            // Initial state
            assertEquals(BluetoothAdapter.STATE_ON, awaitItem())
            
            // Simulate Broadcast
            val intent = mockk<Intent>()
            every { intent.action } returns BluetoothAdapter.ACTION_STATE_CHANGED
            every { intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR) } returns BluetoothAdapter.STATE_OFF
            
            slot.captured.onReceive(context, intent)
            
            assertEquals(BluetoothAdapter.STATE_OFF, awaitItem())
            
            val intentOn = mockk<Intent>()
            every { intentOn.action } returns BluetoothAdapter.ACTION_STATE_CHANGED
            every { intentOn.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR) } returns BluetoothAdapter.STATE_ON
            
            slot.captured.onReceive(context, intentOn)
            assertEquals(BluetoothAdapter.STATE_ON, awaitItem())
        }
        unmockkStatic(Intent::class)
    }
}
