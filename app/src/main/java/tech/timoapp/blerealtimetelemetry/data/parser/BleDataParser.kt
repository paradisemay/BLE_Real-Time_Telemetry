package tech.timoapp.blerealtimetelemetry.data.parser

import tech.timoapp.blerealtimetelemetry.domain.model.TelemetryData
import tech.timoapp.blerealtimetelemetry.util.TelemetryLogger
import tech.timoapp.blerealtimetelemetry.util.TelemetryLogger.TAG_DATA

class BleDataParser {

    /**
     * Parses the full advertisement packet if needed.
     */
    fun parse(data: ByteArray): TelemetryData {
        if (data.size < 2) {
            TelemetryLogger.w(TAG_DATA, "Received data too short: ${data.size} bytes")
            return TelemetryData(0f, 0f)
        }

        val temperature = parseValue(data)

        val telemetry = TelemetryData(
            temperature = temperature,
            humidity = 0f
        )
        
        TelemetryLogger.v(TAG_DATA, "Parsed telemetry: $telemetry")
        return telemetry
    }

    companion object {
        /**
         * Pure function to parse value from raw bytes (Little-Endian Int16).
         * ATC Standard scaling: divide by 100.0f.
         */
        fun parseValue(data: ByteArray): Float {
            if (data.size < 2) return 0f
            
            // Little-Endian: data[0] is LSB, data[1] is MSB
            val raw = ((data[1].toInt() shl 8) or (data[0].toInt() and 0xFF)).toShort()
            return raw.toFloat() / 100.0f
        }
    }
}
