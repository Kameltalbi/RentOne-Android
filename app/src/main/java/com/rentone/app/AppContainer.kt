package com.rentone.app

import android.content.Context
import com.rentone.app.billing.BillingManager
import com.rentone.app.data.local.RentOneDatabase
import com.rentone.app.data.preferences.UserPreferences
import com.rentone.app.data.repository.RentOneRepository
import com.rentone.app.pdf.FiscalReportExporter
import com.rentone.app.pdf.ReceiptPdfGenerator
import com.rentone.app.share.ShareHelper

class AppContainer(context: Context) {
    val appContext = context.applicationContext
    private val database = RentOneDatabase.get(appContext)
    val preferences = UserPreferences(appContext)

    val repository = RentOneRepository(database, preferences)
    val receiptPdfGenerator = ReceiptPdfGenerator(appContext)
    val fiscalReportExporter = FiscalReportExporter(appContext)
    val shareHelper = ShareHelper(appContext)
    val billingManager = BillingManager(appContext)
}
