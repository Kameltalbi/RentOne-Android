package com.rentone.app.auth

import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.fragment.app.FragmentActivity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.rentone.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class GoogleUser(val displayName: String, val email: String)

class GoogleAuthHelper(private val activity: FragmentActivity) {

    private val credentialManager = CredentialManager.create(activity)

    suspend fun signIn(): Result<GoogleUser> = withContext(Dispatchers.IO) {
        val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (clientId.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Configure GOOGLE_WEB_CLIENT_ID dans build.gradle.kts")
            )
        }
        try {
            val option = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val google = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(
                    GoogleUser(
                        displayName = google.displayName ?: google.id,
                        email = google.id
                    )
                )
            } else {
                Result.failure(IllegalStateException("Identifiants Google invalides"))
            }
        } catch (e: GetCredentialException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
