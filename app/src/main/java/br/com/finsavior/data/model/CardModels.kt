package br.com.finsavior.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CardDTO(
    val id: Long = 0L,
    val name: String,
    val style: String? = null
)

data class CreditCard(
    val id: String,
    val name: String,
    val last4Digits: String = "****",
    val styleKey: String = "SLATE_DARK",
    val limit: Double = 0.0,
    val dueDateStr: String = "10"
) {
    companion object {
        val AVAILABLE_STYLES = listOf(
            "SLATE_DARK",
            "INDIGO_BLUE",
            "ROSE_PINK",
            "EMERALD_TEAL",
            "AMBER_ORANGE",
            "VIOLET_PURPLE",
            "CYAN_BLUE"
        )
    }
}
