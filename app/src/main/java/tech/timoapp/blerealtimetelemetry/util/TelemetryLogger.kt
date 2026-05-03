package tech.timoapp.blerealtimetelemetry.util

import android.util.Log

interface ITelemetryLogger {
    fun v(tag: String, message: String)
    fun d(tag: String, message: String)
    fun i(tag: String, message: String)
    fun w(tag: String, message: String)
    fun e(tag: String, message: String, throwable: Throwable? = null)
}

object TelemetryLogger : ITelemetryLogger {
    private const val TAG_PREFIX = "TELEMETRY_"
    
    const val TAG_DATA = "${TAG_PREFIX}DATA"
    const val TAG_DOMAIN = "${TAG_PREFIX}DOMAIN"
    const val TAG_UI = "${TAG_PREFIX}UI"

    var logger: ITelemetryLogger = object : ITelemetryLogger {
        override fun v(tag: String, message: String) { Log.v(tag, message) }
        override fun d(tag: String, message: String) { Log.d(tag, message) }
        override fun i(tag: String, message: String) { Log.i(tag, message) }
        override fun w(tag: String, message: String) { Log.w(tag, message) }
        override fun e(tag: String, message: String, throwable: Throwable?) { Log.e(tag, message, throwable) }
    }

    override fun v(tag: String, message: String) = logger.v(tag, message)
    override fun d(tag: String, message: String) = logger.d(tag, message)
    override fun i(tag: String, message: String) = logger.i(tag, message)
    override fun w(tag: String, message: String) = logger.w(tag, message)
    override fun e(tag: String, message: String, throwable: Throwable?) = logger.e(tag, message, throwable)
}
