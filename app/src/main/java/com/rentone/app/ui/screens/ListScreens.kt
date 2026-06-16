package com.rentone.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.domain.model.PropertyType
import com.rentone.app.ui.components.EmptyState
import com.rentone.app.ui.components.PremiumCard
import com.rentone.app.ui.components.StatusBadge
import com.rentone.app.ui.theme.Spacing
import com.rentone.app.ui.viewmodel.AppUiState
import com.rentone.app.util.formatDate

@Composable
fun PropertiesScreen(
    state: AppUiState,
    onAdd: (String, String, Double, PropertyType, Double?) -> Unit,
    onDelete: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var surface by remember { mutableStateOf("") }
    var rent by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = state.strings.add)
            }
        }
    ) { padding ->
        if (state.properties.isEmpty()) {
            EmptyState(state.strings.noProperties, Modifier.fillMaxSize().padding(padding))
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(Spacing.lg)) {
                items(state.properties) { property ->
                    PremiumCard(Modifier.padding(vertical = Spacing.xs)) {
                        Row(
                            Modifier.padding(Spacing.lg).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(property.name, fontWeight = FontWeight.Bold)
                                Text(property.address, style = MaterialTheme.typography.bodySmall)
                                Text("${property.surface} m² • ${property.type.name}")
                                property.monthlyRent?.let {
                                    Text("$it ${property.currency}/mois", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            IconButton(onClick = { onDelete(property.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = state.strings.delete)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(state.strings.add) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!state.canAddProperty) Text(state.strings.freeLimit, color = MaterialTheme.colorScheme.error)
                    OutlinedTextField(name, { name = it }, label = { Text(state.strings.propertyName) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(address, { address = it }, label = { Text(state.strings.address) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(surface, { surface = it }, label = { Text(state.strings.surface) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(rent, { rent = it }, label = { Text(state.strings.monthlyRent) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank() && state.canAddProperty) {
                        onAdd(name, address, surface.toDoubleOrNull() ?: 0.0, PropertyType.APARTMENT, rent.toDoubleOrNull())
                        showDialog = false
                        name = ""; address = ""; surface = ""; rent = ""
                    }
                }) { Text(state.strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text(state.strings.cancel) }
            }
        )
    }
}

@Composable
fun TenantsScreen(
    state: AppUiState,
    onAdd: (String, String, String, String, String, Double) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var propertyId by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (state.properties.isNotEmpty()) showDialog = true },
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = state.strings.add)
            }
        }
    ) { padding ->
        if (state.tenants.isEmpty()) {
            EmptyState(state.strings.noTenants, Modifier.fillMaxSize().padding(padding))
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(Spacing.lg)) {
                items(state.tenants) { tenant ->
                    val property = state.properties.find { it.id == tenant.propertyId }
                    PremiumCard(Modifier.padding(vertical = Spacing.xs)) {
                        Column(Modifier.padding(Spacing.lg)) {
                            Text("${tenant.firstName} ${tenant.lastName}", fontWeight = FontWeight.Bold)
                            Text(property?.name ?: "", style = MaterialTheme.typography.bodySmall)
                            Text("${tenant.email} • ${tenant.phone}")
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(state.strings.add) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.properties.forEach { p ->
                        Button(
                            onClick = { propertyId = p.id },
                            enabled = propertyId != p.id,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) { Text(if (propertyId == p.id) "✓ ${p.name}" else p.name) }
                    }
                    OutlinedTextField(firstName, { firstName = it }, label = { Text(state.strings.firstName) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(lastName, { lastName = it }, label = { Text(state.strings.lastName) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(email, { email = it }, label = { Text(state.strings.email) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(phone, { phone = it }, label = { Text(state.strings.phone) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (propertyId.isNotBlank() && firstName.isNotBlank()) {
                        onAdd(propertyId, firstName, lastName, email, phone, 0.0)
                        showDialog = false
                    }
                }) { Text(state.strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text(state.strings.cancel) }
            }
        )
    }
}

@Composable
fun PaymentsScreen(
    state: AppUiState,
    onAdd: (String, Double, Long, PaymentStatus) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var propertyId by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (state.properties.isNotEmpty()) showDialog = true },
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = state.strings.add)
            }
        }
    ) { padding ->
        if (state.payments.isEmpty()) {
            EmptyState(state.strings.noPayments, Modifier.fillMaxSize().padding(padding))
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(Spacing.lg)) {
                items(state.payments) { payment ->
                    val property = state.properties.find { it.id == payment.propertyId }
                    PremiumCard(Modifier.padding(vertical = Spacing.xs)) {
                        Row(
                            Modifier.padding(Spacing.lg).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "${payment.amount} ${payment.currency}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(property?.name ?: "")
                                Text(formatDate(payment.dueDate), style = MaterialTheme.typography.bodySmall)
                            }
                            StatusBadge(
                                label = payment.status.name,
                                status = payment.status
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(state.strings.add) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.properties.forEach { p ->
                        Button(
                            onClick = { propertyId = p.id },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(if (propertyId == p.id) "✓ ${p.name}" else p.name)
                        }
                    }
                    OutlinedTextField(amount, { amount = it }, label = { Text(state.strings.amount) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (propertyId.isNotBlank() && amount.isNotBlank()) {
                        onAdd(propertyId, amount.toDoubleOrNull() ?: 0.0, System.currentTimeMillis(), PaymentStatus.PENDING)
                        showDialog = false
                    }
                }) { Text(state.strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text(state.strings.cancel) }
            }
        )
    }
}

@Composable
fun ExpensesScreen(
    state: AppUiState,
    onAdd: (String, String, Double, Boolean) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var propertyId by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (state.properties.isNotEmpty()) showDialog = true },
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = state.strings.add)
            }
        }
    ) { padding ->
        if (state.expenses.isEmpty()) {
            EmptyState(state.strings.noExpenses, Modifier.fillMaxSize().padding(padding))
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(Spacing.lg)) {
                items(state.expenses) { expense ->
                    val property = state.properties.find { it.id == expense.propertyId }
                    PremiumCard(Modifier.padding(vertical = Spacing.xs)) {
                        Column(Modifier.padding(Spacing.lg)) {
                            Text(expense.description, fontWeight = FontWeight.Bold)
                            Text("${expense.amount} ${expense.currency}")
                            Text(property?.name ?: "", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(state.strings.add) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.properties.forEach { p ->
                        Button(
                            onClick = { propertyId = p.id },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(if (propertyId == p.id) "✓ ${p.name}" else p.name)
                        }
                    }
                    OutlinedTextField(description, { description = it }, label = { Text(state.strings.description) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(amount, { amount = it }, label = { Text(state.strings.amount) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (propertyId.isNotBlank() && description.isNotBlank()) {
                        onAdd(propertyId, description, amount.toDoubleOrNull() ?: 0.0, false)
                        showDialog = false
                    }
                }) { Text(state.strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text(state.strings.cancel) }
            }
        )
    }
}
