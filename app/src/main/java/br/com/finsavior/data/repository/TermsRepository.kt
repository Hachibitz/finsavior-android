package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi

class TermsRepository(
    private val api: FinSaviorApi
) {
    suspend fun getTerms(): String = api.getTerms().string()
    suspend fun getPrivacyPolicy(): String = api.getPrivacyPolicy().string()
}
