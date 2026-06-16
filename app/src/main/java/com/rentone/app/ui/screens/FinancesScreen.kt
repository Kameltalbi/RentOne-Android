package com.rentone.app.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.ui.components.EmptyStatePremium
import com.rentone.app.ui.components.KpiMiniCard
import com.rentone.app.ui.components.PremiumCard
import com.rentone.app.ui.components.StatusBadge
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.Background
import com.rentone.app.ui.theme.Primary
import com.rentone.app.ui.theme.Secondary
import com.rentone.app.ui.theme.Spacing
import com.rentone.app.ui.viewmodel.AppUiState
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancesScreen(
    state: AppUiState,
    onScanInvoice: (Uri) -> Unit,
    onExportFiscal: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var showScanSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    // GetContent ouvre un écran plein avec bouton Retour (fiable sur émulateur)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        showScanSheet = false
        uri?.let { onScanInvoice(it) }
    }

    BackHandler(showScanSheet) {
        scope.launch {
            sheetState.hide()
            showScanSheet = false
        }
    }

    if (showScanSheet) {
        ModalBottomSheet(
            onDismissRequest = { showScanSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg)
                    .padding(bottom = Spacing.xxl),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    state.strings.scanInvoice,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Sélectionnez une photo de facture depuis votre galerie.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Button(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Text("  Choisir une image")
                }
                TextButton(
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            showScanSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(state.strings.cancel)
                }
            }
        }
    }

    Scaffold(containerColor = Background) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Primary)
                    .padding(Spacing.lg)
            ) {
                Text(state.strings.financesTab, style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
            }
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                item {
                    KpiMiniCard(Icons.Default.TrendingUp, "${state.dashboard.monthlyRevenue.toInt()} ${state.currency}", "Revenus mois", Modifier.width(130.dp))
                }
                item {
                    val yearRev = state.payments.filter { Calendar.getInstance().get(Calendar.YEAR) == Calendar.getInstance().apply { timeInMillis = it.dueDate }.get(Calendar.YEAR) && it.status == PaymentStatus.PAID }.sumOf { it.amount }
                    KpiMiniCard(Icons.Default.TrendingUp, "${yearRev.toInt()} ${state.currency}", "Revenus année", Modifier.width(130.dp))
                }
                item {
                    KpiMiniCard(Icons.Default.TrendingDown, "${state.dashboard.monthlyExpenses.toInt()} ${state.currency}", "Dépenses", Modifier.width(130.dp))
                }
                item {
                    KpiMiniCard(Icons.Default.TrendingUp, "${state.dashboard.netIncome.toInt()} ${state.currency}", "Cash-flow", Modifier.width(130.dp))
                }
            }
            TabRow(selectedTabIndex = tab, containerColor = Background) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(state.strings.revenuesExpenses) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(state.strings.fiscalReport) })
            }
            when (tab) {
                0 -> TransactionsTab(
                    state = state,
                    onScan = { showScanSheet = true },
                    modifier = Modifier.weight(1f)
                )
                1 -> FiscalReportTab(state, onExportFiscal, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TransactionsTab(
    state: AppUiState,
    onScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transactions = buildList {
        state.payments.forEach { add(Triple(it.description ?: state.strings.payments, it.amount, it.status.name)) }
        state.expenses.forEach { add(Triple(it.description, -it.amount, "EXPENSE")) }
    }.sortedByDescending { kotlin.math.abs(it.second) }

    Column(modifier.padding(Spacing.lg)) {
        OutlinedButton(onClick = onScan, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Text("  ${state.strings.scanInvoice}", fontWeight = FontWeight.SemiBold)
        }
        if (transactions.isEmpty()) {
            EmptyStatePremium(
                title = "Aucune transaction",
                subtitle = "Scannez une facture ou enregistrez vos premiers mouvements.",
                buttonLabel = state.strings.scanInvoice,
                onAction = onScan,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                items(transactions) { (label, amount, status) ->
                    PremiumCard {
                        Row(
                            Modifier.padding(Spacing.lg).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(label, fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (amount >= 0) "+${amount.toInt()} ${state.currency}" else "${amount.toInt()} ${state.currency}",
                                    color = if (amount >= 0) Accent else MaterialTheme.colorScheme.error
                                )
                            }
                            if (status != "EXPENSE") {
                                runCatching { PaymentStatus.valueOf(status) }.getOrNull()?.let { ps ->
                                    StatusBadge(label = status, status = ps)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FiscalReportTab(
    state: AppUiState,
    onExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val revenue = state.dashboard.monthlyRevenue
    val expenses = state.dashboard.monthlyExpenses

    Column(
        modifier.padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        PremiumCard {
            Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Text(state.strings.fiscalReport, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FiscalBarChart(revenue, expenses)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Text("${state.strings.monthlyRevenue}: ${revenue.toInt()} ${state.currency}", color = Accent)
                    Text("${state.strings.expenses}: ${expenses.toInt()} ${state.currency}", color = Secondary)
                }
            }
        }
        Button(
            onClick = onExport,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) {
            Text(state.strings.exportFiscal)
        }
    }
}

@Composable
private fun FiscalBarChart(revenue: Double, expenses: Double) {
    val max = maxOf(revenue, expenses, 1.0).toFloat()
    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val barWidth = size.width / 4
        drawRoundRect(
            color = Accent,
            size = Size(barWidth, size.height * (revenue / max).toFloat()),
            topLeft = androidx.compose.ui.geometry.Offset(barWidth * 0.5f, size.height * (1 - revenue / max).toFloat()),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = Secondary,
            size = Size(barWidth, size.height * (expenses / max).toFloat()),
            topLeft = androidx.compose.ui.geometry.Offset(barWidth * 2.5f, size.height * (1 - expenses / max).toFloat()),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }
}
