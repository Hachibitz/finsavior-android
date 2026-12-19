package br.com.finsavior.core.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

data class GoogleSignInCredential(
    val idToken: String,
    val email: String?,
    val displayName: String?
)

/**
 * Integração nativa de Login com Google usando Android Credential Manager.
 * Usa GetSignInWithGoogleOption (fluxo recomendado pelo Google para botão explícito),
 * evitando o erro comum "No credentials available" do One Tap (GetGoogleIdOption).
 *
 * Requisito no Google Cloud / Firebase Console:
 * - Client ID Web (serverClientId) configurado abaixo
 * - Client ID Android para o package "br.com.finsavior" com o SHA-1 da keystore (debug e release)
 * - Pelo menos uma conta Google conectada no dispositivo/emulador
 */
object GoogleSignInHelper {
    // OAuth 2.0 Web Client ID (público, não é secret). Mesmo valor de finsavior-ui/capacitor.config.ts
    private const val SERVER_CLIENT_ID =
        "770396493441-m20ptqar465dckq4ur9hg597t6tq7v3o.apps.googleusercontent.com"

    suspend fun getGoogleIdToken(activityContext: Context): Result<GoogleSignInCredential?> =
        runCatching {
            val credentialManager = CredentialManager.create(activityContext)
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(SERVER_CLIENT_ID)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val result = try {
                credentialManager.getCredential(
                    request = request,
                    context = activityContext
                )
            } catch (_: GetCredentialCancellationException) {
                return@runCatching null
            } catch (_: NoCredentialException) {
                error(
                    "Nenhuma conta Google disponível neste aparelho. " +
                        "Verifique se há uma conta Google logada no dispositivo e se o SHA-1 de debug " +
                        "está cadastrado no Firebase/Google Cloud."
                )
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
