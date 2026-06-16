package com.rentone.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.rentone.app.data.local.dao.ExpenseDao
import com.rentone.app.data.local.dao.PaymentDao
import com.rentone.app.data.local.dao.PropertyDao
import com.rentone.app.data.local.dao.ReminderDao
import com.rentone.app.data.local.dao.TenantDao
import com.rentone.app.data.local.entity.ExpenseEntity
import com.rentone.app.data.local.entity.PaymentEntity
import com.rentone.app.data.local.entity.PropertyEntity
import com.rentone.app.data.local.entity.ReminderEntity
import com.rentone.app.data.local.entity.TenantEntity

@Database(
    entities = [
        PropertyEntity::class,
        TenantEntity::class,
        PaymentEntity::class,
        ExpenseEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RentOneDatabase : RoomDatabase() {
    abstract fun propertyDao(): PropertyDao
    abstract fun tenantDao(): TenantDao
    abstract fun paymentDao(): PaymentDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var instance: RentOneDatabase? = null

        fun get(context: Context): RentOneDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RentOneDatabase::class.java,
                    "rentone.db"
                ).build().also { instance = it }
            }
    }
}
