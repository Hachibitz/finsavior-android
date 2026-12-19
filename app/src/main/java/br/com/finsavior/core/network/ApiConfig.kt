package br.com.finsavior.core.network

import br.com.finsavior.BuildConfig

object ApiConfig {
    val BASE_URL: String = BuildConfig.API_BASE_URL
    const val TIMEOUT_SECONDS: Long = 30L
}
