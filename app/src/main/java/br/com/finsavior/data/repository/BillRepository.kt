package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi
import br.com.finsavior.data.model.Asset
import br.com.finsavior.data.model.AssetType
import br.com.finsavior.data.model.Bill
import br.com.finsavior.data.model.BillDTO
import br.com.finsavior.data.model.BillTable
import br.com.finsavior.data.model.CardTransaction
import br.com.finsavior.data.model.FixedBill
import br.com.finsavior.data.model.FixedBillGenerationStrategy
import br.com.finsavior.data.model.GenerateNextYearResponse
import br.com.finsavior.data.model.InstallmentGroup
import br.com.finsavior.data.model.InstallmentInfo
import br.com.finsavior.data.model.MigrateStrategyRequest
import br.com.finsavior.data.model.ToggleActiveRequest
import br.com.finsavior.data.model.UpdateFixedBillPayload
import br.com.finsavior.data.model.UpdateInstallmentPayload

class BillRepository(
    private val api: FinSaviorApi
) {
    private val months = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    /** Converte "YYYY-MM" para o formato esperado pelo backend ("MMM YYYY", ex: "Dec 2026"). */
    fun formatMonthForApi(yearMonth: String): String {
        val parts = yearMonth.split("-")
        val year = parts.getOrNull(0) ?: return yearMonth
        val monthIdx = (parts.getOrNull(1)?.toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        return "${months[monthIdx]} $year"
    }

    suspend fun getBills(yearMonth: String): List<Bill> {
        val formatted = formatMonthForApi(yearMonth)
        return api.getMainBills(formatted).map { it.toBill() }
    }

    suspend fun getCardBills(yearMonth: String): List<CardTransaction> {
        val formatted = formatMonthForApi(yearMonth)
        return api.getCardBills(formatted).map { it.toCardTransaction(formatted) }
    }

    suspend fun getCardExpenses(yearMonth: String, cardId: String): List<CardTransaction> {
        val formatted = formatMonthForApi(yearMonth)
        return api.getCardExpenses(formatted, cardId).map { it.toCardTransaction(formatted, cardId) }
    }

    suspend fun getPaymentCardBills(yearMonth: String): List<CardTransaction> {
        val formatted = formatMonthForApi(yearMonth)
        return api.getPaymentCardBills(formatted).map {
            it.toCardTransaction(formatted).copy(billType = "PAYMENT")
        }
    }

    suspend fun getAssetsBills(yearMonth: String): List<Asset> {
        val formatted = formatMonthForApi(yearMonth)
        return api.getAssetsBills(formatted).map { dto ->
            val category = dto.billCategory.lowercase()
            val billType = dto.billType.lowercase()
            val billName = dto.billName.lowercase()

            val type = when {
                category in setOf("poupança", "savings") ||
                    billType in setOf("poupança", "savings") ||
                    billName.contains("poupança") || billName.contains("reserva") -> AssetType.SAVINGS

                category in setOf("salário", "salary") ||
                    billType in setOf("caixa", "income") ||
                    billName.contains("salário") -> AssetType.SALARY

                category in setOf("investimentos", "investment") -> AssetType.INVESTMENT
                else -> AssetType.OTHER
            }

            Asset(
                id = dto.id.toString(),
                amount = dto.billValue,
                description = dto.billName,
                date = dto.billDate.ifBlank { formatted },
                purchaseDate = dto.purchaseDate,
                type = type
            )
        }
    }

    suspend fun createBill(dto: BillDTO): Bill {
        val created = api.createBill(dto.copy(id = 0L, userId = 0L))
        return created.toBill()
    }

    suspend fun updateBill(dto: BillDTO): Bill {
        return api.updateBill(dto).toBill()
    }

    suspend fun deleteBill(id: String, deleteAll: Boolean = false) {
        api.deleteBill(itemId = id, deleteAll = deleteAll)
    }

    suspend fun batchRegister(bills: List<BillDTO>) {
        api.batchRegister(bills)
    }

    suspend fun getFixedBills(): List<FixedBill> = api.getFixedBills()

    suspend fun generateNextYearFixedBills(year: Int): GenerateNextYearResponse =
        api.generateNextYearFixedBills(year)

    suspend fun updateFixedBill(id: Long, payload: UpdateFixedBillPayload): FixedBill =
        api.updateFixedBill(id, payload)

    suspend fun migrateFixedBillStrategy(
        id: Long,
        strategy: FixedBillGenerationStrategy
    ): FixedBill = api.migrateFixedBillStrategy(id, MigrateStrategyRequest(strategy))

    suspend fun toggleFixedBillActive(id: Long, active: Boolean): FixedBill =
        api.toggleFixedBillActive(id, ToggleActiveRequest(active))

    suspend fun deleteFixedBill(id: Long, deleteFutureOnly: Boolean = false) {
        api.deleteFixedBill(id, deleteFutureOnly)
    }

    suspend fun getInstallments(): List<InstallmentGroup> = api.getInstallments()

    suspend fun updateInstallment(id: Long, payload: UpdateInstallmentPayload): InstallmentGroup =
        api.updateInstallment(id, payload)

    suspend fun deleteInstallment(id: Long, deleteUnpaidOnly: Boolean = false) {
        api.deleteInstallment(id, deleteUnpaidOnly)
    }

    private fun BillDTO.toBill(): Bill = Bill(
        id = id.toString(),
        amount = billValue,
        description = billName,
        date = billDate,
        isPaid = paid,
        category = billCategory.ifBlank { "others" },
        paymentType = paymentType,
        cardId = cardId,
        billTable = billTable.name,
        billType = billType,
        purchaseDate = purchaseDate,
        isRecurrent = isRecurrent,
        fixedBillId = fixedBillId,
        fixedBillGenerationStrategy = fixedBillGenerationStrategy,
        installments = if (installmentCount > 0) {
            InstallmentInfo(current = currentInstallment, total = installmentCount)
        } else null
    )

    private fun BillDTO.toCardTransaction(
        fallbackDate: String,
        fallbackCardId: String = ""
    ): CardTransaction = CardTransaction(
        id = id.toString(),
        amount = billValue,
        description = billName,
        date = billDate.ifBlank { fallbackDate },
        category = billCategory.ifBlank { "others" },
        cardId = cardId ?: fallbackCardId,
        paymentType = paymentType,
        purchaseDate = purchaseDate,
        billType = if (billTable == BillTable.PAYMENT_CARD) "PAYMENT" else billType,
        isRecurrent = isRecurrent,
        fixedBillId = fixedBillId,
        installments = if (installmentCount > 0) {
            InstallmentInfo(current = currentInstallment, total = installmentCount)
        } else null
    )
}
