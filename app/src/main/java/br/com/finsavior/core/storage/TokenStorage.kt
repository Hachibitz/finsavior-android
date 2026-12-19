package br.com.finsavior.core.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Armazena tokens JWT e preferências de sessão de forma criptografada
 * usando o Android Keystore (equivalente seguro ao localStorage/sessionStorage do browser).
 */
class TokenStorage(context: Context) {

    private val prefs: SharedPreferences = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (_: Exception) {
        // Fallback raro caso o keystore seja resetado em algum device específico
        context.getSharedPreferences(PREFS_FILE_FALLBACK, Context.MODE_PRIVATE)
    }

    @Volatile
    private var accessTokenMemory: String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getAccessToken(): String? = accessTokenMemory

    fun setAccessToken(token: String) {
        accessTokenMemory = token
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply()
    }

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun setRefreshToken(token: String) {
        prefs.edit().putString(KEY_REFRESH_TOKEN, token).apply()
    }

    fun setRememberMe(remember: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBER_ME, remember).apply()
    }

    fun isRememberMe(): Boolean = prefs.getBoolean(KEY_REMEMBER_ME, true)

    fun setAuthProvider(provider: String) {
        prefs.edit().putString(KEY_AUTH_PROVIDER, provider).apply()
    }

    fun getAuthProvider(): String? = prefs.getString(KEY_AUTH_PROVIDER, null)

    fun setUserEmail(email: String) {
        prefs.edit().putString(KEY_USER_EMAIL, email).apply()
    }

    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)

    fun getLocale(): String = prefs.getString(KEY_LOCALE, "pt-BR") ?: "pt-BR"

    fun setLocale(locale: String) {
        prefs.edit().putString(KEY_LOCALE, locale).apply()
    }

    fun isOnboardingCompleted(): Boolean = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)

    fun setOnboardingCompleted(completed: Boolean = true) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    }

    fun hasSession(): Boolean = !getAccessToken().isNullOrBlank() || !getRefreshToken().isNullOrBlank()

    fun clearSession() {
        accessTokenMemory = null
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_REMEMBER_ME)
            .remove(KEY_AUTH_PROVIDER)
            .remove(KEY_USER_EMAIL)
            .apply()
    }

    private companion object {
        const val PREFS_FILE = "finsavior_secure_prefs"
        const val PREFS_FILE_FALLBACK = "finsavior_prefs_fallback"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_REMEMBER_ME = "remember_me"
        const val KEY_AUTH_PROVIDER = "auth_provider"
        const val KEY_USER_EMAIL = "user_email"
        const val KEY_LOCALE = "locale"
        const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    }
}
