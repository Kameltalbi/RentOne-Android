package com.rentone.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val surface: Double,
    val type: String,
    val monthlyRent: Double?,
    val currency: String,
    val createdAt: Long
)

@Entity(tableName = "tenants")
data class TenantEntity(
    @PrimaryKey val id: String,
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

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val tenantId: String?,
    val amount: Double,
    val currency: String,
    val dueDate: Long,
    val paidDate: Long?,
    val status: String,
    val method: String?,
    val description: String?,
    val notes: String?,
    val createdAt: Long
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val category: String,
    val description: String,
    val amount: Double,
    val currency: String,
    val date: Long,
    val isRecoverable: Boolean,
    val createdAt: Long
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val type: String,
    val title: String,
    val description: String?,
    val dueDate: Long,
    val isCompleted: Boolean,
    val createdAt: Long
)
