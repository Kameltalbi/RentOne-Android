package com.rentone.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.rentone.app.domain.model.Payment
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.domain.model.Property
import com.rentone.app.domain.model.Tenant
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.Spacing
import kotlin.math.roundToInt

@Composable
fun SwipePaymentRow(
    payment: Payment,
    property: Property?,
    tenant: Tenant?,
    statusLabel: String,
    onMarkPaid: () -> Unit,
    modifier: Modifier = Modifier
) {
    var offsetX by remember(payment.id) { mutableFloatStateOf(0f) }
    val isPaid = payment.status == PaymentStatus.PAID
    val bg by animateColorAsState(
        if (isPaid) Accent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        label = "rowBg"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(bg)
    ) {
        if (!isPaid) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .padding(end = Spacing.lg),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Accent)
                Text("Payé", color = Accent, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                .pointerInput(payment.id, isPaid) {
                    if (!isPaid) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (offsetX > 120f) onMarkPaid()
                                offsetX = 0f
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                offsetX = (offsetX + dragAmount).coerceIn(0f, 200f)
                            }
                        )
                    }
                }
                .padding(Spacing.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val name = tenant?.let { "${it.firstName} ${it.lastName}" } ?: property?.name ?: "—"
                Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(property?.name ?: "", style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${payment.amount.toInt()} ${payment.currency}",
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(label = statusLabel, status = payment.status)
            }
        }
    }
}

@Composable
fun WhatsAppReceiptFab(
    visible: Boolean,
    label: String,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Accent)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
        Text(label, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.SemiBold)
    }
}
