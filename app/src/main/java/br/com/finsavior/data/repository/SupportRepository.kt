package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi
import br.com.finsavior.data.model.SupportTicketRequest

class SupportRepository(
    private val api: FinSaviorApi
) {
    suspend fun sendPublicTicket(ticket: SupportTicketRequest): Result<Unit> = runCatching {
        api.sendPublicSupportTicket(ticket.copy(isAuthenticated = false))
    }

    suspend fun sendAuthenticatedTicket(ticket: SupportTicketRequest): Result<Unit> = runCatching {
        api.sendSupportTicket(ticket.copy(isAuthenticated = true))
    }
}
