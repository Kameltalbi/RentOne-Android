package com.rentone.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.Secondary

@Composable
fun CashFlowDonut(
    collected: Double,
    pending: Double,
    currency: String,
    modifier: Modifier = Modifier
) {
    val total = (collected + pending).coerceAtLeast(1.0)
    val collectedSweep = (collected / total * 360f).toFloat()
    val pendingSweep = (pending / total * 360f).toFloat()

    Box(modifier = modifier.size(160.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(160.dp)) {
            val stroke = Stroke(width = 22f, cap = StrokeCap.Round)
            drawArc(
                color = Accent,
                startAngle = -90f,
                sweepAngle = collectedSweep,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = Secondary,
                startAngle = -90f + collectedSweep,
                sweepAngle = pendingSweep,
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${collected.toInt()}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(text = currency, style = MaterialTheme.typography.labelSmall)
        }
    }
}
