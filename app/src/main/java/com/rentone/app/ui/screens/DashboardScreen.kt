package com.rentone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddHome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.ui.components.CountBadge
import com.rentone.app.ui.components.KpiMiniCard
import com.rentone.app.ui.components.PremiumCard
import com.rentone.app.ui.components.QuickActionTile
import com.rentone.app.ui.components.RevenueLineChart
import com.rentone.app.ui.components.SectionHeader
import com.rentone.app.ui.components.SwipePaymentRow
import com.rentone.app.ui.components.WhatsAppReceiptFab
import androidx.compose.foundation.clickable
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.AlertOrangeBg
import com.rentone.app.ui.theme.AlertRedBg
import com.rentone.app.ui.theme.Background
import com.rentone.app.ui.theme.Error
import com.rentone.app.ui.theme.Primary
import com.rentone.app.ui.theme.Secondary
import com.rentone.app.ui.theme.Spacing
import com.rentone.app.ui.theme.Warning
import androidx.compose.foundation.layout.width
import com.rentone.app.ui.theme.TextSecondary
import com.rentone.app.ui.viewmodel.AppUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    state: AppUiState,
    onMarkPaid: (String) -> Unit,
    onShareWhatsApp: () -> Unit,
    onDismissReceipt: () -> Unit,
    onNavigateReminders: () -> Unit = {},
    onNavigateAssets: () -> Unit = {},
    onNavigateTenants: () -> Unit = {},
    onNavigateFinances: () -> Unit = {}
) {
    val s = state.strings
    val d = state.dashboard
    val today = SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH).format(Date())
    val greeting = if (state.userName.isNotBlank()) "${s.helloUser} ${state.userName} 👋" else "${s.helloUser} 👋"
    val occupancy = if (d.totalProperties > 0) (d.occupiedProperties * 100 / d.totalProperties) else 0

    val latePayments = state.payments.filter { it.status == PaymentStatus.LATE }
    val upcomingReminders = state.reminders.filter { !it.isCompleted }.take(3)

    val chartData = buildMonthlyRevenue(state)
    val chartLabels = chartData.second
    val chartValues = chartData.first

    Box(modifier = Modifier.fillMaxSize().background(Background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // ── En-tête vert ──
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Primary)
                        .padding(horizontal = Spacing.lg, vertical = Spacing.xl)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(Modifier.weight(1f))
                        Box {
                            IconButton(onClick = onNavigateReminders) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                            }
                            if (state.reminders.any { !it.isCompleted }) {
                                CountBadge(
                                    count = state.reminders.count { !it.isCompleted },
                                    color = Warning,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Secondary
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    state.userName.firstOrNull()?.uppercaseChar()?.toString() ?: "O",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(Spacing.md))
                    Text(greeting, style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text(today, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                }
            }

            // ── KPI 4 cartes ──
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    item {
                        KpiMiniCard(
                            Icons.Default.Home,
                            "${d.totalProperties}",
                            "Biens",
                            modifier = Modifier.width(100.dp)
                        )
                    }
                    item {
                        KpiMiniCard(
                            Icons.Default.People,
                            "${state.tenants.size}",
                            "Locataires",
                            modifier = Modifier.width(100.dp)
                        )
                    }
                    item {
                        KpiMiniCard(
                            Icons.Default.AccountBalanceWallet,
                            "${d.monthlyRevenue.toInt()} ${state.currency}",
                            "Revenus",
                            modifier = Modifier.width(120.dp)
                        )
                    }
                    item {
                        KpiMiniCard(
                            Icons.Default.PieChart,
                            "$occupancy%",
                            "Occupation",
                            modifier = Modifier.width(100.dp)
                        )
                    }
                }
            }

            // ── Cash flow chart ──
            item {
                PremiumCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                    Column(Modifier.padding(Spacing.lg)) {
                        SectionHeader("Revenus des 12 derniers mois")
                        Spacer(Modifier.height(Spacing.md))
                        RevenueLineChart(chartValues, chartLabels, state.currency)
                    }
                }
            }

            item { Spacer(Modifier.height(Spacing.md)) }

            // ── Alertes côte à côte ──
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    PremiumCard(
                        modifier = Modifier.weight(1f),
                        containerColor = AlertRedBg
                    ) {
                        Column(Modifier.padding(Spacing.md)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Loyers en retard", style = MaterialTheme.typography.labelLarge, color = Error, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(6.dp))
                                CountBadge(latePayments.size.coerceAtLeast(0), Error)
                            }
                            Spacer(Modifier.height(Spacing.sm))
                            latePayments.take(2).forEach { p ->
                                val prop = state.properties.find { it.id == p.propertyId }
                                Text(prop?.name ?: "—", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text("${p.amount.toInt()} ${p.currency}", style = MaterialTheme.typography.labelSmall, color = Error)
                            }
                            if (latePayments.isEmpty()) {
                                Text("Aucun retard", style = MaterialTheme.typography.bodySmall, color = Accent)
                            }
                        }
                    }
                    PremiumCard(
                        modifier = Modifier.weight(1f),
                        containerColor = AlertOrangeBg
                    ) {
                        Column(Modifier.padding(Spacing.md)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Échéances", style = MaterialTheme.typography.labelLarge, color = Warning, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(6.dp))
                                CountBadge(upcomingReminders.size, Warning)
                            }
                            Spacer(Modifier.height(Spacing.sm))
                            upcomingReminders.forEach { r ->
                                Text(r.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                            if (upcomingReminders.isEmpty()) {
                                Text("Rien à prévoir", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(Spacing.lg)) }

            // ── Actions rapides ──
            item {
                Column(Modifier.padding(horizontal = Spacing.lg)) {
                    SectionHeader(s.quickActions)
                    Spacer(Modifier.height(Spacing.sm))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        QuickActionTile(Icons.Default.AddHome, "Ajouter un bien", onNavigateAssets, Modifier.weight(1f))
                        QuickActionTile(Icons.Default.PersonAdd, "Ajouter locataire", onNavigateTenants, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(Spacing.sm))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        QuickActionTile(Icons.Default.Payments, "Enregistrer paiement", onNavigateFinances, Modifier.weight(1f))
                        QuickActionTile(Icons.Default.Description, "Créer quittance", onNavigateFinances, Modifier.weight(1f))
                    }
                }
            }

            // ── Paiements du mois (swipe) ──
            item {
                Spacer(Modifier.height(Spacing.lg))
                Column(
                    modifier = Modifier.padding(horizontal = Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    SectionHeader("Paiements du mois")
                    val monthly = state.payments.filter { isCurrentMonth(it.dueDate) }
                    if (monthly.isEmpty()) {
                        Text(s.noPayments, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    } else {
                        monthly.forEach { payment ->
                            val property = state.properties.find { it.id == payment.propertyId }
                            val tenant = state.tenants.find { it.propertyId == payment.propertyId }
                            val statusLabel = when (payment.status) {
                                PaymentStatus.PAID -> s.paid
                                PaymentStatus.PENDING -> s.pending
                                PaymentStatus.LATE -> s.late
                                PaymentStatus.PARTIAL -> s.partial
                            }
                            SwipePaymentRow(
                                payment = payment,
                                property = property,
                                tenant = tenant,
                                statusLabel = statusLabel,
                                onMarkPaid = { onMarkPaid(payment.id) }
                            )
                        }
                    }
                }
            }
        }

        if (state.lastReceiptFile != null) {
            WhatsAppReceiptFab(
                visible = true,
                label = s.sendReceiptWhatsApp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(Spacing.lg)
                    .fillMaxWidth()
                    .clickable {
                        onShareWhatsApp()
                        onDismissReceipt()
                    }
            )
        }
    }
}

private fun isCurrentMonth(dueDate: Long): Boolean {
    val now = Calendar.getInstance()
    val due = Calendar.getInstance().apply { timeInMillis = dueDate }
    return now.get(Calendar.MONTH) == due.get(Calendar.MONTH) &&
        now.get(Calendar.YEAR) == due.get(Calendar.YEAR)
}

private fun buildMonthlyRevenue(state: AppUiState): Pair<List<Double>, List<String>> {
    val cal = Calendar.getInstance()
    val values = mutableListOf<Double>()
    val labels = mutableListOf<String>()
    val monthFmt = SimpleDateFormat("MMM", Locale.FRENCH)
    for (i in 11 downTo 0) {
        val c = Calendar.getInstance().apply { add(Calendar.MONTH, -i) }
        val m = c.get(Calendar.MONTH)
        val y = c.get(Calendar.YEAR)
        val sum = state.payments.filter {
            val pc = Calendar.getInstance().apply { timeInMillis = it.dueDate }
            pc.get(Calendar.MONTH) == m && pc.get(Calendar.YEAR) == y && it.status == PaymentStatus.PAID
        }.sumOf { it.amount }
        values.add(sum)
        labels.add(monthFmt.format(c.time))
    }
    return values to labels
}
