package com.rentone.app.ui.viewmodel

import android.app.Activity
import android.net.Uri
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rentone.app.AppContainer
import com.rentone.app.auth.GoogleAuthHelper
import com.rentone.app.domain.model.AppLanguage
import com.rentone.app.domain.model.DashboardStats
import com.rentone.app.domain.model.Expense
import com.rentone.app.domain.model.ExpenseCategory
import com.rentone.app.domain.model.Payment
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.domain.model.Property
import com.rentone.app.domain.model.PropertyType
import com.rentone.app.domain.model.Reminder
import com.rentone.app.domain.model.ReminderType
import com.rentone.app.domain.model.SubscriptionPlan
import com.rentone.app.domain.model.Tenant
import com.rentone.app.ocr.InvoiceOcrParser
import com.rentone.app.security.BiometricHelper
import com.rentone.app.ui.i18n.AppStrings
import com.rentone.app.ui.i18n.StringsProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import java.util.UUID

data class AppUiState(
    val strings: AppStrings = StringsProvider.get(AppLanguage.FR),
    val language: AppLanguage = AppLanguage.FR,
    val currency: String = "EUR",
    val subscriptionPlan: SubscriptionPlan = SubscriptionPlan.FREE,
    val userName: String = "",
    val userEmail: String = "",
    val biometricEnabled: Boolean = false,
    val darkMode: Boolean = false,
    val bankDetails: String = "",
    val receiptSignature: String = "",
    val onboardingCompleted: Boolean = false,
    val isUnlocked: Boolean = true,
    val properties: List<Property> = emptyList(),
    val tenants: List<Tenant> = emptyList(),
    val payments: List<Payment> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val reminders: List<Reminder> = emptyList(),
    val dashboard: DashboardStats = DashboardStats(0, 0, 0.0, 0.0, 0, 0.0, 0.0),
    val canAddProperty: Boolean = true,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val showPaywall: Boolean = false,
    val lastReceiptFile: File? = null
) {
    val isPremium: Boolean get() = subscriptionPlan.isPaid
    val needsBiometricUnlock: Boolean get() = biometricEnabled && onboardingCompleted && !isUnlocked
}

class RentOneViewModel(private val container: AppContainer) : ViewModel() {
    private val repository = container.repository

    private val _error = MutableStateFlow<String?>(null)
    private val _info = MutableStateFlow<String?>(null)
    private val _showPaywall = MutableStateFlow(false)
    private val _isUnlocked = MutableStateFlow(true)
    private val _lastReceiptFile = MutableStateFlow<File?>(null)

    private val coreData = combine(
        combine(
            repository.language,
            repository.currency,
            repository.subscriptionPlan
        ) { language, currency, plan -> Triple(language, currency, plan) },
        combine(
            repository.userName,
            repository.userEmail,
            repository.biometricEnabled
        ) { name, email, bio -> Triple(name, email, bio) },
        combine(
            repository.bankDetails,
            repository.receiptSignature,
        ) { bank, sig -> bank to sig },
        combine(
            repository.onboardingCompleted,
            repository.darkMode
        ) { done, dark -> done to dark },
        repository.properties
    ) { prefs, user, bankSig, doneDark, properties ->
        CoreData(
            language = prefs.first,
            currency = prefs.second,
            subscriptionPlan = prefs.third,
            userName = user.first,
            userEmail = user.second,
            biometricEnabled = user.third,
            bankDetails = bankSig.first,
            receiptSignature = bankSig.second,
            onboardingCompleted = doneDark.first,
            darkMode = doneDark.second,
            properties = properties
        )
    }

    private val listsData = combine(
        repository.tenants,
        repository.payments,
        repository.expenses,
        repository.reminders,
        repository.dashboardStats
    ) { tenants, payments, expenses, reminders, dashboard ->
        ListsData(tenants, payments, expenses, reminders, dashboard)
    }

    val uiState: StateFlow<AppUiState> = combine(
        combine(coreData, listsData, _error, _info, _showPaywall) { core, lists, error, info, showPaywall ->
            DataBundle(core, lists, error, info, showPaywall)
        },
        _isUnlocked,
        _lastReceiptFile
    ) { bundle, unlocked, receipt ->
        val core = bundle.core
        val lists = bundle.lists
        AppUiState(
            strings = StringsProvider.get(core.language),
            language = core.language,
            currency = core.currency,
            subscriptionPlan = core.subscriptionPlan,
            userName = core.userName,
            userEmail = core.userEmail,
            biometricEnabled = core.biometricEnabled,
            darkMode = core.darkMode,
            bankDetails = core.bankDetails,
            receiptSignature = core.receiptSignature,
            onboardingCompleted = core.onboardingCompleted,
            isUnlocked = unlocked,
            properties = core.properties,
            tenants = lists.tenants,
            payments = lists.payments,
            expenses = lists.expenses,
            reminders = lists.reminders,
            dashboard = lists.dashboard,
            canAddProperty = core.properties.size < core.subscriptionPlan.maxProperties,
            errorMessage = bundle.error,
            infoMessage = bundle.info,
            showPaywall = bundle.showPaywall,
            lastReceiptFile = receipt
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUiState())

    init {
        container.billingManager.connect()
    }

    fun lockApp() {
        if (uiState.value.biometricEnabled) {
            _isUnlocked.value = false
        }
    }

    fun unlockApp() {
        _isUnlocked.value = true
    }

    fun promptBiometricUnlock(activity: FragmentActivity) {
        BiometricHelper.authenticate(
            activity = activity,
            title = "OneRent",
            subtitle = "Déverrouillez pour accéder à vos données",
            onSuccess = { unlockApp() },
            onError = { _error.value = it }
        )
    }

    fun enableBiometric(activity: FragmentActivity, enabled: Boolean) {
        if (!enabled) {
            viewModelScope.launch { repository.setBiometricEnabled(false) }
            unlockApp()
            return
        }
        if (!BiometricHelper.canAuthenticate(activity)) {
            _error.value = "Biométrie non disponible"
            return
        }
        BiometricHelper.authenticate(
            activity = activity,
            title = "Activer la biométrie",
            subtitle = "Confirmez votre empreinte pour protéger OneRent",
            onSuccess = {
                viewModelScope.launch {
                    repository.setBiometricEnabled(true)
                    unlockApp()
                }
            },
            onError = { _error.value = it }
        )
    }

    fun signInWithGoogle(activity: FragmentActivity, onSuccess: (String, String) -> Unit) {
        viewModelScope.launch {
            val result = GoogleAuthHelper(activity).signIn()
            result.fold(
                onSuccess = { user ->
                    repository.setUserName(user.displayName)
                    repository.setUserEmail(user.email)
                    _info.value = "Connecté : ${user.email}"
                    onSuccess(user.displayName, user.email)
                },
                onFailure = { _error.value = it.message ?: "Connexion Google échouée" }
            )
        }
    }

    fun completeOnboarding(
        language: AppLanguage,
        currency: String,
        userName: String,
        propertyName: String,
        monthlyRent: Double
    ) {
        viewModelScope.launch {
            repository.completeOnboarding(
                language.code, currency, userName, propertyName, monthlyRent
            )
            if (uiState.value.biometricEnabled) _isUnlocked.value = false
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setCurrency(currency: String) {
        viewModelScope.launch { repository.setCurrency(currency) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { repository.setUserName(name) }
    }

    fun setUserEmail(email: String) {
        viewModelScope.launch { repository.setUserEmail(email) }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            unlockApp()
        }
    }

    fun setBankDetails(details: String) {
        viewModelScope.launch { repository.setBankDetails(details) }
    }

    fun setReceiptSignature(signature: String) {
        viewModelScope.launch { repository.setReceiptSignature(signature) }
    }

    fun purchasePlan(activity: Activity, plan: SubscriptionPlan) {
        container.billingManager.purchase(activity, plan) { purchasedPlan ->
            viewModelScope.launch {
                repository.setSubscriptionPlan(purchasedPlan)
                _showPaywall.value = false
                _info.value = "Abonnement ${purchasedPlan.name} activé"
            }
        }
    }

    fun setSubscriptionPlan(plan: SubscriptionPlan) {
        viewModelScope.launch {
            repository.setSubscriptionPlan(plan)
            _showPaywall.value = false
        }
    }

    fun dismissPaywall() {
        _showPaywall.value = false
    }

    fun requestAddProperty(): Boolean {
        if (uiState.value.canAddProperty) return true
        _showPaywall.value = true
        return false
    }

    fun addProperty(
        name: String,
        address: String,
        surface: Double,
        type: PropertyType,
        monthlyRent: Double?
    ) {
        viewModelScope.launch {
            if (!repository.canAddProperty()) {
                _showPaywall.value = true
                return@launch
            }
            repository.saveProperty(
                Property(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    address = address,
                    surface = surface,
                    type = type,
                    monthlyRent = monthlyRent,
                    currency = uiState.value.currency,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteProperty(id: String) {
        viewModelScope.launch { repository.deleteProperty(id) }
    }

    fun addTenant(
        propertyId: String,
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        deposit: Double
    ) {
        viewModelScope.launch {
            repository.saveTenant(
                Tenant(
                    id = UUID.randomUUID().toString(),
                    propertyId = propertyId,
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phone = phone,
                    moveInDate = System.currentTimeMillis(),
                    moveOutDate = null,
                    deposit = deposit,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun renewLease(tenantId: String) {
        viewModelScope.launch {
            val tenant = uiState.value.tenants.find { it.id == tenantId } ?: return@launch
            val baseDate = tenant.moveOutDate ?: System.currentTimeMillis()
            val calendar = java.util.Calendar.getInstance().apply {
                timeInMillis = baseDate
                add(java.util.Calendar.YEAR, 1)
            }
            repository.saveTenant(tenant.copy(moveOutDate = calendar.timeInMillis))
            _info.value = "Contrat renouvelé pour 1 an"
        }
    }

    fun terminateLease(tenantId: String) {
        viewModelScope.launch {
            val tenant = uiState.value.tenants.find { it.id == tenantId } ?: return@launch
            repository.saveTenant(tenant.copy(moveOutDate = System.currentTimeMillis()))
            _info.value = "Fin de contrat enregistrée"
        }
    }

    fun addPayment(propertyId: String, amount: Double, dueDate: Long, status: PaymentStatus, tenantId: String? = null) {
        viewModelScope.launch {
            repository.savePayment(
                Payment(
                    id = UUID.randomUUID().toString(),
                    propertyId = propertyId,
                    tenantId = tenantId,
                    amount = amount,
                    currency = uiState.value.currency,
                    dueDate = dueDate,
                    paidDate = if (status == PaymentStatus.PAID) System.currentTimeMillis() else null,
                    status = status,
                    method = null,
                    description = null,
                    notes = null,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun markPaymentPaid(paymentId: String) {
        viewModelScope.launch {
            repository.markPaymentPaid(paymentId)
            val state = uiState.value
            val payment = state.payments.find { it.id == paymentId }
                ?: return@launch
            val property = state.properties.find { it.id == payment.propertyId }
            val tenant = payment.tenantId?.let { id -> state.tenants.find { it.id == id } }
                ?: state.tenants.find { it.propertyId == payment.propertyId }
            val paid = payment.copy(
                status = PaymentStatus.PAID,
                paidDate = System.currentTimeMillis()
            )
            val file = container.receiptPdfGenerator.generate(
                payment = paid,
                property = property,
                tenant = tenant,
                landlordName = state.userName.ifBlank { "Propriétaire" },
                bankDetails = state.bankDetails
            )
            _lastReceiptFile.value = file
            _info.value = "Quittance PDF générée"
        }
    }

    fun shareReceiptViaWhatsApp() {
        val file = _lastReceiptFile.value ?: return
        val state = uiState.value
        container.shareHelper.shareViaWhatsApp(
            file = file,
            message = "Quittance de loyer — ${state.userName}"
        )
    }

    fun clearLastReceipt() {
        _lastReceiptFile.value = null
    }

    fun scanInvoice(uri: Uri) {
        viewModelScope.launch {
            try {
                val result = InvoiceOcrParser.parse(container.appContext, uri)
                val propertyId = uiState.value.properties.firstOrNull()?.id
                if (propertyId == null) {
                    _error.value = "Ajoutez un bien avant de scanner une facture"
                    return@launch
                }
                val amount = result.amount ?: 0.0
                val description = result.description ?: "Facture scannée"
                repository.saveExpense(
                    Expense(
                        id = UUID.randomUUID().toString(),
                        propertyId = propertyId,
                        category = ExpenseCategory.OTHER,
                        description = description,
                        amount = amount,
                        currency = uiState.value.currency,
                        date = System.currentTimeMillis(),
                        isRecoverable = false,
                        createdAt = System.currentTimeMillis()
                    )
                )
                _info.value = "Dépense ajoutée : $description — $amount ${uiState.value.currency}"
            } catch (e: Exception) {
                _error.value = "OCR échoué : ${e.message}"
            }
        }
    }

    fun exportFiscalReport() {
        viewModelScope.launch {
            val state = uiState.value
            val year = Calendar.getInstance().get(Calendar.YEAR)
            val export = container.fiscalReportExporter.export(
                payments = state.payments,
                expenses = state.expenses,
                currency = state.currency,
                year = year
            )
            container.shareHelper.shareMultiple(
                files = listOf(export.csvFile, export.pdfFile),
                chooserTitle = "Exporter le rapport fiscal $year"
            )
            _info.value = "Rapport fiscal $year exporté"
        }
    }

    fun addExpense(propertyId: String, description: String, amount: Double, recoverable: Boolean) {
        viewModelScope.launch {
            repository.saveExpense(
                Expense(
                    id = UUID.randomUUID().toString(),
                    propertyId = propertyId,
                    category = ExpenseCategory.OTHER,
                    description = description,
                    amount = amount,
                    currency = uiState.value.currency,
                    date = System.currentTimeMillis(),
                    isRecoverable = recoverable,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun addReminder(propertyId: String, title: String, dueDate: Long) {
        viewModelScope.launch {
            repository.saveReminder(
                Reminder(
                    id = UUID.randomUUID().toString(),
                    propertyId = propertyId,
                    type = ReminderType.CUSTOM,
                    title = title,
                    description = null,
                    dueDate = dueDate,
                    isCompleted = false,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleReminder(id: String, completed: Boolean) {
        viewModelScope.launch { repository.toggleReminder(id, completed) }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearInfo() {
        _info.value = null
    }

    fun showInfo(message: String) {
        _info.value = message
    }

    override fun onCleared() {
        container.billingManager.destroy()
        super.onCleared()
    }

    private data class DataBundle(
        val core: CoreData,
        val lists: ListsData,
        val error: String?,
        val info: String?,
        val showPaywall: Boolean
    )

    private data class CoreData(
        val language: AppLanguage,
        val currency: String,
        val subscriptionPlan: SubscriptionPlan,
        val userName: String,
        val userEmail: String,
        val biometricEnabled: Boolean,
        val darkMode: Boolean,
        val bankDetails: String,
        val receiptSignature: String,
        val onboardingCompleted: Boolean,
        val properties: List<Property>
    )

    private data class ListsData(
        val tenants: List<Tenant>,
        val payments: List<Payment>,
        val expenses: List<Expense>,
        val reminders: List<Reminder>,
        val dashboard: DashboardStats
    )
}

class RentOneViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RentOneViewModel::class.java)) {
            return RentOneViewModel(container) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
