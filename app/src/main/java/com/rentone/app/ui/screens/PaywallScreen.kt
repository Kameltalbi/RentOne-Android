package com.rentone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rentone.app.domain.model.SubscriptionPlan
import com.rentone.app.ui.components.PremiumBadge
import com.rentone.app.ui.components.PremiumCard
import com.rentone.app.ui.i18n.StringsProvider
import com.rentone.app.domain.model.AppLanguage
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.Background
import com.rentone.app.ui.theme.ButtonShape
import com.rentone.app.ui.theme.Primary
import com.rentone.app.ui.theme.Secondary
import com.rentone.app.ui.theme.Spacing

private data class PlanOffer(
    val plan: SubscriptionPlan?,
    val name: String,
    val price: String,
    val subtitle: String,
    val recommended: Boolean,
    val features: List<Boolean> // aligned with featureLabels
)

@Composable
fun PaywallScreen(
    currentPlan: SubscriptionPlan = SubscriptionPlan.FREE,
    onSelectPlan: (SubscriptionPlan) -> Unit,
    onDismiss: () -> Unit
) {
    val s = StringsProvider.get(AppLanguage.FR)
    val featureLabels = listOf(
        "Biens gérés",
        "Export PDF / fiscal",
        "Sauvegarde Cloud",
        "Scan OCR factures",
        "Support prioritaire"
    )
    val plans = listOf(
        PlanOffer(SubscriptionPlan.FREE, "Gratuit", "0 €", "2 biens max", false, listOf(true, false, false, false, false)),
        PlanOffer(SubscriptionPlan.INVESTOR, "Premium", "3,90 USD", "Jusqu'à 8 biens", false, listOf(true, true, true, false, false)),
        PlanOffer(SubscriptionPlan.PRO, "Agence", "6,90 USD", "Illimité", true, listOf(true, true, true, true, true))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Primary, Background)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            Spacer(Modifier.height(Spacing.xl))
            Text("OneRent", style = MaterialTheme.typography.labelLarge, color = Secondary, fontWeight = FontWeight.Bold)
            Text(
                s.paywallTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                "Choisissez le plan adapté à votre patrimoine",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            plans.forEach { offer ->
                val isCurrent = offer.plan == currentPlan
                val borderColor = when {
                    offer.recommended -> Secondary
                    isCurrent -> Accent
                    else -> Color.Transparent
                }
                PremiumCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (borderColor != Color.Transparent) Modifier.border(2.dp, borderColor, com.rentone.app.ui.theme.CardShape)
                            else Modifier
                        )
                ) {
                    Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(offer.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(offer.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            when {
                                offer.recommended -> PremiumBadge(s.recommended)
                                isCurrent -> PremiumBadge("ACTUEL")
                            }
                        }
                        Text(
                            "${offer.price}${if (offer.plan != SubscriptionPlan.FREE) " ${s.perMonth}" else ""}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Primary,
                            fontWeight = FontWeight.Bold
                        )
                        featureLabels.forEachIndexed { i, label ->
                            val included = offer.features.getOrElse(i) { false }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (included) Icons.Default.Check else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (included) Accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                    modifier = Modifier.padding(end = Spacing.sm)
                                )
                                Text(
                                    label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (included) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            }
                        }
                        if (offer.plan != null && offer.plan != SubscriptionPlan.FREE) {
                            Button(
                                onClick = { onSelectPlan(offer.plan) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = ButtonShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (offer.recommended) Secondary else Primary
                                ),
                                enabled = !isCurrent
                            ) {
                                Text(if (isCurrent) "Plan actuel" else s.startFreeTrial)
                            }
                        }
                    }
                }
            }

            TextButton(onClick = onDismiss) {
                Text("Continuer en gratuit", color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(Spacing.xxl))
        }
    }
}
