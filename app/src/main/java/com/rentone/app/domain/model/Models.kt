package com.rentone.app.domain.model

enum class PropertyType { APARTMENT, HOUSE, STUDIO, OTHER }

enum class PaymentStatus { PAID, PENDING, LATE, PARTIAL }

enum class PaymentMethod { BANK_TRANSFER, CHECK, CASH, OTHER }

enum class ExpenseCategory { REPAIR, MAINTENANCE, TAX, INSURANCE, UTILITIES, OTHER }

enum class ReminderType { RENT_INDEXATION, LEASE_RENEWAL, CHARGES_REVISION, CUSTOM }

enum class SubscriptionPlan(val maxProperties: Int) {
    FREE(2),
    INVESTOR(8),
    PRO(Int.MAX_VALUE);

    val isPaid: Boolean get() = this != FREE
}

enum class AppLanguage(val code: String) {
    FR("fr"),
    EN("en"),
    EN_IN("en-IN"),
    DE("de"),
    ES("es"),
    PT("pt-BR"),
    AR("ar"),
    HI("hi");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code == code } ?: FR
    }
}

data class Property(
    val id: String,
    val name: String,
    val address: String,
    val surface: Double,
    val type: PropertyType,
    val monthlyRent: Double?,
    val currency: String,
    val createdAt: Long
)

data class Tenant(
    val id: String,
    val propertyId: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val moveInDate: Long,
    val moveOutDate: Long?,
    val deposit: Double,
    val createdAt: Long
)

data class Payment(
    val id: String,
    val propertyId: String,
    val tenantId: String?,
    val amount: Double,
    val currency: String,
    val dueDate: Long,
    val paidDate: Long?,
    val status: PaymentStatus,
    val method: PaymentMethod?,
    val description: String?,
    val notes: String?,
    val createdAt: Long
)

data class Expense(
    val id: String,
    val propertyId: String,
    val category: ExpenseCategory,
    val description: String,
    val amount: Double,
    val currency: String,
    val date: Long,
    val isRecoverable: Boolean,
    val createdAt: Long
)

data class Reminder(
    val id: String,
    val propertyId: String,
    val type: ReminderType,
    val title: String,
    val description: String?,
    val dueDate: Long,
    val isCompleted: Boolean,
    val createdAt: Long
)

data class DashboardStats(
    val totalProperties: Int,
    val occupiedProperties: Int,
    val monthlyRevenue: Double,
    val expectedRevenue: Double,
    val latePayments: Int,
    val monthlyExpenses: Double,
    val netIncome: Double
)
