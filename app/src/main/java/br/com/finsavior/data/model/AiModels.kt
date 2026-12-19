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

@Serializable
data class QuickInsightResponse(
    val insight: String = ""
)

@Serializable
data class ChatRequest(
    val question: String,
    val chatHistory: List<String> = emptyList(),
    val date: String? = null,
    val isUsingCoins: Boolean = false
)

@Serializable
data class ChatResponse(
    val answer: String = ""
)

@Serializable
data class ChatHistoryDTO(
    val userMessage: String = "",
    val assistantResponse: String = "",
    val createdAt: String = ""
)

data class ChatMessage(
    val role: String, // "user" or "assistant"
    val content: String
)

@Serializable
data class GoalAdviceResponse(
    val advice: String = ""
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val type: String = "info", // "info", "success", "warning", "error", "ai"
    val timestampMillis: Long = System.currentTimeMillis(),
    val read: Boolean = false,
    val targetTab: String? = null
)
