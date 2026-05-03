package tech.timoapp.blerealtimetelemetry.presentation.telemetry

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LabeledChart(
    points: List<Float>,
    timestamps: List<Long>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    unit: String = ""
) {
    val (minVal, max) = if (points.isNotEmpty()) {
        val maxPoint = points.maxOrNull() ?: 1f
        val minPoint = points.minOrNull() ?: 0f
        val range = (maxPoint - minPoint).coerceAtLeast(0.1f)
        minPoint - range * 0.1f to maxPoint + range * 0.1f
    } else 0f to 1f

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // Y-Axis Labels (Min/Max)
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "%.1f%s".format(max, unit),
                    fontSize = 10.sp,
                    color = Color.Gray
                )
                Text(
                    text = "%.1f%s".format(minVal, unit),
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }

            // The Chart
            RealTimeChart(
                points = points,
                modifier = Modifier.weight(1f),
                lineColor = lineColor
            )
        }

        // X-Axis Labels (Time)
        if (timestamps.size >= 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = ChartUtils.formatTimestamp(timestamps.first()),
                    fontSize = 10.sp,
                    color = Color.Gray
                )
                Text(
                    text = ChartUtils.formatTimestamp(timestamps.last()),
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
