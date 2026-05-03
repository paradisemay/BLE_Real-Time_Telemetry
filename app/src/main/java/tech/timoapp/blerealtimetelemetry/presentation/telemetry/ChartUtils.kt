package tech.timoapp.blerealtimetelemetry.presentation.telemetry

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ChartUtils {
    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun formatTimestamp(timestamp: Long): String {
        return timeFormatter.format(Date(timestamp))
    }

    fun getBounds(points: List<Float>): Pair<Float, Float> {
        if (points.isEmpty()) return 0f to 1f
        
        val maxPoint = points.maxOrNull() ?: 1f
        val minPoint = points.minOrNull() ?: 0f
        val range = (maxPoint - minPoint).coerceAtLeast(0.1f)
        
        val paddedMax = maxPoint + range * 0.1f
        val paddedMin = minPoint - range * 0.1f
        
        return paddedMin to paddedMax
    }
}
