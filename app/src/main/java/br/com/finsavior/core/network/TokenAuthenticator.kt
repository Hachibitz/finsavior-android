package br.com.finsavior.core.network

import br.com.finsavior.core.storage.TokenStorage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

/**
 * Quando o backend responde 401 em uma rota protegida, renova o accessToken
 * usando o refreshToken e reexecuta a requisição original uma única vez.
 * Sincronizado com lock para evitar múltiplas chamadas simultâneas de refresh.
 */
class TokenAuthenticator(
    private val tokenStorage: TokenStorage,
    private val refreshClient: OkHttpClient,
    private val json: Json,
    private val onSessionExpired: () -> Unit
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.contains("/auth/")) return null
        if (responseCount(response) >= 2) {
            tokenStorage.clearSession()
            onSessionExpired()
            return null
        }

        synchronized(lock) {
            val currentToken = tokenStorage.getAccessToken()
            val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")

            // Outra thread já renovou o token enquanto aguardávamos o lock
            if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = tokenStorage.getRefreshToken() ?: run {
                tokenStorage.clearSession()
                onSessionExpired()
                return null
            }

            val newToken = requestNewAccessToken(refreshToken) ?: run {
                tokenStorage.clearSession()
                onSessionExpired()
                return null
            }

            tokenStorage.setAccessToken(newToken)
            return response.request.newBuilder()
                .header("Authorization", "Bearer $newToken")
                .build()
        }
    }

    private fun requestNewAccessToken(refreshToken: String): String? {
        val body = refreshToken.toRequestBody("text/plain; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url("${ApiConfig.BASE_URL}auth/refresh-token")
            .post(body)
            .build()

        return try {
            refreshClient.newCall(request).execute().use { res ->
                if (!res.isSuccessful) return null
                val raw = res.body?.string()?.trim().orEmpty()
                if (raw.isEmpty()) return null
                parseToken(raw)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseToken(raw: String): String? {
        return try {
            val element = json.parseToJsonElement(raw)
            if (element is JsonObject) {
                element["accessToken"]?.jsonPrimitive?.content
                    ?: element["token"]?.jsonPrimitive?.content
                    ?: raw
            } else {
                element.jsonPrimitive.content
            }
        } catch (_: Exception) {
            raw
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
