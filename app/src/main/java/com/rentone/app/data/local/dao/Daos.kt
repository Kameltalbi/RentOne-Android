package com.rentone.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rentone.app.data.local.entity.ExpenseEntity
import com.rentone.app.data.local.entity.PaymentEntity
import com.rentone.app.data.local.entity.PropertyEntity
import com.rentone.app.data.local.entity.ReminderEntity
import com.rentone.app.data.local.entity.TenantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {
    @Query("SELECT * FROM properties ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getById(id: String): PropertyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(property: PropertyEntity)

    @Query("DELETE FROM properties WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT COUNT(*) FROM properties")
    suspend fun count(): Int
}

@Dao
interface TenantDao {
    @Query("SELECT * FROM tenants ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TenantEntity>>

    @Query("SELECT * FROM tenants WHERE propertyId = :propertyId")
    fun observeByProperty(propertyId: String): Flow<List<TenantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(tenant: TenantEntity)

    @Query("DELETE FROM tenants WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY dueDate DESC")
    fun observeAll(): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(payment: PaymentEntity)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY dueDate ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(reminder: ReminderEntity)

    @Query("UPDATE reminders SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun delete(id: String)
}
