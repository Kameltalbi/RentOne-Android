package com.rentone.app.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"
    const val DASHBOARD = "dashboard"
    const val ASSETS = "assets"
    const val FINANCES = "finances"
    const val SETTINGS = "settings"
    const val TENANTS = "tenants"
    const val REMINDERS = "reminders"
    const val PREMIUM = "premium"
    const val PROPERTY_DETAIL = "property_detail/{propertyId}"

    fun propertyDetail(propertyId: String) = "property_detail/$propertyId"

    // Legacy
    const val PROPERTIES = "properties"
    const val PAYMENTS = "payments"
    const val EXPENSES = "expenses"
}
