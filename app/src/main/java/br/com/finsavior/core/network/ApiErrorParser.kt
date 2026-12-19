package br.com.finsavior.core.network

import br.com.finsavior.data.model.ApiErrorResponse
import retrofit2.HttpException

data class ParsedApiError(
    val statusCode: Int?,
    val message: String,
    val errorCode: String? = null
)

object ApiErrorParser {
    fun parse(throwable: Throwable, fallbackMessage: String): ParsedApiError {
        if (throwable is HttpException) {
            val code = throwable.code()
            val errorBody = try {
                throwable.response()?.errorBody()?.string()
            } catch (_: Exception) {
                null
            }
            if (!errorBody.isNullOrBlank()) {
                try {
                    val parsed = NetworkModule.json.decodeFromString<ApiErrorResponse>(errorBody)
                    val msg = parsed.msg ?: parsed.message ?: errorBody
                    return ParsedApiError(
                        statusCode = code,
                        message = msg.ifBlank { fallbackMessage },
                        errorCode = parsed.errorCode
                    )
                } catch (_: Exception) {
                    return ParsedApiError(statusCode = code, message = errorBody.take(240))
                }
            }
            return ParsedApiError(statusCode = code, message = fallbackMessage)
        }
        return ParsedApiError(
            statusCode = null,
            message = throwable.localizedMessage?.takeIf { it.isNotBlank() } ?: fallbackMessage
        )
    }
}
