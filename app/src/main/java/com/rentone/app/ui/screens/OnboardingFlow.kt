package com.rentone.app.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rentone.app.domain.model.AppLanguage
import com.rentone.app.ui.components.PremiumCard
import com.rentone.app.ui.i18n.StringsProvider
import com.rentone.app.ui.theme.Accent
import com.rentone.app.ui.theme.Background
import com.rentone.app.ui.theme.Primary
import com.rentone.app.ui.theme.Secondary
import com.rentone.app.ui.theme.Spacing
import androidx.fragment.app.FragmentActivity
import com.rentone.app.ui.viewmodel.RentOneViewModel

private enum class OnboardingStep { CAROUSEL, AUTH, MAGIC }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    viewModel: RentOneViewModel,
    activity: FragmentActivity,
    onComplete: () -> Unit
) {
    var step by remember { mutableStateOf(OnboardingStep.CAROUSEL) }
    var language by remember { mutableStateOf(AppLanguage.FR) }
    var currency by remember { mutableStateOf("EUR") }
    var userName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var biometric by remember { mutableStateOf(false) }
    var propertyName by remember { mutableStateOf("") }
    var monthlyRent by remember { mutableStateOf("") }

    val s = StringsProvider.get(language)
    val currencies = listOf("EUR", "USD", "GBP", "MAD", "DZD", "TND", "SAR", "AED")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (step) {
            OnboardingStep.CAROUSEL -> {
                val slides = listOf(
                    Triple(Icons.Default.PictureAsPdf, s.slidePdfTitle, s.slidePdfDesc),
                    Triple(Icons.Default.CalendarMonth, s.slideRentTitle, s.slideRentDesc),
                    Triple(Icons.Default.AccountBalance, s.slideTaxTitle, s.slideTaxDesc)
                )
                val pagerState = rememberPagerState(pageCount = { slides.size })

                Text(s.valueProposition, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Spacer(Modifier.height(Spacing.xl))

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    val (icon, title, desc) = slides[page]
                    PremiumCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.xxl),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
                        ) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(64.dp), tint = Secondary)
                            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                            Text(desc, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    repeat(slides.size) { i ->
                        Box(
                            modifier = Modifier
                                .size(if (pagerState.currentPage == i) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (pagerState.currentPage == i) Primary else Primary.copy(alpha = 0.3f))
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.lg))
                Button(
                    onClick = { step = OnboardingStep.AUTH },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) { Text(s.continueBtn) }
            }

            OnboardingStep.AUTH -> {
                Text(s.createAccount, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(Spacing.lg))

                OutlinedButton(
                    onClick = {
                        viewModel.signInWithGoogle(activity) { name, userEmail ->
                            userName = name
                            email = userEmail
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(s.signInGoogle)
                }
                Spacer(Modifier.height(Spacing.md))
                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text(s.firstName) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(s.email) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(s.password) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, tint = Primary)
                        Spacer(Modifier.width(Spacing.sm))
                        Text(s.enableBiometric, style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(
                        checked = biometric,
                        onCheckedChange = { checked ->
                            if (checked) {
                                viewModel.enableBiometric(activity, true)
                                biometric = true
                            } else {
                                viewModel.enableBiometric(activity, false)
                                biometric = false
                            }
                        }
                    )
                }
                Spacer(Modifier.height(Spacing.md))
                Text(s.chooseLanguage, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    AppLanguage.entries.take(4).forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { language = lang },
                            label = { Text(lang.code.uppercase()) }
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.sm))
                Text(s.chooseCurrency, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    currencies.take(4).forEach { code ->
                        FilterChip(
                            selected = currency == code,
                            onClick = { currency = code },
                            label = { Text(code) }
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        step = OnboardingStep.MAGIC
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = userName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) { Text(s.continueBtn) }
            }

            OnboardingStep.MAGIC -> {
                Text(s.magicOnboardingTitle, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(s.magicOnboardingSubtitle, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                Spacer(Modifier.height(Spacing.xl))

                OutlinedTextField(
                    value = propertyName,
                    onValueChange = { propertyName = it },
                    label = { Text(s.firstPropertyQuestion) },
                    placeholder = { Text(s.firstPropertyPlaceholder) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.md))
                OutlinedTextField(
                    value = monthlyRent,
                    onValueChange = { monthlyRent = it },
                    label = { Text(s.monthlyRentQuestion) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        viewModel.completeOnboarding(
                            language = language,
                            currency = currency,
                            userName = userName,
                            propertyName = propertyName,
                            monthlyRent = monthlyRent.toDoubleOrNull() ?: 0.0
                        )
                        onComplete()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = propertyName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) { Text(s.createDashboard) }
            }
        }
    }
}
