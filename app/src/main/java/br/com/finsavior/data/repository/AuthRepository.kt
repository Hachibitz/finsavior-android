package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi
import br.com.finsavior.core.storage.TokenStorage
import br.com.finsavior.data.model.LoginRequest
import br.com.finsavior.data.model.PasswordRecoveryRequest
import br.com.finsavior.data.model.ResetPasswordRequest
import br.com.finsavior.data.model.SignUpRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Gerencia autenticação e expõe um StateFlow reativo informando se há sessão ativa.
 */
class AuthRepository(
    private val api: FinSaviorApi,
    private val tokenStorage: TokenStorage
) {
    private val _isAuthenticated = MutableStateFlow(tokenStorage.hasSession())
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    suspend fun login(username: String, password: String, rememberMe: Boolean = true): Result<Unit> =
        runCatching {
            tokenStorage.setRememberMe(rememberMe)
            val response = api.login(LoginRequest(username, password, rememberMe))
            val access = response.resolvedAccessToken()
                ?: error("Access token not found in login response")
            val refresh = response.resolvedRefreshToken()

            tokenStorage.setAccessToken(access)
            if (!refresh.isNullOrBlank()) tokenStorage.setRefreshToken(refresh)
            tokenStorage.setAuthProvider("password")
            if (username.contains("@")) tokenStorage.setUserEmail(username)

            _isAuthenticated.value = true
        }

    suspend fun loginWithGoogle(idToken: String): Result<Unit> = runCatching {
        tokenStorage.setRememberMe(true)
        val body = idToken.toRequestBody("text/plain; charset=utf-8".toMediaType())
        val response = api.loginWithGoogle(body)
        val access = response.resolvedAccessToken()
            ?: error("Access token not found in Google login response")
        val refresh = response.resolvedRefreshToken()

        tokenStorage.setAccessToken(access)
        if (!refresh.isNullOrBlank()) tokenStorage.setRefreshToken(refresh)
        tokenStorage.setAuthProvider("google")

        _isAuthenticated.value = true
    }

    suspend fun registerWithGoogle(idToken: String, email: String? = null): Result<Unit> =
        runCatching {
            tokenStorage.setRememberMe(true)
            val body = idToken.toRequestBody("text/plain; charset=utf-8".toMediaType())
            val response = api.registerWithGoogle(body)
            val access = response.resolvedAccessToken()
                ?: error("Access token not found in Google register response")
            val refresh = response.resolvedRefreshToken()

            tokenStorage.setAccessToken(access)
            if (!refresh.isNullOrBlank()) tokenStorage.setRefreshToken(refresh)
            tokenStorage.setAuthProvider("google")
            if (!email.isNullOrBlank()) tokenStorage.setUserEmail(email)

            _isAuthenticated.value = true
        }

    fun isOnboardingCompleted(): Boolean = tokenStorage.isOnboardingCompleted()

    fun completeOnboarding() {
        tokenStorage.setOnboardingCompleted(true)
    }

    fun saveUserEmail(email: String) {
        tokenStorage.setUserEmail(email)
    }

    suspend fun signUp(request: SignUpRequest): Result<Unit> = runCatching {
        api.signUp(request)
    }

    suspend fun validateSession(): Boolean {
        if (!tokenStorage.hasSession()) {
            _isAuthenticated.value = false
            return false
        }
        return try {
            val valid = api.validateToken()
            _isAuthenticated.value = valid
            if (!valid) tokenStorage.clearSession()
            valid
        } catch (_: Exception) {
            // Se houve refresh via TokenAuthenticator, o token pode ter sido renovado
            val hasSession = tokenStorage.hasSession()
            _isAuthenticated.value = hasSession
            hasSession
        }
    }

    suspend fun passwordRecovery(email: String): Result<Unit> = runCatching {
        api.passwordRecovery(PasswordRecoveryRequest(email))
    }

    suspend fun resetPassword(token: String, newPassword: String): Result<Unit> = runCatching {
        api.resetPassword(ResetPasswordRequest(token, newPassword))
    }

    fun logout() {
        tokenStorage.clearSession()
        _isAuthenticated.value = false
    }

    fun onSessionExpired() {
        tokenStorage.clearSession()
        _isAuthenticated.value = false
    }
}
