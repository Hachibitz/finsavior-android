package br.com.finsavior.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
    val rememberMe: Boolean = true
)

@Serializable
data class SignUpRequest(
    val username: String,
    val email: String,
    val password: String,
    val firstName: String? = null,
    val lastName: String? = null
)

@Serializable
data class AuthTokenResponse(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val token: String? = null
) {
    fun resolvedAccessToken(): String? = accessToken ?: token
    fun resolvedRefreshToken(): String? = refreshToken ?: token
}

@Serializable
data class PasswordRecoveryRequest(
    val email: String
)

@Serializable
data class ResetPasswordRequest(
    val token: String,
    val newPassword: String
)

@Serializable
data class ApiErrorResponse(
    val msg: String? = null,
    val message: String? = null,
    val errorCode: String? = null
)
