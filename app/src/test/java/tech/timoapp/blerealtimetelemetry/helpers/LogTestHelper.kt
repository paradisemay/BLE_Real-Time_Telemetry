package tech.timoapp.blerealtimetelemetry.helpers

import tech.timoapp.blerealtimetelemetry.util.ITelemetryLogger
import tech.timoapp.blerealtimetelemetry.util.TelemetryLogger

object LogTestHelper {
    fun setupTestLogger() {
        TelemetryLogger.logger = object : ITelemetryLogger {
            override fun v(tag: String, message: String) { println("V/$tag: $message") }
            override fun d(tag: String, message: String) { println("D/$tag: $message") }
            override fun i(tag: String, message: String) { println("I/$tag: $message") }
            override fun w(tag: String, message: String) { println("W/$tag: $message") }
            override fun e(tag: String, message: String, throwable: Throwable?) {
                println("E/$tag: $message")
                throwable?.printStackTrace()
            }
        }
    }
}
