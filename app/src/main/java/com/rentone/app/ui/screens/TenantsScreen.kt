package com.rentone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.domain.model.Tenant
import com.rentone.app.ui.components.EmptyStatePremium
import com.rentone.app.ui.components.PremiumCard
import com.rentone.app.ui.components.StatusBadge
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.Background
import com.rentone.app.ui.theme.ButtonShape
import com.rentone.app.ui.theme.Primary
import com.rentone.app.ui.theme.Spacing
import com.rentone.app.ui.theme.TextSecondary
import com.rentone.app.ui.viewmodel.AppUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onAddTenant: (String, String, String, String, String, Double) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    val filtered = state.tenants.filter {
        search.isBlank() ||
            "${it.firstName} ${it.lastName}".contains(search, ignoreCase = true) ||
            it.email.contains(search, ignoreCase = true)
    }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = { Text(state.strings.tenants, fontWeight = FontWeight.Bold) },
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
        },
        floatingActionButton = {
            if (state.properties.isNotEmpty()) {
                FloatingActionButton(onClick = { showDialog = true }, containerColor = Primary) {
                    Icon(Icons.Default.Add, contentDescription = state.strings.add, tint = Color.White)
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Rechercher un locataire…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.lg),
                shape = ButtonShape,
                singleLine = true
            )
            if (filtered.isEmpty()) {
                EmptyStatePremium(
                    title = state.strings.noTenants,
                    subtitle = "Ajoutez votre premier locataire pour suivre les loyers.",
                    buttonLabel = state.strings.add,
                    onAction = { showDialog = true },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    items(filtered, key = { it.id }) { tenant ->
                        TenantCard(tenant, state)
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddTenantDialog(
            state = state,
            onDismiss = { showDialog = false },
            onSave = { pid, f, l, e, p ->
                onAddTenant(pid, f, l, e, p, 0.0)
                showDialog = false
            }
        )
    }
}

@Composable
private fun TenantCard(tenant: Tenant, state: AppUiState) {
    val property = state.properties.find { it.id == tenant.propertyId }
    val latestPayment = state.payments
        .filter { it.propertyId == tenant.propertyId }
        .maxByOrNull { it.dueDate }
    val paymentStatus = latestPayment?.status ?: PaymentStatus.PENDING
    val statusLabel = when (paymentStatus) {
        PaymentStatus.PAID -> state.strings.paid
        PaymentStatus.PENDING -> state.strings.pending
        PaymentStatus.LATE -> state.strings.late
        PaymentStatus.PARTIAL -> state.strings.partial
    }

    PremiumCard {
        Row(
            Modifier.padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "${tenant.firstName.firstOrNull() ?: ""}${tenant.lastName.firstOrNull() ?: ""}".uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = Primary,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Column(Modifier.weight(1f)) {
                Text("${tenant.firstName} ${tenant.lastName}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(property?.name ?: "", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, null, Modifier.size(14.dp), tint = TextSecondary)
                    Text(" ${tenant.phone}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, null, Modifier.size(14.dp), tint = TextSecondary)
                    Text(" ${tenant.email}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                property?.monthlyRent?.let {
                    Text("${it.toInt()} ${property.currency}/mois", color = Accent, fontWeight = FontWeight.SemiBold)
                }
            }
            StatusBadge(statusLabel, paymentStatus)
        }
    }
}
