package com.rentone.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.Primary
import com.rentone.app.ui.theme.TextSecondary
import kotlin.math.max

@Composable
fun RevenueLineChart(
    monthlyValues: List<Double>,
    labels: List<String>,
    currency: String,
    modifier: Modifier = Modifier
) {
    val data = monthlyValues.ifEmpty { List(12) { 0.0 } }
    val maxVal = max(data.maxOrNull() ?: 1.0, 1.0).toFloat()

    Canvas(modifier = modifier.fillMaxWidth().height(160.dp)) {
        val w = size.width
        val h = size.height - 24f
        val step = w / (data.size - 1).coerceAtLeast(1)

        val points = data.mapIndexed { i, v ->
            Offset(i * step, h - (v / maxVal * h).toFloat())
        }

        if (points.size >= 2) {
            val fillPath = Path().apply {
                moveTo(points.first().x, h)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, h)
                close()
            }
            drawPath(
                fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Accent.copy(alpha = 0.25f), Accent.copy(alpha = 0.02f))
                )
            )
            for (i in 0 until points.size - 1) {
                drawLine(
                    color = Primary,
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
            points.forEach { pt ->
                drawCircle(color = Accent, radius = 5f, center = pt)
                drawCircle(color = Primary, radius = 3f, center = pt)
            }
        }
    }
    if (labels.isNotEmpty()) {
        Text(
            labels.last(),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
