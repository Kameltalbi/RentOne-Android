package com.rentone.app.data.repository

import com.rentone.app.data.local.RentOneDatabase
import com.rentone.app.data.mapper.toDomain
import com.rentone.app.data.mapper.toEntity
import com.rentone.app.data.preferences.UserPreferences
import com.rentone.app.domain.model.DashboardStats
import com.rentone.app.domain.model.Expense
import com.rentone.app.domain.model.Payment
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.domain.model.Property
import com.rentone.app.domain.model.Reminder
import com.rentone.app.domain.model.Tenant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar

class RentOneRepository(
    database: RentOneDatabase,
    private val preferences: UserPreferences
) {
    private val propertyDao = database.propertyDao()
    private val tenantDao = database.tenantDao()
    private val paymentDao = database.paymentDao()
    private val expenseDao = database.expenseDao()
    private val reminderDao = database.reminderDao()

    val language = preferences.language
    val currency = preferences.currency
    val onboardingCompleted = preferences.onboardingCompleted
    val subscriptionPlan = preferences.subscriptionPlan
    val userName = preferences.userName
    val userEmail = preferences.userEmail
    val biometricEnabled = preferences.biometricEnabled
    val darkMode = preferences.darkMode
    val bankDetails = preferences.bankDetails
    val receiptSignature = preferences.receiptSignature

    val properties: Flow<List<Property>> = propertyDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val tenants: Flow<List<Tenant>> = tenantDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val payments: Flow<List<Payment>> = paymentDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val expenses: Flow<List<Expense>> = expenseDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val reminders: Flow<List<Reminder>> = reminderDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val dashboardStats: Flow<DashboardStats> = combine(properties, payments, expenses) { props, pays, exps ->
        val now = Calendar.getInstance()
        val month = now.get(Calendar.MONTH)
        val year = now.get(Calendar.YEAR)

        val monthlyPayments = pays.filter {
            val cal = Calendar.getInstance().apply { timeInMillis = it.dueDate }
            cal.get(Calendar.MONTH) == month && cal.get(Calendar.YEAR) == year
        }

        val monthlyExpenses = exps.filter {
            val cal = Calendar.getInstance().apply { timeInMillis = it.date }
            cal.get(Calendar.MONTH) == month && cal.get(Calendar.YEAR) == year
        }.sumOf { it.amount }

        val paid = monthlyPayments.filter { it.status == PaymentStatus.PAID }
        val late = monthlyPayments.count { it.status == PaymentStatus.LATE }
        val revenue = paid.sumOf { it.amount }
        val expected = monthlyPayments.sumOf { it.amount }

        DashboardStats(
            totalProperties = props.size,
            occupiedProperties = props.count { (it.monthlyRent ?: 0.0) > 0 },
            monthlyRevenue = revenue,
            expectedRevenue = expected,
            latePayments = late,
            monthlyExpenses = monthlyExpenses,
            netIncome = revenue - monthlyExpenses
        )
    }

    suspend fun saveProperty(property: Property) {
        propertyDao.upsert(property.toEntity())
    }

    suspend fun deleteProperty(id: String) {
        propertyDao.delete(id)
    }

    suspend fun propertyCount(): Int = propertyDao.count()

    suspend fun canAddProperty(): Boolean {
        val plan = subscriptionPlan.first()
        return propertyDao.count() < plan.maxProperties
    }

    suspend fun getPayment(id: String): Payment? =
        paymentDao.observeAll().first().find { it.id == id }?.toDomain()

    suspend fun markPaymentPaid(id: String) {
        val entity = paymentDao.observeAll().first().find { it.id == id } ?: return
        val payment = entity.toDomain().copy(
            status = PaymentStatus.PAID,
            paidDate = System.currentTimeMillis()
        )
        paymentDao.upsert(payment.toEntity())
    }

    suspend fun saveTenant(tenant: Tenant) {
        tenantDao.upsert(tenant.toEntity())
    }

    suspend fun deleteTenant(id: String) {
        tenantDao.delete(id)
    }

    suspend fun savePayment(payment: Payment) {
        paymentDao.upsert(payment.toEntity())
    }

    suspend fun deletePayment(id: String) {
        paymentDao.delete(id)
    }

    suspend fun saveExpense(expense: Expense) {
        expenseDao.upsert(expense.toEntity())
    }

    suspend fun deleteExpense(id: String) {
        expenseDao.delete(id)
    }

    suspend fun saveReminder(reminder: Reminder) {
        reminderDao.upsert(reminder.toEntity())
    }

    suspend fun toggleReminder(id: String, completed: Boolean) {
        reminderDao.setCompleted(id, completed)
    }

    suspend fun deleteReminder(id: String) {
        reminderDao.delete(id)
    }

    suspend fun completeOnboarding(
        languageCode: String,
        currency: String,
        userName: String,
        propertyName: String,
        monthlyRent: Double
    ) {
        preferences.setLanguage(com.rentone.app.domain.model.AppLanguage.fromCode(languageCode))
        preferences.setCurrency(currency)
        preferences.setUserName(userName)
        if (propertyName.isNotBlank()) {
            val propertyId = java.util.UUID.randomUUID().toString()
            saveProperty(
                Property(
                    id = propertyId,
                    name = propertyName,
                    address = propertyName,
                    surface = 0.0,
                    type = com.rentone.app.domain.model.PropertyType.APARTMENT,
                    monthlyRent = monthlyRent,
                    currency = currency,
                    createdAt = System.currentTimeMillis()
                )
            )
            if (monthlyRent > 0) {
                savePayment(
                    Payment(
                        id = java.util.UUID.randomUUID().toString(),
                        propertyId = propertyId,
                        tenantId = null,
                        amount = monthlyRent,
                        currency = currency,
                        dueDate = System.currentTimeMillis(),
                        paidDate = null,
                        status = PaymentStatus.PENDING,
                        method = null,
                        description = "Loyer mensuel",
                        notes = null,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
        }
        preferences.setOnboardingCompleted(true)
    }

    suspend fun setLanguage(language: com.rentone.app.domain.model.AppLanguage) {
        preferences.setLanguage(language)
    }

    suspend fun setCurrency(currency: String) {
        preferences.setCurrency(currency)
    }

    suspend fun setSubscriptionPlan(plan: com.rentone.app.domain.model.SubscriptionPlan) {
        preferences.setSubscriptionPlan(plan)
    }

    suspend fun setUserName(name: String) {
        preferences.setUserName(name)
    }

    suspend fun setUserEmail(email: String) {
        preferences.setUserEmail(email)
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        preferences.setBiometricEnabled(enabled)
    }

    suspend fun setDarkMode(enabled: Boolean) {
        preferences.setDarkMode(enabled)
    }

    suspend fun setBankDetails(details: String) {
        preferences.setBankDetails(details)
    }

    suspend fun setReceiptSignature(signature: String) {
        preferences.setReceiptSignature(signature)
    }

    suspend fun logout() {
        preferences.setOnboardingCompleted(false)
        preferences.setUserEmail("")
        preferences.setBiometricEnabled(false)
    }
}
