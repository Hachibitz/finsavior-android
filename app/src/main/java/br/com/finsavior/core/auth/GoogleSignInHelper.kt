package br.com.finsavior.core.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

data class GoogleSignInCredential(
    val idToken: String,
    val email: String?,
    val displayName: String?
)

/**
 * Integração nativa de Login com Google usando Android Credential Manager.
 * Substitui @codetrix-studio/capacitor-google-auth.
 */
object GoogleSignInHelper {
    // Mesmo serverClientId configurado em finsavior-ui/capacitor.config.ts
    private const val SERVER_CLIENT_ID =
        "770396493441-m20ptqar465dckq4ur9hg597t6tq7v3o.apps.googleusercontent.com"

    suspend fun getGoogleIdToken(activityContext: Context): Result<GoogleSignInCredential?> =
        runCatching {
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(SERVER_CLIENT_ID)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = try {
                credentialManager.getCredential(
                    request = request,
                    context = activityContext
                )
            } catch (_: GetCredentialCancellationException) {
                return@runCatching null
            } catch (e: GetCredentialException) {
                throw e
            }

            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleSignInCredential(
                    idToken = googleCred.idToken,
                    email = googleCred.id,
                    displayName = googleCred.displayName
                )
            } else {
                error("Credencial Google inválida retornada pelo sistema.")
            }
        }
}
