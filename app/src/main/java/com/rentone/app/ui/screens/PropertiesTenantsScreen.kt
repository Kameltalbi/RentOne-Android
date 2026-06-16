package com.rentone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.domain.model.Property
import com.rentone.app.domain.model.PropertyType
import com.rentone.app.ui.components.EmptyStatePremium
import com.rentone.app.ui.components.PremiumCard
import com.rentone.app.ui.components.PropertyStatusPill
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.AlertGreenBg
import com.rentone.app.ui.theme.Background
import com.rentone.app.ui.theme.ButtonShape
import com.rentone.app.ui.theme.Error
import com.rentone.app.ui.theme.Primary
import com.rentone.app.ui.theme.Spacing
import com.rentone.app.ui.theme.Success
import com.rentone.app.ui.theme.TextSecondary
import com.rentone.app.ui.theme.Warning
import com.rentone.app.ui.viewmodel.AppUiState

private enum class PropertyFilter { ALL, OCCUPIED, VACANT, LATE }

private enum class PropertyUiStatus(val label: String, val bg: Color, val fg: Color) {
    OCCUPIED("Occupé", AlertGreenBg, Success),
    VACANT("Vacant", Color(0xFFFEE2E2), Error),
    LATE("En retard", Color(0xFFFEF3C7), Warning)
}

@Composable
fun PropertiesTenantsScreen(
    state: AppUiState,
    onAddProperty: (String, String, Double, PropertyType, Double?) -> Unit,
    onDeleteProperty: (String) -> Unit,
    onAddTenant: (String, String, String, String, String, Double) -> Unit,
    onRequestAddProperty: () -> Boolean,
    onPropertyClick: (String) -> Unit,
    onNavigateTenants: () -> Unit
) {
    var filter by remember { mutableStateOf(PropertyFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showPropertyDialog by remember { mutableStateOf(false) }
    var showTenantDialog by remember { mutableStateOf(false) }

    val filtered = state.properties.filter { property ->
        val matchesSearch = searchQuery.isBlank() ||
            property.name.contains(searchQuery, ignoreCase = true) ||
            property.address.contains(searchQuery, ignoreCase = true)
        val status = resolveStatus(property, state)
        val matchesFilter = when (filter) {
            PropertyFilter.ALL -> true
            PropertyFilter.OCCUPIED -> status == PropertyUiStatus.OCCUPIED
            PropertyFilter.VACANT -> status == PropertyUiStatus.VACANT
            PropertyFilter.LATE -> status == PropertyUiStatus.LATE
        }
        matchesSearch && matchesFilter
    }

    Scaffold(
        containerColor = Background,
        floatingActionButton = {
            androidx.compose.material3.FloatingActionButton(
                onClick = { if (onRequestAddProperty()) showPropertyDialog = true },
                containerColor = Primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = state.strings.add)
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Header vert
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Primary)
                    .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mes biens", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Row {
                        IconButton(onClick = onNavigateTenants) {
                            Icon(Icons.Default.People, contentDescription = state.strings.tenants, tint = Color.White)
                        }
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                        }
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.FilterList, contentDescription = null, tint = Color.White)
                        }
                        IconButton(onClick = { if (onRequestAddProperty()) showPropertyDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(Spacing.sm))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Rechercher un bien…", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = ButtonShape,
                    singleLine = true
                )
                Spacer(Modifier.height(Spacing.sm))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    listOf(
                        PropertyFilter.ALL to "Tous",
                        PropertyFilter.OCCUPIED to "Occupés",
                        PropertyFilter.VACANT to "Vacants",
                        PropertyFilter.LATE to "En retard"
                    ).forEach { (f, label) ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { filter = f },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color.White,
                                selectedLabelColor = Primary,
                                containerColor = Primary.copy(alpha = 0.3f),
                                labelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                if (state.properties.isEmpty()) {
                    EmptyStatePremium(
                        title = "Aucun bien enregistré",
                        subtitle = "Commencez par ajouter votre premier logement pour suivre vos loyers.",
                        buttonLabel = "Ajouter mon premier bien",
                        onAction = { if (onRequestAddProperty()) showPropertyDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text("Aucun résultat", color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    items(filtered, key = { it.id }) { property ->
                        PropertyModernCard(
                            property = property,
                            state = state,
                            onClick = { onPropertyClick(property.id) },
                            onDelete = { onDeleteProperty(property.id) }
                        )
                    }
                    item {
                        PremiumCard(containerColor = AlertGreenBg) {
                            Row(
                                Modifier.padding(Spacing.lg),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                            ) {
                                Icon(Icons.Default.Home, contentDescription = null, tint = Primary)
                                Column(Modifier.weight(1f)) {
                                    Text("Besoin d'ajouter un bien ?", fontWeight = FontWeight.SemiBold)
                                    Text("Gérez tout votre patrimoine locatif", style = MaterialTheme.typography.bodySmall)
                                }
                                androidx.compose.material3.Button(
                                    onClick = { if (onRequestAddProperty()) showPropertyDialog = true },
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Primary),
                                    shape = ButtonShape
                                ) {
                                    Text("Ajouter")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPropertyDialog) {
        PropertyDialog(state, { showPropertyDialog = false }) { n, a, s, r ->
            onAddProperty(n, a, s, PropertyType.APARTMENT, r)
            showPropertyDialog = false
        }
    }
    if (showTenantDialog) {
        AddTenantDialog(state, { showTenantDialog = false }) { pid, f, l, e, p ->
            onAddTenant(pid, f, l, e, p, 0.0)
            showTenantDialog = false
        }
    }
}

@Composable
private fun PropertyModernCard(
    property: Property,
    state: AppUiState,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val status = resolveStatus(property, state)
    val tenant = state.tenants.find { it.propertyId == property.id }

    PremiumCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(Primary.copy(0.7f), Primary))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(property.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    PropertyStatusPill(status.label, status.bg, status.fg)
                }
                Text(property.address, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                property.monthlyRent?.let {
                    Text(
                        "${it.toInt()} ${property.currency}/mois",
                        style = MaterialTheme.typography.titleSmall,
                        color = Accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                tenant?.let {
                    Text("${it.firstName} ${it.lastName}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bed, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextSecondary)
                        Text(" 2", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bathtub, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextSecondary)
                        Text(" 1", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SquareFoot, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextSecondary)
                        Text(" ${property.surface.toInt()} m²", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.MoreVert, contentDescription = state.strings.delete)
            }
        }
    }
}

private fun resolveStatus(property: Property, state: AppUiState): PropertyUiStatus {
    val hasLate = state.payments.any {
        it.propertyId == property.id && it.status == PaymentStatus.LATE
    }
    if (hasLate) return PropertyUiStatus.LATE
    val hasTenant = state.tenants.any { it.propertyId == property.id }
    return if (hasTenant) PropertyUiStatus.OCCUPIED else PropertyUiStatus.VACANT
}

@Composable
private fun PropertyDialog(
    state: AppUiState,
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var surface by remember { mutableStateOf("") }
    var rent by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(state.strings.add) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedTextField(name, { name = it }, label = { Text(state.strings.propertyName) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(address, { address = it }, label = { Text(state.strings.address) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(surface, { surface = it }, label = { Text(state.strings.surface) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(rent, { rent = it }, label = { Text(state.strings.monthlyRent) }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) onSave(name, address, surface.toDoubleOrNull() ?: 0.0, rent.toDoubleOrNull())
            }) { Text(state.strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(state.strings.cancel) } }
    )
}

@Composable
fun AddTenantDialog(
    state: AppUiState,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var propertyId by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(state.strings.add) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                state.properties.forEach { p ->
                    TextButton(onClick = { propertyId = p.id }) {
                        Text(if (propertyId == p.id) "✓ ${p.name}" else p.name)
                    }
                }
                OutlinedTextField(firstName, { firstName = it }, label = { Text(state.strings.firstName) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(lastName, { lastName = it }, label = { Text(state.strings.lastName) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(email, { email = it }, label = { Text(state.strings.email) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text(state.strings.phone) }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (propertyId.isNotBlank() && firstName.isNotBlank()) onSave(propertyId, firstName, lastName, email, phone)
            }) { Text(state.strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(state.strings.cancel) } }
    )
}
