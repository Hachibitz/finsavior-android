package br.com.finsavior.core.network

import br.com.finsavior.core.storage.TokenStorage
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Intercepta toda requisição HTTP para anexar Authorization: Bearer e Accept-Language.
 * Equivalente ao trecho de headers em finsavior-ui/services/api.ts.
 */
class AuthInterceptor(
    private val tokenStorage: TokenStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()
            .header("Accept-Language", tokenStorage.getLocale())

        val token = tokenStorage.getAccessToken()
        if (!token.isNullOrBlank() && original.header("Authorization") == null) {
            builder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(builder.build())
    }
}
