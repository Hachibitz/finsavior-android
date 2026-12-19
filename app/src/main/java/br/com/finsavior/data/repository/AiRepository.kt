package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi
import br.com.finsavior.data.model.AiAdviceDTO
import br.com.finsavior.data.model.AiAdviceResponseDTO
import br.com.finsavior.data.model.AiAnalysis
import br.com.finsavior.data.model.ChatMessage
import br.com.finsavior.data.model.ChatRequest

class AiRepository(
    private val api: FinSaviorApi
) {
    suspend fun getQuickInsight(yearMonth: String): String = try {
        api.getQuickInsight(yearMonth).insight.ifBlank {
            "Mantenha o foco nos seus objetivos financeiros!"
        }
    } catch (_: Exception) {
        "Mantenha o foco nos seus objetivos financeiros!"
    }

    suspend fun getAnalyses(): List<AiAnalysis> = try {
        api.getAnalyses()
    } catch (_: Exception) {
        emptyList()
    }

    suspend fun getAdviceById(id: Long): AiAnalysis = api.getAdviceById(id.toString())

    suspend fun generateFullReport(dto: AiAdviceDTO): AiAdviceResponseDTO =
        api.generateFullReport(dto)

    suspend fun deleteAnalysis(id: String) {
        api.deleteAnalysis(id)
    }

    suspend fun chatWithSavi(
        question: String,
        history: List<String>,
        yearMonth: String,
        isUsingCoins: Boolean = false
    ): String {
        return api.chatWithSavi(
            ChatRequest(
                question = question,
                chatHistory = history,
                date = yearMonth,
                isUsingCoins = isUsingCoins
            )
        ).answer
    }

    suspend fun getChatHistory(offset: Int = 0, limit: Int = 30): List<ChatMessage> = try {
        api.getChatHistory(offset, limit).flatMap { dto ->
            listOf(
                ChatMessage(role = "user", content = dto.userMessage),
                ChatMessage(role = "assistant", content = dto.assistantResponse)
            )
        }
    } catch (_: Exception) {
        emptyList()
    }

    suspend fun clearChatHistory() {
        api.clearChatHistory()
    }
}
