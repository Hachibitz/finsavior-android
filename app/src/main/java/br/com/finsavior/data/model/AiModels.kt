package br.com.finsavior.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AiAnalysis(
    val id: String,
    val userId: Long,
    val analysisType: Int,
    val resultAnalysis: String,
    val date: String,
    val startDate: String,
    val finishDate: String,
    val temperature: Double
)

@Serializable
data class AiAdviceDTO(
    val userId: Long? = null,
    val prompt: String? = null,
    val planId: String? = null,
    val analysisTypeId: Int,
    val temperature: Double,
    val startDate: String,
    val finishDate: String,
    val isUsingCoins: Boolean
)

@Serializable
data class AiAdviceResponseDTO(
    val id: Long
)

@Serializable
data class AiBillExtractionDTO(
    val billName: String? = null,
    val billValue: Double? = null,
    val billDescription: String? = null,
    val billCategory: String? = null,
    val isInstallment: Boolean? = null,
    val installmentCount: Int? = null,
    val currentInstallment: Int? = null,
    val isRecurrent: Boolean? = null,
    val possibleDate: String? = null,
    val redirectAction: String? = null
)
