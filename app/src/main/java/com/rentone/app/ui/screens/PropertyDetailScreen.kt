package com.rentone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.domain.model.Property
import com.rentone.app.ui.components.PremiumCard
import com.rentone.app.ui.components.PropertyStatusPill
import com.rentone.app.ui.components.SectionHeader
import com.rentone.app.ui.components.StatusBadge
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.Background
import com.rentone.app.ui.theme.Primary
import com.rentone.app.ui.theme.ButtonShape
import com.rentone.app.ui.theme.Error
import com.rentone.app.ui.theme.Spacing
import com.rentone.app.ui.theme.TextSecondary
import com.rentone.app.ui.viewmodel.AppUiState
import com.rentone.app.util.formatDate
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailScreen(
    propertyId: String,
    state: AppUiState,
    onBack: () -> Unit,
    onRenewLease: (String) -> Unit = {},
    onTerminateLease: (String) -> Unit = {}
) {
    var showRenewDialog by remember { mutableStateOf(false) }
    var showTerminateDialog by remember { mutableStateOf(false) }
    val property = state.properties.find { it.id == propertyId } ?: run {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Bien introuvable")
        }
        return
    }
    val tenant = state.tenants.find { it.propertyId == propertyId }
    val payments = state.payments.filter { it.propertyId == propertyId }
    val expenses = state.expenses.filter { it.propertyId == propertyId }
    val status = when {
        payments.any { it.status == PaymentStatus.LATE } -> Triple("En retard", Color(0xFFFEF3C7), com.rentone.app.ui.theme.Warning)
        tenant != null -> Triple("Occupé", com.rentone.app.ui.theme.AlertGreenBg, Accent)
        else -> Triple("Vacant", Color(0xFFFEE2E2), com.rentone.app.ui.theme.Error)
    }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = { Text(property.name, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(Spacing.lg)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Primary, Primary.copy(alpha = 0.6f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(property.address, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        property.monthlyRent?.let {
                            Text(
                                "${it.toInt()} ${property.currency}/mois",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    PropertyStatusPill(status.first, status.second, status.third)
                }
            }

            item {
                PremiumCard {
                    Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        SectionHeader("Informations")
                        InfoRow("Surface", "${property.surface.toInt()} m²")
                        InfoRow("Type", property.type.name)
                        InfoRow("Charges", "—")
                        val gross = property.monthlyRent ?: 0.0
                        val netExpenses = expenses.sumOf { it.amount }
                        InfoRow("Rentabilité brute", "${gross.toInt()} ${property.currency}")
                        InfoRow("Rentabilité nette", "${(gross - netExpenses).toInt()} ${property.currency}")
                    }
                }
            }

            item {
                PremiumCard {
                    Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        SectionHeader("Locataire actuel")
                        if (tenant != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Primary.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${tenant.firstName.firstOrNull() ?: ""}${tenant.lastName.firstOrNull() ?: ""}".uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = Primary
                                    )
                                }
                                Column {
                                    Text("${tenant.firstName} ${tenant.lastName}", fontWeight = FontWeight.Bold)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Phone, null, Modifier.size(14.dp), tint = TextSecondary)
                                        Text("  ${tenant.phone}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Email, null, Modifier.size(14.dp), tint = TextSecondary)
                                        Text("  ${tenant.email}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            Spacer(Modifier.height(Spacing.sm))
                            InfoRow("Début contrat", formatDate(tenant.moveInDate))
                            tenant.moveOutDate?.let { InfoRow("Fin contrat", formatDate(it)) }
                            if (tenant.moveOutDate == null || tenant.moveOutDate > System.currentTimeMillis()) {
                                Spacer(Modifier.height(Spacing.sm))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    Button(
                                        onClick = { showRenewDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = ButtonShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                                    ) {
                                        Text("Renouveler")
                                    }
                                    OutlinedButton(
                                        onClick = { showTerminateDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = ButtonShape
                                    ) {
                                        Text("Résilier", color = Error)
                                    }
                                }
                            }
                        } else {
                            Text("Aucun locataire", color = TextSecondary)
                        }
                    }
                }
            }

            item {
                SectionHeader("Historique paiements")
            }
            if (payments.isEmpty()) {
                item { Text("Aucun paiement", color = TextSecondary, modifier = Modifier.padding(horizontal = Spacing.sm)) }
            } else {
                items(payments) { payment ->
                    PremiumCard {
                        Row(
                            Modifier.padding(Spacing.lg).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${payment.amount.toInt()} ${payment.currency}", fontWeight = FontWeight.Bold)
                                Text(formatDate(payment.dueDate), style = MaterialTheme.typography.bodySmall)
                            }
                            StatusBadge(payment.status.name, payment.status)
                        }
                    }
                }
            }

            item {
                PremiumCard {
                    Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        SectionHeader("Documents")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Description, null, tint = Primary)
                            Text("  Bail, état des lieux, quittances", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = Spacing.sm))
                        }
                        Text("Import PDF à venir", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }

    if (showRenewDialog && tenant != null) {
        AlertDialog(
            onDismissRequest = { showRenewDialog = false },
            title = { Text("Renouveler le contrat") },
            text = { Text("Prolonger le bail de ${tenant.firstName} ${tenant.lastName} d'un an ?") },
            confirmButton = {
                Button(onClick = {
                    onRenewLease(tenant.id)
                    showRenewDialog = false
                }) { Text("Confirmer") }
            },
            dismissButton = {
                TextButton(onClick = { showRenewDialog = false }) { Text("Annuler") }
            }
        )
    }

    if (showTerminateDialog && tenant != null) {
        AlertDialog(
            onDismissRequest = { showTerminateDialog = false },
            title = { Text("Résilier le contrat") },
            text = { Text("Enregistrer la fin de bail pour ${tenant.firstName} ${tenant.lastName} ?") },
            confirmButton = {
                Button(
                    onClick = {
                        onTerminateLease(tenant.id)
                        showTerminateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Error)
                ) { Text("Résilier") }
            },
            dismissButton = {
                TextButton(onClick = { showTerminateDialog = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
