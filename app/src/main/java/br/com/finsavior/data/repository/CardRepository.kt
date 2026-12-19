package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi
import br.com.finsavior.data.model.CardDTO
import br.com.finsavior.data.model.CreditCard

class CardRepository(
    private val api: FinSaviorApi
) {
    suspend fun getCards(): List<CreditCard> =
        api.getCards().map { it.toCreditCard() }

    suspend fun createCard(name: String, styleKey: String): CreditCard =
        api.createCard(CardDTO(name = name, style = styleKey)).toCreditCard()

    suspend fun updateCard(card: CreditCard): CreditCard =
        api.updateCard(
            CardDTO(
                id = card.id.toLongOrNull() ?: 0L,
                name = card.name,
                style = card.styleKey
            )
        ).toCreditCard()

    suspend fun deleteCard(id: String) {
        api.deleteCard(id)
    }

    private fun CardDTO.toCreditCard(): CreditCard = CreditCard(
        id = id.toString(),
        name = name,
        styleKey = style ?: "SLATE_DARK"
    )
}
