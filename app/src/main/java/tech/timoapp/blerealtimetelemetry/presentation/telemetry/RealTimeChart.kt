package tech.timoapp.blerealtimetelemetry.presentation.telemetry

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun RealTimeChart(
    points: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    lineWidth: Float = 3f,
    gridColor: Color = Color.Gray.copy(alpha = 0.3f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        if (points.size < 2) return@Canvas

        val (paddedMin, paddedMax) = ChartUtils.getBounds(points)
        val paddedRange = paddedMax - paddedMin

        val width = size.width
        val height = size.height

        val xStep = width / (points.size - 1)
        
        // Draw Grid Lines
        // Horizontal min/max lines
        drawLine(
            color = gridColor,
            start = Offset(0f, 0f),
            end = Offset(width, 0f),
            strokeWidth = 1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
        )
        drawLine(
            color = gridColor,
            start = Offset(0f, height),
            end = Offset(width, height),
            strokeWidth = 1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
        )

        // Vertical time lines
        if (points.size > 1) {
            for (i in 0..4) {
                val x = (width / 4) * i
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
            }
        }

        // Draw Data Path
        val path = Path().apply {
            val startY = height - ((points[0] - paddedMin) / paddedRange) * height
            moveTo(0f, startY)
            
            for (i in 1 until points.size) {
                val x = i * xStep
                val y = height - ((points[i] - paddedMin) / paddedRange) * height
                lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = lineWidth)
        )
    }
}
