package tech.timoapp.blerealtimetelemetry.data.parser

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import tech.timoapp.blerealtimetelemetry.helpers.LogTestHelper

class BleDataParserTest {

    @Before
    fun setup() {
        LogTestHelper.setupTestLogger()
    }

    @Test
    fun `parseValue should handle positive value in Little-Endian`() {
        // Given: 25.50 -> 2550 -> 0x09F6 -> [F6, 09]
        val rawData = byteArrayOf(0xF6.toByte(), 0x09.toByte())
        
        // When
        val result = BleDataParser.parseValue(rawData)
        
        // Then
        assertEquals(25.50f, result, 0.001f)
    }

    @Test
    fun `parseValue should handle negative value in Little-Endian`() {
        // Given: -5.25 -> -525 -> 0xFDF3 -> [F3, FD]
        val rawData = byteArrayOf(0xF3.toByte(), 0xFD.toByte())
        
        // When
        val result = BleDataParser.parseValue(rawData)
        
        // Then
        assertEquals(-5.25f, result, 0.001f)
    }

    @Test
    fun `parseValue should return 0 for invalid data length`() {
        val result = BleDataParser.parseValue(byteArrayOf(0x01))
        assertEquals(0f, result, 0.001f)
    }

    @Test
    fun `parse should return combined telemetry data`() {
        val parser = BleDataParser()
        // Temp: 22.50 (2250 -> 0x08CA -> [CA, 08])
        val result = parser.parse(byteArrayOf(0xCA.toByte(), 0x08.toByte()))
        
        assertEquals(22.50f, result.temperature, 0.001f)
    }
}
