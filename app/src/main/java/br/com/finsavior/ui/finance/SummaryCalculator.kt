package br.com.finsavior.ui.finance

import br.com.finsavior.data.model.Asset
import br.com.finsavior.data.model.Bill
import br.com.finsavior.data.model.CardTransaction
import br.com.finsavior.data.model.SummaryData
import br.com.finsavior.data.model.SummaryStatus

object SummaryCalculator {
    fun calculate(
        bills: List<Bill>,
        cardTransactions: List<CardTransaction>,
        paymentCardBills: List<CardTransaction>,
        assets: List<Asset>
    ): SummaryData {
        val totalIncome = assets.sumOf { it.amount }
        val mainExpenses = bills.sumOf { it.amount }
        val cardExpenses = cardTransactions.sumOf { it.amount }
        val paidCards = paymentCardBills.sumOf { it.amount }

        // Saldo realizado usa despesas pagas + pagamentos de fatura; previsão inclui tudo
        val realizedExpense = bills.filter { it.isPaid }.sumOf { it.amount } + paidCards
        val totalExpense = mainExpenses + cardExpenses
        val totalBalance = totalIncome - realizedExpense
        val forecastBalance = totalIncome - totalExpense

        val status = when {
            forecastBalance < 0 -> SummaryStatus.RED
            totalIncome > 0 && forecastBalance < totalIncome * 0.15 -> SummaryStatus.YELLOW
            else -> SummaryStatus.GREEN
        }

        return SummaryData(
            totalBalance = totalBalance,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            forecastBalance = forecastBalance,
            status = status
        )
    }

    fun categoryBreakdown(
        bills: List<Bill>,
        cardTransactions: List<CardTransaction>
    ): List<Pair<String, Double>> {
        val totals = mutableMapOf<String, Double>()
        bills.forEach { b ->
            val key = b.category.ifBlank { "others" }.lowercase()
            totals[key] = (totals[key] ?: 0.0) + b.amount
        }
        cardTransactions.forEach { tx ->
            val key = tx.category.ifBlank { "others" }.lowercase()
            totals[key] = (totals[key] ?: 0.0) + tx.amount
        }
        return totals.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }
}
