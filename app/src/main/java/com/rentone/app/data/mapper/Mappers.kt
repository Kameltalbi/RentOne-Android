package com.rentone.app.data.mapper

import com.rentone.app.data.local.entity.ExpenseEntity
import com.rentone.app.data.local.entity.PaymentEntity
import com.rentone.app.data.local.entity.PropertyEntity
import com.rentone.app.data.local.entity.ReminderEntity
import com.rentone.app.data.local.entity.TenantEntity
import com.rentone.app.domain.model.Expense
import com.rentone.app.domain.model.ExpenseCategory
import com.rentone.app.domain.model.Payment
import com.rentone.app.domain.model.PaymentMethod
import com.rentone.app.domain.model.PaymentStatus
import com.rentone.app.domain.model.Property
import com.rentone.app.domain.model.PropertyType
import com.rentone.app.domain.model.Reminder
import com.rentone.app.domain.model.ReminderType
import com.rentone.app.domain.model.Tenant

fun PropertyEntity.toDomain() = Property(
    id = id,
    name = name,
    address = address,
    surface = surface,
    type = PropertyType.valueOf(type),
    monthlyRent = monthlyRent,
    currency = currency,
    createdAt = createdAt
)

fun Property.toEntity() = PropertyEntity(
    id = id,
    name = name,
    address = address,
    surface = surface,
    type = type.name,
    monthlyRent = monthlyRent,
    currency = currency,
    createdAt = createdAt
)

fun TenantEntity.toDomain() = Tenant(
    id = id,
    propertyId = propertyId,
    firstName = firstName,
    lastName = lastName,
    email = email,
    phone = phone,
    moveInDate = moveInDate,
    moveOutDate = moveOutDate,
    deposit = deposit,
    createdAt = createdAt
)

fun Tenant.toEntity() = TenantEntity(
    id = id,
    propertyId = propertyId,
    firstName = firstName,
    lastName = lastName,
    email = email,
    phone = phone,
    moveInDate = moveInDate,
    moveOutDate = moveOutDate,
    deposit = deposit,
    createdAt = createdAt
)

fun PaymentEntity.toDomain() = Payment(
    id = id,
    propertyId = propertyId,
    tenantId = tenantId,
    amount = amount,
    currency = currency,
    dueDate = dueDate,
    paidDate = paidDate,
    status = PaymentStatus.valueOf(status),
    method = method?.let { PaymentMethod.valueOf(it) },
    description = description,
    notes = notes,
    createdAt = createdAt
)

fun Payment.toEntity() = PaymentEntity(
    id = id,
    propertyId = propertyId,
    tenantId = tenantId,
    amount = amount,
    currency = currency,
    dueDate = dueDate,
    paidDate = paidDate,
    status = status.name,
    method = method?.name,
    description = description,
    notes = notes,
    createdAt = createdAt
)

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    propertyId = propertyId,
    category = ExpenseCategory.valueOf(category),
    description = description,
    amount = amount,
    currency = currency,
    date = date,
    isRecoverable = isRecoverable,
    createdAt = createdAt
)

fun Expense.toEntity() = ExpenseEntity(
    id = id,
    propertyId = propertyId,
    category = category.name,
    description = description,
    amount = amount,
    currency = currency,
    date = date,
    isRecoverable = isRecoverable,
    createdAt = createdAt
)

fun ReminderEntity.toDomain() = Reminder(
    id = id,
    propertyId = propertyId,
    type = ReminderType.valueOf(type),
    title = title,
    description = description,
    dueDate = dueDate,
    isCompleted = isCompleted,
    createdAt = createdAt
)

fun Reminder.toEntity() = ReminderEntity(
    id = id,
    propertyId = propertyId,
    type = type.name,
    title = title,
    description = description,
    dueDate = dueDate,
    isCompleted = isCompleted,
    createdAt = createdAt
)
