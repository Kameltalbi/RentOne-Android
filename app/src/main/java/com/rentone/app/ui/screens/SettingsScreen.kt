package com.rentone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import com.rentone.app.R
import com.rentone.app.domain.model.AppLanguage
import com.rentone.app.domain.model.SubscriptionPlan
import com.rentone.app.ui.components.CountBadge
import com.rentone.app.ui.components.PremiumCard
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.AlertGreenBg
import com.rentone.app.ui.theme.Background
import com.rentone.app.ui.theme.Border
import com.rentone.app.ui.theme.ButtonShape
import com.rentone.app.ui.theme.CardShape
import com.rentone.app.ui.theme.Error
import com.rentone.app.ui.theme.Primary
import com.rentone.app.ui.theme.Secondary
import com.rentone.app.ui.theme.Spacing
import com.rentone.app.ui.theme.TextSecondary
import com.rentone.app.ui.viewmodel.AppUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class SettingsDialog {
    NONE, ACCOUNT, SIGNATURE, BANK, LANGUAGE, CURRENCY, LOGOUT
}

@Composable
fun SettingsScreen(
    state: AppUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onBankDetailsChange: (String) -> Unit,
    onSignatureChange: (String) -> Unit,
    onUserNameChange: (String) -> Unit,
    onUserEmailChange: (String) -> Unit,
    onUpgrade: () -> Unit,
    onNavigateReminders: () -> Unit = {},
    onLogout: () -> Unit = {},
    onShowInfo: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val openUrl: (String) -> Unit = { url ->
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
    var dialog by remember { mutableStateOf(SettingsDialog.NONE) }
    var signature by remember { mutableStateOf(state.receiptSignature) }
    var bankDetails by remember { mutableStateOf(state.bankDetails) }
    var userName by remember { mutableStateOf(state.userName) }
    var userEmail by remember { mutableStateOf(state.userEmail) }

    LaunchedEffect(state.receiptSignature) { signature = state.receiptSignature }
    LaunchedEffect(state.bankDetails) { bankDetails = state.bankDetails }
    LaunchedEffect(state.userName) { userName = state.userName }
    LaunchedEffect(state.userEmail) { userEmail = state.userEmail }

    val planLabel = state.subscriptionPlan.displayLabel()
    val renewalDate = remember(state.subscriptionPlan) {
        Calendar.getInstance().apply { add(Calendar.MONTH, 1) }
    }
    val renewalText = SimpleDateFormat("d MMMM yyyy", Locale.FRENCH).format(renewalDate.time)
    val pendingReminders = state.reminders.count { !it.isCompleted }
    val initials = buildString {
        state.userName.firstOrNull()?.let { append(it.uppercaseChar()) }
        if (isEmpty()) append("O")
    }

    Box(Modifier.fillMaxSize().background(Background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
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
                        Text(
                            state.strings.settings,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                androidx.compose.material3.IconButton(onClick = onNavigateReminders) {
                                    Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                                }
                                if (pendingReminders > 0) {
                                    CountBadge(
                                        count = pendingReminders,
                                        color = Secondary,
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    )
                                }
                            }
                            Spacer(Modifier.width(Spacing.sm))
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = Secondary
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(initials, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(40.dp))
                }
            }

            item {
                SubscriptionHeroCard(
                    planLabel = planLabel,
                    isPremium = state.isPremium,
                    renewalText = renewalText,
                    onManage = onUpgrade,
                    modifier = Modifier
                        .padding(horizontal = Spacing.lg)
                        .offset(y = (-36).dp)
                )
            }

            item { Spacer(Modifier.height(Spacing.xs)) }

            item {
                SettingsSection(title = "COMPTE & FACTURATION") {
                    SettingsRow(
                        icon = Icons.Default.Person,
                        iconBg = AlertGreenBg,
                        iconTint = Primary,
                        title = "Informations du compte",
                        subtitle = "Gérez vos informations personnelles",
                        onClick = { dialog = SettingsDialog.ACCOUNT }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.CreditCard,
                        iconBg = Color(0xFFECFDF5),
                        iconTint = Accent,
                        title = "Abonnement",
                        subtitle = "Gérez votre offre et facturation",
                        onClick = onUpgrade
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.Edit,
                        iconBg = Color(0xFFF3E8FF),
                        iconTint = Color(0xFF9333EA),
                        title = "Signature numérique",
                        subtitle = "Configurez votre signature pour les quittances",
                        onClick = { dialog = SettingsDialog.SIGNATURE }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.AccountBalance,
                        iconBg = Color(0xFFFFFBEB),
                        iconTint = Secondary,
                        title = "Coordonnées bancaires",
                        subtitle = "RIB / IBAN pour vos paiements",
                        onClick = { dialog = SettingsDialog.BANK }
                    )
                }
            }

            item {
                SettingsSection(title = "PRÉFÉRENCES") {
                    SettingsRow(
                        icon = Icons.Default.Language,
                        iconBg = Color(0xFFEFF6FF),
                        iconTint = Color(0xFF2563EB),
                        title = "Langue",
                        trailing = languageLabel(state.language),
                        onClick = { dialog = SettingsDialog.LANGUAGE }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.Payments,
                        iconBg = AlertGreenBg,
                        iconTint = Primary,
                        title = "Devise",
                        trailing = currencyLabel(state.currency),
                        onClick = { dialog = SettingsDialog.CURRENCY }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.DarkMode,
                        iconBg = Color(0xFFF3E8FF),
                        iconTint = Color(0xFF9333EA),
                        title = "Mode sombre",
                        showChevron = false,
                        trailingContent = {
                            Switch(
                                checked = state.darkMode,
                                onCheckedChange = onDarkModeChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Primary
                                )
                            )
                        }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.Notifications,
                        iconBg = Color(0xFFFFFBEB),
                        iconTint = Color(0xFFF59E0B),
                        title = "Notifications",
                        subtitle = "Gérer les notifications et rappels",
                        onClick = onNavigateReminders
                    )
                }
            }

            item {
                SettingsSection(title = "SUPPORT & LÉGAL") {
                    SettingsRow(
                        icon = Icons.Default.Help,
                        iconBg = Color(0xFFEFF6FF),
                        iconTint = Color(0xFF2563EB),
                        title = "Centre d'aide",
                        subtitle = "FAQ et guides d'utilisation",
                        onClick = { onShowInfo("Centre d'aide bientôt disponible") }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.SupportAgent,
                        iconBg = AlertGreenBg,
                        iconTint = Primary,
                        title = "Nous contacter",
                        subtitle = "Obtenez de l'aide",
                        onClick = {
                            val email = context.getString(R.string.support_email)
                            context.startActivity(
                                Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
                            )
                        }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.Description,
                        iconBg = Color(0xFFF3E8FF),
                        iconTint = Color(0xFF9333EA),
                        title = "Conditions d'utilisation",
                        subtitle = "Consulter les conditions",
                        onClick = { openUrl(context.getString(R.string.terms_of_service_url)) }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.Shield,
                        iconBg = AlertGreenBg,
                        iconTint = Primary,
                        title = "Politique de confidentialité",
                        subtitle = "Comment nous protégeons vos données",
                        onClick = { openUrl(context.getString(R.string.privacy_policy_url)) }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Default.Info,
                        iconBg = Color(0xFFEFF6FF),
                        iconTint = Color(0xFF2563EB),
                        title = "À propos",
                        subtitle = "Version 1.0.0 · com.onerent.android",
                        onClick = { onShowInfo("OneRent v1.0.0\nPackage: com.onerent.android") }
                    )
                }
            }

            item {
                Spacer(Modifier.height(Spacing.md))
                LogoutButton(onClick = { dialog = SettingsDialog.LOGOUT })
                Spacer(Modifier.height(Spacing.lg))
            }
        }
    }

    when (dialog) {
        SettingsDialog.ACCOUNT -> AlertDialog(
            onDismissRequest = { dialog = SettingsDialog.NONE },
            title = { Text("Informations du compte") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OutlinedTextField(
                        value = userName,
                        onValueChange = { userName = it },
                        label = { Text("Nom") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = userEmail,
                        onValueChange = { userEmail = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUserNameChange(userName)
                    onUserEmailChange(userEmail)
                    dialog = SettingsDialog.NONE
                }) { Text("Enregistrer") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = SettingsDialog.NONE }) { Text("Annuler") }
            }
        )
        SettingsDialog.SIGNATURE -> AlertDialog(
            onDismissRequest = { dialog = SettingsDialog.NONE },
            title = { Text("Signature numérique") },
            text = {
                OutlinedTextField(
                    value = signature,
                    onValueChange = { signature = it },
                    label = { Text("Signature") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSignatureChange(signature)
                    dialog = SettingsDialog.NONE
                }) { Text("Enregistrer") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = SettingsDialog.NONE }) { Text("Annuler") }
            }
        )
        SettingsDialog.BANK -> AlertDialog(
            onDismissRequest = { dialog = SettingsDialog.NONE },
            title = { Text("Coordonnées bancaires") },
            text = {
                OutlinedTextField(
                    value = bankDetails,
                    onValueChange = { bankDetails = it },
                    label = { Text("RIB / IBAN") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onBankDetailsChange(bankDetails)
                    dialog = SettingsDialog.NONE
                }) { Text("Enregistrer") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = SettingsDialog.NONE }) { Text("Annuler") }
            }
        )
        SettingsDialog.LANGUAGE -> AlertDialog(
            onDismissRequest = { dialog = SettingsDialog.NONE },
            title = { Text(state.strings.chooseLanguage) },
            text = {
                Column {
                    AppLanguage.entries.forEach { lang ->
                        TextButton(
                            onClick = {
                                onLanguageChange(lang)
                                dialog = SettingsDialog.NONE
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                languageLabel(lang),
                                modifier = Modifier.fillMaxWidth(),
                                fontWeight = if (state.language == lang) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { dialog = SettingsDialog.NONE }) { Text("Fermer") }
            }
        )
        SettingsDialog.CURRENCY -> AlertDialog(
            onDismissRequest = { dialog = SettingsDialog.NONE },
            title = { Text(state.strings.chooseCurrency) },
            text = {
                Column {
                    listOf("EUR", "USD", "MAD", "DZD", "TND").forEach { code ->
                        TextButton(
                            onClick = {
                                onCurrencyChange(code)
                                dialog = SettingsDialog.NONE
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                currencyLabel(code),
                                modifier = Modifier.fillMaxWidth(),
                                fontWeight = if (state.currency == code) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { dialog = SettingsDialog.NONE }) { Text("Fermer") }
            }
        )
        SettingsDialog.LOGOUT -> AlertDialog(
            onDismissRequest = { dialog = SettingsDialog.NONE },
            title = { Text("Se déconnecter") },
            text = { Text("Voulez-vous vous déconnecter ? Vos données locales seront conservées.") },
            confirmButton = {
                Button(
                    onClick = {
                        dialog = SettingsDialog.NONE
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Error)
                ) { Text("Déconnexion") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = SettingsDialog.NONE }) { Text("Annuler") }
            }
        )
        SettingsDialog.NONE -> Unit
    }
}

@Composable
private fun SubscriptionHeroCard(
    planLabel: String,
    isPremium: Boolean,
    renewalText: String,
    onManage: () -> Unit,
    modifier: Modifier = Modifier
) {
    PremiumCard(modifier = modifier) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = Secondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        buildAnnotatedString {
                            append("Vous utilisez l'offre ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(planLabel) }
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (isPremium) {
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            color = AlertGreenBg,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                "Actif",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                color = Accent,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Prochain renouvellement : $renewalText",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Passez à Premium pour débloquer toutes les fonctionnalités",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
            Button(
                onClick = onManage,
                modifier = Modifier.fillMaxWidth(),
                shape = ButtonShape,
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Secondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(Spacing.sm))
                Text(if (isPremium) "Gérer mon abonnement" else "Passer à Premium")
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm)) {
        Text(
            title,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(start = Spacing.xs, bottom = Spacing.sm)
        )
        PremiumCard { content() }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String? = null,
    trailing: String? = null,
    showChevron: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(Spacing.md))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        when {
            trailingContent != null -> trailingContent()
            trailing != null -> Text(trailing, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        if (showChevron && onClick != null) {
            Spacer(Modifier.width(Spacing.xs))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = Spacing.lg),
        color = Border.copy(alpha = 0.6f)
    )
}

@Composable
private fun LogoutButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg)
            .clip(CardShape)
            .border(1.dp, Error.copy(alpha = 0.35f), CardShape)
            .clickable(onClick = onClick),
        color = Color(0xFFFEF2F2)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.md),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Error)
            Spacer(Modifier.width(Spacing.sm))
            Text("Se déconnecter", color = Error, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun SubscriptionPlan.displayLabel(): String = when (this) {
    SubscriptionPlan.FREE -> "Gratuit"
    SubscriptionPlan.INVESTOR -> "Premium"
    SubscriptionPlan.PRO -> "Agence"
}

private fun languageLabel(language: AppLanguage): String = when (language) {
    AppLanguage.FR -> "Français"
    AppLanguage.EN -> "English"
    AppLanguage.EN_IN -> "English (IN)"
    AppLanguage.DE -> "Deutsch"
    AppLanguage.ES -> "Español"
    AppLanguage.PT -> "Português"
    AppLanguage.AR -> "العربية"
    AppLanguage.HI -> "हिन्दी"
}

private fun currencyLabel(code: String): String = when (code) {
    "EUR" -> "EUR (€)"
    "USD" -> "USD ($)"
    "MAD" -> "MAD (DH)"
    "DZD" -> "DZD (DA)"
    "TND" -> "TND (DT)"
    else -> code
}
