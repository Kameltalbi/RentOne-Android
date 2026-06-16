package com.rentone.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rentone.app.domain.model.AppLanguage
import com.rentone.app.domain.model.SubscriptionPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rentone_prefs")

class UserPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val CURRENCY = stringPreferencesKey("currency")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        val SUBSCRIPTION_PLAN = stringPreferencesKey("subscription_plan")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val BANK_DETAILS = stringPreferencesKey("bank_details")
        val RECEIPT_SIGNATURE = stringPreferencesKey("receipt_signature")
    }

    val language: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "fr")
    }

    val currency: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.CURRENCY] ?: "EUR"
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_DONE] ?: false
    }

    val subscriptionPlan: Flow<SubscriptionPlan> = context.dataStore.data.map { prefs ->
        SubscriptionPlan.valueOf(prefs[Keys.SUBSCRIPTION_PLAN] ?: SubscriptionPlan.FREE.name)
    }

    val userName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.USER_NAME] ?: ""
    }

    val userEmail: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.USER_EMAIL] ?: ""
    }

    val biometricEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.BIOMETRIC_ENABLED] ?: false
    }

    val darkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: false
    }

    val bankDetails: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.BANK_DETAILS] ?: ""
    }

    val receiptSignature: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.RECEIPT_SIGNATURE] ?: ""
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setCurrency(currency: String) {
        context.dataStore.edit { it[Keys.CURRENCY] = currency }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setSubscriptionPlan(plan: SubscriptionPlan) {
        context.dataStore.edit { it[Keys.SUBSCRIPTION_PLAN] = plan.name }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name }
    }

    suspend fun setUserEmail(email: String) {
        context.dataStore.edit { it[Keys.USER_EMAIL] = email }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setBankDetails(details: String) {
        context.dataStore.edit { it[Keys.BANK_DETAILS] = details }
    }

    suspend fun setReceiptSignature(signature: String) {
        context.dataStore.edit { it[Keys.RECEIPT_SIGNATURE] = signature }
    }
}
